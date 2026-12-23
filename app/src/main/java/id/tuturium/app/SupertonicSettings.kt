package id.tuturium.app

import android.content.Context
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.clickable
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp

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
        return history(p, false)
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

    fun record(context: Context, hybrid: Boolean, steps: Int, audio: Long, elapsed: Long) {
        val p = prefs(context)
        // Retain only the CPU cost used by adaptive quality, not benchmark totals.
        if (hybrid) return
        val cost = updatedCost(history(p, false), steps, audio, elapsed)
        p.edit().putFloat("false-cost", cost).apply()
    }
}

/**
 * User-facing Libra speaking style. NONE intentionally uses the neutral model
 * style; AUTO delegates to the offline analysis instead of a fixed style.
 */
internal enum class LibraStyle(val title: String, val id: String?) {
    AUTO("Otomatis", null),
    NONE("Netral", "none"),
    WARM("Hangat", "warm"),
    CHEERFUL("Ceria", "cheerful"),
    EXCITED("Antusias", "excited"),
    SAD("Sedih", "sad"),
    FRIGHTENED("Takut", "frightened"),
    CALM("Tenang", "calm"),
    SERIOUS("Serius", "serious"),
    WRY("Ironis", "wry"),
    TENDER("Lembut", "tender"),
    WHISPERING("Berbisik", "whispering"),
    DRAMATIC("Dramatis", "dramatic"),
    DOCUMENTARY("Dokumenter", "documentary");

    companion object {
        fun fromSaved(value: String?): LibraStyle =
            entries.firstOrNull { it.name == value } ?: AUTO
    }
}

internal object LibraStylePreferences {
    private fun prefs(context: Context) =
        context.getSharedPreferences("libra_tts", Context.MODE_PRIVATE)

    fun read(context: Context): LibraStyle =
        LibraStyle.fromSaved(prefs(context).getString("style", null))

    fun write(context: Context, style: LibraStyle) {
        prefs(context).edit().putString("style", style.name).apply()
    }
}

@Composable
internal fun SupertonicSettings(onBack: () -> Unit) {
    val context = LocalContext.current
    val prefs = VoicePerformance.prefs(context)
    var quality by remember { mutableStateOf(VoicePerformance.quality(context)) }
    var style by remember { mutableStateOf(LibraStylePreferences.read(context)) }
    var choosingQuality by remember { mutableStateOf(false) }
    var choosingStyle by remember { mutableStateOf(false) }

    Column(Modifier.fillMaxSize()) {
        ModernDetailHeader("Pengaturan Suara", onBack)
        Column(
            Modifier.verticalScroll(rememberScrollState()).padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("Supertonic 3", style = MaterialTheme.typography.titleMedium)
            Card(Modifier.fillMaxWidth()) {
                VoiceSettingRow("Kualitas suara", quality.title) { choosingQuality = true }
            }
            Spacer(Modifier.height(4.dp))
            Text("Libra TTS", style = MaterialTheme.typography.titleMedium)
            Card(Modifier.fillMaxWidth()) {
                VoiceSettingRow("Gaya pembacaan", style.title) { choosingStyle = true }
            }
        }
    }

    if (choosingQuality) TuturiumDialog(
        onDismissRequest = { choosingQuality = false },
        title = { Text("Kualitas suara Supertonic") },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState())) {
                VoiceQuality.entries.forEach { option ->
                    Row(
                        Modifier.fillMaxWidth().selectable(quality == option, role = Role.RadioButton) {
                            quality = option
                            prefs.edit().putString("quality", option.name).apply()
                            choosingQuality = false
                        }.heightIn(min = 52.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(quality == option, null)
                        Text(option.title, Modifier.weight(1f).padding(start = 10.dp))
                        if (option.steps > 0) Text(
                            "${option.steps} langkah",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            }
        },
        confirmButton = { TextButton({ choosingQuality = false }) { Text("Batal") } }
    )

    if (choosingStyle) TuturiumDialog(
        onDismissRequest = { choosingStyle = false },
        title = { Text("Gaya pembacaan Libra") },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState())) {
                LibraStyle.entries.forEach { option ->
                    Row(
                        Modifier.fillMaxWidth().selectable(style == option, role = Role.RadioButton) {
                            style = option
                            LibraStylePreferences.write(context, option)
                            choosingStyle = false
                        }.heightIn(min = 52.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(style == option, null)
                        Column(Modifier.weight(1f).padding(start = 10.dp)) {
                            Text(option.title)
                            if (option == LibraStyle.AUTO) Text(
                                "Ikuti konteks teks",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        },
        confirmButton = { TextButton({ choosingStyle = false }) { Text("Batal") } }
    )
}

@Composable
private fun VoiceSettingRow(title: String, value: String, onClick: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().clickable(onClick = onClick)
            .heightIn(min = 56.dp).padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(title, Modifier.weight(1f))
        Text(value, color = MaterialTheme.colorScheme.primary)
        Icon(Icons.Rounded.KeyboardArrowDown, null)
    }
}
