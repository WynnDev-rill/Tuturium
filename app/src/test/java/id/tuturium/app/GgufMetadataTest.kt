package id.tuturium.app

import java.io.DataOutputStream
import java.io.File
import java.io.RandomAccessFile
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class GgufMetadataTest {
    @Test fun recognizesTranslateGemma12BWithoutParsingTensorLayout() {
        modelHeader(splitCount = 1).useFixture { model ->
            val metadata = readGgufMetadata(model)
            assertEquals("gemma3", metadata.architecture)
            assertEquals(GgufProfile.TRANSLATEGEMMA,
                translationProfile(metadata.architecture, metadata.identity, false))
        }
    }

    @Test fun givesSpecificReasonForActualShards() {
        modelHeader(splitCount = 2).useFixture { model ->
            val error = runCatching { readGgufMetadata(model) }.exceptionOrNull()
            assertTrue(error is TranslationUnavailable && error.message.orEmpty().contains("beberapa file"))
        }
    }

    private fun modelHeader(splitCount: Int): File = File.createTempFile("translation-metadata", ".gguf").also {
        DataOutputStream(it.outputStream()).use { stream ->
            stream.writeBytes("GGUF")
            stream.writeInt(Integer.reverseBytes(3))
            stream.writeLong(java.lang.Long.reverseBytes(10))
            stream.writeLong(java.lang.Long.reverseBytes(4))
            stream.string("general.architecture")
            stream.writeInt(Integer.reverseBytes(8))
            stream.string("gemma3")
            stream.string("tokenizer.ggml.tokens")
            stream.writeInt(Integer.reverseBytes(9))
            stream.writeInt(Integer.reverseBytes(8))
            stream.writeLong(java.lang.Long.reverseBytes(2))
            stream.string("first")
            stream.string("second")
            stream.string("general.name")
            stream.writeInt(Integer.reverseBytes(8))
            stream.string("TranslateGemma 12B IT")
            stream.string("split.count")
            stream.writeInt(Integer.reverseBytes(2))
            stream.writeByte(splitCount)
            stream.writeByte(0)
        }
    }

    private fun File.useFixture(block: (RandomAccessFile) -> Unit) {
        try {
            RandomAccessFile(this, "r").use(block)
        } finally {
            delete()
        }
    }

    private fun DataOutputStream.string(value: String) {
        val data = value.toByteArray()
        writeLong(java.lang.Long.reverseBytes(data.size.toLong()))
        write(data)
    }
}
