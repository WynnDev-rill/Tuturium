package id.tuturium.app

import android.content.Context
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.clickable
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.KeyboardArrowDown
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
    AUTO("Otomatis", 0), LOW("Rendah", 7), MEDIUM("Standar", 10),
    HIGH("Tinggi", 14), VERY_HIGH("Sangat tinggi", 18), ULTRA("Ultra", 22);

    fun choose(adaptive: Int, thermal: Int): Int {
        val requested = if (this == AUTO) adaptive else steps
        return when {
            thermal >= 3 -> minOf(requested, 7)
            thermal >= 2 -> minOf(requested, 10)
            thermal == 1 && this == AUTO -> minOf(requested, 14)
            else -> requested
        }
    }
}

// Normalize to ten steps using the buffer's fixed encoder/vocoder cost model.
internal fun synthesisCost(steps: Int) = (8 + 3 * steps) / 38f

internal fun updatedCost(previous: Float, steps: Int, audio: Long, elapsed: Long): Float {
    val sample = elapsed.toFloat() / audio.coerceAtLeast(1) / synthesisCost(steps)
    if (previous <= 0f) return sample
    val weight = (audio / 12000f).coerceIn(.08f, .35f)
    return previous + weight * (sample - previous)
}

internal class AdaptiveVoice {
    private var last = 7
    private val levels = VoiceQuality.entries.drop(1).map { it.steps }

    fun select(cost: Float, rate: Float, queuedMs: Long, filling: Boolean, thermal: Int): Int {
        val runway = queuedMs / rate
        // Keep more headroom during startup and refill. Upgrade one level at a time.
        val budget = when {
            filling || runway < 6000 -> .58f
            runway < 20000 -> .72f
            else -> .88f
        }
        val target = levels.lastOrNull { steps ->
            val margin = if (steps > last) .92f else 1f
            cost * synthesisCost(steps) * rate <= budget * margin
        } ?: 7
        val ceiling = if (filling || runway < 6000) 10 else levels.firstOrNull { it > last } ?: 22
        last = VoiceQuality.AUTO.choose(minOf(target, ceiling), thermal)
        return last
    }
}

internal object VoicePerformance {
    fun prefs(context: Context) = context.getSharedPreferences("supertonic", Context.MODE_PRIVATE)
    fun quality(context: Context): VoiceQuality {
        val selected = prefs(context).getString("quality", null)
        return VoiceQuality.entries.firstOrNull { it.name == selected } ?: VoiceQuality.AUTO
    }

    fun cost(context: Context): Float {
        val p = prefs(context)
        val hybrid = p.getBoolean("nnapi", false) && !p.getBoolean("failed", false)
        return history(p, hybrid)
    }

    private fun history(p: android.content.SharedPreferences, hybrid: Boolean): Float {
        val recent = p.getFloat("$hybrid-cost", 0f)
        if (recent > 0f) return recent
        // Import measurements from 1.3.56 without running a benchmark.
        var audio = 0L
        var time = 0f
        for (steps in listOf(5, 6, 8, 10)) {
            audio += p.getLong("$hybrid-$steps-audio", 0)
            time += p.getLong("$hybrid-$steps-time", 0) / synthesisCost(steps)
        }
        return if (audio > 0) time / audio else 0f
    }

    val status = MutableStateFlow("Belum ada sintesis")
    val revision = MutableStateFlow(0)
    fun record(context: Context, hybrid: Boolean, steps: Int, audio: Long, elapsed: Long) {
        val p = prefs(context)
        val key = "$hybrid-$steps"
        val cost = updatedCost(history(p, hybrid), steps, audio, elapsed)
        p.edit().putFloat("$hybrid-cost", cost).putLong("$key-audio", p.getLong("$key-audio", 0) + audio)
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
        quality.steps.takeIf { it > 0 } ?: prefs.getInt("lastSteps", 7)
    }
    Column(Modifier.fillMaxSize()) {
        ModernDetailHeader("Supertonic", onBack)
        Column(Modifier.verticalScroll(rememberScrollState()).padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)) {
            var choosing by remember { mutableStateOf(false) }
            Card {
                Row(Modifier.fillMaxWidth().clickable { choosing = true }.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically) {
                    Text("Kualitas suara", Modifier.weight(1f))
                    Text(quality.title, color = MaterialTheme.colorScheme.primary)
                    Icon(Icons.Rounded.KeyboardArrowDown, null)
                }
                HorizontalDivider()
                Row(Modifier.fillMaxWidth().toggleable(experiment, role = Role.Switch) {
                    experiment = it
                    prefs.edit().putBoolean("nnapi", it).remove("failed").apply()
                }.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text("NPU (Neural Processing Unit)", Modifier.weight(1f))
                    Switch(checked = experiment, onCheckedChange = null)
                }
            }
            if (choosing) TuturiumDialog(
                onDismissRequest = { choosing = false },
                title = { Text("Kualitas suara") },
                text = {
                    Column(Modifier.verticalScroll(rememberScrollState())) {
                        VoiceQuality.entries.forEach { option ->
                            Row(Modifier.fillMaxWidth().selectable(quality == option, role = Role.RadioButton) {
                                quality = option
                                prefs.edit().putString("quality", option.name).apply()
                                choosing = false
                            }.heightIn(min = 52.dp), verticalAlignment = Alignment.CenterVertically) {
                                RadioButton(quality == option, null)
                                Text(option.title, Modifier.weight(1f).padding(start = 10.dp))
                                if (option.steps > 0) Text("${option.steps} langkah", style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }
                },
                confirmButton = { TextButton({ choosing = false }) { Text("Batal") } }
            )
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
            if (experiment) Text("NNAPI · NPU atau GPU", style = MaterialTheme.typography.bodySmall)
            TextButton(onClick = {
                val edit = prefs.edit()
                prefs.all.keys.filter { it.startsWith("true-") || it.startsWith("false-") }.forEach { edit.remove(it) }
                edit.remove("lastSteps").apply()
                VoicePerformance.status.value = "Belum ada sintesis"
                VoicePerformance.revision.value++
            }) { Text("Atur ulang statistik") }
        }
    }
}
