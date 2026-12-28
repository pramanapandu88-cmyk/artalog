# ARTALOG Fleet Monitoring

Folder ini berisi aplikasi monitoring berbasis browser:

- `admin.html` — dashboard Fleet Command untuk komputer.
- `client.html` — portal baca-saja untuk memantau pengiriman klien.
- `driver.html` — aplikasi supir yang responsif untuk ponsel.
- `login.html` — login email/password yang mengarahkan pengguna sesuai role.
- `accounts.html` — formulir admin untuk membuat akun dan menetapkan role.
- `index.html` — portal untuk membuka aplikasi.

## Menjalankan

Buka situs utama melalui hosting HTTPS, lalu klik **Fleet Monitoring** untuk membuka modal login di halaman yang sama. `monitoring/login.html` tetap dapat dipakai sebagai akses langsung/fallback. Konfigurasi Web App untuk proyek ARTALOG sudah disertakan; portal dan halaman login tidak menyediakan editor konfigurasi. Akun akan diarahkan ke Fleet Command, Driver, atau Client Portal sesuai role. Driver masuk dengan akun Driver, memasukkan kode Trip yang diberikan Admin, lalu mengizinkan GPS HP. Setelah izin lokasi diberikan, posisi tersinkron otomatis ke peta Admin dan Klien melalui Firestore; sesi berikutnya melanjutkan otomatis bila izin masih aktif. Pengguna tetap dapat menghentikan pelacakan dari tombol GPS.

Pada situs utama, tautan **Fleet Monitoring** membuka modal login tanpa meninggalkan halaman. Pilih role, lalu masuk dengan email dan password; pengguna diarahkan ke aplikasi sesuai role. Halaman `monitoring/login.html` tetap tersedia sebagai akses langsung/fallback.

Aplikasi memakai Leaflet dan tile standar OpenStreetMap tanpa API key, serta Firebase SDK dari CDN. Peta, login, reset password, dan sinkronisasi cloud membutuhkan koneksi internet. Tile server OSM tersedia tanpa biaya, tetapi bersifat best-effort tanpa SLA: tampilkan atribusi OSM, gunakan hanya untuk tampilan peta interaktif normal, jangan mengunduh tile secara massal atau untuk penggunaan offline, dan siapkan provider lain jika trafik meningkat atau membutuhkan ketersediaan terjamin. Service worker menyimpan kerangka halaman untuk akses ulang, bukan data GPS offline.

Semua halaman monitoring menyediakan pilihan bahasa Indonesia, English, 日本語, dan 中文. Pilihan disimpan dengan key `artalog_lang`, sama seperti situs utama, sehingga tetap terpilih saat berpindah halaman. Yang diterjemahkan adalah teks antarmuka; nama, catatan, alamat, dan data operasional pengguna tidak diubah.

## WMS Manajemen Gudang

Halaman `../Manajemen/artalog_wms_sistem_manajemen_gudang_2d_2_5d.html` memakai proyek Firebase yang sama dengan Fleet Monitoring dan memiliki halaman login khusus WMS. Sesi Admin memakai role `admin`, sedangkan sesi Karyawan memakai role `karyawan`. Data WMS tersimpan real-time pada koleksi `artifacts/artalog-ops-v1/public/data/artalog_wms`; dokumen Fleet Monitoring tidak disentuh. Deploy `firestore.rules` setelah perubahan aturan sebelum menggunakan WMS. Logo perusahaan tidak memerlukan Firebase Storage: unggah gambar ke hosting publik (misalnya Firebase Hosting atau repository GitHub publik), lalu Admin menempelkan URL HTTPS langsung ke file gambar pada **Master Perusahaan → Edit**. Untuk GitHub, buka file gambar dari repository publik, pilih **Raw**, lalu salin alamat yang mengarah ke `raw.githubusercontent.com` (bukan URL halaman pratinjau GitHub). URL harus bisa dibuka tanpa login; gambar menjadi publik dan tampil di banner portal Klien perusahaan tersebut. Untuk menerbitkan situs utama, Fleet Monitoring, dan WMS ke Firebase Hosting, jalankan dari root repository `firebase deploy --only hosting --project artalog-33305`; konfigurasi Hosting mengabaikan rules, panduan, dependency, direktori Android, dan tool server. Master, stok, dan riwayat WMS dimulai kosong; data lokal versi lama tidak diimpor. Tombol hapus WMS menghapus data untuk semua Admin, tetapi tidak menghapus data Fleet Monitoring.

Tab 2 (**Denah Layout Gudang 2D**) sekarang berfungsi murni sebagai editor layout visual 2D yang dapat dikustomisasi (ukuran gudang, zona berwarna, serta blok kustom seperti rak, dock, lorong, sekat, meja/kantor, dan area kustom) tanpa memengaruhi saldo stok. Data blok kustom tersimpan di konfigurasi `warehouse.layoutBlocks` sehingga tetap terbatas untuk Admin melalui Firestore Rules yang ada.

Dashboard, Daftar Stok, Bongkar Muat (Inbound/Outbound), Stock Opname & Adjustment, Riwayat, dan ekspor Excel memakai satu sumber kebenaran saldo stok (`unlocatedStocks`). Saat Admin pertama kali masuk setelah pembaruan ini, data penempatan peta lama (`placements`) yang tersisa di Firestore otomatis digabungkan ke saldo stok dan dokumen peta lama dibersihkan agar tidak ada stok yang hilang. Volume saldo pada ekspor Excel dihitung proporsional terhadap jumlah unit. Grafik status SKU berasal dari saldo tersebut, sedangkan arus inbound/outbound dan antrean armada tetap berasal dari log transaksi.

Tab Master Produk & Pallet menyediakan filter Perusahaan dan pencarian SKU, nama, jenis, sub-jenis, perusahaan, atau PIC. Filter kategori Produk/Pallet dapat digunakan bersamaan dengan keduanya.

Sidebar WMS menggunakan panel navy penuh dengan menu yang membungkus label agar tidak terpotong; tautan WhatsApp, email, dan situs perusahaan berada di bagian bawah. Dashboard akun Klien menampilkan jumlah unit Inbound/Outbound hari ini dan agregat hasil opname untuk tanggal terakhir yang tersedia, tanpa kontrol input atau perubahan data.

Pada tab **Daftar Produk & Stok Gudang**, tombol **Ekspor Daily Stok** menghasilkan workbook terpisah dari **Ekspor Laporan WMS Lengkap**. Ekspor Daily Stok memakai filter tanggal daftar stok, membuat nama file dan nama sheet stok dari tanggal/periode aktif, serta menyusun 15 sheet (tanpa sheet M3 GOTRANS). Untuk filter **Semua Waktu**, tanggal snapshot ekspor memakai tanggal hari ini. Detail transaksi yang sudah ada di Master Perusahaan, Master Vendor, dan log bongkar/muat ikut dipetakan ke sheet; pada formulir satu mobil maupun batch, buka **Data tambahan untuk sheet Daily Stock** untuk mengisi referensi dokumen seperti PO, Customer PO, Oracle SO, Nomor BA, container/seal, dan informasi pengiriman lainnya. Isian tersebut opsional dan berlaku untuk seluruh SKU pada mobil. Baris transaksi hanya muncul jika log tersedia; nilai yang tidak pernah dicatat tidak dibuat-buat.

Pada tab **Stock Opname & Stock Adjustment**, pilih **Tanggal Input** untuk membuka catatan hari itu; filter periode otomatis mengikuti tanggal input, dan saat pertama dibuka menampilkan hari ini. Catatan lama tanpa tanggal tidak dianggap sebagai catatan hari ini. Jika tanggal belum memiliki lembar, klik tombol **Buat lembar opname [tanggal]** pada tabel atau **Buat / Lengkapi Lembar Opname**; sistem membuat baris dari saldo yang tersedia tanpa mengganti catatan tanggal lain. Filter periode dan perusahaan menyaring tabel serta kedua sheet dalam tombol ekspor yang sama. Sheet **Stock_Opname** memuat seluruh SKU katalog untuk perusahaan terpilih, termasuk yang bersaldo nol atau belum diopname; sheet **Stock_Adjustment** menggunakan kolom tersendiri untuk stok sebelum/sesudah, jumlah dan arah penyesuaian, status, serta alasan. Saldo historis yang tidak pernah diopname ditandai **Belum diopname** dan tidak ditebak dari saldo hari ini. Mode Klien hanya menampilkan hasil setelah Admin menekan **Apply Adj**; stok fisik dan alasan ditampilkan sebagai teks baca-saja, dan lembar yang belum diterapkan tidak dibagikan.

Setelah **Apply Adj**, kolom fisik dan alasan terkunci. Gunakan **Batalkan Adj** untuk mengembalikan saldo persis ke kondisi sebelum penerapan, lalu perbaiki input dan terapkan lagi. Pembatalan ditolak jika stok terkait sudah berubah sejak adjustment, agar transaksi lain tidak tertimpa. Adjustment lama yang tidak memiliki snapshot sebelum/sesudah hanya dapat dikoreksi melalui opname/adjustment baru setelah saldo diperiksa. **Terapkan Semua Selisih** memproses bertahap agar halaman tetap responsif; tunggu sampai selesai sebelum memulai aksi lain.

## Formulir dan dokumen A4

Di Fleet Command, pilih **Dokumen A4** untuk membuka generator formulir. Template yang tersedia: PO, DO, Surat Jalan, Invoice, Berita Acara Serah Terima (BAST), dan Tanda Terima Barang. Semua template memakai logo ARTALOG dan menempatkan blok tanda tangan di bagian bawah. Isi kolom template, tambahkan sampai 8 kolom custom, lalu periksa pratinjau A4 yang diperbarui otomatis. Tombol **Cetak / Simpan PDF** membuka dialog cetak browser; pilih printer atau **Save as PDF / Simpan sebagai PDF**. Generator ini tidak menyimpan formulir ke Firestore, jadi simpan atau cetak dokumen sebelum menutupnya.

## Menyiapkan akun dan akses berbasis role di Firebase Spark

1. Buat/pilih proyek Firebase, daftarkan aplikasi Web, aktifkan **Email/Password** di Firebase Authentication, dan buat Firestore Database. Aplikasi tidak memerlukan Cloud Functions atau upgrade Blaze; penggunaan Authentication dan Firestore tetap tunduk pada kuota gratis Spark.
2. Dari folder `monitoring`, deploy Firestore Rules saja:
   ```powershell
   cd monitoring
   firebase login
   firebase use artalog-33305
   firebase deploy --only firestore:rules
   ```
3. Buat akun pengguna melalui Firebase Console > Authentication > Users > Add user. Gunakan password awal minimal 12 karakter dan salin UID akun tersebut.
4. Tetapkan custom claim role melalui komputer tepercaya memakai service account yang memiliki izin **Firebase Authentication Admin**. Simpan key di luar folder proyek dan jangan commit, unggah, atau bagikan:
   ```powershell
   cd monitoring
   npm --prefix functions ci
   $env:FIREBASE_PROJECT_ID = "artalog-33305"
   $env:GOOGLE_APPLICATION_CREDENTIALS = "C:\path\aman\service-account.json"
   npm --prefix functions run set-role -- UID_DRIVER driver "NAMA DRIVER"
   ```
   Ganti `UID_DRIVER` dan nama Driver. Untuk Klien, gunakan `npm --prefix functions run set-role -- UID_KLIEN client "NAMA PERUSAHAAN"`. Untuk Admin pertama, gunakan skrip `grant-admin` dengan UID akun Admin. Untuk akun karyawan WMS, gunakan `npm --prefix functions run set-role -- UID_KARYAWAN karyawan`. Skrip berjalan lokal memakai Firebase Admin SDK; tidak ada key yang dikirim ke browser. Pengguna perlu masuk kembali setelah role diberikan agar token terbaru dimuat.
5. Setelah Rules berhasil dideploy, masuk sebagai Admin di Fleet Command. Buka **Perusahaan** pada menu kiri untuk menambahkan nama perusahaan dan membuka monitoring khusus perusahaan. Penambahan perusahaan di halaman Admin memakai Firestore Rules dan tidak memerlukan Cloud Functions.
6. Untuk membuat akun Driver:
   - Buka **Buat Akun** dari Fleet Command untuk melihat panduan, lalu buat akun melalui Firebase Console > Authentication > Users > Add user.
   - Jalankan skrip `set-role` dengan UID akun, role `driver`, dan nama tampilan Driver. Nama ini tidak harus sama dengan nama di DO atau data armada.
   - Berikan email dan password awal kepada Driver melalui jalur aman. Setelah login, Driver memasukkan kode Trip yang dibagikan Admin untuk membuka satu tugas.
7. Untuk membuat akun Klien:
   - Pastikan perusahaan sudah ditambahkan pada menu kiri **Perusahaan**.
   - Buat akun melalui Firebase Console, lalu jalankan `set-role` dengan UID akun, role `client`, dan nama perusahaan yang sama persis.
   - Berikan kredensial dengan aman. Klien masuk melalui halaman login dengan role **Klien** dan hanya melihat pengiriman yang nama perusahaannya cocok dengan perusahaan pada akun.
8. Saat membuat pengiriman/DO, pilih nama Klien yang sama persis dengan perusahaan akun Klien. Admin tetap dapat melihat semua perusahaan. Jika pengaturan role gagal, periksa UID, project ID, izin service account, dan pesan error skrip lokal.
9. Admin dapat memindahkan DO ke **Recycle Bin** dari **Daftar Pengiriman & DO** atau daftar di halaman monitoring perusahaan. Untuk mengembalikannya, buka **Recycle Bin** dari menu kiri lalu pilih **Pulihkan**. Driver dan Klien tidak lagi melihat DO selama DO berada di arsip.
10. Admin dapat memindahkan perusahaan ke **Recycle Bin** dari kartu pada menu **Perusahaan**. Pilih **Pulihkan** untuk memasukkannya kembali ke pilihan akun dan DO. Akun Klien dan histori DO terkait tetap tersimpan saat perusahaan diarsipkan.
11. Pengiriman berstatus **Selesai** otomatis tampil di menu **Riwayat Pengiriman** Admin dan bagian **Riwayat pengiriman selesai** portal Klien. Admin dapat memfilter berdasarkan tanggal selesai dan perusahaan. Filter tanggal berlaku untuk penyelesaian yang tercatat setelah fitur pencatatan tanggal tersedia; data lama tanpa tanggal tetap terlihat saat filter tanggal tidak digunakan. Riwayat dan timeline/e-POD tetap tersimpan di dokumen DO yang sama; pengiriman selesai disembunyikan dari daftar operasional aktif. Klien hanya dapat melihat riwayat milik perusahaannya.
12. Terbitkan situs melalui layanan hosting yang dipakai proyek. `monitoring/firebase.json` mengatur Firestore Rules, bukan Firebase Hosting. Konfigurasi Web Firebase di aplikasi bersifat publik dan bukan kredensial admin; jangan pernah menaruh service-account key di browser atau repository.

## Backup data dan batas Spark

Tombol **Backup Data** di Fleet Command mengunduh satu file JSON berisi semua dokumen Firestore aplikasi: pengiriman termasuk item Recycle Bin dan e-POD, armada, peringatan, perusahaan, serta indeks kode Trip dan klaim akun Driver. Timestamp ditandai sebagai nilai Firestore di dalam JSON. Backup hanya dilakukan saat tombol ditekan.

Backup memakai kuota pembacaan Firestore dan disimpan ke perangkat melalui unduhan browser; file tidak otomatis disimpan ke cloud. Ekspor ini tidak mencakup akun Firebase Authentication, password, atau preferensi bahasa lokal. File memuat data sensitif seperti foto, tanda tangan, lokasi, dan hubungan kode Trip dengan UID Driver; simpan secara aman. Belum ada fitur impor/pemulihan otomatis dari file JSON.

Firestore Spark tidak menghapus data otomatis ketika kuota penuh. Data lama tetap ada, tetapi penulisan baru dapat gagal jika batas penyimpanan atau kuota tercapai. Untuk mengosongkan ruang, buat dan simpan backup terlebih dahulu, lalu hapus data yang memang tidak diperlukan secara permanen dari **Recycle Bin**; tindakan itu tidak dapat dibatalkan. Pantau **Firebase Console → Firestore → Usage**. Backup terkelola/PITR memerlukan billing.

## Menambah armada

Masuk sebagai Admin, buka **Data Armada & Supir → Tambah Armada**, lalu isi nomor polisi, jenis armada, data supir, kapasitas, odometer, serta tanggal berlaku KIR dan STNK. Unit baru disimpan ke Firestore dengan status **Standby Pool**. Untuk memperbarui data, pilih **Edit Data Armada** pada kartu unit dan simpan perubahan. Perubahan nomor polisi memindahkan dokumen armada ke ID baru; status serta koordinat GPS terakhir tetap dipertahankan. Penugasan Driver ke DO menggunakan kode Trip, bukan kecocokan nama pada data armada.

## Kode Trip Driver

Admin membuat kode Trip saat menerbitkan DO. Kode merupakan kredensial akses untuk satu trip: bagikan hanya kepada Driver yang ditugaskan melalui jalur aman. Driver tetap harus login memakai akun Firebase ber-role Driver. Saat pertama kali dipakai, kode terikat ke UID akun tersebut dan tidak dapat diklaim oleh akun lain. Jika salah dibagikan atau perlu dipindahkan, Admin dapat memilih tombol bergambar kunci pada baris DO aktif untuk mengganti kode. Kode lama langsung tidak berlaku dan Driver yang sedang membuka trip tersebut perlu memasukkan kode baru.

Saat Admin pertama kali membuka dashboard setelah pembaruan ini, kode lama pada semua DO aktif akan diganti otomatis dengan kode acak yang lebih kuat. Admin harus membagikan kode baru kepada Driver; kode lama tidak lagi membuka trip. Trip yang sudah selesai dan riwayatnya tidak diubah. Jangan kirim atau tampilkan kode Trip di kanal publik.

## Tujuan custom dan titik muat/bongkar

Saat membuat DO, form langsung memilih mode **Masukkan data custom secara manual** sehingga Admin dapat mengisi armada dan supir tanpa memilih unit dari direktori. Untuk memakai data tersimpan, ubah sumber data ke **Pilih dari data Armada & Supir tersimpan** dan pilih unit. Pilih titik muat melalui **Pilih titik muat di peta** dan titik tujuan melalui **Pilih titik tujuan di peta**; setiap perubahan alamat mewajibkan pemilihan ulang pin yang sesuai. Tambahkan titik tambahan sebanyak yang diperlukan dengan **Tambah Titik Muat** atau **Tambah Titik Bongkar**; isi alamat, pilih titiknya di peta, dan atur urutannya dengan tombol panah. Titik-titik rute disimpan bersama DO. Alamat custom tidak dikirim ke layanan geocoding; koordinat dipilih langsung oleh Admin pada peta.

Driver mengaktifkan GPS HP dan memilih **Buka Rute GPS ke Titik Tujuan** pada tab Beranda. Tombol membuka Google Maps dengan lokasi GPS Driver sebagai awal, lalu titik muat, titik tambahan sesuai urutan, dan tujuan DO. Peta Admin, Driver, dan Klien tetap menampilkan jalur serta titik singgah yang tersimpan.

## Tampilan dokumen

Generator dokumen A4 memakai header dengan nama perusahaan dan kontak di sisi kiri, serta logo ARTALOG dan wordmark di sisi kanan. Footer navy-biru menampilkan nama perusahaan, alamat, telepon/WhatsApp, email, dan website; blok tanda tangan tetap berada di bagian bawah. Saat mencetak, aktifkan **Background graphics / Grafik latar belakang** pada pengaturan browser agar warna footer ikut tercetak.

Recycle Bin menyimpan soft delete tanpa batas waktu otomatis. Admin dapat memulihkan item atau menghapusnya secara permanen dari Recycle Bin. Penghapusan permanen tidak dapat dibatalkan.

## Batasan penting sebelum operasional

Kode lokal tidak berarti perubahan sudah terbit. Sebelum dipakai, deploy Firestore Rules ke proyek Firebase yang benar, terbitkan situs ke hosting, lalu uji login setiap role serta batas baca/tulis di Firebase Emulator atau proyek staging. Proyek Spark ini tidak menggunakan Cloud Functions. Driver hanya dapat membaca dan memperbarui satu trip setelah kode diklaim oleh akun Firebase Driver miliknya; kode Trip tidak menggantikan login. Akun Klien hanya membaca pengiriman perusahaan yang ditetapkan dan tidak memiliki akses tulis. Daftar perusahaan hanya dapat dibaca, ditambah, diarsipkan, atau dihapus permanen oleh Admin. Pengarsipan perusahaan tidak menghapus akun Klien atau pengiriman lama. Pengiriman yang diarsipkan disembunyikan dari portal Driver dan Klien; pengiriman berstatus selesai tetap tersedia di riwayat yang sesuai. Password awal dibagikan oleh admin; pengguna dapat meminta reset password melalui email. Sebelum operasional produksi, validasi alur pada perangkat nyata dan tinjau retensi lokasi, audit log, validasi lokasi dan data, serta kebijakan keamanan akun.

Browser ponsel juga dapat menangguhkan pembaruan lokasi saat layar terkunci atau aplikasi di latar belakang. Untuk pelacakan berkelanjutan, uji perangkat dan kebijakan OS; pertimbangkan aplikasi native dengan foreground location service. Browser memerlukan HTTPS dan izin lokasi.

Tidak ada shipment atau koordinat contoh yang dipakai sebagai data operasional. Koleksi Firestore yang kosong tidak lagi diisi otomatis; masukkan data operasional yang sudah diverifikasi melalui Fleet Command. Lokasi hanya ditampilkan setelah perangkat Driver mengirim koordinat GPS aktual.

## Login WMS

Situs utama membuka halaman login WMS dengan pilihan sesi **Admin** atau **Karyawan**. Admin memakai role Firebase `admin`; karyawan memakai role `karyawan`. Akun karyawan dapat membaca data WMS dan menulis saldo belum ditempatkan, penempatan stok, bongkar/muat, stock opname, dan riwayat. Master, konfigurasi, penghapusan data, dan perubahan lain tetap khusus Admin; Firestore Rules menegakkan pembatasan ini di server. Buat akun Firebase di Authentication, tetapkan role karyawan dengan skrip `set-role`, lalu deploy Firestore Rules dan situs sebelum digunakan.
