package id.tuturium.app

import android.content.Context
import android.os.SystemClock
import com.google.android.gms.auth.api.identity.ClearTokenRequest
import com.google.android.gms.auth.api.identity.Identity
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

/** A local library is linked to one Drive account after its first cloud transfer. */
fun isCompatibleCloudAccount(saved: String?, next: String): Boolean =
    next.isNotBlank() && (saved == null || saved.trim().equals(next.trim(), ignoreCase = true))

internal fun isMatchingDriveAccount(selected: String, authorized: String?): Boolean =
    selected.isNotBlank() && !authorized.isNullOrBlank() &&
        selected.trim().equals(authorized.trim(), ignoreCase = true)

internal open class CloudAccessException(message: String) : java.io.IOException(message)
internal class DriveHttpException(val status: Int, message: String) : CloudAccessException(message)

internal data class TuturiumCloudState(
    val email: String? = null,
    val displayName: String? = null,
    val photoUrl: String? = null,
    val connected: Boolean = false,
    val busy: Boolean = false,
    val message: String = "Masuk dengan Google untuk menggunakan penyimpanan Drive.",
    val lastSynced: Long = 0L,
    val failed: Boolean = false,
    val backupBytes: Long = 0,
    val backupFrequency: BackupFrequency = BackupFrequency.DAILY,
    val backupCellular: Boolean = true,
    val sentBytes: Long = 0,
    val transferBytes: Long = 0,
    val manualBackupActive: Boolean = false
) {
    val driveStatus: String get() = when {
        email == null -> "Belum terhubung"
        busy && connected -> "Menyinkronkan…"
        busy -> "Menghubungkan…"
        failed -> "Gagal"
        connected -> "Terhubung"
        else -> "Menunggu"
    }
}

internal object TuturiumCloud {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val mutex = Mutex()
    private val mutable = MutableStateFlow(TuturiumCloudState())
    val state = mutable.asStateFlow()
    private val archiveRevision = MutableStateFlow(0)
    val restoredArchives = archiveRevision.asStateFlow()

    @Volatile private var manualBackupJob: Job? = null
    @Volatile private var token: String? = null
    @Volatile private var authorizedAt = 0L
    @Volatile private var requiresConsent = false

    val shouldReconnect: Boolean get() = state.value.email != null && !state.value.busy &&
        (!state.value.connected || tokenExpired())

    private fun tokenExpired() = token == null || SystemClock.elapsedRealtime() - authorizedAt >= 45 * 60_000L

    fun hasAttemptedDriveConsent(context: Context) = prefs(context).getBoolean("drive_consent_attempted", false)
    fun rememberDriveConsentAttempt(context: Context) {
        prefs(context).edit().putBoolean("drive_consent_attempted", true).apply()
    }

    fun message(text: String) { mutable.update { it.copy(message = text, busy = false) } }
    fun waiting(text: String) { mutable.update { it.copy(message = text, busy = true, failed = false) } }

    fun restoreIdentity(context: Context) {
        if (state.value.email != null) return
        val saved = prefs(context)
        val account = saved.getString("session_email", null) ?: return
        mutable.value = TuturiumCloudState(account, saved.getString("display_name", null),
            saved.getString("photo_url", null), message = "Google Drive akan diperiksa otomatis.",
            lastSynced = saved.getLong("last_synced", 0L), backupBytes = saved.getLong("backup_bytes", 0L),
            backupFrequency = policy(context).frequency, backupCellular = policy(context).cellular)
        DriveBackupJob.schedule(context, policy(context), true)
    }

    fun signIn(context: Context, email: String, displayName: String?, photoUrl: String?) {
        val account = email.trim()
        if (!isCompatibleCloudAccount(prefs(context).getString("account_email", null), account)) {
            throw CloudAccessException("Pustaka ini terhubung ke akun Google lain. Pilih akun yang sebelumnya digunakan.")
        }
        val previous = state.value.takeIf { isMatchingDriveAccount(account, it.email) }
        val name = displayName?.trim()?.take(120)?.takeIf { it.isNotEmpty() } ?: previous?.displayName
        val photo = photoUrl?.takeIf { it.startsWith("https://") }?.take(2048) ?: previous?.photoUrl
        prefs(context).edit().putString("session_email", account)
            .putString("display_name", name).putString("photo_url", photo).apply()
        mutable.value = TuturiumCloudState(account, name, photo,
            message = "Memeriksa Google Drive…", lastSynced = previous?.lastSynced ?: 0L,
            backupBytes = previous?.backupBytes ?: 0, backupFrequency = policy(context).frequency,
            backupCellular = policy(context).cellular)
        DriveBackupJob.schedule(context, policy(context), true)
    }

    suspend fun connect(context: Context, account: String, accessToken: String) =
        withContext(Dispatchers.IO) {
            mutex.withLock {
                waiting("Memverifikasi akun Google Drive…")
                val verifiedToken = try {
                    verifyDriveAccount(accessToken, account)
                    accessToken
                } catch (error: DriveHttpException) {
                    if (error.status != 401) throw error
                    clearCachedToken(context, accessToken)
                    renewToken(context, account)
                }
                val saved = prefs(context)
                if (!isCompatibleCloudAccount(saved.getString("account_email", null), account)) {
                    throw CloudAccessException("Pustaka ini terhubung ke akun Google lain.")
                }
                // Remember the account before applying a remote snapshot or sending local data.
                if (!saved.edit().putString("account_email", account).commit()) {
                    throw CloudAccessException("Akun Drive tidak dapat disimpan di perangkat.")
                }
                token = verifiedToken
                authorizedAt = SystemClock.elapsedRealtime()
                try {
                    syncWithRenewal(context, account, verifiedToken, publish = false)
                } catch (error: BackupNetworkUnavailable) {
                    message(error.message.orEmpty())
                }
                requiresConsent = false
                rememberDriveConsentAttempt(context)
                mutable.update { it.copy(connected = true, failed = false) }
            }
        }

    // Changes are saved locally. Never upload just because the reading position changed.
    @Suppress("UNUSED_PARAMETER")
    fun markDirty(context: Context) = Unit

    fun policy(context: Context): BackupPolicy {
        val p = prefs(context)
        val frequency = runCatching { BackupFrequency.valueOf(p.getString("backup_frequency", "DAILY").orEmpty()) }
            .getOrDefault(BackupFrequency.DAILY)
        return BackupPolicy(frequency, p.getBoolean("backup_cellular", true))
    }

    fun setBackupPolicy(context: Context, next: BackupPolicy) {
        val previous = policy(context)
        prefs(context).edit().putString("backup_frequency", next.frequency.name)
            .putBoolean("backup_cellular", next.cellular).apply {
                if (next.frequency != previous.frequency) putLong("backup_schedule_anchor", System.currentTimeMillis())
            }.apply()
        mutable.update { it.copy(backupFrequency = next.frequency, backupCellular = next.cellular) }
        DriveBackupJob.schedule(context, next, state.value.email != null, replace = true)
    }

    fun requestBackup(context: Context) {
        if (state.value.busy || state.value.manualBackupActive || state.value.email == null) return
        waiting("Menyiapkan cadangan…")
        mutable.update { it.copy(manualBackupActive = true, sentBytes = 0, transferBytes = 0) }
        manualBackupJob = scope.launch {
            runBackup(context.applicationContext, manual = true)
        }.also { job ->
            job.invokeOnCompletion { error ->
                if (error is CancellationException) message("Pencadangan dibatalkan.")
                mutable.update { it.copy(manualBackupActive = false, busy = false, sentBytes = 0, transferBytes = 0) }
            }
        }
    }

    fun cancelManualBackup() {
        if (!state.value.manualBackupActive) return
        waiting("Membatalkan cadangan…")
        manualBackupJob?.cancel()
    }

    suspend fun runScheduledBackup(context: Context): Boolean = runBackup(context, manual = false)

    private suspend fun runBackup(context: Context, manual: Boolean): Boolean = withContext(Dispatchers.IO) {
        restoreIdentity(context)
        mutex.withLock {
            val email = state.value.email ?: return@withLock false
            val current = policy(context)
            val saved = prefs(context)
            val last = maxOf(saved.getLong("backup_last_check", 0), saved.getLong("backup_schedule_anchor", 0))
            if (!manual && !current.due(last, System.currentTimeMillis()))
                return@withLock false
            try {
                current.requireNetwork(context)
                waiting("Menyiapkan cadangan…")
                BackupNotification.show(context)
                val currentToken = if (tokenExpired()) renewToken(context, email) else checkNotNull(token)
                syncWithRenewal(context, email, currentToken, publish = true, automatic = !manual)
                mutable.update { it.copy(connected = true, failed = false) }
                false
            } catch (error: CancellationException) {
                throw error
            } catch (error: BackupNetworkUnavailable) {
                message(error.message.orEmpty())
                !manual && policy(context).frequency != BackupFrequency.MANUAL
            } catch (error: DriveConsentRequired) {
                requiresConsent = true
                driveFailure(error.message.orEmpty())
                false
            } catch (error: Exception) {
                driveFailure(googleAccessMessage(error, drive = true))
                !manual
            } finally {
                BackupNotification.hide(context)
                mutable.update { it.copy(busy = false, sentBytes = 0, transferBytes = 0) }
            }
        }
    }

    private suspend fun syncWithRenewal(
        context: Context, email: String, accessToken: String, publish: Boolean, automatic: Boolean = false
    ) {
        val job = kotlin.coroutines.coroutineContext[Job]
        fun client(token: String) = DriveAppDataClient(token) {
            job?.ensureActive()
            val current = policy(context)
            if (automatic && current.frequency == BackupFrequency.MANUAL) {
                throw BackupNetworkUnavailable("Pencadangan otomatis nonaktif.")
            }
            current.requireNetwork(context)
        }
        try {
            sync(context.applicationContext, client(accessToken), publish)
            if (token != accessToken) {
                token = accessToken
                authorizedAt = SystemClock.elapsedRealtime()
            }
        } catch (error: DriveHttpException) {
            if (error.status != 401) throw error
            clearCachedToken(context, accessToken)
            sync(context.applicationContext, client(renewToken(context, email)), publish)
        }
    }

    private suspend fun clearCachedToken(context: Context, accessToken: String) {
        token = null
        val client = Identity.getAuthorizationClient(context.applicationContext)
        client.clearToken(ClearTokenRequest.builder().setToken(accessToken).build()).await()
    }

    private fun verifyDriveAccount(accessToken: String, email: String) {
        if (!isMatchingDriveAccount(email, DriveAppDataClient(accessToken).accountEmail()))
            throw CloudAccessException("Izin Drive diberikan untuk akun berbeda. Pilih akun Google yang sama.")
    }

    private class DriveConsentRequired : CloudAccessException(
        "Google Drive memerlukan izin. Buka status Drive untuk melanjutkan.")

    private suspend fun renewToken(context: Context, email: String): String {
        val client = Identity.getAuthorizationClient(context.applicationContext)
        val granted = client.authorize(driveAuthorization(email)).await()
        val accessToken = granted.accessToken
        if (granted.hasResolution() || accessToken.isNullOrBlank() ||
            DRIVE_APPDATA_SCOPE !in granted.grantedScopes
        ) throw DriveConsentRequired()
        verifyDriveAccount(accessToken, email)
        token = accessToken
        authorizedAt = SystemClock.elapsedRealtime()
        return accessToken
    }

    private fun sync(context: Context, api: DriveAppDataClient, publish: Boolean) {
        val saved = prefs(context)
        waiting(if (publish) "Mencadangkan ke Google Drive…" else "Memeriksa cadangan Google Drive…")
        val result = IncrementalDriveArchive(context, api).sync(
            saved.getString("v2_index_md5", null), saved.getString("last_remote_md5", null), publish,
            onProgress = { sent, total ->
                val state = mutable.value
                if (total != state.transferBytes || (sent * 100 / total.coerceAtLeast(1) !=
                        state.sentBytes * 100 / state.transferBytes.coerceAtLeast(1))) {
                    mutable.update { it.copy(sentBytes = sent, transferBytes = total,
                        message = if (total <= 0) "Memverifikasi cadangan…" else it.message) }
                }
            }
        ) { archiveRevision.update { it + 1 } }
        val timestamp = result.time.takeIf { it > 0 } ?: saved.getLong("last_synced", 0L)
        val size = result.bytes.takeIf { it > 0 } ?: saved.getLong("backup_bytes", 0L)
        saved.edit().apply {
            result.digest?.let { putString("v2_index_md5", it) }
            result.legacyDigest?.let { putString("last_remote_md5", it) }
            if (publish) putLong("backup_last_check", System.currentTimeMillis())
            putLong("last_synced", timestamp).putLong("backup_bytes", size)
        }.apply()
        mutable.update { it.copy(busy = false, connected = true, failed = false, lastSynced = timestamp,
            backupBytes = size, message = when {
                result.wrote -> "Cadangan berhasil."
                publish -> "Tidak ada perubahan untuk dicadangkan."
                result.restored -> "Cadangan berhasil dipulihkan."
                else -> "Google Drive terhubung."
            }) }
    }

    fun driveFailure(text: String) {
        mutable.update { it.copy(connected = false, busy = false, failed = true, message = text) }
    }

    suspend fun disconnect(context: Context) {
        mutex.withLock {
            token = null
            authorizedAt = 0L
            requiresConsent = false
            prefs(context).edit().remove("session_email").remove("display_name").remove("photo_url").apply()
            DriveBackupJob.schedule(context, policy(context), false)
            mutable.value = TuturiumCloudState()
        }
    }

    private fun prefs(context: Context) = context.getSharedPreferences("tuturium_cloud", Context.MODE_PRIVATE)
}
