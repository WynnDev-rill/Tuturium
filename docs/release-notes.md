## Tuturium 1.3.64

- Libra mencoba Vulkan di ARM64 dengan jalur CPU cadangan. Bobot BF16, delapan suara, dan pilihan gaya dipertahankan.
- Saat cadangan rendah, pemutar menerima potongan audio lebih awal. Cadangan awal dan pengisian ulang mengikuti kecepatan sintesis dan jumlah gangguan.
- Anggaran thread mengikuti suhu dan penghemat baterai saat sesi dibuka. Persiapan awal mengikuti laju baca. Pemenggalan teks dan pengolahan PCM khusus Libra mengurangi konversi dan menghindari kompresi saat sintesis.
- Kecepatan 3× tetap bergantung pada kemampuan perangkat menghasilkan audio selama pemutaran.

## Tuturium 1.3.60

- Memperbaiki kegagalan Libra ketika pustaka C++ dinamis tidak disertakan di APK. Runtime sekarang menggunakan pustaka C++ statis terisolasi. Paket model BF16 dan pengaturan yang sudah diunduh tetap digunakan.
- Informasi galat pemuatan native ditampilkan dan dicatat; tes memeriksa pemuatan runtime sebelum mengunduh model.

## Tuturium 1.3.59

- Libra TTS dapat diunduh secara opsional di Pustaka Suara, dengan delapan suara Indonesia (Nina, Sofia, Aliya, Maya, Omar, Jon, Bob, Sam) dan bobot BF16. Tidak ada pengurangan ke Q8 otomatis.
- Pengaturan Suara: kualitas Supertonic tetap adaptif; eksperimen NNAPI dan tampilan perbandingan CPU dihapus. Libra menyediakan gaya otomatis, netral, atau 12 ekspresi manual.
- Analisis gaya berjalan offline memakai model Indonesia yang kecil dan petunjuk konteks; jika tidak yakin, gaya netral. Teks asli tidak diubah. Lihat [batasan model gaya](../models/libra-emotion/README.md).
- Sesi Libra menjaga model tetap hangat, memakai cache dengan identitas suara dan gaya, dan memperbesar cadangan saat pemutaran cepat. Target 3× tanpa jeda belum boleh dinyatakan tercapai tanpa pengukuran berkelanjutan pada POCO F6.

## Tuturium 1.3.58

- Buku panjang memakai indeks teks bersama. Perpustakaan menampilkan estimasi awal tanpa memuat seluruh buku besar untuk menghitung durasi.
- Pembaca PDF mengolah tata letak bertahap dan memprioritaskan halaman yang sedang dilihat ketika menggulir.
- Supertonic mencoba NNAPI hanya pada Vector Estimator. CPU menangani tahap lain dan mengambil alih jika akselerasi gagal.

## Tuturium 1.3.57

- Otomatis menyesuaikan kualitas Supertonic dari riwayat sintesis, kecepatan baca, suhu, dan cadangan audio.
- Ketuk Kualitas suara untuk memilih Otomatis atau 7, 10, 14, 18, dan 22 langkah. Sakelar NPU ada di bawahnya.

## Tuturium 1.3.56

- Buka Profil → Supertonic untuk memilih kualitas suara. Otomatis mengikuti cadangan audio. Empat pilihan manual memakai 5, 6, 8 atau 10 langkah, dengan batas saat perangkat panas.
- Coba NPU menggunakan NNAPI untuk operasi yang didukung. Android dapat memilih NPU atau GPU. CPU menangani sisanya dan mengambil alih bila percobaan gagal.
- Bandingkan kecepatan pembuatan audio baru pada jumlah langkah yang sama. Hasil cache tidak dihitung.

## Tuturium 1.3.54

- PDF bisa dibuka saat analisis tata letak masih berjalan. Perpustakaan menghitung estimasi durasi dari teks yang tersedia.
- Ketuk Periksa pembaruan di profil. Jika tersedia, versi baru dan tombol unduh muncul dalam dialog.
- Perpindahan layar dan respons sentuhan tab lebih halus.
- Pencadangan Drive menghitung SHA-256 sambil menyalin berkas dan memeriksa indeks sebelum mengunggahnya.
- Pemutar menghindari penghitungan ulang sorotan pada kata yang sama.

## Tuturium 1.3.53

- Pencadangan Google Drive bertahap dengan jadwal dan pilihan jaringan.

## Tuturium 1.3.52

- Sampul dokumen yang lama maupun baru ikut cadangan pribadi Google Drive dan dipulihkan ketika akun yang sama dihubungkan lagi.
- Opsi Tambahkan/Ganti sampul berada tepat di bawah Sematkan di atas.

## Tuturium 1.3.51

- Keluar dari pembaca kembali ke folder dokumen dan menampilkan indikator penyimpanan progres.
- Tambahkan atau ganti sampul dari menu tiga titik. Label format dokumen tetap terlihat; gambar sampul disimpan hanya di perangkat.

## Tuturium 1.3.50

- Mode PDF tetap menampilkan halaman asli tanpa kotak terjemahan. Sorotan tetap mengikuti posisi audio terjemahan di teks asli. Untuk membaca hasil terjemahan, gunakan mode Teks.

## Tuturium 1.3.49

- Perubahan bahasa sumber atau tujuan otomatis menyiapkan paket bahasa ML Kit yang diperlukan. Paket yang tersimpan langsung dipakai.
- Unduhan paket berlanjut setelah panel ditutup. Panel menampilkan status dan menyediakan **Coba lagi** jika gagal. TranslateGemma tidak diunduh ulang saat bahasa diganti.
- Tekan lama ikon terjemahan di toolbar pembaca untuk membuka panel Terjemahan.

## Tuturium 1.3.48

- Gemma dan ML Kit dapat menerjemahkan blok berbeda secara bersamaan. Jatah minimum ML Kit naik dari 20% hingga 40% sesuai suhu ketika paket bahasa siap.
- Warna panel Terjemahan mengikuti palet aplikasi. Kartu model menunjukkan estimasi ukuran gabungan untuk pasangan bahasa yang dipilih.

## Tuturium 1.3.47

- Panel Terjemahan memakai tampilan ringkas dengan dua pilihan bahasa, kartu model, dan status pemasangan.
- TranslateGemma memprioritaskan NPU Hexagon HVX. CPU lalu GPU tersedia sebagai cadangan otomatis.

## Tuturium 1.3.46

- Model Offline Terjemahan menggabungkan TranslateGemma dan ML Kit dalam satu kartu. Paket terpasang langsung tersedia untuk dokumen dengan terjemahan aktif.
- Gemma mengerjakan blok yang memerlukan konteks. ML Kit menangani teks sederhana atau blok yang segera dibutuhkan pemutar ketika paket bahasa siap.
- Impor model eksternal dan VoxNexus dilepas dari aplikasi. File pengguna tetap berada di penyimpanan perangkat.

## Tuturium 1.3.45

- File resmi VoxNexus diverifikasi berdasarkan ukuran dan SHA-256, lalu dipakai oleh runtime khusus VoxNexus. Pilih file di HP untuk mengaktifkannya langsung.
- Impor GGUF mengenali model dari metadata, dengan pesan terpisah untuk file terpecah, arsitektur yang belum didukung, dan kegagalan pemuatan.

## Tuturium 1.3.44

- Tambahkan opsi VoxNexus-MT 0.6B Q4_0. Tautan unduh membuka halaman Hugging Face resmi untuk login dan persetujuan lisensi. Setelah file dipasang, terjemahan berjalan offline lewat CPU ARM64.

## Tuturium 1.3.43

- Tambahkan GGUF dari penyimpanan lewat tombol + di panel Terjemahan. Pilih model secara manual atau lepaskan aksesnya dengan ×.
- Kenali TranslateGemma, Tencent HY-MT, dan model instruksi yang memakai arsitektur serta template yang kompatibel. ML Kit tersedia melalui paket bahasa terpisah.

## Tuturium 1.3.42

- Saat terjemahan dibacakan dengan Supertonic, pemutar mengisi cadangan audio sebelum mulai atau lanjut setelah jeda. Pengisian berikutnya mengikuti durasi audio siap putar dan waktu menyiapkan blok.
- Pencadangan terjemahan tambahan menunggu cadangan audio menipis dan suhu mereda. Model terjemahan, suara, dan pengaturan sintesis tetap sama.

## Tuturium 1.3.41

- Katalog daring Buku dan pengaturan Sumber buku dihapus. Perpustakaan, impor, dan dokumen yang sudah disimpan tetap tersedia.
- Pilih bahasa utama sumber secara manual. Kutipan atau istilah dalam bahasa lain tidak menghentikan terjemahan halaman.
- Audio terjemahan Indonesia memakai normalisasi pembaca yang sama untuk angka, kapital, singkatan, dan angka Romawi kontekstual. Teks yang tampil tetap asli dari hasil terjemahan.
- Mode PDF mengikuti posisi audio terjemahan dengan sorotan kata pada teks sumber; tata letak PDF tetap utuh.

## Tuturium 1.3.40

- Mesin NPU Hexagon memakai HVX untuk menghindari jalur HMX yang dilaporkan menghasilkan keluaran rusak pada Snapdragon 8s Gen 3.
- Jika NPU mencapai batas token sebelum blok selesai, Tuturium menerjemahkan ulang blok yang sama di CPU dan menampilkan alasannya.

## Tuturium 1.3.39

- Pilih CPU, GPU Adreno OpenCL, NPU Hexagon HTP, atau Otomatis di menu Terjemahan. Akselerasi bergantung pada driver dan RAM yang tersedia. CPU tetap menjadi pilihan awal.
- Menu menampilkan mesin yang benar-benar dipakai, waktu muat model, waktu prompt, dan laju token. Model TranslateGemma 4B Q4_K_S yang sudah diunduh tetap bisa dipakai.

## Tuturium 1.3.38

- Cadangan terjemahan bertambah sesuai kecepatan baca dan waktu inferensi terukur. Aplikasi membatasi persiapan saat perangkat panas.
- Supertonic meneruskan hasil dari beberapa halaman ke antrean audio yang sama. TranslateGemma 4B Q4_K_S memakai kembali awal prompt yang identik jika masih tersedia di cache.
- Termasuk pilihan beberapa sumber Buku dan kontrol terjemahan dari 1.3.37.

## Tuturium 1.3.37

- Kelola beberapa sumber katalog secara bersamaan, dengan checkbox, pilihan aktifkan/nonaktifkan semua, dan migrasi otomatis sumber lama. Di tab Buku, pilih katalog aktif lewat chip sumber.
- Tombol terjemahan di toolbar pembaca langsung mengaktifkan atau menonaktifkan terjemahan dokumen; status dan pengaturan bahasa tetap tersinkron dengan menu Terjemahan.
- Indikator berputar muncul selama pekerjaan nyata, menampilkan persentase blok selesai dan hitungan token aktual dari mesin native. Tidak ada persentase interpolasi buatan. Ketuk indikator untuk melihat detail atau kesalahan.
- Model TranslateGemma 4B, format Q4_K_S, identitas aplikasi dan konfigurasi signing tetap dipertahankan.

## Tuturium 1.3.35

- **Buku** mengambil daftar langsung dari sumber online. Kelola dan pilih katalog lintas bahasa di **Pengaturan → Sumber buku**, tanpa tombol **Ekstensi**.
- Terjemahan menyiapkan blok untuk posisi baca aktif, menyimpan blok yang sudah selesai, dan meneruskan sisanya tanpa mengganti mesin suara. Progres kecil di kiri bawah hanya muncul saat halaman aktif diproses; area PDF tidak dipotong panel.
- Unduhan TranslateGemma menampilkan notifikasi progres dan mendukung **Jeda**, **Lanjutkan**, dan **Batalkan**. Aplikasi memeriksa integritas model sebelum menggunakannya.

## Tuturium 1.3.34

- Tab **Buku** menyediakan katalog pilihan dengan sampul, pencarian judul atau penulis, dan filter kategori.
- Aktifkan sumber dari **Pengaturan → Sumber buku**, tambahkan katalog HTTPS, atau impor konektor JSON. Unduhan disimpan ke folder **Unduhan** Android.

## Tuturium 1.3.33

- **Terjemahan** di menu pembaca mendeteksi bahasa sumber dan memakai TranslateGemma 4B yang diunduh sekali. Model berjalan di perangkat.
- PDF dan Teks berbagi hasil per halaman. Narasi memakai suara offline bahasa tujuan dan menunggu bila halaman berikutnya belum siap.
- Pemetaan halaman DOCX mengikuti posisi kata pada PDF pratinjau, termasuk ketika satu kalimat terbagi pada dua halaman.

## Tuturium 1.3.32

- Sorotan PDF mengikuti baris dan menjaga kontras huruf. Kata aktif punya garis bawah bergerak.
- Supertonic memakai taksiran batas tiap kata dari suara dan posisi pemutar, tanpa mengubah audio. Android TTS tetap memakai penanda waktu mesin bila tersedia.

## Tuturium 1.3.31

- Judul, pencarian, menu, dan filter Perpustakaan tetap terlihat saat daftar buku dan folder digulir.
- Tema pemutar hanya mengubah halaman ebook dalam mode Teks atau PDF. Menu, panel, dan navigasi aplikasi tetap gelap.
- Ikon matahari/bulan di toolbar mengganti tema ebook langsung, menggantikan pilihan tema di panel Tampilan. Bookmark tetap di menu tiga titik.

## Tuturium 1.3.27

- Tandai buku selesai dari menu tiga titik atau dengan menahan dokumen. Progres menjadi 100% dan centang hijau tampil di pustaka, tanpa menghapus markah.
- Dokumen DOCX, termasuk yang sudah diimpor, sekarang punya pilihan PDF dan Teks. Halaman PDF dibuat offline ketika pertama kali dibuka.
- Pratinjau memakai tata letak baca Tuturium dari teks yang sudah tersimpan, bukan salinan persis tata letak Microsoft Word. Progres, markah, dan narasi tetap memakai entri buku yang sama.

## Tuturium 1.3.26

- Mode PDF menampilkan nomor halaman di kanan atas. Indikator menampilkan jumlah halaman saat layar disentuh atau digulir.
- Halaman PDF memakai lebar pembaca. Renggangkan dua jari untuk memperbesar dan cubit untuk memperkecil. Geser bagian yang diperbesar untuk melihat sisi halaman.

## Tuturium 1.3.25

- Pulihkan hanya cadangan Drive yang lolos pemeriksaan isi. Pulihkan PDF asli yang hilang sambil mempertahankan progres dan markah lokal yang lebih baru.
- Tampilkan kembali buku di tingkat utama bila folder rujukannya tidak tersedia. Perbarui pustaka dan setelan sesudah menerima data Drive. Pembaca tetap bisa ditutup setelah dokumennya dihapus melalui sinkronisasi.
- Ikut bersihkan catatan lokal dan salinan berbagi sementara ketika buku dihapus permanen.
- Siapkan susunan teks dan indeks PDF di luar thread antarmuka. Pertahankan isi pembaca sampai transisi kembali selesai.
- Pemeriksaan pembaruan otomatis bisa dicoba lagi ketika aplikasi kembali ke depan.
## Tuturium 1.3.24

- Normalisasi angka Indonesia dan singkatan otomatis pada Google TTS dan Supertonic, dengan posisi sorotan mengikuti teks asli.
- Filter PDF membaca koordinat halaman untuk mengenali header/footer berulang, nomor halaman, catatan kaki, dan tabel yang memiliki pola tata letak yang jelas.
- Area bacaan PDF dapat diatur per halaman atau untuk seluruh buku, tanpa mengubah PDF asli, markah, atau posisi yang tersimpan.
- [Riset dan cakupan pemrosesan teks](https://github.com/WynnDev-rill/Tuturium/blob/main/docs/narration-text-processing.md).

## Tuturium 1.3.23

- Akselerasi Supertonic 3 tersedia di Pustaka Suara. Unduhan satu kali berukuran 66 MB, lalu pemrosesan berlangsung di perangkat.
- Graf INT8 mempercepat estimator. Aplikasi mempertahankan 6–8 langkah jika cadangan cukup dan menyesuaikannya saat perangkat panas atau produksi audio tertinggal.
- Sepuluh pilihan suara, posisi baca, dan pemutaran latar tetap memakai jalur Tuturium yang sama.
- [Perbandingan runtime dan benchmark](https://github.com/WynnDev-rill/Tuturium/blob/main/docs/supertonic-acceleration.md).

## Tuturium 1.3.22

- Estimasi waktu di pembaca dan panel kecepatan tetap stabil saat narasi berjalan dan mesin suara mengumpulkan pengukuran baru.
- Percobaan ulang Google TTS pada 1× tidak mengubah total durasi setiap kali mesin beralih kembali ke kecepatan pilihan.

## Tuturium 1.3.21

- Pemutar kembali menampilkan estimasi waktu berjalan / total (≈ 03:58 / 16:39:35), dengan kalibrasi durasi dan filter teks tetap aktif.
- Hapus bagian impor penyimpanan perangkat / cloud yang redundan; tombol File tetap membuka pemilih dokumen Android.

## Tuturium 1.3.20

- Progres di daftar, kotak, dan pembaca mengikuti jumlah kata sampai posisi baca yang tersimpan.
- Sisa durasi memperhitungkan teks yang dilewati, jeda tambahan, dan kecepatan. Tuturium menyesuaikan estimasi dari audio yang selesai diputar oleh Supertonic atau Google TTS.
- Pembaca dan panel kecepatan menampilkan sisa waktu dengan tanda ≈. Perpustakaan membulatkannya ke atas dalam menit.

## Tuturium 1.3.19

- Supertonic mengikuti klausa, merapikan singkatan, dan memangkas hening di tepi audio.
- Jeda narasi menyesuaikan tanda baca dan sambungan PDF. Pengaturan jeda tambahan tersedia di menu Audio.
- Pencarian kata menempel dekat keyboard. Menu folder mendukung pindah folder, dan layar Dihapus mendukung pilih, pulihkan, serta hapus permanen secara massal.
- [Riset, benchmark, dan pengujian](https://github.com/WynnDev-rill/Tuturium/blob/main/docs/narration-flow.md).

## Tuturium 1.3.18

- Gunakan audio focus MAY_DUCK untuk opsi musik latar; pemulihan volume ditangani Android saat focus dilepas.
- Sorotan PDF lebih kontras tanpa menutup tinta, tombol kembali ke bacaan mengambang pada PDF dan teks.
- Perpustakaan utama hanya menampilkan dokumen tanpa folder; pemindahan mendukung tujuan Perpustakaan, pencarian dan pembuatan folder, serta konfirmasi.
- Unduh dokumen asli PDF atau salinan teks melalui pemilih penyimpanan Android.
- Laman Tentang Tuturium terpisah.

## Tuturium 1.3.17

- Supertonic menyesuaikan langkah inferensi dengan laju dengar, cadangan audio, dan suhu sambil memakai model Indonesia yang sama.
- Cadangan awal dan pemulihan antrean mengikuti throughput sintesis. Antrean memiliki batas waktu dan ruang agar disk tetap terkendali.
- Pada Android 10 ke atas, cache ulang dapat menyimpan Opus saat antrean aman. PCM tetap dipakai untuk sintesis langsung dan sebagai cadangan cache bila codec tidak tersedia.
- [Hasil benchmark dan metode pengujian](https://github.com/WynnDev-rill/Tuturium/blob/main/docs/supertonic-adaptive.md).

## 1.3.53
- Akun → Penyimpanan Google Drive menampilkan cadangan terakhir, ukuran, tombol Cadangkan, jadwal, dan pilihan data seluler. Mode manual mematikan jadwal, bukan penyimpanan lokal.
- Cadangan Drive sekarang memakai indeks kecil dan berkas berdasarkan hash; isi PDF, teks, dan sampul yang sama tidak dikirim berulang. Cadangan ZIP lama tetap tersedia untuk pemulihan/migrasi.
- Progres dan markah memiliki revisi yang terpisah. Tindakan Keluar akun memakai warna merah.
- Cadangan otomatis berjalan dengan JobScheduler saat aplikasi ditutup dan menampilkan notifikasi proses bila izin Android diberikan.
- Cadangan manual mengganti tombol dengan bilah progres unggahan berdasarkan ukuran transfer dan kontrol batal.
