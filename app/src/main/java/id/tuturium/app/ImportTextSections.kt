package id.tuturium.app

import java.io.Reader

/** Keep large TXT/DOCX text in manageable reader sections without rejecting or clipping it. */
internal class ImportTextSections(private val title: String, private val targetLength: Int = 128 * 1024) {
    private val chunks = mutableListOf<Section>()
    private val current = StringBuilder()

    fun append(value: CharSequence) {
        current.append(value)
    }

    fun append(value: Char) {
        current.append(value)
        if (value == '\n' && current.length >= targetLength) flush()
    }

    private fun flush() {
        if (current.isEmpty()) return
        val label = if (chunks.isEmpty()) title else "$title · Bagian ${chunks.size + 1}"
        chunks += Section(label, current.toString())
        current.setLength(0)
    }

    fun finish(): List<Section> {
        flush()
        return chunks
    }
}

internal fun copyPlainText(reader: Reader, chunks: ImportTextSections, checkActive: () -> Unit) {
    val buffer = CharArray(8192)
    var initial = true
    var afterCr = false
    while (true) {
        checkActive()
        val count = reader.read(buffer)
        if (count < 0) return
        for (i in 0 until count) {
            val char = buffer[i]
            if (initial) {
                initial = false
                if (char == '\uFEFF') continue
            }
            require(char != '\u0000') { "Berkas TXT berisi data biner." }
            if (afterCr && char == '\n') {
                afterCr = false
                continue
            }
            afterCr = char == '\r'
            chunks.append(if (afterCr) '\n' else char)
        }
    }
}
