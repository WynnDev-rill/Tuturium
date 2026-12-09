package id.tuturium.app

import android.annotation.SuppressLint
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Intent
import android.os.Build
import android.os.IBinder
import android.os.PowerManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.collect

/** Owns the user-initiated transfer independently of the reader Activity. */
internal class TranslationDownloadService : Service() {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private val model by lazy { Translation.get(applicationContext).model }
    private val notifications by lazy { getSystemService(NotificationManager::class.java) }
    private var foreground = false
    private var session: Job? = null
    private var stateJob: Job? = null
    private var wakeLock: PowerManager.WakeLock? = null
    private var latestStartId = 0

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        latestStartId = startId
        when (intent?.action) {
            PAUSE -> {
                model.pause()
                if (session == null) stopSelf(startId)
                return START_NOT_STICKY
            }
            CANCEL -> {
                model.cancel()
                notifications.cancel(NOTIFICATION)
                if (session == null) stopSelf(startId)
                return START_NOT_STICKY
            }
        }
        if (foreground) {
            if (session?.isCompleted == false) return START_NOT_STICKY
            finish(keepPausedNotification = false, stopService = false)
        }
        notifications.createNotificationChannel(NotificationChannel(
            CHANNEL, "Unduhan model offline", NotificationManager.IMPORTANCE_LOW
        ))
        try {
            startForeground(NOTIFICATION, notification(model.state.value.copy(
                paused = false, status = "Menyiapkan unduhan…")))
        } catch (_: Exception) {
            model.serviceUnavailable()
            stopSelf(startId)
            return START_NOT_STICKY
        }
        foreground = true
        acquireWakeLock()
        val transfer = model.startTransfer()
        session = transfer
        if (transfer == null) {
            finish()
            return START_NOT_STICKY
        }
        stateJob = scope.launch {
            var lastPercent = -1
            var lastStatus: String? = null
            model.state.collect { value ->
                val received = value.received ?: return@collect
                val percent = modelDownloadPercent(received)
                if (foreground && !value.paused && (percent != lastPercent || value.status != lastStatus)) {
                    lastPercent = percent
                    lastStatus = value.status
                    show(notification(value))
                }
            }
        }
        scope.launch {
            transfer.join()
            if (session === transfer) finish()
        }
        return START_NOT_STICKY
    }

    // On Android 15+ this may be called after the dataSync service time budget is used.
    override fun onTimeout(startId: Int, fgsType: Int) {
        model.pause()
        finish(keepPausedNotification = false)
    }

    private fun finish(keepPausedNotification: Boolean = true, stopService: Boolean = true) {
        stateJob?.cancel()
        stateJob = null
        session = null
        releaseWakeLock()
        if (foreground) stopForeground(STOP_FOREGROUND_REMOVE)
        foreground = false
        val state = model.state.value
        if (keepPausedNotification && state.paused) show(notification(state))
        if (stopService) stopSelf(latestStartId)
    }

    override fun onDestroy() {
        if (session?.isActive == true) model.pause()
        releaseWakeLock()
        scope.cancel()
        super.onDestroy()
    }

    @SuppressLint("MissingPermission") // Caller asks on Android 13+; denied permission is safe.
    private fun show(notification: Notification) {
        runCatching { notifications.notify(NOTIFICATION, notification) }
    }

    private fun notification(value: TranslationDownload): Notification {
        val title = if (value.paused) "Unduhan TranslateGemma dijeda" else "Mengunduh TranslateGemma 4B"
        val received = value.received ?: 0L
        val percent = modelDownloadPercent(received)
        val detail = value.error ?: when {
            value.paused -> "$percent% · ${received / 1_000_000} MB tersimpan"
            received >= TRANSLATION_MODEL_BYTES -> "Memeriksa checksum model…"
            received > 0 -> "$percent% · ${received / 1_000_000} MB dari 2.380 MB"
            else -> value.status ?: "Menyiapkan unduhan…"
        }
        val openApp = PendingIntent.getActivity(this, 910, Intent(this, MainActivity::class.java)
            .addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP), FLAGS)
        return Notification.Builder(this, CHANNEL)
            .setSmallIcon(android.R.drawable.stat_sys_download)
            .setContentTitle(title).setContentText(detail)
            .setContentIntent(openApp)
            .setOnlyAlertOnce(true).setOngoing(!value.paused)
            .setProgress(100, percent, received == 0L || (!value.paused && received >= TRANSLATION_MODEL_BYTES))
            .also { builder ->
                if (Build.VERSION.SDK_INT >= 31 && !value.paused)
                    builder.setForegroundServiceBehavior(Notification.FOREGROUND_SERVICE_IMMEDIATE)
                if (value.paused) builder.addAction(
                    Notification.Action.Builder(null, "Lanjutkan",
                        PendingIntent.getForegroundService(this, 911,
                            Intent(this, TranslationDownloadService::class.java), FLAGS)).build()
                ) else builder.addAction(action("Jeda", PAUSE, 912))
                builder.addAction(action("Batalkan", CANCEL, 913))
            }.build()
    }

    private fun action(label: String, action: String, code: Int): Notification.Action =
        Notification.Action.Builder(null, label, PendingIntent.getService(this, code,
            Intent(this, TranslationDownloadService::class.java).setAction(action), FLAGS)).build()

    private fun acquireWakeLock() {
        runCatching {
            wakeLock = getSystemService(PowerManager::class.java)
                .newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "Tuturium:Terjemahan")
                .apply { acquire(2 * 60 * 60 * 1000L) }
        }
    }

    private fun releaseWakeLock() {
        wakeLock?.let { if (it.isHeld) it.release() }
        wakeLock = null
    }

    companion object {
        private const val PAUSE = "id.tuturium.app.TRANSLATION_DOWNLOAD_PAUSE"
        private const val CANCEL = "id.tuturium.app.TRANSLATION_DOWNLOAD_CANCEL"
        private const val CHANNEL = "offline-model-download"
        private const val NOTIFICATION = 12701
        private const val FLAGS = PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE

        fun clearPausedNotification(context: android.content.Context) {
            context.getSystemService(NotificationManager::class.java).cancel(NOTIFICATION)
        }
    }
}

internal fun modelDownloadPercent(received: Long): Int =
    ((received.coerceIn(0L, TRANSLATION_MODEL_BYTES) * 100L) / TRANSLATION_MODEL_BYTES).toInt()
