# Changelog

Semua perubahan penting pada Pedeef dicatat di sini. Formatnya mengikuti [Keep a Changelog](https://keepachangelog.com).

## v26.1.1

Pass penyempurnaan pada desain Signal Studio, diverifikasi di emulator ponsel dalam mode terang dan gelap.

### Perbaikan

- **Tata letak pemilih skema:** tiga pratinjau skema dan labelnya kini tampil dalam kolom yang sama lebar. Label terpilih memakai warna aksen, dan nama panjang tidak lagi menyusut menjadi satu huruf per baris.
- **Pengaturan animasi:** opsi Ikuti sistem, Reduksi, dan Penuh kini berupa pill yang membungkus, sehingga Ikuti sistem tidak lagi terpotong menjadi dua baris di dalam segmented row.
- **Baris aksi alat:** Simpan sebagai default, Simpan workflow, dan Riwayat membungkus ke beberapa baris dengan label utuh, bukan terpotong menjadi Save wor... di layar sempit.

### Peningkatan

- **Satu gaya chip:** filter bagian di Home, filter pintar di Files, serta chip animasi dan bagian di Pengaturan memakai `PedeefChip` baru: bulat penuh, putih saat diam, indigo solid saat dipilih.
- **Layar selamat datang:** wordmark raksasa yang duplikat diganti dengan emblem dokumen tersusun dengan lencana privasi dan alat, dan kontrol bahasa serta navigasi menjadi pill penuh.
- **Warna wordmark:** nama aplikasi memakai tinta di masthead, kartu Pengaturan, layar kunci, dan gerbang penyimpanan, sehingga aksen tetap milik aksi dan hero selamat datang.
- **Kolom pencarian:** pencarian Files dan Pengaturan kini seragam dengan pencarian pill di Home dan isian permukaan putih.
- **Scroll Pengaturan:** grup pengaturan terakhir mendapat jarak bawah agar tidak tertutup dock.

### Instal / Perbarui

Unduh APK dari aset rilis dan pasang di atas v26.1.0. File dan pengaturanmu tetap tersimpan.

## v26.1.0

Generasi baru Pedeef: Signal Studio. Meja porselen dingin, teks tinta pekat, satu aksen indigo sinyal dengan penyeimbang amber, bentuk membulat yang ekspresif, dan gerak spring yang terasa.

### Fitur baru

- **Palet Signal Studio:** ground kertas hangat sudah pergi. Mode terang memakai porselen `#EEF0F6` dengan lembar putih dan teks tinta `#141826`; mode gelap memakai studio tinta pekat `#0D1017`. Skema bawaan kini Signal (indigo), ditemani Berry dan Lagoon. Pilihan skema tersimpan tetap berfungsi.
- **Dock tinta melayang:** tiga tujuan utama duduk di satu permukaan pil gelap dengan pil primary solid di belakang ikon aktif, gerakan seleksi yang springy, dan tick haptik singkat saat berpindah. Layar lebar tetap memakai rail dengan tanda merek di squircle tonal.
- **Bentuk ekspresif:** kartu membesar ke sudut squircle yang lega, tombol utama dan kolom pencarian jadi pil penuh, chip sepenuhnya bulat, dan hero pindai membawa asimetri yang disengaja (sudut depan rapat, pasangan belakang lembut). Layar yang didorong mendapat chip kembali melingkar di top bar.
- **Wordmark geometris:** wajah tulisan tangan pensiun. Nama aplikasi kini diatur rapat dalam Poppins SemiBold di semua tempat ia berdiri sendiri (masthead Home, onboarding, layar kunci, gerbang penyimpanan, Pengaturan).
- **Pemilih skema beranimasi:** memilih skema di Pengaturan mengangkat kartunya, menebalkan garisnya, dan memunculkan centang dengan satu spring.
- **Masthead Home:** tanda merek di tile squircle tonal, sapaan seukuran teks baca, pencarian pil, hero pindai, aksi cepat, lanjut membaca, file terbaru, dan grid alat berbagi satu hierarki yang lebih jelas.
- **Onboarding dan layar kunci baru:** halaman paralaks dengan titik beranimasi, dan layar kunci yang bergetar saat PIN salah.
- **Transisi hero:** ikon alat berpindah dari kartunya di Home ke header layar alat.

### Peningkatan

- **Token desain:** skema Signal, Berry, dan Lagoon dibangun ulang dengan peran surface lengkap, skala bentuk, tipografi yang ditata, dan token gerak berbasis spring. Semua pasangan teks lolos WCAG AA di terang dan gelap.
- **Kit bersama:** kartu, baris daftar dengan tile ikon squircle berwarna, tombol pil, strip halaman, chip opsi, empty state, dialog, dan top bar dibangun ulang sekali di `ui/kit` lalu dipakai di mana-mana.
- **Gerak:** tekanan kini menyusut dengan spring dan memantul kembali, chip dan indikator sedikit overshoot saat dipilih, perpindahan tab mengendap di tempat, dan setiap durasi tetap mengikuti pengaturan animasi sistem serta pilihan reduced motion di aplikasi.
- **Layar alat:** langkah wizard menjadi jejak langkah bersambung, dan aksi utama duduk di bar yang tenang.
- **Layar Files:** aksi sekunder dipindah ke satu menu overflow, jadi top bar bukan lagi deretan ikon.
- **Viewer:** bar halaman di bawah menampilkan progres baca dan membuka thumbnail saat diketuk, dan kolom pencariannya seragam dengan layar lain.
- **Atur Halaman:** ketuk halaman untuk memilihnya, lalu geser, putar, hapus, atau pulihkan dari satu action bar. Tile beranimasi saat urutannya berubah, dan empat tombol yang berdesakan per tile sudah hilang.
- **Batch:** progres langsung di kartu dengan aksi berhenti, dan laporan hasil di kartunya sendiri.
- **Bandingkan:** tiap kolom diberi label nama filenya.
- **Isi & TTD:** tombol aksi membungkus alih-alih meluber di layar sempit, tiap item yang ditaruh jadi kartu dengan kontrolnya sendiri, dan kontrol warna hanya muncul untuk teks.
- **Workflow:** tiap langkah jadi kartu yang bisa dibuka tutup dengan ringkasan kondisi dan jumlah ulangannya.
- **Strip halaman:** satu pemilih halaman bersama di Crop, Redaksi, dan Isi & TTD, dengan titik untuk halaman yang sudah punya tanda.
- **Scan:** form pemindaian jadi kartu hero plus daftar opsi berkotak, bukan tombol berserakan.
- **Preview Files:** sheet preview bisa di-scroll, halaman tampil di kartu, dan aksi buka memakai tombol bersama.
- **Layar lebar:** navigation rail membawa tanda merek dan indikator tonal yang sama dengan dock, dan grid alat memuat lebih banyak kolom di tablet alih-alih meregangkan tata letak ponsel.
- **Widget dan peluncuran:** widget layar utama dan background jendela mengikuti ground studio di kedua mode.
- **System bar:** ikon status dan navigasi mengikuti tema aplikasi yang dipakai, bukan tema OS.
- **Aksesibilitas:** palet baru lolos kontras WCAG AA di terang dan gelap, dan target sentuh tetap 48 dp.

### Instal / Perbarui

Unduh APK dari aset rilis dan pasang di atas versi sebelumnya. File dan pengaturanmu tetap aman.

## v26.0.0

Pengerasan audit: hasil redaksi dibangun ulang, dan beberapa temuan P1/P2 diperbaiki.

### Peningkatan

- **Redaksi:** halaman teredaksi diganti dalam dokumen PDF yang benar-benar baru, halaman lain diimpor, dan tidak ada katalog, Info, atau XMP lama yang dibawa. Entri resource yang tidak dipakai halaman tersisa dibuang, dan pointer balik anotasi dihapus, sehingga isi teredaksi tidak tertinggal sebagai objek yatim.
- **Kunci:** PIN wajib dimasukkan untuk mematikan kunci aplikasi, PIN baru diminta dua kali, lockout bertingkat dan tidak tertipu perubahan jam atau reboot, serta lockout dilaporkan sebagai lockout.
- **Android 7:** kunci memakai PBKDF2-HMAC-SHA1 di versi yang belum punya SHA256.
- **File dibagikan:** file yang tidak bisa dibaca menampilkan pesan, tidak gagal diam-diam, dan nama dokumen memakai display name provider.
- **Batch:** PDF owner-password dibuka seperti di pemilih alat.
- **Hapus JavaScript:** hanya aksi berskrip yang dihapus, termasuk aksi URI `javascript:` dan paket XFA, sementara tautan biasa tetap.
- **File terbaru:** entri terbaru dipertahankan saat menjelajah pohon.
- **Peluncuran:** latar jendela mengikuti tema, jadi tema gelap tidak berkedip putih.
- **CI:** action dipin ke commit SHA.

### Perbaikan Bug

- **Alat pola:** ekspresi reguler yang patologis dihentikan oleh tenggat, bukan menggantung.
- **Resource redaksi:** kamus resource bersama tidak lagi menyimpan gambar yang hanya dipakai halaman teredaksi.

## v25.0.1

Hotfix redaksi dan cetak, dari audit Desember.

> [!IMPORTANT]
> Redaksi yang dibuat dengan Redaksi Frasa, Redaksi Pola, Redaksi Email, atau Redaksi Nomor Telepon di versi sebelumnya mungkin belum menutup teksnya. Buka file aslinya dan redaksi ulang dengan versi ini.

### Perbaikan Bug

- **Kotak redaksi:** kotak kini menutup huruf di atas baseline, bukan dimulai dari baseline. Sorotan pencarian viewer, sorot frasa, garis bawah, dan coret memakai kotak yang sama.
- **Frasa lintas kata:** frasa yang terpecah ke beberapa kata atau baris dicocokkan per baris utuh, bukan per potongan kata.
- **Tanpa redaksi parsial diam-diam:** jika halaman yang cocok tidak bisa ditandai, alat berhenti dengan nomor halamannya, bukan melapor sukses.
- **Padding redaksi:** kotak diberi padding dua poin, jadi tepi miring atau antialiasing tidak bisa menyembul.
- **Cetak:** file sementara tidak lagi dihapus setelah penulisan pertama, jadi mengubah rentang halaman atau ukuran kertas lalu mencetak ulang tetap berhasil. File tetap dihapus saat pekerjaan cetak selesai, dan bila pekerjaan gagal dimulai.
- **Cache startup**: pembersihan file sementara berjalan sekali per proses di scope seumur aplikasi, jadi rotasi tidak bisa membatalkannya atau menghapus sesi render yang sedang dipakai.

## v25.0.0

Mikro-gerak: antarmuka merespons dengan gerakan kecil yang punya tujuan.

### Peningkatan

- **Cascade alat:** kartu alat pertama memudar dan naik masuk, 20 ms antar item, sekali per layar.
- **Pop hasil:** centang pada hasil selesai memantul masuk, dan berulang untuk tiap proses baru.
- **Haptic:** getaran singkat mengonfirmasi simpan sukses dan batch selesai.

### Perbaikan Bug

- **Gerak dikurangi:** pop hasil dan cascade dilewati saat animasi dimatikan.
- **Batch dibatalkan:** menghentikan batch tidak lagi bergetar seperti batch selesai.

## v24.0.0

Satu bahasa gerak untuk setiap perubahan layar.

### Peningkatan

- **Transisi rute:** membuka alat, viewer, banding, atau pemindai kini memakai transisi bergaya shared-axis Material: layar baru memudar masuk dengan geseran pendek dan melambat, layar lama keluar makin cepat, dan tombol Back membalik arahnya.
- **Sadar RTL:** geseran mengikuti arah tata letak, jadi locale kanan-ke-kiri masuk dan keluar di sisi yang benar.
- **Gerak dikurangi:** durasi berasal dari MotionSpec, jadi skala animasi sistem dan pengaturan Reduced di aplikasi tetap mematikannya.

### Perbaikan Bug

- **Navigation bar:** tetap terlihat saat shell memudar selama transisi, bukan membuat konten berpindah mendadak.
- **Transisi pop:** layar yang kembali tidak lagi tertutup oleh fade masuk yang lebih cepat.

## v23.0.0

Menyesuaikan shell untuk layar besar dan memperketat kontras.

### Peningkatan

- **Navigation rail:** mulai 600 dp (tablet, foldable, split screen) bottom bar menjadi navigation rail Material dengan destinasi yang sama. Bar juga disembunyikan saat onboarding.
- **Kontras hero:** teks banner pemindai memakai on-primary penuh, bukan alpha rendah.
- **Aksen kustom:** teks di atas warna aksen kustom kini dipilih dari luminansinya, jadi aksen terang mendapat teks gelap.

### Perbaikan Bug

- **State shell:** keputusan tata letak tidak lagi membuang isi layar saat jendela melewati breakpoint, jadi dialog, filter, dan batch yang berjalan bertahan saat ukuran berubah.
- **Lebar breakpoint:** keputusan memakai lebar jendela sebelum inset sistem, jadi cutout layar tidak bisa memaksa tata letak ponsel di tablet.

## v22.0.0

Penyempurnaan desain: permukaan lebih jelas, target sentuh sesuai standar, dan warna role yang jujur.

### Peningkatan

- **Target sentuh:** pin di kartu alat ringkas tetap 48 dp penuh, ditempatkan sebagai lapisan di atas header agar ikon tetap bulat.
- **Permukaan swipe:** geseran di Files menampilkan bintang atau hapus di atas warna container yang sesuai, terbaca di semua tema.
- **Navigasi:** destinasi Home berlabel Home atau Beranda, bukan nama merek.
- **Warna role:** banner pemindai memakai role primary langsung, jadi dynamic color dan tema gelap tetap benar.
- **Petunjuk langkah:** label pilih sesuai jenis input alat yang sebenarnya.

### Perbaikan Bug

- **Kartu ringkas:** pin tidak lagi menghimpit ikon alat saat tiga kolom di layar sempit.

## v21.0.0

Edit dokumen dari viewer.

### Fitur baru

- **Isi form.** Viewer mencantumkan field form PDF, kamu mengedit nilainya, dan dokumen dimuat ulang di halaman yang sama dengan perubahan diterapkan.
- **Tambah catatan.** Letakkan catatan tempel singkat di halaman saat ini tanpa keluar dari viewer.

### Peningkatan

- **Status jujur:** hasil edit di viewer disimpan di tab yang terbuka dan ditandai belum tersimpan, jadi Simpan ke file tinggal satu ketukan. Pesannya Diedit, bukan Tersimpan.
- **Field terbatas:** paling banyak 200 field terminal dengan panjang nama dan nilai dibatasi dalam daftar lazy; karakter kontrol dibuang dan field read-only atau kata sandi dilewati.
- **Hanya yang berubah:** saat form diterapkan hanya field yang kamu edit yang dikirim, dan tampilan field dibuat ulang.

## v20.0.0

Lebih banyak umpan balik, gerak, dan kelancaran.

### Fitur baru

- **Tarik untuk menyegarkan.** Tarik ke bawah di Files untuk membaca ulang folder, bahkan saat folder kosong.

### Peningkatan

- **Umpan balik tekan.** Kartu alat sedikit mengecil saat ditekan.
- **Ikon seksi.** Chip filter di Home menampilkan ikon seksinya.
- **Skeleton pemuatan.** Halaman yang sedang dirender menampilkan denyut lembut, bukan spinner.
- **Daftar beranimasi.** Baris menetap ke posisinya di viewer dan Files.

### Perbaikan Bug

- **Indikator segarkan:** selalu berhenti saat pemuatan selesai.
- **Baterai:** denyut pemuatan berhenti begitu halaman selesai dirender.
- **Aksesibilitas:** placeholder pemuatan diumumkan ke TalkBack.

## v19.0.0

Lanjutkan dari tempat terakhir: folder terbaru, sapaan, dan tata letak daftar.

### Fitur baru

- **Folder terbaru.** Folder yang kamu buka di Files muncul sebagai chip di Home; satu ketukan kembali ke sana. Daftarnya bisa dihapus sekali ketuk.
- **Tata letak daftar alat.** Pilih grid atau daftar di Pengaturan; daftar menampilkan satu baris lebar per alat.

### Peningkatan

- **Sapaan.** Home menyapa sesuai waktu.
- **Keamanan folder.** Folder yang sudah tidak ada dibuang dengan pesan, bukan diam-diam membuka root.

### Perbaikan Bug

- **Chip Home:** disembunyikan saat mencari, dan tombol kolom disembunyikan di mode daftar.
- **Lompat folder:** bertahan saat rotasi, dan folder terbaru ditulis di bawah lock.
- **Pembatasan:** pengecekan folder sadar pemisah, jadi folder sebelah dengan nama mirip ditolak.

## v18.0.0

Menyempurnakan pengalaman pertama dan identitas visual.

### Fitur baru

- **Onboarding tiga langkah.** Sambutan dan bahasa, apa yang bisa dilakukan aplikasi, lalu privasi. Tombol Coba PDF contoh membuat contoh di perangkat dan membukanya di viewer.

### Peningkatan

- **Empty state.** Files dan hasil pencarian menampilkan ilustrasi bergambar dengan judul jelas, bukan satu baris kosong.
- **Pratinjau tema.** Pengaturan menampilkan pratinjau kecil aplikasi untuk tiap skema, bukan titik warna.
- **Kerapatan grid.** Tombol di Home beralih antara dua dan tiga kolom dan mengingat pilihannya.

### Perbaikan Bug

- **Tata letak onboarding:** setiap langkah bisa digulir, dan tombol back sistem mundur satu langkah, bukan keluar.
- **Teks Home:** status tanpa hasil tidak lagi menampilkan teks empty state milik Files.
- **Layar sempit:** kartu tema berbagi lebar baris, dan kartu alat ringkas tetap bulat ikonnya.

## v17.0.0

Membuat daftar Files terasa native dengan aksi geser.

### Fitur baru

- **Aksi geser.** Geser file ke kanan untuk membintanginya, atau ke kiri untuk menghapus. Hapus tetap meminta konfirmasi dan tetap menawarkan Urungkan.

### Peningkatan

- **Aturan jelas:** geser nonaktif untuk folder dan saat memilih beberapa file, dan getaran singkat mengonfirmasi setiap aksi.
- **Penulisan aman:** path berbintang ditulis di bawah satu lock, jadi dua aksi cepat tidak menghilangkan bintang.

## v16.0.0

Menambah tampilan banding berdampingan dan sentuhan native kecil.

### Fitur baru

- **Bandingkan berdampingan.** Pilih tepat dua file di Files dan buka berdampingan: halaman N dari kedua dokumen dalam satu baris gulir, jadi kedua kolom selalu sinkron.

### Peningkatan

- **Haptic.** Getaran singkat mengonfirmasi hapus dan selesainya proses alat.
- **Memori:** tampilan banding memakai satu sesi render per dokumen dengan anggaran bitmap setengah masing-masing, pasangan dibatasi 64 MB dan dibersihkan saat keluar.

## v15.0.0

Akses penyimpanan kini wajib: Pedeef memintanya tepat setelah layar sambutan.

### Peningkatan

- **Gerbang penyimpanan yang memblokir.** Layar jelas menjelaskan alasan akses, menawarkan izin sistem, coba lagi, dan jalan pintas ke pengaturan aplikasi.
- **Tanpa cadangan.** Tab Files tidak lagi menawarkan "pakai penyimpanan aplikasi"; dokumen selalu ke Download/Pedeef.
- **Gerbang stabil.** Ditampilkan di atas aplikasi, sehingga state navigasi bertahan saat akses dicabut lalu diberikan lagi.

### Kompatibilitas

- **Android 10:** memakai penyimpanan aplikasi karena tidak ada akses penyimpanan langsung dengan target SDK modern.

### Perbaikan Bug

- **Intent pengaturan:** dijaga dan jatuh ke layar semua file global lalu pengaturan aplikasi.
- **Penolakan permanen:** gerbang selalu bisa membuka pengaturan aplikasi, jadi izin masih bisa diberikan setelah "jangan tanya lagi".

## v14.0.0

Rilis penyempurnaan dari audit mendalam keempat. Tanpa alat baru; katalog tetap 217.

### Peningkatan

- **Stabilitas:** Atur Halaman tidak lagi crash saat dibuka, dan render halaman yang gagal menampilkan pesan, bukan spinner.
- **Hasil alat:** dibuka di viewer sebagai belum tersimpan, jadi Simpan ke file ditawarkan dan tidak ada posisi baca yang ditulis untuk dokumen tanpa file.
- **Memori:** Gambar ke PDF mendekode, menyisipkan, dan membebaskan satu gambar sekaligus.
- **Privasi:** preset tidak pernah menyimpan kata sandi, dan preset, default, serta cadangan lama dibersihkan saat dibaca.
- **Tab:** halaman disimpan ke tab pemiliknya, anggaran memori mengikuti heap perangkat, tab dibersihkan saat shortcut keluar dari viewer, dan permintaan salin atau bicara tidak saling tertukar.
- **Files:** tahan lama memulai pilihan banyak, dan bintang atau entri indeks hanya dihapus saat penghapusan benar-benar terjadi.
- **Cetak:** dokumen dialirkan ke layanan cetak, bukan disalin ke memori.
- **Android 10:** penyimpanan jatuh ke file privat aplikasi karena scoped storage tidak memberi akses langsung.
- **Cadangan:** pemulihan menerima file dari versi lebih baru, dan ekspor melaporkan kegagalan alih-alih mengaku sukses.

### Perbaikan bug

- **Engine:** pemisah orientasi, kebocoran merge selang-seling, rasio halaman ke gambar, dan BBox halaman tertanam diperbaiki.
- **Batch:** lewati yang sudah diproses memakai path lengkap, bukan hanya nama file.
- **Tempat sampah:** penghapusan yang gagal tidak lagi melapor sukses, menghapus metadata file yang masih ada, atau membuang satu-satunya salinan yang bisa dipulihkan.
- **Isi dan Tanda Tangan:** pad tanda tangan menyimpan di luar main thread, tidak bisa menaruh gambar lama, dan tidak pernah menghapus tanda tangan tersimpan.
- **Viewer:** salin dan bicara melacak halamannya sendiri, dan pergantian tab menandai tab yang benar sebagai tersimpan.

## v13.0.0

Rilis alur: tab dokumen, pengaturan yang bisa dicari, widget layar utama, dan jalan pintas ke edit halaman.

### Fitur baru

- **Tab dokumen.** Simpan hingga empat dokumen terbuka di viewer, berpindah lewat strip chip, tutup tab, atau buka PDF lain dari menu. Tiap tab mengingat halaman terakhirnya.
- **Pengaturan yang bisa dicari.** Ketik yang kamu cari dan layar langsung menuju seksi yang cocok.
- **Widget layar utama.** Menampilkan tiga PDF terbaru dan membuka masing-masing di viewer, memakai bahasa yang kamu pilih di aplikasi.
- **Edit halaman dari viewer.** Menu viewer menyerahkan dokumen yang terbuka ke alat Atur Halaman.

### Peningkatan

- **Memori tab:** tab berbagi anggaran 256 MB dan yang tertua dikeluarkan, sehingga beberapa PDF besar tidak menghabiskan memori.
- **Privasi:** isi tab dibuang saat viewer ditutup atau aplikasi dikunci, dan widget menyembunyikan nama file selama kunci aplikasi aktif.

## v12.0.0

Rilis mayor: 30 alat PDF tambahan, lembar info dokumen, tema latar baca, dan run bar yang menetap.

### Fitur baru

- **30 alat baru.** Teks di halaman, cap gambar di satu halaman, penulis dan geser anotasi, cek aksesibilitas, halaman ke gambar, putar ke portrait, hapus header dan footer, laporan halaman berwarna, ZIP thumbnail, gabung dengan bookmark, ekstrak bagian bookmark, laporan kedalaman, ratakan dan cari, metadata JSON masuk dan keluar, judul dari nama file, bandingkan metadata, tanggal dokumen, grid gambar dan halaman berdampingan, gambar ke halaman, ZIP gambar ke bab, persiapan cetak, tanda registrasi, trim box, imposisi kartu, dan watermark gambar. Katalog kini 217 alat.
- **Info dokumen.** Lembar di viewer berisi jumlah halaman, ukuran, judul, penulis, produsen, dan enkripsi.
- **Latar baca.** Putih, kertas, atau gelap di belakang halaman, dipilih di Pengaturan.

### Peningkatan

- **Run bar menetap.** Aksi utama selalu terjangkau saat opsi digulir.
- **Petunjuk langkah.** Alat kompleks menunjukkan posisimu: pilih, sesuaikan, hasil.

### Perbaikan bug

- **Penulisan bookmark:** judul yang ditambahkan dibersihkan, sehingga tidak bisa menyisipkan bookmark tambahan.
- **ZIP bab:** gambar dimasukkan satu per satu, sehingga ZIP berisi banyak gambar tidak menghabiskan memori.
- **Impor metadata:** nilai dibatasi dan tanggal harus tanggal kalender yang nyata.

## v11.0.0

Rilis perbaikan bug dari perburuan dua arah di engine dan UI. Tidak ada alat baru.

### Peningkatan

- **Redaksi dan markup:** redaksi frasa gagal alih-alih menyimpan PDF yang tidak berubah, redaksi pola memetakan halaman berotasi dengan benar, dan garis bawah atau coret tidak pernah digambar tanpa kotak.
- **Bookmark:** alat "tambah bookmark" menambahkan ke outline yang ada, dan outline bertingkat dibaca penuh.
- **Engine:** header digambar di atas, file terenkripsi kecil terdeteksi, AutoTrim dan alat gambar panjang membatasi sisi panjang sebelum alokasi, lampiran dibaca dengan anggaran dan melaporkan yang dilewati, penyimpanan atomik dan terserialisasi, serta cap gambar, watermark, dan nomor Bates mengikuti rotasi.
- **Data:** setiap store JSON lokal menulis atomik, peta tag dan bookmark dibatasi, dan sematan selamat dari rename yang gagal.
- **UI:** seret redaksi menyimpan kotak sebelumnya, dokumen baru mereset viewer, intent peluncuran dipakai sekali, filter tag punya chip penghapus, lock screen punya status sibuk, dan dialog file memuat data di luar main thread.

### Perbaikan bug

- **Hapus JavaScript:** skrip tingkat halaman, field, dan bookmark ikut dihapus.
- **Hapus tanda tangan:** field form dan /Perms dibersihkan, jadi tanda tangan tidak bertahan.
- **Rotasi:** pemetaan 180 derajat diperbaiki, sehingga header, cap, nomor, dan sorotan jatuh di posisi yang benar.
- **Jendela aman:** thumbnail recents dan screenshot diblokir saat kunci aplikasi aktif.
- **Pencarian:** query Files di-debounce, dan gabung dengan nama file tak dikenal melaporkannya alih-alih membuang file.

## v10.1.0

Putaran audit ketiga: perbaikan kebenaran, render lebih mulus, dan lebih sedikit proses tersendat di main thread, tanpa alat baru.

### Peningkatan

- **Indeks pencarian:** banyak dokumen diindeks dengan satu baca dan satu tulis, entri file yang dihapus dibersihkan, dan hasil tidak pernah menampilkan teks file terhapus.
- **Viewer:** tautan halaman internal tampil bersama tautan web, render halaman yang gagal menampilkan pesan, dan posisi baca lewat satu penulis.
- **Files:** baris folder menampilkan jumlah file sebenarnya, Pilih semua mengikuti daftar yang terlihat, dan ganti nama massal mempertahankan ekstensi, urutan tampil, serta melaporkan kegagalan.
- **Android 10:** penyimpanan jatuh ke file privat aplikasi karena scoped storage tidak memberi akses langsung.
- **Main thread:** penulisan pengaturan, pemuatan tag, preset, riwayat dan batch, serta data dialog dipindah dari main thread.

### Perbaikan bug

- **Halaman berotasi:** kotak redaksi pola dan garis bawah/coret dipetakan dengan benar.
- **Geometri halaman:** BBox halaman tertanam sesuai konten yang ditranslasi, crop box tumbuh per sumbu, dan pemisah orientasi menghormati rotasi.
- **Urutan halaman:** halaman pengganti dipakai sesuai urutan pilihan.
- **Ekspor:** ekspor JPEG dibatasi dan memberi tahu jika ada halaman terlewat, CSV anotasi aman dari formula.
- **Pengaturan:** penulisan diserialisasi sehingga dua simpan bersamaan tidak merusak file.
- **Bicara:** mesin suara yang gagal tidak membuat tombol bicara macet.

## v10.0.0

Rilis mayor: 31 alat PDF tambahan, pencarian di dalam dokumen, daftar bacaan, dan manajer tanda tangan.

### Fitur baru

- **31 alat baru.** Laporan field form, isi form dari JSON, ratakan dan hapus form, ekspor, impor, ratakan, dan hapus anotasi per jenis, info dan ratakan tanda tangan, bahasa dokumen, preferensi viewer, tampilan awal, versi PDF, hapus thumbnail, optimalkan untuk dibagikan, media dan crop box, bleed marks, margin cermin, laporan rasio halaman, bookmark dari pencarian, ekspor dan impor bookmark JSON, CSV, JSON, dan Markdown ke PDF, frekuensi kata, checksum halaman, dan laporan font tertanam. Katalog kini 187 alat.
- **Cari di dalam dokumen.** Indeks teks lokal memungkinkan Files menemukan frasa di seluruh PDF dan langsung ke halaman yang tepat.
- **Daftar bacaan.** Antre dokumen dari Files dan lanjutkan dari Home.
- **Manajer tanda tangan.** Simpan beberapa tanda tangan bernama dan pilih salah satunya di Isi dan Tanda Tangan.
- **Hasil terbaru.** Home menampilkan hasil alat terakhir dan bisa membukanya lagi.
- **Personalisasi Home.** Pilih dua atau tiga kolom grid dan sembunyikan seksi yang tidak dipakai.
- **Tip singkat.** Petunjuk sekali pakai yang bisa ditutup.

### Peningkatan

- **Viewer:** bisa dibuka di halaman tertentu dan menyimpan posisi saat keluar.
- **Render:** teks halaman dan pencarian memakai sesi render yang terbuka, dan halaman tetangga dirender lebih dulu.
- **Memori:** cache render mengikuti kelas memori perangkat.
- **Penyimpanan:** setiap store JSON lokal ditulis secara atomik.

### Perbaikan bug

- **Ratakan:** anotasi yang tidak bisa digambar tetap dipertahankan, tidak dihapus diam-diam.
- **Bleed marks:** tanda tumbuh keluar dari trim dan kotak halaman tetap konsisten.
- **Impor bookmark:** baris rusak dilewati, bukan menggagalkan seluruh impor.
- **Daftar bacaan:** entri terbaru dipertahankan saat daftar penuh.
- **Tabel CSV:** dirender dengan font monospace agar kolom sejajar.
- **Form:** nilai checkbox seperti Yes dihormati, dan hanya field yang benar-benar diisi yang dihitung diterapkan.

## v9.0.0

Rilis audit mendalam kedua: fitur yang ada diperdalam dan semua penyimpanan lokal kini aman dari crash.

### Fitur baru

- **Lanjut baca.** Home menampilkan dokumen terakhir dan membukanya lagi di halaman tempat kamu berhenti.
- **Daftar hasil pencarian.** Lihat semua hasil pencarian dan lompat ke salah satunya.
- **Pratinjau file.** Pratinjau halaman pertama PDF dari Files sebelum membukanya.
- **Validasi inline.** Angka salah dan pola tidak valid ditandai di bawah opsi, dan tombol Jalankan tetap nonaktif sampai diperbaiki.
- **Urungkan hapus.** Aksi Snackbar memulihkan file yang dihapus dari tempat sampah ke folder asalnya.
- **Info alat.** Lembar info kini menampilkan jenis input yang diterima dan jumlah file minimum.

### Peningkatan

- **Penyimpanan aman crash.** Semua store JSON lokal (pengaturan, tag, bookmark, workflow, resep, riwayat) ditulis lewat file sementara unik lalu rename.
- **Memori terbatas.** Alat gambar panjang mengecek tinggi sebelum alokasi dan mendekode tersampel; pemindai membatasi memori galeri sesuai kelas perangkat dan membebaskan bitmap setelah dipakai; ZIP ke PDF membatasi memori hasil dekode.
- **Viewer.** Halaman dua kolom berbagi lebar dengan benar, statistik sesi menghitung kedua halaman, dan posisi baca disimpan saat keluar.
- **Batch.** Lanjutkan bekerja setelah Stop, dan titik lanjut tidak lagi dihapus oleh proses yang dibatalkan.
- **Tag dan bookmark.** Peta dibatasi, entri terbaru dipertahankan, dan warna tag langsung tampil.

### Perbaikan bug

- **Penulisan atomik:** rename gagal tidak lagi bisa menghapus store, dan penulisan yang tumpang tindih diserialisasi.
- **Pratinjau dan urungkan:** pembacaan pratinjau yang terlambat tidak bisa menukar file, dan urungkan bekerja dari layar mana pun.
- **Engine:** pemisah orientasi tidak menghasilkan bagian kosong, sisip halaman dibatasi, JSON meng-escape karakter kontrol, filter file mempertahankan ekstensi asli, halaman tambahan bertahan setelah OCR, dan mesin TTS yang gagal tidak lagi membuat tombol bicara macet.

## v8.0.0

Rilis audit dan optimalisasi mendalam: fitur yang ada jadi lebih mulus, lebih benar, dan lebih terintegrasi, tanpa alat baru.

### Peningkatan

- **Toolbox viewer.** Pilih teks halaman, buka tautan web dari lembar, geser antarhalaman saat pas layar, putar satu halaman, dan lihat potongan hasil pencarian.
- **Render.** Cache bitmap mengikuti kelas memori perangkat, prefetch hanya saat daftar diam, dan halaman muncul dengan fade.
- **Home.** Alat sematan bisa diurutkan, seksi menampilkan jumlah alat, aksi cepat mengikuti pemakaian nyata, dan file terbaru di-cache sampai file berubah.
- **Files dan pemindai.** Baris folder menampilkan jumlah file sebenarnya, titik tag memakai warnanya, dan hasil pindai dikelompokkan per sesi.
- **Responsivitas.** Sisa pembacaan JSON kecil dipindah dari main thread, dan tombol bicara tidak macet lagi saat mesin suara gagal.
- **Supply chain.** CI memverifikasi checksum unduhan gitleaks dan distribusi Gradle wrapper di-pin checksum.
- **Penamaan jujur.** Hasil kompresi ditandai best effort bila ukuran yang diminta tidak tercapai.

### Perbaikan bug

- **Geser halaman:** posisi gulir dibaca langsung, jadi geser terus maju dan tidak kembali ke halaman 2.
- **File terbaru:** cache menghormati batas pemanggil dan tidak ditimpa hasil jelajah lama.
- **Sematan:** penulisan diserialisasi dan atomik, jadi dua edit cepat tidak menghilangkan urutan terbaru.
- **Lembar viewer:** lembar tautan dan teks direset antar dokumen.
- **Tautan:** hanya tautan http dan https yang dibuka; skema lain disalin.
- **Ekspor teks:** karakter yang tidak didukung dibuang, bukan membuat alat crash.

## v7.1.0

Rilis audit dan penyempurnaan: render lebih mulus, metadata file yang benar, dan lebih sedikit proses yang tersendat di main thread.

### Peningkatan

- **Render viewer:** teks halaman dan pencarian memakai sesi render yang sudah terbuka, bukan menulis ulang PDF, dan halaman tetangga dirender lebih dulu ke cache.
- **Kontrol viewer:** rotasi per halaman di mode tunggal dan dua halaman, timpaan jadwal malam yang tidak bertabrakan dengan pengaturan tersimpan, dan posisi baca tersimpan per halaman di mode dua halaman.
- **Files:** baris folder menampilkan jumlah file dan ukuran sebenarnya dari satu kali jelajah; titik tag memakai warna tag tersimpan; aksi salin, cetak, penyimpanan, aktivitas dan profil urutan tersedia.
- **UI reaktif:** file terbaru dan aksi cepat di Home menyegarkan diri saat file atau pemakaian berubah, dan aksi cepat tersemat diurutkan sesuai pemakaian nyata.
- **Layar alat:** pratinjau langsung dibatasi dan disembunyikan untuk alat yang menandai dirinya tanpa pratinjau; hasil kosong menjadi error, bukan sukses palsu.
- **Kunci aplikasi:** status buka bertahan saat rotasi lewat ViewModel, proses baru tetap terkunci, dan flag kunci hasil pemulihan cadangan tanpa PIN tidak lagi mengunci aplikasi selamanya.
- **Keamanan input:** file masuk dibatasi 200 MB, respons pembaruan 64 KB, impor cadangan melaporkan pemotongan, dan ekspor ZIP dibatasi ukurannya.

### Perbaikan bug

- **Metadata folder:** daftar Files tidak lagi menampilkan ukuran byte folder sebagai jumlah file.
- **Salin dan ganti nama:** folder tidak bisa disalin ke dalam dirinya sendiri, dan isi tempat sampah tidak pernah tertimpa.
- **Engine:** ekspor teks membuang karakter yang tidak didukung alih-alih crash, halaman pengganti dipakai berurutan, dan pemisah orientasi menghormati rotasi halaman.
- **Pemindai dan ekspor:** status sibuk selalu kembali setelah error.

## v7.0.0

Rilis lanjutan yang melengkapi fitur workspace dan viewer yang tersisa.

### Fitur baru

- **Pemindai.** Tambah halaman pindai atau impor ke PDF tertentu dan susun ulang gambar sebelum dibuat PDF.
- **Share sheet.** Share gambar tunggal dan banyak sekaligus dialihkan ke alat Gambar ke PDF; gambar masuk menambah, bukan mengganti pilihan.
- **Viewer.** Putar halaman sementara 90 derajat, lembar bookmark dengan susun ulang dan simpan, serta bookmark yang tersimpan ditulis sebagai PDF baru.
- **Warna tag.** Tag bisa diberi warna di Files dan ditampilkan dalam dialog.

### Peningkatan

- **Kebenaran tambah:** OCR berjalan pada dokumen gabungan sehingga halaman tambahan tidak hilang saat jadi searchable.
- **Keamanan input:** pilihan pemindai dan aliran masuk dibatasi 200 MB; penanganan share mendukung ACTION_SEND_MULTIPLE.

### Perbaikan bug

- **Status sibuk:** pemindai selalu kembali normal setelah error.
- **Bookmark:** judul dengan koma atau titik koma tidak merusak outline, dan simpan hanya melapor sukses saat file benar-benar ditulis.

## v6.0.0

Rilis penyempurnaan mayor: workflow, batch, dan alat file yang sudah ada dilengkapi dan dikerasikan.

### Fitur baru

- **Workflow penuh.** Langkah kini punya kondisi dan jumlah pengulangan, mendukung variabel pada opsi, serta bisa disimpan dan dimuat langsung dari editor.
- **Batch v3.** Lanjutkan dari file terakhir, lewati input yang sudah diproses, batalkan batch terakhir ke tempat sampah, dan dapatkan progres per file serta baris CSV lebih lengkap.
- **Files.** Pulihkan semua file dari tempat sampah sekaligus dan lihat rincian penyimpanan seluruh pohon file.

### Peningkatan

- **File masuk.** URI VIEW dan SEND diperiksa skemanya dan dibatasi 200 MB.
- **Pemeriksaan pembaruan:** respons GitHub dibatasi 64 KB.
- **Cetak:** file sementara memakai nama UUID untuk menghindari tabrakan.

### Perbaikan bug

- **Kondisi workflow:** kondisi ukuran kini sesuai label dan satuan ambangnya.
- **Batch:** proses biasa tidak lagi mewarisi status lanjutkan; lewati yang sudah diproses kini cocok dengan nama output nyata.
- **State:** progres batch dikirim ke main thread, bukan ditulis dari IO.
- **CSV:** semua field di-escape dan aliran masuk tidak lagi memotong PDF besar tanpa pemberitahuan.

## v5.0.0

Rilis mayor: 27 alat PDF tambahan, resep batch tersimpan, jadwal malam viewer, dan lebih banyak kontrol file native.

### Fitur baru

- **27 alat baru.** Urutan label halaman, laporan versi dan rotasi, alat anotasi dan tautan, ekspor XML, JSON, dan CSV, rencana baca, statistik teks, laporan gambar, PDF lembar kontak, naskah bicara, dan alat gabung berbasis CSV. Katalog kini 156 alat.
- **Resep dan Batch v2.** Simpan resep batch dengan pola nama variabel, hentikan proses, lanjutkan dari folder terakhir, dan dapatkan baris CSV per file.
- **Jadwal malam.** Viewer otomatis membalik warna halaman pada rentang waktu tertentu, dengan timpa manual.
- **Layar alat.** Pratinjau hasil pertama, dialog informasi alat, dan atur ulang ke default.
- **Files.** Salin ke folder, cetak pilihan, profil pengurutan, dan lembar aktivitas lokal.

### Peningkatan

- **Pengaturan.** Kontrol waktu kunci otomatis dan jadwal malam.
- **Statistik sesi.** Viewer menghitung halaman unik yang dibaca dalam sesi berjalan.
- **String.** Katalog berbasis peta mendapat 23 pasangan EN/ID baru.

### Perbaikan bug

- **String rusak:** dua belas karakter elipsis dikembalikan setelah mojibake.
- **Laporan CSV:** hasil batch kini ditulis ke `report.csv`, bukan hanya header kosong.
- **Jadwal malam:** jam diperbarui saat viewer terbuka dan toggle manual mengalahkan jadwal.
- **Output alat:** ekspor XML, JSON, dan CSV memakai ekstensi aslinya; rencana baca dan alat tautan menangani kasus tepi.

## v4.0.0

Rilis mayor: 30 alat PDF tambahan, kunci PIN, workspace bertag, dan lebih banyak kontrol native, semuanya di perangkat.

### Fitur baru

- **30 alat baru.** Redaksi frasa dan pola, ganti teks, laporan tautan dan lampiran, ekstrak email dan nomor, waktu baca, lembar kontak, ZIP ke PDF, filter halaman, dan cek lapisan teks. Katalog kini 129 alat.
- **Kunci PIN.** PIN lokal opsional dengan PBKDF2 bergaram, kunci otomatis yang bisa diatur, dan layar kunci.
- **Tag dan pencarian tersimpan.** Beri tag file, simpan pencarian beserta filternya, dan filter berdasarkan tag.
- **Rincian penyimpanan dan atasi duplikat.** Lihat pemakaian ruang per jenis file dan atasi duplikat hash dari dialog.
- **Aksen kustom dan mode baca.** Terapkan warna aksen heksadesimal dan pilih baca berkesinambungan atau satu halaman.

### Peningkatan

- **String:** katalog kini berbasis peta, sehingga penambahan string tidak lagi menabrak batas argumen metode JVM.
- **Log aktivitas:** aksi file terakhir tercatat lokal dan bisa dihapus.
- **Pembersihan otomatis:** file cache yang lebih tua dari batas hari dihapus saat startup.

### Perbaikan bug

- **Garis bawah dan coretan:** menggambar dengan nilai RGB float, bukan warna packed.
- **ZIP ke PDF:** pencocokan ekstensi gambar kini bekerja pada nama entri.
- **Redaksi:** kotak pola dibatasi pada glif yang cocok, dan pembersihan anotasi menjaga tautan serta widget form.
- **PIN:** PBKDF2 menggantikan hash biasa, dan kunci tidak bisa dilewati setelah proses mati.

## v3.0.0

Rilis mayor: 24 alat PDF tambahan, workflow tersimpan, workspace lebih cerdas, dan kontrol pembaca ekstra. Semua tetap berjalan di perangkat.

### Fitur baru

- **24 alat baru.** Ekspor teks, HTML, Markdown, dan ZIP, tambah gambar, gabung rentang halaman, urutkan, putar rentang, tukar halaman, pisah orientasi, alat bookmark, tautan, catatan tempel, cap tanggal, sampul, alat tanda tangan, proteksi cepat, verifikasi checksum, dan laporan file duplikat.
- **Workflow.** Simpan rangkaian alat, pakai ulang, dan simpan default per alat.
- **Riwayat operasi.** 20 proses terakhir tersimpan lokal dan bisa diulang dengan opsi sama.
- **Workspace cerdas.** Filter Terbaru, Berbintang, Besar, PDF, dan Gambar, tempat sampah dengan pemulihan, ganti nama massal, serta ekspor ZIP untuk pilihan.
- **Ekstra pembaca.** Bookmark baca, tampilan teks, serta ekspor dan impor cadangan pengaturan, preset, dan workflow.

### Peningkatan

- **Katalog alat:** 99 alat, satu ikon per alat, tes katalog dan string diperbarui; suite kini 63 tes.
- **Pengaturan:** kontrol animasi, ukuran teks, dan gerakan halaman.
- **Migrasi data:** JSON pengaturan lama tetap terbaca dengan field baru.

### Perbaikan bug

- **Alat halaman:** sampul dan pemisah orientasi menjaga isi halaman, bukan membuat halaman kosong.
- **Tanda tangan:** kolom tanda tangan terdeteksi lewat jenis field, bukan hanya subtipe anotasi.
- **Tempat sampah:** berfungsi lintas penyimpanan publik dan privat serta mendukung folder.

## v2.2.0

Rilis performa: fitur yang sudah ada kini memakai satu renderer PDF bersama, menyimpan halaman yang sudah dirender, dan menghindari kerja disk berulang.

### Peningkatan

- **Viewer:** satu file sementara dan satu `PdfRenderer` per dokumen, bukan per halaman, dengan cache bitmap terbatas dan render yang terserialisasi.
- **Ukuran render:** halaman dirender sesuai ukuran layar dan zoom, bukan lebar tetap 1200 px; thumbnail dirender 120 px dengan format warna lebih ringan.
- **Editor alat:** Organize, Redact, Fill, dan Crop memakai satu sesi render, sehingga menjelajah halaman tidak menulis ulang seluruh PDF.
- **Files:** jumlah file folder dihitung sekali, bukan dua kali, dan penghapusan membersihkan path berbintang tanpa memindai seluruh pohon.
- **Posisi baca:** JSON diurai sekali dan dibaca di luar main thread.
- **Tes:** matematika ukuran render diuji di JVM; suite kini 60 tes.

### Perbaikan bug

- **PDF besar:** membuka dokumen tidak lagi menyalin seluruh file di main thread.
- **Pembersihan renderer:** sesi ditutup setelah render berjalan selesai, dan pembatalan saat membuka tidak meninggalkan file sementara.
- **Hapus folder:** file berbintang di dalam folder yang dihapus ikut dibersihkan.

## v2.1.0

Rilis desain dan kenyamanan: token gerak bersama, ikon alat yang lebih jelas, kontrol viewer yang lebih tenang, dan umpan balik yang lebih cepat di semua layar.

### Peningkatan

- **Sistem desain:** satu skala jarak dan radius, satu kosakata gerak yang mengikuti pengaturan animasi sistem, serta tulisan tangan untuk nama aplikasi.
- **Ikon alat:** ke-75 alat punya ikon tersendiri, dijaga oleh unit test.
- **Home:** tombol hapus pencarian, label offline, aksi cepat berikon, skeleton file terbaru, dan pemisah tanggal yang sudah benar di kartu terbaru.
- **Viewer:** aksi sekunder pindah ke menu, kontrol yang hilang saat membaca dan muncul kembali saat disentuh, indikator halaman beranimasi, label dua halaman, dan bottom sheet bookmark.
- **Layar lain:** breadcrumb seksi di alat, breadcrumb jalur di Files, bottom sheet untuk privasi dan lisensi, umpan balik progres di Batch dan Scanner, serta konfirmasi Snackbar menggantikan teks inline.
- **Navigasi:** posisi tab tersimpan, back prediktif di Android 13, dan transisi layar berarah.

### Perbaikan bug

- **Viewer dua halaman:** tombol halaman berhenti di pasangan terakhir dan tidak menggulir melewati dokumen.
- **Batch:** tombol jalankan dinonaktifkan saat batch berjalan sehingga dua proses tidak bisa tumpang tindih.
- **File terbaru:** status pemuatan hilang meski pemindaian file gagal.

## v2.0.0

Rilis mayor: 24 alat PDF baru, preset dan pemrosesan batch, workspace yang lebih kaya, serta viewer dua halaman.

### Fitur baru

- **24 alat baru.** Cap gambar, sorot frasa, ganti halaman, timpa PDF, booklet, petak poster, sisip halaman kosong, duplikat halaman, bingkai halaman, nomor Bates, cap teks, hitam putih, laporan halaman kosong, ekstrak komentar, hapus lampiran, hapus JavaScript, proteksi terperinci, buka dengan kata sandi pemilik, PDF ke gambar panjang, gambar ke gambar panjang, teks bermarker halaman, manifest checksum, cek integritas, dan bersihkan semua.
- **Preset.** Simpan konfigurasi alat dengan nama dan muat ulang dari layar alat yang sama.
- **Batch runner.** Pilih preset dan jalankan ke maksimal 100 PDF di pohon file. Hasil masuk folder bertanggal dengan laporan teks.
- **Workspace Files.** Pilih banyak file untuk hapus massal, bintangi file penting, dan pilih semua.
- **Riwayat pencarian.** Frasa terakhir tampil sebagai chip di Home dan bisa dihapus.
- **Aksi cepat.** Batch runner dan empat alat terpin paling sering tampil di atas grid alat.
- **Dasar Viewer Pro.** Mode buku dua halaman dan grid thumbnail penuh, melengkapi strip thumbnail dan zoom yang sudah ada.
- **Input.Any.** Alat kini bisa menerima PDF dan gambar dalam satu pemilih.

### Peningkatan

- **Katalog alat:** 75 alat, tes katalog dan README EN/ID diperbarui; suite unit kini 54 tes.
- **Pemakaian ulang engine:** penempatan halaman, form embedding, dan operasi pembersihan memakai helper internal yang sama dengan alat lama.
- **Spek dan review:** setiap alat baru mengikuti pola English source, Indonesian translation.

### Perbaikan bug

- **Tidak ada regresi yang diketahui saat rilis.** Kode baru lolos 54 unit test dan lint sebelum CI.

## v1.23.0

Pisah di Halaman Kosong dan Ambil Halaman Ganjil/Genap, plus audit ronde kelimabelas.

### Fitur baru

- **Pisah di Halaman Kosong.** Mendeteksi halaman pemisah yang benar-benar kosong pada pindai dan memisah PDF menjadi bagian-bagian, membuang pemisahnya. Dibatasi 500 halaman yang dianalisis.
- **Ambil Halaman Ganjil/Genap.** Mengambil hanya halaman ganjil atau genap, untuk depan atau belakang pindai duplex.

### Peningkatan

- **Katalog alat:** 51 alat; tes katalog dan README EN/ID diperbarui.

### Perbaikan bug

- **Nomor halaman dan penanda di halaman 180 derajat (High).** `unrotate(180)` tidak membalik y, sehingga nomor halaman, header/footer, dan penempatan crop salah sisi. Diperbaiki beserta ekspektasi unit test.
- **Paket XMP arsip (Medium).** Memakai atribut `begin` kosong yang sesuai spesifikasi serta menyatakan PDF/A-2b (sesuai PDF 1.7), bukan kombinasi PDF/A-1b + 1.7 yang kontradiktif.
- **Bacakan Keras mulai dua kali (Medium).** Effect bicara tidak lagi menulis salah satu kuncinya sendiri, mencegah flush/ulang halaman yang sama.
- **PDF terkunci di thread UI (Medium).** Percobaan kata sandi kosong dan dialog kata sandi kini berjalan di dispatcher latar.
- **Ketuk file terbaru (Low).** Membaca PDF terbaru kini di luar thread utama.
- **Spinner scanner (Low).** `finish()` yang mengelola state busy; blok `finally` pemanggil tidak membatalkannya lebih awal.
- **Laporan ukuran halaman (Low).** Membulatkan alih-alih memotong dan melewati dimensi halaman tidak valid.

## v1.22.0

Salinan Arsip dan Laporan Ukuran Halaman, plus audit ronde keempatbelas dengan perbaikan High pada Pangkas Margin dan permintaan teks halaman.

### Fitur baru

- **Salinan Arsip.** Menulis penanda identifikasi XMP PDF/A-1b minimal dan menetapkan versi PDF 1.7. Konformitas penuh tidak divalidasi (tanpa cek font), dan alat menyatakannya.
- **Laporan Ukuran Halaman.** Mencantumkan setiap ukuran halaman yang berbeda dalam point, milimeter, dan inci.

### Peningkatan

- **Katalog alat:** 49 alat; tes katalog dan README EN/ID diperbarui.

### Perbaikan bug

- **Pangkas Margin sumbu vertikal terbalik (High).** Batas piksel berarah atas-bawah sedangkan ruang form PDF bawah-atas; jendela pangkas kini dikonversi ke koordinat bawah-atas sebelum penempatan form.
- **Pangkas Margin mengabaikan rotasi halaman (High).** Form hasil pangkas kini ditempatkan dengan helper sadar-rotasi; batas tampilan dipakai pada halaman sebagaimana ditampilkan.
- **Salin/Bacakan Keras no-op pada ketukan pertama (High).** Token disimpan sampai teks halaman yang diminta siap, bukan dikonsumsi saat `pageText` sementara null.
- **Teks halaman lama saat PDF masuk (Medium).** `pageText` dan `pageTextIndex` kini ber-kunci versi payload.
- **Header/footer di halaman terputar (Medium).** Memakai penempatan sadar-rotasi yang sama dengan nomor halaman.
- **Sapuan cache.** Prefix `trim-` ditambahkan, sehingga force-stop saat Pangkas Margin tidak menyisakan salinan PDF plaintext.
- **Pisah Tiap N Halaman** kini menamai bagian satu halaman `page-N` secara konsisten.

## v1.21.0

Dua alat tata letak halaman (Pisah Tiap N Halaman, Pangkas Margin), plus audit ronde ketigabelas dengan perbaikan High pada penempatan header/footer.

### Fitur baru

- **Pisah Tiap N Halaman.** Pisah PDF menjadi bagian berurutan dengan jumlah halaman tetap (1-500).
- **Pangkas Margin.** Deteksi batas isi non-putih pada tiap halaman pindai dan pangkas margin putih otomatis.

### Peningkatan

- **Katalog alat:** 47 alat; tes katalog dan README EN/ID diperbarui.

### Perbaikan bug

- **Footer saja tidak terlihat (High).** Penempatan footer memakai offset relatif dari matriks teks header yang tidak ada, sehingga berada di luar halaman. Header dan footer kini memakai matriks teks absolut, benar untuk mediaBox dengan titik awal bukan nol.
- **Posisi x footer (Medium).** Variabel yang tertutup membuat footer mewarisi x header; tiap baris kini dipusatkan sendiri, dan teks dipotong menurut lebar terukur.
- **Jebakan token clipboard/bicara (Medium).** Token dikonsumsi meski ekstraksi teks menghasilkan null, sehingga perubahan halaman berikutnya tidak menyalin atau membacakan secara diam-diam.
- **State dokumen lama (Medium).** Hasil pencarian, sorotan, dan teks halaman kini ber-kunci versi payload, jadi PDF yang masuk saat viewer terbuka tidak mewarisi hasil file sebelumnya.
- **Penjaga generasi TTS (Medium).** Error terlambat dari sesi bicara lama tidak menghentikan sesi baru.
- **Crash penyimpanan scanner (Medium).** Penyimpanan gagal kini menampilkan error generik, bukan melempar exception di coroutine tanpa penangan.

## v1.20.0

Cari di PDF dan Header & Footer, plus audit ronde kedua belas yang memperbaiki sisa edge case Bacakan Keras.

### Fitur baru

- **Cari di PDF.** Alat baru: cari frasa dalam satu atau beberapa PDF dan dapatkan laporan teks nomor halaman yang cocok per file.
- **Header & Footer.** Alat baru: cap baris header dan/atau footer pendek di tengah setiap halaman dengan font standar dan normalisasi teks.

### Peningkatan

- **Katalog alat:** 45 alat; tes katalog dan README EN/ID diperbarui.

### Perbaikan bug

- **Bacakan Keras menimpa clipboard (Medium).** Efek salin menyimpan token dan terpicu kembali saat Bacakan Keras mengubah `pageText`, menimpa clipboard. Token kini dikonsumsi setelah satu kali salin.
- **Bacakan Keras membacakan halaman lama (Medium).** `pageText` kini dikosongkan saat halaman yang diminta berubah, sehingga teks lama tidak pernah dibacakan atau disalin.
- **Tombol Simpan hilang untuk PDF masuk (Medium).** `persisted` diremember tanpa kunci versi; PDF masuk yang tidak tersimpan kini menawarkan Simpan ke file meski viewer sudah terbuka.
- **Kegagalan antrean TTS (Medium).** Error pada potongan mana pun kini mengakhiri bacaan, bukan membiarkan UI Macet di "Stop reading"; ID utterance memuat penghitung generasi agar callback terlambat dari sesi lama tidak menghentikan sesi baru.
- **Error rename (Low).** Rename yang gagal kini menampilkan error di dialog, alih-alih diam-diam menutupnya.

## v1.19.0

Audit ronde kesebelas: menstabilkan Bacakan Keras dan perbaikan pengiriman payload masuk.

### Peningkatan

- **Status bar dan aksesibilitas** tidak berubah; 43 alat dan 48 unit test tetap hijau.

### Perbaikan bug

- **Bacakan Keras memotong halaman panjang (High).** Potongan teks TTS diantre dengan `QUEUE_ADD`, lalu potongan terakhir memakai `QUEUE_FLUSH` yang menghapus potongan sebelumnya. Sekarang potongan pertama flush dan sisanya di-ADD; selesai hanya dipicu pada potongan terakhir dan diposting ke thread utama untuk state Compose.
- **Bacakan Keras tidak bisa diulang (High).** Ketuk bicara, berhenti, lalu ketuk lagi di halaman yang sama tidak memicu suara. Penghitung permintaan kini jadi kunci effect.
- **Penemuan mesin TTS.** Query `TTS_SERVICE` ditambahkan ke manifest agar perangkat Android 11+ bisa menemukan mesin bicara.
- **Teks TTS tertunda terpotong.** Saat synthesizer masih init, hanya 3500 karakter pertama yang disimpan; sekarang seluruh halaman diputar ulang lewat helper chunking.
- **Bacakan Keras menimpa clipboard.** Jalur speaker tidak lagi menulis ke clipboard atau menampilkan toast "tersalin"; hanya tombol Salin yang melakukannya.
- **Pengiriman payload masuk (Medium).** `ViewerPayload.version` dan `ShortcutRoute.version` kini state Compose, sehingga PDF/shortcut yang masuk saat di `shell` langsung dinavigasi, dan viewer membaca ulang payload saat dokumen baru tiba saat viewer terbuka.
- **Penutupan TTS** kini mereset state dan menghapus antrean pending.

## v1.18.0

Ratakan Halaman, bacakan keras di viewer, dan audit ronde kesepuluh yang memperbaiki ekstraksi lampiran serta pembersihan privasi.

### Fitur baru

- **Ratakan Halaman.** Alat baru: merender tiap halaman jadi gambar sehingga tampilannya beku. Teks yang bisa diedit, tautan, formulir, dan anotasi tidak lagi ada; teks tidak bisa dipilih. Bisa juga dipakai sebagai langkah workflow.
- **Bacakan keras.** Viewer punya tombol speaker yang membacakan halaman saat ini memakai text-to-speech perangkat; ketuk lagi untuk berhenti. Memakai ekstraksi teks yang sama dengan salin teks halaman.

### Peningkatan

- **Katalog alat:** 43 alat; tes katalog dan README EN/ID diperbarui.

### Perbaikan bug

- **Lampiran bernama Unicode (Medium).** Ekstraksi kini fallback dari `/EF /UF` ke `/EF /F`, dan memakai nama tampilan file lampiran (bukan kunci numerik pohon nama) beserta ekstensinya. Batas total 128 MB mencegah penggunaan memori berlebih pada file jahat.
- **Data tanda tangan tertinggal (Medium).** Hapus Anotasi kini juga menghapus entri `/Perms` katalog, sehingga data tanda tangan sertifikasi tidak bertahan setelah pembersihan privasi.
- **Pembersihan audit.** Penghitung anotasi yang mati dihapus; penanganan error pohon nama rusak tetap ada.

## v1.17.0

Dua alat privasi (Hapus Anotasi, Ekstrak Lampiran) plus audit ronde kesembilan.

### Fitur baru

- **Hapus Anotasi.** Hapus semua komentar, sorotan, tautan, dan kolom formulir dari semua halaman sebelum membagikan. Kamus AcroForm juga dihapus.
- **Ekstrak Lampiran.** Simpan file yang tertanam di pohon nama PDF ke penyimpanan aplikasi dengan nama yang disanitasi.

### Peningkatan

- **Katalog alat:** 42 alat; tes katalog dan README EN/ID diperbarui.
- **FAQ privasi README diperbaiki.** Tidak lagi mengklaim aplikasi tanpa izin jaringan: `INTERNET` hanya dipakai cek pembaruan sesuai permintaan.

### Perbaikan bug

- **Back viewer saat dekripsi (Medium).** `BackHandler` terdaftar setelah early return, sehingga tombol back sistem saat spinner kata sandi kosong melewatinya dan membuka viewer lagi dengan payload lama. Dipindah sebelum early return; dinonaktifkan hanya saat dialog kata sandi tampil.
- **Alpha berlebih di PDF hasil filter.** Halaman abu-abu/balik warna tidak lagi membawa soft mask bening yang tidak perlu.
- **Akurasi changelog.** Deskripsi penanganan teks non-Latin di Teks ke PDF diperbaiki (karakter dihapus, bukan diganti `?`).

## v1.16.0

Filter halaman abu-abu dan balik warna, plus audit ronde kedelapan yang memperbaiki bug halaman kosong kritis pada Teks ke PDF.

### Fitur baru

- **PDF Abu-abu.** Alat baru: merender tiap halaman dalam abu-abu pada resolusi standar/tinggi, untuk pembaca e-ink dan cetak. Teks menjadi bagian dari gambar halaman.
- **Balik Warna Halaman.** Alat baru: membalik warna halaman untuk membaca dengan latar gelap atau mencetak negatif. Teks menjadi bagian dari gambar halaman.

### Peningkatan

- **Katalog alat:** 40 alat; tes katalog dan README EN/ID diperbarui; jumlah unit test diperbarui ke 48.

### Perbaikan bug

- **Teks ke PDF menghasilkan halaman kosong (Critical).** `beginText()` membiarkan matriks teks PDF pada identitas, tetapi kode tidak pernah memposisikan baris pertama, sehingga setiap halaman hasil kosong. Baris pertama kini diposisikan secara absolut di margin kiri/atas; baris berikutnya memakai offset relatif. Ditambah unit test yang mengekstrak teks kembali dari PDF hasil.
- **Jebakan tombol kembali sistem di viewer (High).** Tombol back perangkat melewati `onBack` viewer, menyisakan byte plaintext di `ViewerPayload` dan langsung kembali ke viewer. Ditambahkan `BackHandler` di viewer.
- **Teks non-Latin menggagalkan Teks ke PDF (Medium).** Input kini dinormalisasi dengan `winAnsi()` (seperti watermark/fillSign/OCR), sehingga tanda kutip melengkung dan CJK dihapus alih-alih menggagalkan alat.
- **Kata terlalu panjang terpotong (Medium).** Kata yang lebih lebar dari halaman dipotong menjadi potongan-potongan; input kosong kini gagal dengan pesan "Enter some text." alih-alih menghasilkan PDF kosong.
- **Sapuan file temp saat warm-start.** Prefix `filter-` ditambahkan, sehingga force-stop saat grayscale/invert tidak menyisakan salinan PDF plaintext di cache.
- **Sinkron ID/EN:** jumlah test di README Bahasa Indonesia diperbaiki.

## v1.15.0

Teks ke PDF dan Ukur Ulang Halaman, plus audit ronde ketujuh yang memperbaiki tertukarnya peran kata sandi.

### Fitur baru

- **Teks ke PDF.** Alat baru: menulis teks yang diketik/ditempel ke PDF baru dengan pembungkusan baris dan halaman otomatis; pilih A4/A5/Letter/Legal dan ukuran huruf kecil/normal/besar.
- **Ukur Ulang Halaman.** Alat baru: menyesuaikan tiap halaman ke ukuran kertas standar dengan menjaga rasio dan orientasi, memakai form XObject PDF asli (tanpa rasterisasi).

### Peningkatan

- **Katalog alat:** 38 alat; tes katalog dan README EN/ID diperbarui.
- **Petunjuk opsi Bahasa Indonesia:** placeholder opsi teks kini punya versi lokal; label aksesibilitas tombol sematan dilokalisir.

### Perbaikan bug

- **Peran kata sandi tertukar (Medium).** `StandardProtectionPolicy` PDFBox menerima (owner, user) dalam urutan itu; kode sebelumnya memasukkan kata sandi buka sebagai owner. Diperbaiki, dan kata sandi pemilik yang berbeda kini menerapkan batasan yang masuk akal (tanpa ubah, anotasi, isi formulir, susun, atau ekstrak untuk kata sandi buka).
- **Sapuan cache saat mulai.** Prefix `blank-`, `dup-`, `lint-`, `report-`, `compare-` ditambahkan, sehingga force-stop saat alat tersebut tidak menyisakan salinan teks biasa di cache.
- **Placeholder alat teks** dilokalisir untuk Bahasa Indonesia.

## v1.14.0

Buat Bookmark, kata sandi pemilik terpisah, dan audit ronde keenam yang memperbaiki bug kehilangan data pada deteksi halaman kosong.

### Fitur baru

- **Buat Bookmark.** Alat baru: menambahkan outline/bookmark ke PDF dari baris seperti `1=Pendahuluan, 5=Bab Satu`; nomor halaman mulai dari 1 dan baris invalid dilewati. Navigasi bookmark di viewer akan menampilkannya.
- **Kata sandi pemilik.** Alat Set Password kini punya opsi kata sandi pemilik terpisah dari kata sandi buka; default mengikuti kata sandi buka bila kosong.

### Peningkatan

- **Sisa UI lokal.** "Reset", "Warna" dan label aksesibilitas halaman kini lokal di Atur Halaman, Isi & Tanda, Crop, Redaksi, dan viewer.
- **Jumlah unit test** di README diperbarui sesuai suite (46 tes).

### Perbaikan bug

- **Deteksi halaman kosong (High).** Pemeriksaan putih membandingkan seluruh integer RGB 24-bit, sehingga tanda merah/kuning bisa dihitung putih dan halaman dihapus. Sekarang tiap kanal diperiksa terpisah.
- **Render halaman kosong.** Halaman dirender tanpa mengosongkan bitmap ke putih lebih dulu, sehingga halaman kosong vektor tidak terdeteksi dan duplikat putih-vs-transparen terlewat. Ditambahkan `eraseColor(WHITE)` di kedua deteksi.
- **Ukuran bitmap dibatasi.** Tinggi halaman hasil render dibatasi 3200 px di kedua alat, mencegah alokasi besar pada halaman sempit-tinggi.
- **PDF masuk dari aplikasi lain.** Berbagi PDF saat layar alat/viewer terbuka kini langsung dibuka saat kembali ke shell.
- **Page adoption cetak.** PrintOps kini memakai helper `adopt` bersama, bukan salinan lokal.

## v1.13.0

Tiga alat perapian halaman untuk dokumen hasil pindai dan gabung, plus hardening audit.

### Fitur baru

- **Hapus Halaman Kosong.** Mendeteksi halaman benar-benar kosong lewat render resolusi rendah lalu menghapusnya; menulis PDF bersih plus laporan teks nomor halaman yang dihapus. Dibatasi 400 halaman yang dianalisis.
- **Balik Halaman.** Membalik urutan halaman PDF (misal dokumen yang dipindai dari belakang ke depan), dengan unit test yang memeriksa urutan baru dan ukuran halaman.
- **Cari Duplikat** (v1.12.0) dan **Hapus Halaman Kosong** saling melengkapi setelah alur scan + gabung.

### Peningkatan

- **Katalog alat:** 35 alat; tes katalog dan README EN/ID diperbarui. Hapus halaman kosong tidak termasuk langkah workflow (menghasilkan dua keluaran).

### Perbaikan bug

- **Page adoption dibagikan.** Helper internal `adopt` kini dipakai bersama antar operasi engine halaman, sehingga dokumen yang dibalik/dibangun ulang tetap menyimpan resource halaman.

## v1.12.0

Cari Duplikat: alat PDF yang melaporkan halaman identik secara visual (misal halaman pindai yang terulang), plus hardening audit.

### Fitur baru

- **Cari Duplikat.** Alat baru: merender tiap halaman dengan resolusi rendah lalu melakukan hash piksel; mengelompokkan halaman yang secara visual identik dan menulis laporan teks bernomor halaman. Dibatasi 400 halaman dengan ukuran bitmap yang dibatasi, sehingga pekerjaan pindai besar tidak meledakkan memori atau waktu.

### Peningkatan

- **Katalog alat:** 33 alat, tes katalog diperbarui; `cariDuplikat` tidak termasuk langkah workflow (menghasilkan laporan, bukan PDF).

### Perbaikan bug

- **Hardening audit:** tidak ada cacat baru; keselarasan Strings dijamin oleh tes regresi.

## v1.11.0

Alat baru: PDF Lint dan sort berdasarkan ekstensi. Audit lima ronde di seluruh aplikasi.

### Fitur baru

- **PDF Lint.** Alat baru: laporan teks tentang isi PDF - versi, font, enkripsi, producer, dan daftar masalah yang ditemukan (font tidak ter-embed, keanehan yang tersebut). Satu ketukan menghasilkan `.txt`.
- **Urutkan berdasarkan ekstensi.** Opsi baru di menu sort tab Files: sort berdasarkan ekstensi file lalu nama; folder tetap berada di atas. File tanpa ekstensi diurutkan menggunakan nama.
- **Tata letak tab Files diperhalus.** Placeholder sort dan string plural dilokalisikan; memindahkan file ke folder yang sudah punya nama sama muncul error di `moveError`, alih-alih diam-diam membiarkan pemindahannya berhasil. Komentar menjadi mutakhir.

### Peningkatan

- **Tab Files**: opsi sort berdasarkan ekstensi ditambahkan ke menu sort.
- **PDF Lint** dipecahkan `ToolCatalogTest` (32 alat) dan mendapat smoke test JVM khusus pakai font Poppins ter-embed, sehingga font benar-benar dieksekusi pada run unit test JVM.

### Perbaikan bug

- **Tab Files (audit lima)**: komentar sort diperbarui; error baru `moveError` menampilkan `genericError` kalau folder target sudah punya nama sama.
- **ComparePdf load ordering**: pada PDF kedua yang tidak terbaca, dokumen pertama sekarang ditutup dengan benar.
- **Compare excerpt marking**: potongan yang terpotong kini diakhiri dengan penanda `(excerpt truncated)` alih-alih terlihat seperti diff lengkap; pemotongan aman di batas code point.
- **Compare unreadable pages**: halaman yang teksnya tidak bisa dibaca kini dilaporkan pada ringkasan alih-alih dihitung identik.
- **extractImages + temporary file naming**: nama file temp proses-wide unik menghindari tabrakan antar render paralel.
- **String mati dihapus**: `nothingYet`, `batchHint`, `imagesToPdfNote`, `jumpToPage`, `noTextOnPage`, `saveAs`, `savedCopies` dihapus (tak dipakai); tes lokalasi diperkuat dengan asersi bebas variabel di posisi dan nilai kedua bahasa.

## v1.10.0

Dua alat baru, perbaikan lokal teks Bahasa Indonesia, dan audit mendalam kelima di seluruh aplikasi.

### Fitur baru

- **Laporan Dokumen.** Alat baru: laporan teks tentang halaman, ukuran halaman pertama, metadata (judul, penulis, subjek, kata kunci, creator, producer, tanggal), jumlah gambar tertanam dan nilai kolom formulir, dibatasi untuk formulir besar.
- **Hapus Metadata.** Alat baru: menghapus dictionary informasi dokumen dan metadata XMP dalam satu ketukan, untuk berbagi file tanpa detail pribadi. Bisa juga dipakai sebagai langkah dalam Workflow Builder.

### Peningkatan

- **Strings Indonesia diperbaiki.** Pergeseran posisi pos memindahkan label sort, tombol putar semua, notice dekripsi dan seluruh bagian update/sponsor ke field yang salah dalam Bahasa Indonesia. Diperbaiki, dengan tes regresi.
- **Tab Files work di luar thread utama.** Daftar folder Move-to kini dihitung di dispatcher latar dan dibatasi 500 folder; konfirmasi delete dan migrasi penyimpanan sekali tidak memblokir UI.
- **Home recent files di luar thread utama.** Query file terbaru di Home kini berjalan di Dispatchers.IO.
- **Startup dan cache clearing di luar thread utama.** Pembersihan file sementara saat peluncuran dan baris Hapus cache tidak lagi di thread utama.
- **Label thumbnail lokal.** Button thumbnail di viewer kini punya content description Bahasa Indonesia.
- **Compare melaporkan halaman tak terbaca.** Halaman yang teksnya tidak bisa diekstrak dilaporkan, bukan diam-diam dihitung identik. Potongan yang terpotong ditandai eksplisit.

### Perbaikan bug

- **Compare resource leak.** Kegagalan saat membuka PDF kedua tidak lagi membiarkan dokumen pertama terbuka.
- **Parsing rentang tolak teks.** Rentang salah seperti `abc` atau `x-3` kini memunculkan error alih-alih diam-diam memilih halaman 1.
- **Nama file sementara unik.** Counter proses-wide mencegah dua render paralel berkolisi pada path berbasis timestamp.
- **Gambar besar dilaporkan.** Saat Ekstrak Gambar melewati gambar di atas 60 megapiksel, file `skipped-images.txt` disertakan dalam hasil.
- **CTA Bandingkan butuh dua file.** CTA tetap nonaktif sampai dua PDF dipilih, alih-alih gagal setelah diklik.

## v1.9.0

Bandingkan PDF, dan audit ronde ketiga di seluruh aplikasi.

### Fitur baru

- **Bandingkan PDF.** Alat baru: bandingkan dua PDF halaman demi halaman dan dapatkan laporan teks: halaman identik, halaman berubah, dan baris yang tepat berbeda (dibatasi per halaman). Berguna untuk meninjau revisi kontrak dan spesifikasi.

### Peningkatan

- **Walk file terbaru dibatasi.** Membuka kembali PDF terakhir tidak lagi memindai seluruh pohon Download/Pedeef di thread utama; walk dibatasi dan berjalan di background.
- **Penjaga memori Ekstrak Gambar.** Gambar di atas 60 megapiksel dilewati alih-alih berisiko mematikan aplikasi karena out-of-memory pada PDF hasil pindai, dan gambar yang diekstrak ditulis ke ZIP satu per satu alih-alih semuanya ditahan sebelum di-zip.
- **Posisi baca di luar thread utama.** Penyimpanan posisi halaman kini berjalan di coroutine latar.
- **Pintasan diantar saat onboarding.** PDF yang dibagikan saat onboarding belum selesai dibuka begitu aplikasi sampai ke layar utama, alih-alih diabaikan.

### Perbaikan bug

- **Rentang halaman cetak di-clamp.** Akhir rentang yang tidak dibatasi tidak lagi meledakkan daftar indeks; pemilihan kosong melaporkan error alih-alih menghasilkan job kosong.
- **ID pintasan bebas tabrakan.** Pintasan file terbaru memakai path penuh sebagai id, bukan hash 32-bit, jadi dua path tidak pernah jatuh ke pintasan yang sama.
- **Pesan error PDF kosong.** Jumlah halaman tidak valid menampilkan pesan yang dimaksud alih-alih error generik.

## v1.8.0

Ikon aplikasi baru, buka kembali PDF terakhir dari launcher, PDF kosong, dan audit ronde kedua untuk v1.7.0 beserta perbaikannya.

### Fitur baru

- **Ikon aplikasi baru.** Lambang resmi Pedeef (dokumen krem di atas halaman peach di atas ubin gradien terakota), dikemas sebagai ikon adaptif dengan lapisan bertema monokrom untuk Android 13+, plus ikon bulat dan ikon lawas. Lambang yang sama menggantikan karya seni di repo.
- **Buka kembali PDF terakhir.** Tahan ikon aplikasi dan PDF yang terakhir diubah muncul sebagai pintasan (sampai 4); ketuk sekali untuk membukanya langsung ke viewer.
- **PDF kosong.** Alat baru: buat PDF kosong di A4, A5, Letter atau Legal, sampai 200 halaman, tanpa file sumber.

### Peningkatan

- **Race lanjut baca diperbaiki.** Penyimpanan posisi halaman 600ms tidak lagi menimpa posisi hasil pemulihan sebelum gulir lanjut baca selesai, jadi PDF besar atau terenkripsi bisa lanjut baca dengan andal.
- **Pengantaran pintasan di luar shell diperbaiki.** Pintasan yang diklik saat layar lain terbuka (atau onboarding masih tampil) kini langsung membuka layar tujuannya saat aplikasi kembali ke shell, alih-alih diam diabaikan.
- **Ekstrak Gambar lebih ringan dan dibatasi.** Gambar JPEG di-encode ulang sebagai JPEG, bukan membengkak menjadi PNG, dan total data yang diekstrak dibatasi dengan pesan error yang jelas alih-alih tekanan memori.
- **Posisi baca ditulis atomik.** Crash di tengah penyimpanan tidak lagi bisa menghapus posisi baca yang tersimpan.
- **Status loading tab Files.** Tab Files menampilkan spinner pada render pertama alih-alih sekilas menyatakan "tidak ada file".
- **Catatan dekripsi.** Saat PDF terproteksi dibuka tanpa sandi, viewer menampilkan catatan satu baris bahwa salinan yang disimpan dan dibagikan tidak dilindungi sandi.

### Perbaikan bug

- **Jalur cetak dirapikan.** Job cetak dokumen penuh tidak lagi mem-parse PDF sama sekali; rentang halaman parsial divalidasi terhadap jumlah halaman sebelum ditulis ulang.
- **Tampilan jumlah folder.** Folder dengan lebih dari 10.000 file kini menampilkan "10,000+", bukan angka polos.
- **Warna badge versi.** Badge README memakai terakota brand baru.

## v1.7.0

Mode malam, lanjut baca, pintasan launcher, ekstraksi gambar, dan audit mendalam kedua dengan perbaikannya.

### Fitur baru

- **Mode malam.** Penampil dapat membalik warna halaman untuk nyaman membaca di tempat gelap. Aktifkan dari baris atas penampil atau di Pengaturan pada Tampilan.
- **Lanjut baca.** Pedeef mengingat halaman terakhir yang kamu lihat per dokumen dan membukanya di sana.
- **Pintasan launcher.** Tahan ikon aplikasi untuk Pindai, Gabung PDF, Isi & tanda, dan Atur halaman.
- **Ekstrak Gambar.** Alat baru: menyimpan setiap gambar yang tertanam di PDF sebagai PNG, digabung ZIP jika banyak. Ikon lebih kecil dari 48px dilewati.

### Peningkatan

- **Dekripsi di luar thread utama.** Membuka PDF terenkripsi tidak lagi membekukan UI; spinner muncul saat percobaan kata sandi kosong berjalan di background.
- **Perbaikan cetak.** Menyiapkan pekerjaan cetak sekarang berjalan di thread latar, dan salinan sementara berupa teks biasa dihapus saat layanan cetak selesai tanpa menulis (misalnya saat dialog ditutup).
- **Hapus cache benar-benar menghapus.** Baris Hapus cache kini menghapus seluruh direktori cache, termasuk salinan berbagi dan sisa cetak, bukan daftar prefix sebagian.
- **Pemindaian file di luar thread utama.** Tab Files menampilkan dan menghitung dari thread latar; pengurutan berdasarkan tanggal atau ukuran tetap menampilkan folder lebih dulu.
- **Pencarian dan salin anti-crash.** PDF yang rusak tidak lagi membuat crash penampil saat mencari atau menyalin teks halaman; pesan error umum ditampilkan.
- **Penyimpanan di background.** Menyimpan hasil alat dan menyimpan dari penampil kini berjalan di thread latar dengan penanganan error, bukan di thread utama.
- **Sumber versi tunggal.** Versi yang ditampilkan di Pengaturan dan dipakai untuk cek pembaruan kini berasal dari konfigurasi build.
- **Perbandingan tag diperkuat.** Akhiran prarilis seperti `-beta` tidak lagi dianggap sama dengan rilis dasarnya.

### Perbaikan bug

- **String penghitung rusak.** Pesan "file tersimpan" setelah menyimpan hasil alat tidak lagi berisi karakter rusak.
- **Tombol salin dinonaktifkan pada PDF kosong.** Salin teks halaman dinonaktifkan saat dokumen tidak punya halaman, alih-alih meneruskan indeks halaman negatif ke text stripper.
- **Jumlah item folder di thread latar.** Jumlah file folder tidak lagi dihitung sinkron saat render daftar.
- **PDF masuk tidak lagi membekukan peluncuran.** PDF yang dibuka dari aplikasi lain dibaca di thread latar.

## v1.6.0

Cetak dari viewer, simpan ke file langsung dari viewer, dan penguatan audit secara menyeluruh.

### Fitur baru

- **Cetak.** Ikon cetak di viewer mengirim PDF yang sedang dibuka ke dialog cetak sistem; halaman dapat dicetak apa adanya.
- **Simpan ke file dari viewer.** Buka PDF dari aplikasi lain atau Files, periksa dulu, lalu ketuk Simpan untuk menuliskannya ke Download/Pedeef (atau penyimpanan aplikasi) hanya saat kamu ingin menyimpannya.
- **Urutkan file.** Urutkan filemu berdasarkan nama, tanggal atau ukuran di tab Files dengan menu baru.
- **Putar semua.** Di Atur Halaman, satu ketukan memutar setiap halaman 90 derajat; setiap halaman masih bisa diputar terpisah.

### Peningkatan

- **Keamanan rename.** Ganti nama kini menolak menimpa file yang sudah ada, alih-alih diam-diam menghapusnya.
- **Muatan kadaluwarsa dibersihkan.** State viewer (kata sandi, status tersimpan, zoom) tidak lagi bocor antar-PDF; kembali menutup dokumen dengan bersih.
- **Sorotan halaman terputar diperbaiki.** Kotak sorotan hasil pencarian pada halaman dengan /Rotate diputar pada sumbu vertikal sebelum dipetakan, sehingga kotak ada di tempat yang benar.
- **Tata letak viewer tetap.** Bookmark dan indikator halaman tidak lagi ikut bergeser ke samping saat PDF diperbesar.
- **Perhitungan Settings dipindah ke background.** Jumlah file dan ukuran penyimpanan dihitung di thread latar dengan batas 10k entri; input tetap responsif.
- **Bocoran koneksi diperbaiki.** Cek pembaruan memutus koneksi HTTP di setiap jalur.
- **Buka kunci batch.** Beberapa PDF dengan kata sandi yang dipilih berurutan semuanya dibuka sebelum dialog ditutup.
- **File .part dimigrasi dengan bersih.** File .part yang tersisa dari salinan gagal dihapus di awal migrasi.

### Perbaikan bug

- **Sapu cache.** File sementara share dan export dihapus saat aplikasi mulai dan melalui tombol Hapus cache.

## v1.5.0

Membuka PDF dari aplikasi lain, navigasi bookmark di viewer, perbaikan keamanan mendalam, dan audit lengkap.

### Fitur baru

- **PDF handler.** Buka PDF dari aplikasi lain atau Files; Pedeef langsung menampilkannya di viewer dan hanya disimpan ke Download/Pedeef saat kamu menekan tombol Simpan di bilah atas viewer.
- **Navigasi bookmark.** Viewer menampilkan outline bookmark dengan ketukan sekali ke setiap bagian.
- **Preset zoom.** Berganti 100%, 125% dan 150% langsung dari bilah atas viewer.

### Peningkatan

- **Redaksi lebih aman.** Daftar pembersihan tingkat dokumen kini meliputi PageLabels, Dests, file terkait, collection, open action dan piece info; entri AF tingkat halaman juga dihapus.
- **Migrasi lebih aman.** Migrasi ke penyimpanan publik memverifikasi setiap file yang disalin berdasarkan ukuran, rename secara atomik, tidak pernah menimpa file publikmu yang sudah ada, menulis marker .migrated hanya jika semuanya berhasil, dan mengulangi salinan parsial pada peluncuran berikutnya.
- **Berbagi lebih aman.** Share dan ekspor dinonaktifkan untuk folder; pemberian izin folder tidak pernah membocorkan seluruh direktori ke aplikasi lain.
- **Kompresi akurat.** JPEG CMYK, YCCK dan ICCBased tidak lagi di-encode ulang; perubahan warna pada PDF terkompresi dihindari.
- **Penanganan file terkunci.** PDF dengan owner-password saja kini terbuka tanpa prompt kata sandi (kata sandi kosong dicoba lebih dulu).
- **Highlight halaman terputar.** Sorotan pencarian berfungsi pada halaman terputar, tidak lagi dilewatkan.
- **Perbaikan tanda tangan berulang.** Tombol "TTD tersimpan" berfungsi kembali: tanda tangan tersimpan diterima sebagai gambar buatan aplikasi.

### Perbaikan bug

- **Bocor cache polos.** Gambar dan PDF share/eksport sementara dibersihkan saat startup dan baris Hapus cache mencakupnya.
- **Kebersihan manifest.** Flag legacy external storage dihapus; izin baca dibatasi sampai API 29.

## v1.4.0

Sorotan pencarian, file terbaru dan kontrol cache: audit makin dalam.

### Fitur baru

- **Sorotan pencarian di viewer.** Temukan frasa dan setiap halaman berisi frasa itu disorot langsung di halamannya; ketuk ikon kisi untuk thumbnail halaman.
- **File terbaru di Home.** Lima PDF yang paling baru diubah, satu ketukan untuk membuka.

### Peningkatan

- **Scan terbatas.** Penghitungan ukuran dan jumlah file dibatasi 10.000 entri, jadi folder besar tetap ringan.
- **Baris Hapus cache.** Satu ketukan membersihkan file sementara, dengan ukurannya ditampilkan di Pengaturan.

### Perbaikan bug

- **Stabilitas daftar.** Baris Files kini di-key berdasarkan path absolut, jadi berpindah folder tidak membocorkan state ke baris lain.

## v1.3.0

Update besar: perbaikan audit, strip thumbnail di viewer, tanda tangan yang bisa dipakai berulang, dan pengatur ekspor yang lebih baik.

### Fitur baru

- **Thumbnail halaman di viewer.** Ketuk ikon kisi di viewer untuk lompat ke halaman mana pun sekilas; halaman aktif diberi sorotan.

- **Tanda tangan dapat dipakai ulang.** Gambar sekali di Isi & Tanda Tangan; tanda tanganmu tersimpan dan ditawarkan di setiap halaman yang kamu tandatangani.

- **Kualitas ekspor.** PDF ke Gambar kini membiarkanmu memilih ukuran gambar (1600 atau 2400 px) dan kualitas JPEG (75, 90 atau 100).

### Peningkatan

- **Perbaikan audit.** Daftar file membatasi hasil pencarian; penyimpanan gambar tanda tangan dipindah dari cache ke internal files supaya proyek Isi & Tanda Tangan bertahan; pelacakan halaman di viewer memakai snapshot-derived state sehingga tidak recompose pada setiap frame gulir.
- **Lebih banyak tes.** Unit test kini mencakup pemeriksa pembaruan dan penyanitasi nama file.

### Perbaikan bug

- **Gambar Isi & Tanda Tangan bisa rusak.** Referensi tanda tangan dan gambar berada di cache yang mudah hilang; sekarang di internal files aplikasi.

## v1.2.0

Segarkan tampilan menyeluruh: token desain konsisten, tata letak lebih rapi dan animasi halus yang ringan.

### Peningkatan

- **Segarkan visual.** Satu skala jarak, radius dan elevasi seragam di semua layar: Home, Files, Pengaturan, layar alat, dialog dan onboarding.
- **Home lebih rapi.** Ikon aplikasi di samping tulisan Pedeef, kartu pahlawan pemindai dengan gradien halus dan ikon panah, alat terpin animasi, kartu alat konsisten.
- **Pengaturan lebih rapi.** Kartu kepala dengan ikon aplikasi, bagian terkelompok, segmented control selebar penuh. Memperbaiki bug label "Mode" dan "Bahasa" yang terpotong berdiri.
- **Files lebih rapi.** Baris daftar konsisten dengan ikon melingkar berlatar warna, empty state di tengah, gerbang izin penyimpanan lebih baik.
- **Transisi tab halus.** Crossfade antara Home, Files dan Pengaturan; cepat dan ringan.

### Perbaikan bug

- **Label Pengaturan terpotong.** Label Mode dan Bahasa tidak lagi terpotong vertikal pada baris yang sempit.
- **Kontras kartu pemindai.** Teks di kartu pemindai tetap kontras di semua tema.

## v1.1.0

File sekarang tersimpan di folder publik Download/Pedeef, ditambah cek pembaruan dan desain ulang pengaturan.

### Fitur baru

- **Penyimpanan publik.** Semua yang disimpan Pedeef (pindaian, hasil alat) masuk ke `Download/Pedeef`, terlihat di file manager mana pun. Izinkan "All files access" atau tetap pakai penyimpanan dalam aplikasi.
- **Periksa pembaruan.** Ketuk baris versi di Pengaturan untuk memeriksa rilis terbaru di GitHub.
- **Sponsor.** Dukung pengembang lewat GitHub Sponsors, Saweria, SociaBuzz atau BagiBagi.
- **Profil GitHub.** Bagian Tentang di Pengaturan menampilkan tautan ke GitHub pengembang.

### Peningkatan

- **File di Download/Pedeef.** Gerbang izin baru pada tab Files dan migrasi sekali jalan untuk file yang tersimpan dari versi sebelumnya.
- **Pengaturan lebih rapi.** Tata letak didesain ulang: kartu kepala, bagian terkelompok, jarak konsisten.
- **Tab bar disembunyikan di layar detail.** Bar bawah tidak lagi menutupi layar viewer, alat atau pemindai.
- **PDF to Images tersimpan ke ponsel.** Halaman JPEG hasil ekspor mendarat di Download/Pedeef seperti lainnya.
- **Ikon adaptif.** Foreground transparan di dalam zona aman; varian monochrome tetap ada untuk launcher bertema.
- **Gerbang lint.** Build sekarang menjalankan Android lint dengan nol error, lokal dan di CI.

### Perbaikan bug

- **Paksaan potret dihapus.** Pedeef tidak lagi memaksa orientasi potret.

## v1.0.0

Rilis publik pertama. Pedeef membangun ulang gagasan peralatan PDF menjadi aplikasi Android yang sepenuhnya offline dan dwibahasa.

### Fitur baru

- **Peralatan PDF offline.** 26 alat: gabung, selang-seling dan campur, pisah (setiap halaman, rentang, teks, bookmark, dua, ukuran), atur halaman, putar, balik, beberapa halaman per lembar, pangkas dan ubah ukuran, watermark, nomor halaman, redaksi, isi dan tanda tangan, editor detail, kompres, OCR, setel dan hapus kata sandi, PDF ke ZIP, pembuat workflow, dan mode batch.
- **Alat baru.** Gambar ke PDF, PDF ke Gambar, Ekstrak Teks.
- **Pemindai kamera.** Deteksi tepi dan deskew di perangkat (ML Kit Document Scanner), impor galeri sebagai cadangan, lapisan teks OCR opsional.
- **Penampil bawaan.** Gulir, zoom, cari dengan navigasi hasil, salin teks halaman. Berfungsi mulai Android 7.0 ke atas.
- **Pohon file.** Simpan, folder, pencarian, ganti nama, pindah, bagikan, hapus, ekspor salinan. Semuanya tersimpan di penyimpanan privat aplikasi.
- **UI dwibahasa.** English dan Bahasa Indonesia, bisa diganti di Pengaturan.
- **Tiga tema.** Ember, Black Cherry, Arctic Blue, plus warna dinamis di Android 12+.
- **Privasi sejak desain.** Tanpa izin jaringan, tanpa izin penyimpanan luas, allowBackup nonaktif.
