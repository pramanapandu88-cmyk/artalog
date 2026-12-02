# ARTALOG Fleet Monitoring

Folder ini berisi aplikasi monitoring berbasis browser:

- `admin.html` — dashboard Fleet Command untuk komputer.
- `client.html` — portal baca-saja untuk memantau pengiriman klien.
- `driver.html` — aplikasi supir yang responsif untuk ponsel.
- `login.html` — login email/password yang mengarahkan pengguna sesuai role.
- `accounts.html` — formulir admin untuk membuat akun dan menetapkan role.
- `index.html` — portal untuk membuka aplikasi.

## Menjalankan

Buka situs utama melalui hosting HTTPS, lalu klik **Fleet Monitoring** untuk membuka modal login di halaman yang sama. `monitoring/login.html` tetap dapat dipakai sebagai akses langsung/fallback. Konfigurasi Web App untuk proyek ARTALOG sudah disertakan; portal dan halaman login tidak menyediakan editor konfigurasi. Akun akan diarahkan ke Fleet Command, Driver, atau Client Portal sesuai role. Driver memilih trip dan mengizinkan GPS HP. Setelah izin lokasi diberikan, posisi tersinkron otomatis ke peta Admin dan Klien melalui Firestore; sesi berikutnya melanjutkan otomatis bila izin masih aktif. Pengguna tetap dapat menghentikan pelacakan dari tombol GPS.

Pada situs utama, tautan **Fleet Monitoring** membuka modal login tanpa meninggalkan halaman. Pilih role, lalu masuk dengan email dan password; pengguna diarahkan ke aplikasi sesuai role. Halaman `monitoring/login.html` tetap tersedia sebagai akses langsung/fallback.

Aplikasi memakai Leaflet dan tile standar OpenStreetMap tanpa API key, serta Firebase SDK dari CDN. Peta, login, reset password, dan sinkronisasi cloud membutuhkan koneksi internet. Tile server OSM tersedia tanpa biaya, tetapi bersifat best-effort tanpa SLA: tampilkan atribusi OSM, gunakan hanya untuk tampilan peta interaktif normal, jangan mengunduh tile secara massal atau untuk penggunaan offline, dan siapkan provider lain jika trafik meningkat atau membutuhkan ketersediaan terjamin. Service worker menyimpan kerangka halaman untuk akses ulang, bukan data GPS offline.

Semua halaman monitoring menyediakan pilihan bahasa Indonesia, English, 日本語, dan 中文. Pilihan disimpan dengan key `artalog_lang`, sama seperti situs utama, sehingga tetap terpilih saat berpindah halaman. Yang diterjemahkan adalah teks antarmuka; nama, catatan, alamat, dan data operasional pengguna tidak diubah.

## Formulir dan dokumen A4

Di Fleet Command, pilih **Dokumen A4** untuk membuka generator formulir. Template yang tersedia: PO, DO, Surat Jalan, Invoice, Berita Acara Serah Terima (BAST), dan Tanda Terima Barang. Semua template memakai logo ARTALOG dan menempatkan blok tanda tangan di bagian bawah. Isi kolom template, tambahkan sampai 8 kolom custom, lalu periksa pratinjau A4 yang diperbarui otomatis. Tombol **Cetak / Simpan PDF** membuka dialog cetak browser; pilih printer atau **Save as PDF / Simpan sebagai PDF**. Generator ini tidak menyimpan formulir ke Firestore, jadi simpan atau cetak dokumen sebelum menutupnya.

## Menyiapkan akun dan akses berbasis role

1. Buat/pilih proyek Firebase, daftarkan aplikasi Web, aktifkan **Email/Password** di Firebase Authentication, dan buat Firestore Database. Fungsi pembuatan akun memerlukan paket **Blaze** (pay-as-you-go); biaya dapat berlaku. Siapkan anggaran dan notifikasi biaya sebelum mengaktifkannya.
2. Dari folder `monitoring`, deploy Cloud Function dan Firestore Rules:
   ```powershell
   cd monitoring
   firebase login
   firebase use artalog-33305
   firebase deploy --only functions,firestore:rules
   ```
3. Buat akun admin pertama melalui Firebase Console > Authentication > Users > Add user. Salin UID akun tersebut.
4. Pasang role Admin satu kali memakai service account tepercaya yang memiliki izin **Firebase Authentication Admin**. Simpan key di luar folder proyek dan jangan commit atau bagikan:
   ```powershell
   npm --prefix functions ci
   $env:FIREBASE_PROJECT_ID = "artalog-33305"
   $env:GOOGLE_APPLICATION_CREDENTIALS = "C:\path\aman\service-account.json"
   npm --prefix functions run grant-admin -- UID_ADMIN
   ```
5. Setelah fungsi dan Rules berhasil dideploy, masuk sebagai Admin di Fleet Command. Buka **Perusahaan** pada menu kiri untuk menambahkan nama perusahaan dan membuka monitoring khusus perusahaan. Jika belum ada perusahaan, tombol tambah akan tampil di tengah halaman; setelah ada perusahaan, tombol **Tambah Perusahaan Lain** tampil di bawah daftar.
6. Untuk membuat akun Driver dari Fleet Command:
   - Klik **Buat Akun** di bagian atas dashboard.
   - Pilih **Driver**, masukkan email dan password awal minimal 12 karakter.
   - Masukkan nama Driver persis sama dengan nama Driver pada pengiriman/DO, lalu klik **Buat Akun**.
   - Berikan email dan password awal kepada Driver melalui jalur yang aman. Driver masuk dari halaman login dengan role **Driver**.
7. Untuk membuat akun Klien:
   - Pastikan perusahaan sudah ditambahkan pada menu kiri **Perusahaan**.
   - Klik **Buat Akun Klien** dari halaman monitoring perusahaan yang sesuai, atau klik **Buat Akun** di bagian atas dashboard lalu pilih **Klien perusahaan**.
   - Masukkan email dan password awal minimal 12 karakter, pilih nama perusahaan yang benar, lalu klik **Buat Akun**.
   - Berikan kredensial dengan aman. Klien masuk melalui halaman login dengan role **Klien** dan hanya melihat pengiriman yang nama perusahaannya cocok dengan perusahaan pada akun.
8. Saat membuat pengiriman/DO, pilih nama Klien yang sama persis dengan perusahaan akun Klien. Admin tetap dapat melihat semua perusahaan. Pastikan Cloud Functions sudah berhasil dideploy; jika tombol pembuatan akun gagal, baca pesan status di dashboard dan periksa log Cloud Functions.
9. Admin dapat memindahkan DO ke **Recycle Bin** dari **Daftar Pengiriman & DO** atau daftar di halaman monitoring perusahaan. Untuk mengembalikannya, buka **Recycle Bin** dari menu kiri lalu pilih **Pulihkan**. Driver dan Klien tidak lagi melihat DO selama DO berada di arsip.
10. Admin dapat memindahkan perusahaan ke **Recycle Bin** dari kartu pada menu **Perusahaan**. Pilih **Pulihkan** untuk memasukkannya kembali ke pilihan akun dan DO. Akun Klien dan histori DO terkait tetap tersimpan saat perusahaan diarsipkan.
11. Pengiriman berstatus **Selesai** otomatis tampil di menu **Riwayat Pengiriman** Admin dan bagian **Riwayat pengiriman selesai** portal Klien. Admin dapat memfilter berdasarkan tanggal selesai dan perusahaan. Filter tanggal berlaku untuk penyelesaian yang tercatat setelah fitur pencatatan tanggal tersedia; data lama tanpa tanggal tetap terlihat saat filter tanggal tidak digunakan. Riwayat dan timeline/e-POD tetap tersimpan di dokumen DO yang sama; pengiriman selesai disembunyikan dari daftar operasional aktif. Klien hanya dapat melihat riwayat milik perusahaannya.
12. Terbitkan situs melalui layanan hosting yang dipakai proyek. `monitoring/firebase.json` saat ini mengatur Functions dan Firestore Rules, bukan Firebase Hosting. Konfigurasi Web Firebase di aplikasi bersifat publik dan bukan kredensial admin; jangan pernah menaruh service-account key di browser atau repository.

## Tujuan custom dan titik muat/bongkar

Saat membuat DO, pilih tujuan utama dari daftar atau ketik alamat custom. Untuk alamat custom, tekan **Pilih titik tujuan di peta**, klik lokasi tujuan, lalu gunakan titik tersebut. Tambahkan titik tambahan sebanyak yang diperlukan dengan **Tambah Titik Muat** atau **Tambah Titik Bongkar**; isi alamat, pilih titiknya di peta, dan atur urutannya dengan tombol panah. Titik tambahan dilalui sebelum tujuan utama. Alamat custom tidak dikirim ke layanan geocoding; koordinat dipilih langsung oleh Admin pada peta.

Rute dan titik singgah tersimpan pada DO. Driver dan Klien dapat melihat urutan titik muat/bongkar; peta Admin, Driver, dan Klien menampilkan jalur beserta titik tambahan.

## Tampilan dokumen

Generator dokumen A4 memakai header dengan nama perusahaan dan kontak di sisi kiri, serta logo ARTALOG dan wordmark di sisi kanan. Footer navy-biru menampilkan nama perusahaan, alamat, telepon/WhatsApp, email, dan website; blok tanda tangan tetap berada di bagian bawah. Saat mencetak, aktifkan **Background graphics / Grafik latar belakang** pada pengaturan browser agar warna footer ikut tercetak.

Recycle Bin menyimpan soft delete tanpa batas waktu otomatis. Admin dapat memulihkan item atau menghapusnya secara permanen dari Recycle Bin. Penghapusan permanen tidak dapat dibatalkan.

## Batasan penting sebelum operasional

Kode lokal tidak berarti perubahan sudah terbit. Sebelum dipakai, deploy fungsi dan Rules ke proyek Firebase yang benar, terbitkan situs ke hosting, lalu uji login setiap role serta batas baca/tulis di Firebase Emulator atau proyek staging. Akun Driver hanya membaca dan memperbarui trip yang cocok dengan nama driver; akun Klien hanya membaca pengiriman perusahaan yang ditetapkan dan tidak memiliki akses tulis. Daftar perusahaan hanya dapat dibaca, ditambah, diarsipkan, atau dihapus permanen oleh Admin. Pengarsipan perusahaan tidak menghapus akun Klien atau pengiriman lama. Pengiriman yang diarsipkan disembunyikan dari portal Driver dan Klien; pengiriman berstatus selesai tetap tersedia di riwayat yang sesuai. Password awal dibagikan oleh admin; pengguna dapat meminta reset password melalui email. Untuk produksi, tinjau retensi lokasi, audit log, validasi lokasi dan data dari server, serta kebijakan keamanan akun.

Browser ponsel juga dapat menangguhkan pembaruan lokasi saat layar terkunci atau aplikasi di latar belakang. Untuk pelacakan berkelanjutan, uji perangkat dan kebijakan OS; pertimbangkan aplikasi native dengan foreground location service. Browser memerlukan HTTPS dan izin lokasi.

Tidak ada shipment atau koordinat contoh yang dipakai sebagai data operasional. Koleksi Firestore yang kosong tidak lagi diisi otomatis; masukkan data operasional yang sudah diverifikasi melalui Fleet Command. Lokasi hanya ditampilkan setelah perangkat Driver mengirim koordinat GPS aktual.
