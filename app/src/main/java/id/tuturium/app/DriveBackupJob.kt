package id.tuturium.app

import android.app.job.JobInfo
import android.app.job.JobParameters
import android.app.job.JobScheduler
import android.app.job.JobService
import android.content.ComponentName
import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import kotlinx.coroutines.*

internal enum class BackupFrequency(val label: String, val interval: Long) {
    DAILY("Harian", 86_400_000), WEEKLY("Mingguan", 7 * 86_400_000L),
    MONTHLY("Bulanan", 30 * 86_400_000L), MANUAL("Hanya saat mengetuk Cadangkan", 0);
}

internal data class BackupPolicy(val frequency: BackupFrequency = BackupFrequency.DAILY, val cellular: Boolean = true) {
    fun allows(online: Boolean, unmetered: Boolean) = online && (cellular || unmetered)
    fun due(last: Long, now: Long) = frequency.interval > 0 && (last <= 0 || now - last >= frequency.interval)
    fun requireNetwork(context: Context) {
        val manager = context.getSystemService(ConnectivityManager::class.java)
        val caps = manager.getNetworkCapabilities(manager.activeNetwork)
        val connected = caps?.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED) == true
        val unmetered = caps?.hasCapability(NetworkCapabilities.NET_CAPABILITY_NOT_METERED) == true
        if (!allows(connected, unmetered)) throw BackupNetworkUnavailable(
            if (!connected) "Menunggu koneksi internet." else "Menunggu Wi-Fi. Cadangan lewat data seluler nonaktif.")
    }
}
internal class BackupNetworkUnavailable(message: String) : CloudAccessException(message)

class DriveBackupJob : JobService() {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private var worker: Job? = null

    override fun onStartJob(params: JobParameters): Boolean {
        worker = scope.launch {
            val retry = TuturiumCloud.runScheduledBackup(applicationContext)
            jobFinished(params, retry)
        }
        return true
    }
    override fun onStopJob(params: JobParameters): Boolean {
        worker?.cancel()
        return true
    }
    override fun onDestroy() {
        scope.cancel()
        super.onDestroy()
    }

    companion object {
        private const val ID = 23753
        internal fun schedule(context: Context, policy: BackupPolicy, signedIn: Boolean, replace: Boolean = false) {
            val scheduler = context.getSystemService(JobScheduler::class.java)
            if (!signedIn || policy.frequency == BackupFrequency.MANUAL) {
                scheduler.cancel(ID)
                return
            }
            if (!replace && scheduler.getPendingJob(ID) != null) return
            // Check periodically using the successful-backup timestamp for the user's actual cadence.
            // This avoids postponing the next run merely because the app was reopened.
            val info = JobInfo.Builder(ID, ComponentName(context, DriveBackupJob::class.java))
                .setPersisted(true).setPeriodic(3_600_000L, 900_000L)
                .setRequiredNetworkType(if (policy.cellular) JobInfo.NETWORK_TYPE_ANY else JobInfo.NETWORK_TYPE_UNMETERED)
                .build()
            scheduler.schedule(info)
        }
    }
}
