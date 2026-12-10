package id.tuturium.app

internal enum class TranslationEngine(val title: String, val nativeId: Int) {
    NPU("NPU Hexagon (HVX)", 2),
    GPU("GPU Adreno (OpenCL)", 1),
    CPU("CPU", 0);

    fun nextCandidates(): List<TranslationEngine> = loadOrder.drop(loadOrder.indexOf(this) + 1)

    companion object {
        val loadOrder = listOf(NPU, CPU, GPU)
    }
}
