package id.tuturium.app

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.io.File

class LibraStyleClassifierTest {
    private fun classifier(): LibraStyleClassifier {
        val artifact = listOf(
            File("models/libra-emotion/style-v1.txt"),
            File("../models/libra-emotion/style-v1.txt")
        ).firstOrNull { it.isFile } ?: error("Indonesian style model fixture missing")
        return LibraStyleClassifier(artifact)
    }

    @Test fun neutralAndScientificTextDoNotAcquireSpuriousEmotion() {
        val c = classifier()
        assertNull(c.classify("Pada pagi hari ia berjalan menuju perpustakaan dan membuka halaman pertama bukunya."))
        assertNull(c.classify("Tiga penyebab utama kenaikan suhu perangkat adalah aktivitas CPU, GPU, dan suhu lingkungan."))
        assertEquals("documentary", c.classify("Hasil penelitian menunjukkan adanya perubahan suhu di sekitar kota."))
    }

    @Test fun classifiesClearLiteraryEmotionsButRejectsMixedOrNegatedMood() {
        val c = classifier()
        assertEquals("sad", c.classify("Ia menangis tersedu-sedu. Hatinya hancur karena ibunya meninggal."))
        assertEquals("frightened", c.classify("Aku sangat takut! Ada sesuatu yang bersembunyi dalam gelap."))
        assertEquals("excited", c.classify("Aku senang sekali akhirnya kita bertemu lagi!"))
        assertNull(c.classify("Dia tidak sedih, ia hanya merasa lega."))
        assertNull(c.classify("Ia menangis dan merasa sangat bahagia."))
        assertNull(c.classify("Dia membahas sejarah, takut kehilangan catatan, dan marah sekaligus."))
    }

    @Test fun explicitSpeechCueAndContextPreserveSpeakingStyle() {
        val c = classifier()
        assertEquals("whispering", c.classify("\"Jangan sampai mereka mendengar kita,\" bisiknya."))
        assertEquals("whispering", c.classify("\"Mereka akan datang sebentar lagi.\"", "Ia berbisik kepada saudaranya."))
        assertNull(c.classify("Suara burung terdengar di semak belukar.", "Ia berbisik kepada saudaranya."))
        assertEquals("tender", c.classify("\"Aku mencintaimu,\" kata dia."))
        assertNull(c.classify("Ia membaca artikel yang menjelaskan bagaimana berbisik bekerja."))
    }

    @Test fun missingOrCorruptWeightsNeverImpersonateAWorkingModel() {
        val c = LibraStyleClassifier(null)
        assertNull(c.classify("Ia menangis tersedu-sedu. Hatinya hancur."))
        assertEquals("whispering", c.classify("\"Diam,\" bisiknya."))
        assertNull(c.classify(""))
    }
}

