# ARTALOG Fleet Monitoring

Folder ini berisi aplikasi monitoring berbasis browser:

- `admin.html` — dashboard Fleet Command untuk komputer.
- `client.html` — portal baca-saja untuk memantau pengiriman klien.
- `driver.html` — aplikasi supir yang responsif untuk ponsel.
- `login.html` — login email/password yang mengarahkan pengguna sesuai role.
- `accounts.html` — panduan admin untuk membuat akun dan menetapkan role.
- `index.html` — portal untuk membuka aplikasi.

## Menjalankan

Buka situs utama melalui hosting HTTPS, lalu klik **Fleet Monitoring** untuk membuka modal login di halaman yang sama. `monitoring/login.html` tetap dapat dipakai sebagai akses langsung/fallback. Konfigurasi Web App untuk proyek ARTALOG sudah disertakan; portal dan halaman login tidak menyediakan editor konfigurasi. Akun akan diarahkan ke Fleet Command, Driver, atau Client Portal sesuai role. Untuk GPS, supir masuk dengan akun Driver yang dibuat admin, pilih trip miliknya, lalu pilih **GPS HP** dan izinkan akses lokasi.

Pada situs utama, tautan **Fleet Monitoring** membuka modal login tanpa meninggalkan halaman. Modal menampilkan pratinjau dashboard demo, pilihan role Admin/Driver/Klien, dan login Firebase; setelah autentikasi berhasil, pengguna diarahkan ke aplikasi sesuai role. Halaman `monitoring/login.html` tetap tersedia sebagai akses langsung/fallback.

Aplikasi memakai Leaflet/OpenStreetMap dan Firebase SDK dari CDN. Peta, login, reset password, dan sinkronisasi cloud membutuhkan koneksi internet. Service worker menyimpan kerangka halaman untuk akses ulang, bukan data GPS offline.

Semua halaman monitoring menyediakan pilihan bahasa Indonesia, English, 日本語, dan 中文. Pilihan disimpan dengan key `artalog_lang`, sama seperti situs utama, sehingga tetap terpilih saat berpindah halaman. Yang diterjemahkan adalah teks antarmuka; nama, catatan, alamat, dan data operasional pengguna tidak diubah.

## Formulir dan dokumen A4

Di Fleet Command, pilih **Dokumen A4** untuk membuka generator formulir. Template yang tersedia: PO, DO, Surat Jalan, Invoice, Berita Acara Serah Terima (BAST), dan Tanda Terima Barang. Isi kolom template, tambahkan sampai 8 kolom custom, lalu periksa pratinjau A4 yang diperbarui otomatis. Tombol **Cetak / Simpan PDF** membuka dialog cetak browser; pilih printer atau **Save as PDF / Simpan sebagai PDF**. Generator ini tidak menyimpan formulir ke Firestore, jadi simpan atau cetak dokumen sebelum menutupnya.

## Menyiapkan login dan akses berbasis role (paket Spark)

1. Buat/pilih proyek Firebase, daftarkan aplikasi Web, aktifkan **Email/Password** di Firebase Authentication, dan buat Firestore Database.
2. Deploy Firestore Rules dari folder `monitoring` (Rules sudah dideploy untuk proyek `artalog-33305`):
   ```powershell
   cd monitoring
   firebase login
   firebase use artalog-33305
   firebase deploy --only firestore:rules
   ```
3. Buat akun admin pertama melalui Firebase Console > Authentication > Users > Add user. Salin UID akun tersebut.
4. Pasang role admin menggunakan service account lokal yang memiliki izin **Firebase Authentication Admin**. Simpan key di luar folder proyek dan jangan commit atau bagikan:
   ```powershell
   $env:FIREBASE_PROJECT_ID = "artalog-33305"
   $env:GOOGLE_APPLICATION_CREDENTIALS = "C:\path\aman\service-account.json"
   npm --prefix functions run grant-admin -- UID_ADMIN
   ```
5. Buka `login.html`; konfigurasi Firebase proyek sudah disertakan di aplikasi, sehingga tidak perlu pengaturan browser.
6. Untuk membuat akun Driver/Klien/Admin berikutnya, buat user di Firebase Console > Authentication > Users > Add user, salin UID, lalu jalankan dari folder `monitoring`:
   ```powershell
   npm --prefix functions run set-role -- UID_DRIVER driver "Nama Supir"
   npm --prefix functions run set-role -- UID_KLIEN client "Nama Perusahaan"
   npm --prefix functions run set-role -- UID_ADMIN admin
   ```
   Untuk Driver, nama harus sama persis dengan nama supir pada shipment. Untuk Klien, gunakan nama perusahaan yang sama persis. Pengguna harus masuk kembali setelah role dipasang agar token diperbarui. Halaman **Kelola Akun** menampilkan alur ini.
7. Firestore Rules membatasi pembacaan shipment per perusahaan/supir; hanya admin yang dapat mengelola fleet dan membuat shipment.

Alur ini tidak memakai Cloud Functions atau paket Blaze. Skrip lokal menggunakan Firebase Admin SDK untuk memasang custom claims `role`, `driverName`, atau `clientName`; akun dan password dibuat di Firebase Console. Konfigurasi Web Firebase bersifat publik di aplikasi browser dan bukan kredensial admin. Hak akses data diatur oleh Firebase Authentication dan Firestore Rules. Service-account key hanya boleh berada di lingkungan tepercaya dan jangan pernah ditaruh di browser/repository.

Jika nanti memilih Cloud Functions, `firebase deploy --only functions` dapat memerlukan paket Blaze (pay-as-you-go) dan pemakaian layanan berpotensi menimbulkan biaya. Fungsi `createManagedAccount` tetap tersedia di source, tetapi belum dideploy.

## Batasan penting sebelum operasional

Implementasi ini menyediakan login email/password, custom claims melalui skrip lokal, dan Firestore Rules. Cloud Function pembuatan akun tersedia sebagai opsi, tetapi belum dideploy. Tetap uji Rules di Firebase Emulator dan validasi alur di proyek Firebase khusus sebelum operasional. Akun Driver hanya membaca/memperbarui trip yang cocok dengan nama supirnya; akun Klien hanya membaca pengiriman dengan nama perusahaan yang sama. Pastikan nama tersebut konsisten. Password awal dibagikan oleh admin; pengguna dapat memakai reset password melalui email. Untuk produksi, tinjau retensi lokasi, audit log, validasi lokasi dan data dari server, serta kebijakan keamanan akun.

Browser ponsel juga dapat menangguhkan pembaruan lokasi saat layar terkunci atau aplikasi di latar belakang. Untuk pelacakan berkelanjutan, uji perangkat dan kebijakan OS; pertimbangkan aplikasi native dengan foreground location service. Browser memerlukan HTTPS dan izin lokasi.

Data contoh yang tertanam di antarmuka bukan posisi GPS langsung. Koleksi Firestore yang kosong tidak lagi diisi otomatis oleh Fleet Command; masukkan data operasional yang sudah diverifikasi melalui alur admin. Simulasi dashboard dan supir dimatikan saat pertama kali dibuka.
