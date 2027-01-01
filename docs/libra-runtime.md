# Libra TTS — runtime dan pengukuran

- Model: [Ekam/Libra-TTS](https://huggingface.co/Ekam/Libra-TTS), Apache-2.0, 8 suara, bahasa Indonesia `id`, 24 kHz mono. Model utama 307 M parameter; decoder 114 M. Gaya suara ditetapkan lewat opsi `style`.
- Paket [BF16](https://huggingface.co/audio-cpp/audio.cpp-gguf/blob/main/Libra-TTS-GGUF/libra-tts-bf16.gguf) dari audio.cpp (commit `af8e30c95ed885d889cee2d4963c10204d6730bb`), 999421536 byte, SHA-256 `8385c9f341f1493c8335404e7eede5a769dfdd74b572f73b73f40de317d370ca`. Bobot talker dan predictor BF16; decoder mempertahankan presisi FP16/FP32 sumber. Tidak ada fallback ke kuantisasi Q8. Pengemasan GGUF bukan model llama.cpp, dan tidak menggunakan mesin terjemahan.
- [audio.cpp](https://github.com/0xShug0/audio.cpp/tree/d7d8dd26f5e9edd43098678ed2e7f88524ee58e5), Apache-2.0, disematkan dengan C ABI lokal. Gradle membangun JNI dari sumber yang dipin, terpisah dari GGML milik TranslateGemma. Bobot GGUF diunduh terpisah di Pustaka Suara. Runtime C++ ditautkan secara statis dan simbol internal disembunyikan, sehingga tidak memerlukan libc++_shared.so di APK.
- [Validasi upstream](https://github.com/0xShug0/audio.cpp/blob/main/docs/community_models/libra_tts.md): pada satu kalimat uji bahasa Inggris, BF16 menghasilkan WAV identik dengan checkpoint Safetensors; FP16 biasa menghasilkan durasi berbeda. Ini bukti terbatas, bukan garansi hasil audio identik dengan demo pada semua perangkat.

## Sasaran kecepatan

Target audio 3× membutuhkan throughput sintesis stabil di atas 3 detik audio per detik komputasi (RTF < 0,333). Cadangan audio tidak mengubah batas ini: jika throughput hanya 2× dan pengguna mendengar pada 3×, cadangan berkurang satu detik audio setiap detik waktu nyata. Tidak boleh menyatakan target terpenuhi tanpa pengukuran.

Benchmark upstream Libra ONNX CPU pada Mac menghasilkan 2,4× real-time. Benchmark native Q8 pada CPU desktop (bukan model BF16 yang dipakai di Tuturium) juga tidak membuktikan 3× pada Android. CPU/Vulkan memiliki performa berbeda pada perangkat nyata. Paket tetap BF16; tidak menurunkan presisi agar cepat.

Pengujian yang diperlukan pada POCO F6:

1. Pilih model BF16 dan gaya manual yang sama. Putar teks Indonesia panjang pada 1× dan 3×, tanpa mode terjemahan; catat suhu, throughput aktual, cadangan dan jumlah jeda selama 30 menit.
2. Ulangi dengan gaya Otomatis serta dengan terjemahan aktif; perhatikan waktu analisis ekspresi dan perebutan CPU/GPU.
3. Uji angka, singkatan, huruf kapital, dialog, kutipan, nama asing, negasi dan sorotan. Tidak mengubah teks buku untuk keperluan pelafalan.
4. Bandingkan backend CPU/Vulkan jika driver mendukung. Build Vulkan bersifat opsional, CPU tersedia jika build Vulkan gagal. Hasil perangkat diperlukan sebelum menyatakan Vulkan lebih cepat; bobot dan suara tetap sama.
5. Uji pergantian suara/gaya, kembali ke posisi sebelumnya, hentikan pemutaran saat sintesis aktif, hapus model, unduh ulang, dan mode pesawat setelah paket lengkap.

Referensi: [model asli dan benchmark](https://huggingface.co/Ekam/Libra-TTS), [runtime C ABI](https://github.com/0xShug0/audio.cpp/blob/main/docs/c_api.md).

## 1.3.64

ARM64 builds request Vulkan by default. Check the build log for "compiled Vulkan + CPU" and the device log for "vulkan=true". The existing BF16 GGUF carries the streaming spec. A failed GPU initialization or inference before any published samples can retry on CPU. After partial publication, playback reports the error rather than duplicating a spoken prefix. Streaming uses growing blocks when the queue is short, otherwise fixed blocks. Cached audio is replayed as one clip. Word times during incremental playback are estimates.

Run the optional Android integration test with -Pandroid.testInstrumentationRunnerArguments.libraPlaybackSmoke=true and connectedDebugAndroidTest. The short test checks ordering, not sustained performance. For sustained tests stop playback after each run and capture adb logcat -d -s TuturiumLibra:I. Divide warm_source_ms by warm_synth_ms excluding cache hits. Compare against the requested speed together with startup_ms, stalls_over_200ms, stall_ms and thermal_peak.
