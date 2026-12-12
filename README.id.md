<div align="center">
  <img src="assets/pedeef-icon-512.png" alt="Logo Pedeef" width="120" />

  <h1>Pedeef: Peralatan PDF Offline untuk Android</h1>

  <p><b>Semua alat PDF yang kamu butuhkan dalam satu aplikasi gratis.<br/>Semuanya berjalan di ponselmu, file tetap di Download/Pedeef.</b></p>

  <a href="https://github.com/nekonaru/pedeef/releases/latest">
    <img alt="Rilis" src="https://img.shields.io/github/v/release/nekonaru/pedeef?style=flat-square&color=C8501E" />
  </a>
  <a href="https://github.com/nekonaru/pedeef/actions/workflows/ci.yml">
    <img alt="CI" src="https://img.shields.io/github/actions/workflow/status/nekonaru/pedeef/ci.yml?branch=main&style=flat-square" />
  </a>
  <img alt="Platform: Android" src="https://img.shields.io/badge/platform-Android-3DDC84?style=flat-square&logo=android&logoColor=white" />
  <img alt="Min SDK: Android 7.0" src="https://img.shields.io/badge/minSdk-24-C8501E?style=flat-square" />
  <img alt="Kotlin" src="https://img.shields.io/badge/Kotlin-2.2-7F52FF?style=flat-square&logo=kotlin&logoColor=white" />
  <img alt="Lisensi: MIT" src="https://img.shields.io/badge/license-MIT-C8501E?style=flat-square" />
</div>

<br />

[English](README.md) | **Bahasa Indonesia**

---

## Daftar Isi

- [Tentang](#tentang)
- [Fitur](#fitur)
- [Kebutuhan](#kebutuhan)
- [Instalasi](#instalasi)
- [Penggunaan](#penggunaan)
- [Konfigurasi](#konfigurasi)
- [Struktur Proyek](#struktur-proyek)
- [Pengembangan](#pengembangan)
- [Pengujian](#pengujian)
- [Keamanan](#keamanan)
- [Integrasi Berkelanjutan](#integrasi-berkelanjutan)
- [Tanya Jawab](#tanya-jawab)
- [Penulis](#penulis)
- [Lisensi](#lisensi)

---

## Tentang

Pedeef adalah peralatan PDF gratis untuk Android. Pedeef menggabungkan, memisahkan, mengompres, memindai, melakukan OCR, meredaksi, menandatangani dan melindungi file PDF, semuanya di perangkat, tanpa akun dan tanpa pelacakan. Satu-satunya panggilan jaringan adalah cek pembaruan opsional.

Pedeef adalah implementasi ulang asli dari aplikasi open source PDF Tools (MIT, (c) 2026 SammyZi), dengan arsitektur yang dibangun ulang, UI dwibahasa dan alat-alat baru miliknya sendiri.

> _"Dokumenmu tidak pernah keluar dari ponsel kecuali kamu sendiri yang mengirimnya."_

---

## Fitur

### Pindai

| Fitur | Deskripsi |
|-------|-----------|
| **Pindai kamera** | Pemindaian dokumen di perangkat dengan deteksi tepi otomatis, perapihan sudut dan deskew. |
| **Impor galeri** | Gambar dari galerimu menjadi pindaian yang sama, satu halaman per gambar. |
| **Pindaian dapat dicari** | Lapisan OCR opsional (teks tak terlihat) ditanam ke PDF yang tersimpan, dikerjakan di perangkat. |

### Gabung dan pisah

| Fitur | Deskripsi |
|-------|-----------|
| **Gabung PDF** | Gabungkan banyak PDF menjadi satu; urutkan file sebelum menggabung. |
| **Selang-seling & Campur** | Selingi halaman dua PDF atau lebih, bergiliran satu halaman untuk tiap file. |
| **Pisah** | Setiap halaman menjadi file sendiri, atau ekstrak rentang kustom seperti `1-3, 7, 9-`. |
| **Pisah berdasarkan Teks** | Mulai file baru pada setiap halaman yang memuat frasa pilihanmu. |
| **Pisah berdasarkan Bookmark** | Ubah setiap bagian bookmark menjadi PDF tersendiri. |
| **Pisah Jadi Dua** | Dua file dipisahkan di tengah, atau iris setiap halaman vertikal atau horizontal untuk pindaian buku. |
| **Pisah berdasarkan Ukuran** | Bagi PDF besar menjadi bagian yang masing-masing di bawah batas ukuran. |
| **PDF ke ZIP** | Gabungkan PDF menjadi satu arsip ZIP. |

### Atur halaman

| Fitur | Deskripsi |
|-------|-----------|
| **Atur Halaman** | Urutkan ulang, putar dan hapus halaman, dengan thumbnail halaman. |
| **Putar** | 90, 180 atau 270 derajat, semua halaman atau rentang terpilih. |
| **Balik** | Cerminkan halaman secara horizontal, vertikal atau keduanya. |
| **Beberapa Halaman per Lembar** | 2, 4, 6, 9 atau 16 halaman per lembar untuk dicetak. |
| **Pangkas & Ubah Ukuran** | Seret bingkai pangkas per halaman, atau muat setiap halaman ke A4, A5, Letter atau Legal. |
| **Putar Rentang** | Putar hanya halaman yang kamu sebut, misalnya `1, 3-5`. |
| **Tukar Halaman** | Tukar posisi dua halaman. |
| **Pisah Orientasi** | Pisahkan halaman portrait dan landscape menjadi dua file. |

### Isi dan tandai

| Fitur | Deskripsi |
|-------|-----------|
| **Isi & Tanda Tangan** | Ketik pada formulir, letakkan gambar tanda tangan atau gambar apa pun di mana pun pada halaman. |
| **Watermark** | Teks diagonal seperti CONFIDENTIAL pada setiap halaman, ukuran dan opasitas bisa diatur. |
| **Nomor Halaman** | Bawah kiri, tengah atau kanan; format `1, 2, 3` atau `Halaman 1 dari N`. |
| **Redaksi** | Hitamkan area sehingga isinya benar-benar dihapus, bukan sekadar ditutup. |
| **Redaksi Frasa atau Pola** | Hitamkan setiap kemunculan frasa atau ekspresi reguler. |
| **Tambah Teks & Cap** | Tulis teks atau letakkan gambar di posisi tertentu pada halaman. |
| **Garis Bawah & Coret** | Gambar garis di bawah atau menembus setiap kemunculan frasa. |
| **Catatan Tempel & Tautan** | Tambah anotasi catatan dan tautan yang bisa diketuk. |
| **Edit Detail PDF** | Judul, penulis, subjek dan kata kunci. |

### Lindungi dan perkecil

| Fitur | Deskripsi |
|-------|-----------|
| **Kompres** | Kompres ulang foto yang tertanam ke level tertentu, atau perkecil sampai file muat batas ukuran yang kamu tentukan. |
| **OCR** | Tambahkan lapisan teks tak terlihat pada pindaian sehingga cari, pilih dan salin berfungsi. |
| **Setel Kata Sandi** | Enkripsi AES-256; PDF meminta kata sandi sebelum terbuka. |
| **Hapus Kata Sandi** | Simpan salinan yang terbuka tanpa kata sandi, batasan juga dihapus. |
| **Hapus Metadata** | Hapus judul, penulis, subjek, kata kunci, creator, producer, dan XMP dari PDF. |
| **Bersihkan Semua** | Satu langkah menghapus metadata, anotasi, lampiran, JavaScript, dan XMP. |
| **Cek Integritas** | Baca setiap halaman dan laporkan isi yang tidak terbaca. |

### Otomatisasi

| Fitur | Deskripsi |
|-------|-----------|
| **Pembuat Workflow** | Rangkai alat apa pun berurutan dan jalankan pada satu atau banyak PDF. |
| **Mode batch** | Alat satu-file berjalan pada setiap PDF yang dipilih sekaligus. |
| **Sematan** | Sematkan alat yang paling sering kamu pakai di bagian atas Home. |

### Baru di Pedeef

| Fitur | Deskripsi |
|-------|-----------|
| **Gambar ke PDF** | Ubah gambar JPG dan PNG menjadi satu PDF, satu halaman per gambar. |
| **PDF ke Gambar** | Ekspor halaman sebagai JPEG (ZIP untuk dokumen multi-halaman). |
| **Ekstrak Teks** | Salin semua teks dari PDF ke file `.txt` biasa. |
| **Ekstrak Gambar** | Simpan setiap gambar yang tertanam di PDF sebagai PNG, digabung ZIP jika banyak. |
| **UI dwibahasa** | English dan Bahasa Indonesia, bisa diganti di Pengaturan. |
| **Download/Pedeef** | Setiap file yang kamu simpan masuk ke folder Download/Pedeef publik, terlihat di file manager mana pun. Satu-satunya panggilan jaringan adalah cek pembaruan opsional. |
| **Penampil bawaan** | Gulir halus, preset zoom (100/125/150%), navigasi bookmark, sorotan pencarian di halaman, thumbnail halaman, salin teks halaman, di semua versi Android yang didukung. |
| **Periksa pembaruan** | Cek pembaruan sesuai permintaan ke rilis GitHub, di Pengaturan. |
| **Sponsor** | Dukung pengembang lewat GitHub Sponsors, Saweria, SociaBuzz atau BagiBagi. |
| **PDF handler** | Buka PDF dari aplikasi lain, lihat di Pedeef, dan simpan ke Download/Pedeef kalau kamu mau. |
| **Cetak ke printer** | Cetak PDF apa pun langsung dari dialog cetak sistem. |
| **Urutkan file** | Urutkan file berdasarkan nama, tanggal, ukuran, atau ekstensi di tab Files. |
| **Putar semua** | Putar semua halaman di Atur Halaman dengan satu ketukan. |
| **Mode malam** | Balikkan warna halaman di penampil untuk nyaman membaca di tempat gelap. Bisa diaktifkan di baris atas atau di Pengaturan. |
| **Lanjut baca** | Buka kembali dokumen persis di halaman terakhir kamu; penampil mengingat halaman terakhir per file. |
| **Pintasan launcher** | Tahan ikon aplikasi untuk Pindai, Gabung PDF, Isi & tanda, dan Atur halaman. |
| **Buka kembali PDF terakhir** | Pintasan launcher juga menampilkan PDF yang terakhir diubah (sampai 4); ketuk sekali untuk membukanya. |
| **Ikon aplikasi baru** | Lambang terakota baru dengan ikon adaptif dan ikon bertema (monokrom) untuk Android 13+. |
| **PDF kosong** | Buat PDF kosong di A4, A5, Letter atau Legal, sampai 200 halaman, tanpa file sumber. |
| **Bandingkan PDF** | Bandingkan dua PDF halaman demi halaman dan dapatkan laporan teks: halaman identik, halaman berubah, dan baris yang tepat berbeda. |
| **Laporan Dokumen** | Laporan teks tentang halaman, metadata, gambar tertanam, dan kolom formulir sebuah PDF. |
| **Pemeriksa PDF** | Pemeriksaan masalah intern sebuah PDF: font yang tidak ter-embed, versi ganjil, enkripsi, producer. |
| **Cari Duplikat** | Laporkan halaman yang secara visual identik dalam PDF (misal pindaian ganda) sebagai file teks. |
| **Hapus Halaman Kosong** | Hapus halaman kosong dari hasil pindai dan dapatkan laporan nomor halaman yang dihapus. |
| **Balik Halaman** | Balik urutan halaman PDF, misal setelah memindai dokumen dari belakang ke depan. |
| **Buat Bookmark** | Tambahkan bookmark ke PDF dari baris "1=Judul" lalu gunakan navigasi bookmark di viewer. |
| **Kata sandi pemilik** | Opsi kata sandi pemilik terpisah saat mengunci PDF (default mengikuti kata sandi buka). |
| **Teks ke PDF** | Ubah teks yang diketik atau ditempel menjadi PDF dengan pembungkusan dan halaman otomatis. |
| **Ukur Ulang Halaman** | Sesuaikan tiap halaman ke A4, A5, Letter atau Legal dengan menjaga rasio dan orientasi. |
| **PDF Abu-abu** | Render halaman abu-abu untuk e-ink atau cetak; resolusi standar/tinggi. |
| **Balik Warna Halaman** | Balik warna halaman untuk baca latar gelap atau cetak negatif. |
| **Hapus Anotasi** | Hapus komentar, sorotan, tautan, dan kolom formulir sebelum membagikan PDF. |
| **Ekstrak Lampiran** | Simpan file yang tertanam di dalam PDF ke penyimpanan aplikasi. |
| **Ratakan Halaman** | Bekukan tampilan tiap halaman jadi gambar: tanpa teks yang bisa diedit, tautan, formulir atau anotasi. |
| **Bacakan Keras** | Dengarkan halaman yang sedang dibuka dari viewer memakai text-to-speech di perangkat. |
| **Cari di PDF** | Cari frasa dalam satu atau beberapa PDF; dapatkan laporan nomor halaman yang cocok. |
| **Header & Footer** | Tambahkan header dan/atau footer pendek di setiap halaman PDF. |
| **Pisah Tiap N Halaman** | Pisah PDF menjadi bagian berurutan dengan jumlah halaman tetap. |
| **Pangkas Margin** | Pangkas otomatis margin putih di sekeliling isi halaman pindai. |
| **Salinan Arsip** | Tulis penanda identifikasi PDF/A-1b dan tetapkan versi 1.7 (bukan validasi konformitas penuh). |
| **Laporan Ukuran Halaman** | Cantumkan ukuran halaman yang berbeda dalam point, milimeter, dan inci. |
| **Pisah di Halaman Kosong** | Pisah pindai menjadi bagian-bagian pada halaman pemisah kosong dan buang halaman itu. |
| **Ambil Halaman Ganjil/Genap** | Ambil hanya halaman ganjil atau genap dari pindai duplex. |
| **Stamp Gambar** | Tempel logo atau gambar di setiap halaman PDF. |
| **Sorot Frasa** | Sorot otomatis setiap kemunculan frasa di PDF. |
| **Ganti / Timpa Halaman** | Ganti halaman dari PDF lain atau timpa konten PDF kedua di atas pertama. |
| **Booklet & Poster** | Susun dua halaman per lembar atau pecah halaman jadi petak cetak. |
| **Nomor Bates & Cap Teks** | Penomoran dokumen dan cap teks di posisi tertentu. |
| **Presets & Batch** | Simpan konfigurasi alat dan jalankan ke seluruh PDF dalam folder. |
| **Workspace Files** | Pilih banyak file, bintangi file penting, dan riwayat pencarian. |
| **Viewer Dua Halaman** | Mode buku dua halaman dan grid thumbnail semua halaman. |
| **Alat v3** | 24 alat tambahan untuk ekspor, tautan, catatan, proteksi, dan checksum. |
| **Workflow & Riwayat** | Simpan rangkaian alat, ulangi proses terakhir, dan atur default per alat. |
| **Workspace Cerdas** | Filter cerdas, tempat sampah, ganti nama massal, dan ekspor ZIP. |
| **Ekstra Pembaca** | Bookmark baca, tampilan teks, dan posisi baca tersimpan. |
| **Alat v4** | 30 alat tambahan untuk redaksi, laporan, tautan, lampiran, dan lembar kontak. |
| **Kunci PIN** | PIN lokal opsional dengan PBKDF2 dan kunci otomatis. |
| **Workspace Bertag** | Tag, pencarian tersimpan, rincian penyimpanan, dan atasi duplikat. |
| **Alat v5** | 27 alat tambahan untuk label halaman, tautan, ekspor terstruktur, dan laporan. |
| **Resep & Batch v2** | Resep batch tersimpan dengan variabel, pembatalan, dan baris CSV per file. |
| **Jadwal Malam** | Mode malam viewer otomatis pada rentang waktu tertentu. |
| **Workflow Penuh** | Workflow tersimpan dengan kondisi, pengulangan, dan variabel. |
| **Batch v3** | Lanjutkan, lewati yang sudah diproses, batalkan, dan laporan CSV lebih lengkap. |
| **Pindai & Bagikan** | Tambah halaman pindai, susun gambar, dan terima gambar dari share. |
| **Atur Ulang Viewer** | Susun ulang bookmark PDF dan putar halaman. |
| **Warna Tag** | Warnai tag untuk pengelompokan cepat. |
| **Render Mulus** | Satu renderer halaman bersama, prefetch, dan bitmap tersimpan. |
| **Daftar Reaktif** | Home dan Files menyegarkan diri saat file atau pemakaian berubah. |
| **Toolbox Viewer** | Pilih teks halaman, buka tautan web, geser antarhalaman, dan putar halaman. |
| **Sadar Memori** | Cache halaman mengikuti kelas memori perangkat, dengan prefetch saat diam. |
| **Rotasi Benar** | Cap, header, nomor, dan sorotan jatuh di posisi tepat pada halaman berotasi. |
| **Alat v12** | 30 alat tambahan untuk form, anotasi, struktur, cetak, dan tata gambar. |
| **Info Dokumen** | Jumlah halaman, ukuran, judul, penulis, dan enkripsi dalam satu lembar. |
| **Latar Baca** | Putih, kertas, atau gelap di belakang halaman. |
| **Tab Dokumen** | Simpan hingga empat PDF terbuka dan berpindah di antaranya. |
| **Widget Layar Utama** | PDF terbaru langsung di layar utama. |
| **Pengaturan Bisa Dicari** | Langsung menuju pengaturan yang kamu maksud. |
| **Jendela Aman** | Thumbnail recents dan screenshot diblokir saat kunci aplikasi aktif. |
| **Lanjut Baca** | Home membuka lagi dokumen terakhir di halaman tempat kamu berhenti. |
| **Urungkan & Pratinjau** | Urungkan hapus dari Snackbar dan pratinjau file sebelum dibuka. |
| **Penyimpanan Aman** | Semua pengaturan, tag, dan bookmark lokal ditulis secara atomik. |
| **Alat v10** | 31 alat tambahan untuk form, anotasi, struktur, cetak, dan ekspor. |
| **Cari di Dalam** | Temukan frasa di seluruh PDF dan langsung ke halamannya. |
| **Tautan Internal & Daftar Hasil** | Ikuti tautan halaman di dalam PDF dan lompat antarhasil pencarian. |
| **Pratinjau File & Urungkan** | Pratinjau PDF dari Files dan urungkan hapus dari Snackbar. |
| **Manajer Tanda Tangan** | Simpan beberapa tanda tangan bernama dan pakai ulang di Isi & Tanda Tangan. |
| **Daftar Bacaan & Tanda Tangan** | Antre dokumen dan pakai ulang tanda tangan tersimpan. |
| **Banding Berdampingan** | Dua PDF halaman per halaman dalam satu tampilan sinkron. |

---

## Kebutuhan

| Ketergantungan | Versi Minimum | Catatan |
|----------------|---------------|---------|
| **Android** | **7.0 (API 24)** | Penampil bawaan dan semua alat berfungsi mulai Android 7. |
| **Google Play services** | terbaru | Hanya untuk pemindai kamera. Semua fitur lain berfungsi tanpanya; impor galeri berfungsi di mana pun. |
| **JDK** | **17** | Untuk membangun dari kode sumber. |
| **Android SDK** | compileSdk **36** | Untuk membangun dari kode sumber. |

> [!TIP]
> Kamu tidak perlu membangun apa pun: unduh APK dari rilis terbaru sebagai gantinya.

### Belum pernah memakai terminal? Mulai di sini

<details>
<summary><b>Cara menjalankan perintah build di Windows, macOS dan Linux</b></summary>

1. **Windows**: tekan `Win + R`, ketik `powershell`, tekan Enter.
2. **macOS**: buka `Applications > Utilities > Terminal`.
3. **Linux**: buka aplikasi terminal (seringnya `Ctrl + Alt + T`).
4. Masuk ke folder proyek dengan `cd` dan jalankan perintah dari README ini apa adanya. Di Windows, gunakan `.\gradlew` sebagai ganti `./gradlew`.

</details>

---

## Instalasi

### Opsi A: Unduh APK (paling mudah)

1. Buka [rilis terbaru](https://github.com/nekonaru/pedeef/releases/latest).
2. Unduh `pedeef-16.0.0.apk` (ditandatangani dengan key debug bawaan aplikasi).
3. Ketuk file untuk memasang. Jika Android memperingatkan sumber tidak dikenal, izinkan pemasangan dari browser atau file manager.
4. Buka Pedeef. Tepat setelah layar sambutan, izinkan akses file yang diminta supaya file-mu masuk ke Download/Pedeef.

> [!IMPORTANT]
> APK ini ditandatangani dengan key debug bawaan aplikasi, belum dengan key upload toko. Jika kamu nanti memasang versi Google Play, kamu mungkin perlu menghapus build ini lebih dulu.

### Opsi B: Build dari kode sumber (untuk pengembangan)

#### 1. Ambil kodenya

<details>
<summary><b>Saya sudah menginstal Git</b></summary>

```bash
git clone https://github.com/nekonaru/pedeef.git
cd pedeef
```

</details>

<details>
<summary><b>Saya belum menginstal Git</b></summary>

1. Buka [repositori](https://github.com/nekonaru/pedeef) di GitHub.
2. Klik **Code**, lalu **Download ZIP**.
3. Ekstrak dan buka terminal di dalam folder `pedeef`.

</details>

#### 2. Instal ketergantungan dan verifikasi

Kamu butuh JDK 17 dan Android SDK (platform 36). Android Studio membawa keduanya.

```bash
./gradlew :app:testDebugUnitTest
```

> [!IMPORTANT]
> Analitik dan semua unit test harus lulus. Jangan lanjut ke langkah berikutnya sebelum semuanya hijau.

#### 3. Build

```bash
./gradlew :app:assembleDebug   # APK di app/build/outputs/apk/debug/app-debug.apk
./gradlew :app:installDebug    # pasang ke ponsel yang terhubung
```

---

## Penggunaan

### Peluncuran pertama

1. Pedeef terbuka dengan layar selamat datang. Pilih **English** atau **Bahasa Indonesia**.
2. Ketuk **Mulai**.
3. Sematkan alat yang paling sering kamu pakai: ketuk ikon pin pada kartu alat mana pun.

### Pemakaian sehari-hari

- **Jalankan alat**: ketuk, pilih PDF-mu, atur opsinya, ketuk tombol aksinya. Hasilnya bisa dipratinjau, dibagikan, dibuka di penampil bawaan, atau disimpan ke Download/Pedeef di ponselmu.
- **Pindai dokumen**: ketuk kartu pindai di Home. Halaman terdeteksi dan dirapikan otomatis; pindaian dapat dicari jika OCR dibiarkan aktif.
- **Temukan filemu**: tab Files menampilkan semua yang ada di Download/Pedeef, dengan folder, pencarian, ganti nama, pindah, bagikan dan hapus. Izinkan akses file saat diminta, semuanya lewat situ.
- **PDF terkunci?**: file dengan kata sandi menanyakan kata sandi saat kamu memilihnya; kata sandi tidak pernah disimpan.

---

## Konfigurasi

### Bahasa Tampilan

1. Buka **Pengaturan**.
2. Pada **Bahasa**, pilih **English**, **Bahasa Indonesia** atau **Sistem**.

### Tampilan

1. Buka **Pengaturan**.
2. Pilih **Sistem**, **Terang** atau **Gelap**, lalu salah satu dari tiga skema warna: **Ember**, **Black Cherry** atau **Arctic Blue**.
3. Di Android 12+, aktifkan **Warna dinamis** untuk mengikuti wallpaper.

### Penyimpanan

1. Buka **Pengaturan**.
2. Di **Files**, berikan akses file agar hasil tersimpan di **Download/Pedeef**.
3. Tanpa akses, file tetap di penyimpanan privat aplikasi dan tab Files tetap berfungsi.

### Privasi dan kunci

1. Buka **Pengaturan**, lalu **Kunci aplikasi**.
2. Nyalakan kunci dan atur PIN 4 sampai 8 angka.
3. Pilih waktu kunci otomatis. Saat kunci aktif, pratinjau recents dan screenshot diblokir.

### Membaca

1. Buka **Pengaturan**, lalu **Tampilan**.
2. Pilih latar baca (**Putih**, **Kertas**, atau **Gelap**), jadwal malam, ukuran teks, dan jumlah kolom grid Home.

---

## Struktur Proyek

```
pedeef/
  app/                      Modul aplikasi Android
    src/main/java/com/nekonaru/pedeef/
      MainActivity.kt       titik masuk, intent, penyegaran widget
      engine/               Engine PDF di atas PDFBox: operasi inti plus ToolsV2 sampai ToolsV9
      tools/                katalog alat (217 alat, EN + ID)
      ui/                   shell, lock screen, onboarding
        home/               Layar Home, aksi cepat
        files/              Workspace Files, pratinjau, pencarian mendalam
        viewer/             viewer, pembaca halaman, tab dokumen
        tool/               layar alat dan editor (atur, redaksi, isi, potong)
        batch/              runner batch
        scan/               pemindai
        settings/           pengaturan
        kit/                komponen bersama, sesi render, helper halaman
        theme/              tema, tipografi, ikon alat
      i18n/                 String bahasa Inggris dan Bahasa Indonesia
      data/                 file store, pengaturan, preset, indeks pencarian, tempat sampah, kunci
    src/main/res/           layout, ikon launcher, widget layar utama
    src/test/               Unit test JVM (19 kelas)
  assets/                   Lampiran karya logo dan ikon
  docs/specs/               spesifikasi
  .github/workflows/        CI (build, tes, pemindaian rahasia)
  README.md                 Dokumentasi bahasa Inggris (sumber acuan)
  README.id.md              Dokumentasi Bahasa Indonesia
  CHANGELOG.md              Riwayat rilis (bahasa Inggris)
  CHANGELOG.id.md           Riwayat rilis (Bahasa Indonesia)
  SECURITY.md               Kebijakan keamanan
  THIRD_PARTY_NOTICES.md     Lisensi pihak ketiga
```

---

## Pengembangan

### Menambah alat

1. Implementasikan operasinya di `engine/` (misalnya `ToolsV9.kt`): bytes masuk, bytes keluar, tanpa UI Android.
2. Tambahkan entri dwibahasa di `tools/Tools.kt` (daftar `TOOLS`) dengan judul, deskripsi dan CTA EN dan ID.
3. Jika butuh editor kustom, tambahkan di bawah `ui/tool/` dan panggil dari `ToolScreen.kt`.
4. Tambahkan unit test di `app/src/test/` (logika murni) atau catat alasannya kalau hanya untuk perangkat.
5. Tambahkan unit test di `app/src/test/` (logika murni) atau sebutkan alasan hanya bisa diuji di perangkat.
6. Perbarui jumlah alat di `ToolCatalogTest.kt`, lalu `README.md` dan `README.id.md` bersamaan.

> [!WARNING]
> Jangan edit JAR Gradle wrapper yang ter-generate. Perbarui lewat tugas Gradle wrapper.

### Menambah string yang terlihat pengguna

1. Tambahkan ke `Strings.kt` di `En` dan `Id`.
2. Pakai `LocalPedeefStrings.current` di composable. Tidak ada string UI yang di-hardcode.

---

## Pengujian

```bash
./gradlew :app:testDebugUnitTest
./gradlew :app:assembleDebug
./gradlew :app:lintDebug
```

| Pengecekan | Persyaratan |
|------------|-------------|
| Kompilasi Kotlin | Nol error |
| Unit test | Semua lulus (100 test) |
| APK debug | Berhasil dibangun |
| Lint | Nol error |
| Pemindaian rahasia | gitleaks melaporkan nol temuan |

---

## Keamanan

Pedeef menyimpan dokumenmu di ponsel: file hanya ditulis ke Download/Pedeef atau penyimpanan privat aplikasi, dan satu-satunya panggilan jaringan adalah cek pembaruan opsional lewat HTTPS. File yang dibagikan dari aplikasi lain dibatasi ke sumber `content://` dan batas ukuran, file provider tidak diekspor, dan rahasia dipindai di CI pada setiap push dan rilis.

> [!NOTE]
> Untuk melaporkan kerentanan, gunakan jalur privat yang dijelaskan di [SECURITY.md](SECURITY.md). Mohon jangan membuka issue publik.

---

## Integrasi Berkelanjutan

| Workflow | Tujuan |
|----------|--------|
| `ci.yml` | Unit test, lint, build APK debug, pemindaian rahasia gitleaks pada setiap push, PR dan tag `v*` |

---

## Tanya Jawab

<details>
<summary><b>Apakah Pedeef berfungsi tanpa internet?</b></summary>

Ya. Semua alat, pemindai dan OCR berjalan di ponselmu. Aplikasi mendeklarasikan izin INTERNET hanya untuk cek pembaruan opsional, yang dijalankan saat kamu mengetuknya; cek itu mengirim satu permintaan GET HTTPS ke GitHub dan tidak ada lagi.
</details>

<details>
<summary><b>Di mana file saya?</b></summary>

Di Download/Pedeef, terlihat oleh file manager mana pun. Pedeef meminta akses penyimpanan tepat setelah layar sambutan dan membutuhkannya untuk menyimpan dan membuka file. Android 10 memakai penyimpanan aplikasi karena tidak ada akses langsung.
</details>

<details>
<summary><b>Kenapa tidak ada sinkronisasi Google Drive?</b></summary>

Aplikasi ini memang bebas jaringan. Cadangkan dengan mengekspor salinan ke tempat kamu mencadangkan semuanya.
</details>

<details>
<summary><b>Alat bilang PDF saya dilindungi kata sandi. Bagaimana?</b></summary>

Pilih lagi file-nya dan ketik kata sandinya pada dialog. Kata sandi dipakai sekali dan tidak pernah disimpan.
</details>

<details>
<summary><b>Pemindai kamera tidak bereaksi di ponsel saya.</b></summary>

Pemindai membutuhkan Google Play services. Di ponsel tanpa itu, gunakan "Impor dari galeri" pada layar pindai.
</details>

<details>
<summary><b>Bagaimana lisensi Pedeef?</b></summary>

MIT. Lihat [LICENSE](LICENSE) dan [THIRD_PARTY_NOTICES.md](THIRD_PARTY_NOTICES.md).
</details>

---

## Penulis

<div align="center">

| [![Nicolas Dwi Dharma](https://github.com/nekonaru.png?size=100)](https://github.com/nekonaru) |
|:---:|
| **Nicolas Dwi Dharma** |
| [github.com/nekonaru](https://github.com/nekonaru) |

</div>

---

## Lisensi

Didistribusikan di bawah **Lisensi MIT**. Lihat [`LICENSE`](LICENSE) untuk informasi selengkapnya.
