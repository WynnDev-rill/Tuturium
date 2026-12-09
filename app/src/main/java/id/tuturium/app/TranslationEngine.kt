package id.tuturium.app

internal enum class TranslationEngine(val title: String, val nativeId: Int) {
    AUTO("Otomatis", -1),
    GPU("GPU Adreno (OpenCL)", 1),
    NPU("NPU Hexagon (HTP)", 2),
    CPU("CPU", 0);

    fun candidates(): List<TranslationEngine> = when (this) {
        AUTO -> listOf(GPU, NPU, CPU)
        GPU, NPU -> listOf(this, CPU)
        CPU -> listOf(CPU)
    }
}

internal data class TranslationEngineStatus(
    val engine: TranslationEngine,
    val loadMs: Long,
    val thermalStatus: Int?,
    val fallback: String?,
    val prefillMs: Long? = null,
    val decodeMs: Long = 0L,
    val generatedTokens: Long = 0L
) {
    val tokensPerSecond: Double?
        get() = if (decodeMs > 0) generatedTokens * 1000.0 / decodeMs else null
}
