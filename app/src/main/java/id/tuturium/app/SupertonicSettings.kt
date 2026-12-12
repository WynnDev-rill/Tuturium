package id.tuturium.app

import android.content.Context
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import java.util.Locale
import kotlinx.coroutines.flow.MutableStateFlow

internal enum class VoiceQuality(val title: String, val steps: Int) {
    AUTO("Otomatis", 0), LOW("Rendah", 5), MEDIUM("Menengah", 6), HIGH("Tinggi", 8), ULTRA("Ultra", 10);

    fun choose(adaptive: Int, thermal: Int): Int = when {
        steps == 0 -> adaptive
        thermal >= 3 -> 5
        thermal >= 2 -> minOf(6, steps)
        else -> steps
    }
}

internal object VoicePerformance {
    fun prefs(context: Context) = context.getSharedPreferences("supertonic", Context.MODE_PRIVATE)
    fun quality(context: Context): VoiceQuality {
        val selected = prefs(context).getString("quality", null)
        return VoiceQuality.entries.firstOrNull { it.name == selected } ?: VoiceQuality.AUTO
    }

    val status = MutableStateFlow("Belum ada sintesis")
    val revision = MutableStateFlow(0)
    fun record(context: Context, hybrid: Boolean, steps: Int, audio: Long, elapsed: Long) {
        val p = prefs(context)
        val key = "$hybrid-$steps"
        p.edit().putLong("$key-audio", p.getLong("$key-audio", 0) + audio)
            .putLong("$key-time", p.getLong("$key-time", 0) + elapsed)
            .putInt("$key-count", p.getInt("$key-count", 0) + 1)
            .putInt("lastSteps", steps).apply()
        revision.value++
    }
}

@Composable
internal fun SupertonicSettings(onBack: () -> Unit) {
    val context = LocalContext.current
    val prefs = VoicePerformance.prefs(context)
    var quality by remember { mutableStateOf(VoicePerformance.quality(context)) }
    var experiment by remember { mutableStateOf(prefs.getBoolean("nnapi", false)) }
    val status by VoicePerformance.status.collectAsState()
    val revision by VoicePerformance.revision.collectAsState()
    val steps = remember(quality, revision) {
        quality.steps.takeIf { it > 0 } ?: prefs.getInt("lastSteps", 8)
    }
    Column(Modifier.fillMaxSize()) {
        ModernDetailHeader("Supertonic", onBack)
        Column(Modifier.verticalScroll(rememberScrollState()).padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Text("Kualitas suara", style = MaterialTheme.typography.titleMedium)
            Card {
                VoiceQuality.entries.forEach { option ->
                    Row(Modifier.fillMaxWidth().selectable(quality == option, role = Role.RadioButton) {
                        quality = option
                        prefs.edit().putString("quality", option.name).apply()
                    }.padding(horizontal = 16.dp).heightIn(min = 52.dp), verticalAlignment = Alignment.CenterVertically) {
                        RadioButton(quality == option, null)
                        Text(option.title, Modifier.weight(1f).padding(start = 12.dp))
                        Text(if (option.steps == 0) "5–8 langkah" else "${option.steps} langkah",
                            style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
            Text("Otomatis mengikuti cadangan audio. Saat HP panas, jumlah langkah bisa turun. Berlaku untuk audio yang baru dibuat.",
                style = MaterialTheme.typography.bodySmall)
            Card {
                Row(Modifier.fillMaxWidth().toggleable(experiment, role = Role.Checkbox) {
                    experiment = it
                    prefs.edit().putBoolean("nnapi", it).remove("failed").remove("testing").apply()
                }.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(experiment, null)
                    Text("Coba NPU · Eksperimental", Modifier.padding(start = 12.dp))
                }
                Text("Android memilih akselerator melalui NNAPI. CPU menangani operasi lain dan mengambil alih jika gagal.",
                    Modifier.padding(start = 16.dp, end = 16.dp, bottom = 16.dp), style = MaterialTheme.typography.bodySmall)
            }
            Text("Kecepatan sintesis · $steps langkah", style = MaterialTheme.typography.titleMedium)
            Text(if (prefs.getBoolean("failed", false)) "NNAPI gagal · kembali ke CPU" else status)
            fun speedFor(hybrid: Boolean): Float {
                val key = "$hybrid-$steps"
                return prefs.getLong("$key-audio", 0).toFloat() / prefs.getLong("$key-time", 0).coerceAtLeast(1)
            }
            val cpu = speedFor(false)
            val neural = speedFor(true)
            val scale = maxOf(2.3f, cpu, neural)
            for (hybrid in listOf(false, true)) {
                val key = "$hybrid-$steps"
                val count = prefs.getInt("$key-count", 0)
                val speed = if (hybrid) neural else cpu
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(if (hybrid) "NNAPI + CPU" else "CPU")
                    Text(if (count == 0) "Belum ada data" else String.format(Locale.forLanguageTag("id"), "%.2f× · %d klip", speed, count))
                }
                LinearProgressIndicator(progress = { (speed / scale).coerceIn(0f, 1f) }, modifier = Modifier.fillMaxWidth())
            }
            if (cpu > 0 && neural > 0) {
                val difference = ((neural / cpu - 1f) * 100).toInt()
                Text(when {
                    difference > 0 -> "NNAPI + CPU lebih cepat $difference%"
                    difference < 0 -> "NNAPI + CPU lebih lambat ${-difference}%"
                    else -> "Kecepatan hampir sama"
                }, style = MaterialTheme.typography.titleMedium)
            }
            Text("2,3× berarti 2,3 detik audio dibuat per detik. Rata-rata mencakup pemuatan mesin, tanpa cache. NNAPI bisa memakai NPU atau GPU.",
                style = MaterialTheme.typography.bodySmall)
            TextButton(onClick = {
                val edit = prefs.edit()
                prefs.all.keys.filter { it.startsWith("true-") || it.startsWith("false-") }.forEach { edit.remove(it) }
                edit.apply()
                VoicePerformance.revision.value++
            }) { Text("Atur ulang statistik") }
        }
    }
}
