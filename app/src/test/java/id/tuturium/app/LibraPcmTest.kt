package id.tuturium.app

import java.io.ByteArrayOutputStream
import java.io.File
import java.nio.ByteBuffer
import java.nio.ByteOrder
import org.junit.Assert.*
import org.junit.Test

class LibraPcmTest {
    @Test fun workerPipeRequiresCompletionAfterLastEvent() {
        val payload = ByteArrayOutputStream()
        val output = java.io.DataOutputStream(payload)
        val samples = floatArrayOf(.125f, -.8f, 0f)
        LibraPipe().send(output, samples)
        val partial = payload.toByteArray()
        output.writeInt(0)
        val received = mutableListOf<FloatArray>()
        LibraPipe().receive(java.io.DataInputStream(payload.toByteArray().inputStream())) { received.add(it) }
        assertArrayEquals(samples, received.single(), 0f)
        for (length in 0..partial.size) {
            assertThrows(java.io.EOFException::class.java) {
                LibraPipe().receive(java.io.DataInputStream(partial.copyOf(length).inputStream())) {}
            }
        }
    }

    @Test fun threadsFitCpuAndThermalBudget() {
        assertEquals(1, libraThreadCount(1))
        assertEquals(5, libraThreadCount(8))
        assertEquals(4, libraThreadCount(8, 1))
        assertEquals(3, libraThreadCount(8, saving = true))
        assertEquals(2, libraThreadCount(8, 3))
    }

    @Test fun longerClauseDoesNotCreateTinyTail() {
        val text = "Buku ".repeat(51).trimEnd()
        assertEquals(listOf(text.indices), libraRanges(text))
        val long = ("Aku membaca. 📖 " + text).repeat(4)
        val parts = libraRanges(long)
        assertEquals(long.filterNot { it.isWhitespace() },
            parts.joinToString("") { long.substring(it) }.filterNot { it.isWhitespace() })
        assertTrue(parts.none { long[it.first].isLowSurrogate() || long[it.last].isHighSurrogate() })
    }

    @Test fun streamingPreservesSamplesPauseAndWordOffsets() {
        val source = "Hari ini saya membaca sebuah buku cerita sebelum tidur."
        val file = File.createTempFile("libra-test", ".wav")
        val payload = ByteArrayOutputStream()
        val clips = mutableListOf<SynthesizedAudio>()
        try {
            LibraPcm(file, source, { part, audio ->
                try {
                    clips += audio
                    val wav = part.readBytes()
                    assertEquals(wav.size - 44, ByteBuffer.wrap(wav).order(ByteOrder.LITTLE_ENDIAN).getInt(40))
                    payload.write(wav, 44, wav.size - 44)
                } finally { part.delete() }
            }) {}.use { writer ->
                val request = writer.Range(source.indices, 125, true)
                repeat(8) { batch ->
                    request.accept(FloatArray(24_000) { frame -> if (frame % 2 == 0) .24f else -.23f })
                    if (batch == 1) assertEquals(1_000L, clips.single().durationMs)
                }
                assertTrue(clips.isNotEmpty())
                assertFalse(clips.any { it.isFinal })
                request.flush(true)
                val full = writer.finish()
                assertEquals(8_125L, full.durationMs)
                assertEquals(1, clips.count { it.isFinal })
                assertTrue(clips.last().isFinal)
                assertEquals(full.durationMs, clips.sumOf { it.durationMs })
                assertTrue(full.cues.all { it.range.first in source.indices && it.range.last in source.indices })
                assertTrue(full.cues.zipWithNext().all { (a,b) -> a.startMs <= b.startMs && a.range.first <= b.range.first })
                assertEquals("tidur", source.substring(full.cues.last().range))
            }
            val data = file.readBytes()
            assertArrayEquals(data.copyOfRange(44, data.size), payload.toByteArray())
            assertTrue(data.takeLast(6_000).all { it.toInt() == 0 })
        } finally { file.delete() }
    }
}
