package id.tuturium.app

import java.io.EOFException
import java.io.RandomAccessFile

internal data class GgufMetadata(val architecture: String, val identity: String, val template: String?)

internal fun readGgufMetadata(file: RandomAccessFile): GgufMetadata {
    try {
        return GgufMetadataReader(file).read()
    } catch (_: EOFException) {
        throw TranslationUnavailable("Header GGUF belum lengkap. Periksa apakah unduhan sudah selesai.")
    } catch (_: IllegalArgumentException) {
        throw TranslationUnavailable("Format metadata GGUF ini belum didukung.")
    }
}

private class GgufMetadataReader(private val file: RandomAccessFile) {
    private val end = minOf(file.length(), 128L * 1024 * 1024)
    private val widths = intArrayOf(1, 1, 2, 2, 4, 4, 4, 1, 0, 0, 8, 8, 8)

    fun read(): GgufMetadata {
        if (file.readInt() != 0x47475546)
            throw TranslationUnavailable("File yang dipilih bukan GGUF.")
        if (int() !in 2..3)
            throw TranslationUnavailable("Versi GGUF ini belum didukung.")
        if (long() <= 0)
            throw TranslationUnavailable("File GGUF ini tidak berisi bobot model.")
        val entries = long()
        require(entries in 1..100_000)
        val values = mutableMapOf<String, String>()
        val keys = setOf("general.architecture", "general.type", "general.name",
            "general.basename", "general.finetune", "tokenizer.chat_template")
        repeat(entries.toInt()) {
            val key = string(1024)
            val type = int()
            when {
                key == "split.count" -> {
                    val count = when (type) {
                        2 -> java.lang.Short.reverseBytes(file.readShort()).toInt() and 0xffff
                        4 -> int()
                        else -> throw IllegalArgumentException()
                    }
                    if (count > 1) throw TranslationUnavailable("Model GGUF ini terbagi ke beberapa file. Pilih versi satu file.")
                }
                type == 8 && key in keys -> values[key] = string(256 * 1024)
                type == 9 -> {
                    val elementType = int()
                    val count = long()
                    require(count in 0..8_000_000)
                    if (elementType == 8) repeat(count.toInt()) { skip(long()) }
                    else skip(count * width(elementType))
                }
                type == 8 -> skip(long())
                else -> skip(width(type).toLong())
            }
        }
        if (values["general.type"]?.let { it != "model" } == true)
            throw TranslationUnavailable("Pilih bobot model GGUF lengkap, seperti model instruksi atau terjemahan.")
        val architecture = values["general.architecture"]
            ?: throw TranslationUnavailable("Arsitektur model tidak tercantum di metadata GGUF.")
        val identity = listOfNotNull(values["general.name"], values["general.basename"], values["general.finetune"])
            .joinToString(" ")
        return GgufMetadata(architecture, identity, values["tokenizer.chat_template"])
    }

    private fun width(type: Int): Int = widths.getOrElse(type) { 0 }.also { require(it > 0) }
    private fun int() = Integer.reverseBytes(file.readInt())
    private fun long() = java.lang.Long.reverseBytes(file.readLong())

    private fun skip(bytes: Long) {
        require(bytes >= 0)
        if (bytes > end - file.filePointer) throw EOFException()
        file.seek(file.filePointer + bytes)
    }

    private fun string(max: Int): String {
        val size = long()
        require(size in 0..max.toLong())
        if (size > end - file.filePointer) throw EOFException()
        return ByteArray(size.toInt()).also(file::readFully).decodeToString()
    }
}
