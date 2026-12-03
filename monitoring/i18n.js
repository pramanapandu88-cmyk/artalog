const rows = [
  ["ARTALOG Fleet Monitoring", "ARTALOG Fleet Monitoring", "ARTALOG Fleet Monitoring", "ARTALOG 車両モニタリング", "ARTALOG 车队监控"],
  ["Masuk — ARTALOG Fleet Monitoring", "Sign in — ARTALOG Fleet Monitoring", "Masuk — ARTALOG Fleet Monitoring", "ログイン — ARTALOG 車両モニタリング", "登录 — ARTALOG 车队监控"],
  ["Kelola Akun — ARTALOG", "Manage Accounts — ARTALOG", "Kelola Akun — ARTALOG", "アカウント管理 — ARTALOG", "账号管理 — ARTALOG"],
  ["ARTALOG Client Portal — Monitoring Pengiriman", "ARTALOG Client Portal — Shipment Monitoring", "ARTALOG Client Portal — Monitoring Pengiriman", "ARTALOG クライアントポータル — 配送状況", "ARTALOG 客户门户 — 货运监控"],
  ["ARTALOG Fleet Command — PT Artha Tama Logistik", "ARTALOG Fleet Command — PT Artha Tama Logistik", "ARTALOG Fleet Command — PT Artha Tama Logistik", "ARTALOG Fleet Command — PT Artha Tama Logistik", "ARTALOG Fleet Command — PT Artha Tama Logistik"],
  ["ARTALOG Driver — Aplikasi GPS & Operasional Supir", "ARTALOG Driver — GPS & Driver Operations App", "ARTALOG Driver — Aplikasi GPS & Operasional Supir", "ARTALOG Driver — GPS・運転手業務アプリ", "ARTALOG Driver — GPS 与司机运营应用"],
  ["Masuk sistem", "Sign in", "Masuk sistem", "ログイン", "登录"],
  ["Situs perusahaan ↗", "Company website ↗", "Situs perusahaan ↗", "会社サイト ↗", "公司网站 ↗"],
  ["PROTOTIPE OPERASIONAL • DATA DEMO", "OPERATIONAL PROTOTYPE • DEMO DATA", "PROTOTIPE OPERASIONAL • DATA DEMO", "運用プロトタイプ • デモデータ", "运营原型 • 演示数据"],
  ["Kendalikan pengiriman.", "Control shipments.", "Kendalikan pengiriman.", "配送を管理", "管理货运"],
  ["Kenali posisi armada.", "Know where your fleet is.", "Kenali posisi armada.", "車両の位置を確認", "掌握车队位置"],
  ["Satu ruang kerja untuk tim dispatch dan satu aplikasi praktis untuk supir PT Artha Tama Logistik.", "One workspace for dispatch teams and a practical app for Artha Tama Logistik drivers.", "Satu ruang kerja untuk tim dispatch dan satu aplikasi praktis untuk supir PT Artha Tama Logistik.", "配車チーム向けのワークスペースと、運転手向けの便利なアプリです。", "为调度团队提供工作区，并为司机提供便捷应用。"],
  ["Mode demo, belum untuk operasional nyata.", "Demo mode, not for live operations.", "Mode demo, belum untuk operasional nyata.", "デモモード（実運用には未対応）", "演示模式，暂不可用于实际运营。"],
  ["Dashboard komputer untuk peta armada, status DO, pengelolaan perjalanan, laporan, dan pemantauan e-POD serta kendala.", "Desktop dashboard for fleet maps, delivery-order status, trip management, reports, e-POD, and incident monitoring.", "Dashboard komputer untuk peta armada, status DO, pengelolaan perjalanan, laporan, dan pemantauan e-POD serta kendala.", "車両マップ、配送状況、運行管理、レポート、電子受領証、問題を確認できるPCダッシュボードです。", "用于查看车队地图、运单状态、行程管理、报告、电子签收及异常的电脑仪表板。"],
  ["Buka Dashboard Admin", "Open Admin Dashboard", "Buka Dashboard Admin", "管理ダッシュボードを開く", "打开管理员仪表板"],
  ["Aplikasi telepon supir untuk memilih tugas, mengaktifkan lokasi GPS, memperbarui checkpoint, melaporkan kendala/SOS, dan mencatat bukti serah-terima.", "Driver mobile app to select tasks, share GPS, update checkpoints, report incidents/SOS, and record proof of delivery.", "Aplikasi telepon supir untuk memilih tugas, mengaktifkan lokasi GPS, memperbarui checkpoint, melaporkan kendala/SOS, dan mencatat bukti serah-terima.", "運転手が業務を選択し、GPS共有、チェックポイント更新、問題/SOS報告、受領証記録を行うアプリです。", "司机可在此选择任务、共享 GPS、更新检查点、报告异常/SOS 并记录交接凭证。"],
  ["Buka Aplikasi Supir", "Open Driver App", "Buka Aplikasi Supir", "ドライバーアプリを開く", "打开司机应用"],
  ["Halaman baca-saja untuk klien memantau status, estimasi tiba, posisi, dan pembaruan pengiriman tanpa menu operasional admin.", "Read-only client page to monitor shipment status, ETA, location, and updates without admin controls.", "Halaman baca-saja untuk klien memantau status, estimasi tiba, posisi, dan pembaruan pengiriman tanpa menu operasional admin.", "管理者向け操作メニューなしで、配送状況、到着予定、位置、更新情報を確認できる閲覧専用ページです。", "客户只读页面，可查看货运状态、预计到达时间、位置和更新，无管理员操作菜单。"],
  ["Buka Monitoring Klien", "Open Client Monitoring", "Buka Monitoring Klien", "クライアント監視を開く", "打开客户监控"],
  ["Masuk dengan akun klien yang dibuat admin; daftar pengiriman dibatasi per perusahaan.", "Sign in with an admin-created client account; shipments are limited to that company.", "Masuk dengan akun klien yang dibuat admin; daftar pengiriman dibatasi per perusahaan.", "管理者が作成したクライアントアカウントでログインしてください。配送一覧は会社ごとに制限されます。", "使用管理员创建的客户账号登录；货运列表按公司限制。"],
  ["Masuk ke aplikasi", "Sign in to the app", "Masuk ke aplikasi", "アプリにログイン", "登录应用"],
  ["Gunakan ID email dan password yang diberikan administrator. Sistem akan membuka Fleet Command, Driver, atau Client Portal sesuai role akun.", "Use the email and password provided by your administrator. The system opens Fleet Command, Driver, or Client Portal based on your account role.", "Gunakan ID email dan password yang diberikan administrator. Sistem akan membuka Fleet Command, Driver, atau Client Portal sesuai role akun.", "管理者から提供されたメールアドレスとパスワードを使用してください。アカウントの役割に応じて Fleet Command、Driver、Client Portal が開きます。", "使用管理员提供的邮箱和密码。系统将根据账号角色打开 Fleet Command、Driver 或 Client Portal。"],
  ["ID / Email", "ID / Email", "ID / Email", "ID / メールアドレス", "ID / 邮箱"],
  ["Password", "Password", "Password", "パスワード", "密码"],
  ["Tampilkan", "Show", "Tampilkan", "表示", "显示"],
  ["Sembunyikan", "Hide", "Sembunyikan", "非表示", "隐藏"],
  ["Tampilkan password", "Show password", "Tampilkan password", "パスワードを表示", "显示密码"],
  ["Sembunyikan password", "Hide password", "Sembunyikan password", "パスワードを非表示", "隐藏密码"],
  ["Masuk", "Sign in", "Masuk", "ログイン", "登录"],
  ["Kirim tautan reset password", "Send password reset link", "Kirim tautan reset password", "パスワード再設定リンクを送信", "发送密码重置链接"],
  ["← Kembali ke portal aplikasi", "← Back to application portal", "← Kembali ke portal aplikasi", "← アプリポータルに戻る", "← 返回应用门户"],
  ["Keluar", "Sign out", "Keluar", "ログアウト", "退出"],
  ["← Fleet Command", "← Fleet Command", "← Fleet Command", "← Fleet Command", "← Fleet Command"],
  ["MANAJEMEN AKSES", "ACCESS MANAGEMENT", "MANAJEMEN AKSES", "アクセス管理", "访问管理"],
  ["Panduan pembuatan akun", "Account creation guide", "Panduan pembuatan akun", "アカウント作成ガイド", "账号创建指南"],
  ["Proyek tetap pada paket gratis.", "The project remains on the free plan.", "Proyek tetap pada paket gratis.", "プロジェクトは無料プランのままです。", "项目继续使用免费套餐。"],
  ["Pada paket Spark, buat kredensial di Firebase Console. Setelah itu, tetapkan role menggunakan skrip lokal di komputer admin. Password dan service-account key tidak dimasukkan ke halaman ini.", "On the Spark plan, create credentials in Firebase Console, then assign roles using the local script on the admin computer. Do not enter passwords or service-account keys on this page.", "Pada paket Spark, buat kredensial di Firebase Console. Setelah itu, tetapkan role menggunakan skrip lokal di komputer admin. Password dan service-account key tidak dimasukkan ke halaman ini.", "SparkプランではFirebase Consoleで認証情報を作成し、管理者のPCでローカルスクリプトを使って役割を設定します。このページにパスワードやサービスアカウントキーを入力しないでください。", "Spark 套餐下，请在 Firebase Console 创建凭据，然后在管理员电脑上使用本地脚本分配角色。请勿在此页面输入密码或服务账号密钥。"],
  ["Jangan bagikan file service account, password, atau token. Simpan service-account key di luar folder proyek dan gunakan hanya di komputer tepercaya.", "Do not share service-account files, passwords, or tokens. Keep the service-account key outside the project folder and use it only on a trusted computer.", "Jangan bagikan file service account, password, atau token. Simpan service-account key di luar folder proyek dan gunakan hanya di komputer tepercaya.", "サービスアカウントファイル、パスワード、トークンを共有しないでください。サービスアカウントキーはプロジェクト外に保管し、信頼できるPCでのみ使用してください。", "请勿分享服务账号文件、密码或令牌。将服务账号密钥保存在项目文件夹之外，并仅在可信电脑上使用。"],
  ["Di Firebase Console, buka Authentication → Users → Add user. Buat email dan password awal, lalu salin UID akun yang dibuat.", "In Firebase Console, open Authentication → Users → Add user. Create an email and initial password, then copy the new account's UID.", "Di Firebase Console, buka Authentication → Users → Add user. Buat email dan password awal, lalu salin UID akun yang dibuat.", "Firebase Consoleで Authentication → Users → Add user を開きます。メールアドレスと初期パスワードを作成し、アカウントのUIDをコピーします。", "在 Firebase Console 中打开 Authentication → Users → Add user。创建邮箱和初始密码，然后复制新账号的 UID。"],
  ["Di Firebase Console, buka", "In Firebase Console, open", "Di Firebase Console, buka", "Firebase Consoleで開く：", "在 Firebase Console 中打开"],
  [". Buat email dan password awal, lalu salin UID akun yang dibuat.", ". Create an email and initial password, then copy the new account's UID.", ". Buat email dan password awal, lalu salin UID akun yang dibuat.", "。メールアドレスと初期パスワードを作成し、アカウントのUIDをコピーします。", "。创建邮箱和初始密码，然后复制新账号的 UID。"],
  ["Buka PowerShell pada folder", "Open PowerShell in the", "Buka PowerShell pada folder", "フォルダーでPowerShellを開きます：", "在以下文件夹打开 PowerShell："],
  ["Set project dan path service-account key yang memiliki izin Firebase Authentication Admin:", "Set the project and the path to a service-account key with Firebase Authentication Admin permissions:", "Set project dan path service-account key yang memiliki izin Firebase Authentication Admin:", "Firebase Authentication Admin権限を持つサービスアカウントキーのパスとプロジェクトを設定します：", "设置项目及具有 Firebase Authentication Admin 权限的服务账号密钥路径："],
  [". Set project dan path service-account key yang memiliki izin Firebase Authentication Admin:", ". Set the project and the path to a service-account key with Firebase Authentication Admin permissions:", ". Set project dan path service-account key yang memiliki izin Firebase Authentication Admin:", "。Firebase Authentication Admin権限を持つサービスアカウントキーのパスとプロジェクトを設定します：", "。设置项目及具有 Firebase Authentication Admin 权限的服务账号密钥路径："],
  ["Jalankan perintah sesuai role. Nama perusahaan Klien harus sama persis dengan data pengiriman. Nama Driver hanya sebagai nama tampilan:", "Run the command for the required role. The Client company name must exactly match the shipment data. The Driver name is only a display name:", "Jalankan perintah sesuai role. Nama perusahaan Klien harus sama persis dengan data pengiriman. Nama Driver hanya sebagai nama tampilan:", "役割に応じたコマンドを実行します。クライアント会社名は配送データと完全に一致する必要があります。ドライバー名は表示名のみです：", "按角色运行命令。客户公司名称必须与货运数据完全一致。司机名称仅用于显示："],
  ["Untuk admin pertama, gunakan", "For the first admin, use", "Untuk admin pertama, gunakan", "最初の管理者には", "首个管理员请使用"],
  ["yang sama seperti di panduan. Minta pengguna masuk kembali setelah role dipasang agar token akses diperbarui.", "as shown in the guide. Ask the user to sign in again after assigning the role so the access token refreshes.", "yang sama seperti di panduan. Minta pengguna masuk kembali setelah role dipasang agar token akses diperbarui.", "をガイドと同じ手順で使用します。役割を設定した後、アクセストークン更新のため再ログインしてください。", "按指南中的方式操作。分配角色后请用户重新登录，以刷新访问令牌。"],
  ["UID dapat dilihat pada Authentication → Users. Buat akun di Firebase Console, lalu tetapkan custom claims secara lokal melalui Firebase Admin SDK tanpa Cloud Functions.", "Find the UID under Authentication → Users. Create the account in Firebase Console, then assign custom claims locally through the Firebase Admin SDK without Cloud Functions.", "UID dapat dilihat pada Authentication → Users. Buat akun di Firebase Console, lalu tetapkan custom claims secara lokal melalui Firebase Admin SDK tanpa Cloud Functions.", "UIDはAuthentication → Usersで確認できます。Firebase Consoleでアカウントを作成し、Cloud Functionsを使わずFirebase Admin SDKでローカルからカスタムクレームを設定します。", "UID 可在 Authentication → Users 中查看。在 Firebase Console 中创建账号，然后通过 Firebase Admin SDK 在本地设置自定义声明，无需 Cloud Functions。"],
  ["Data kendaraan dan pengiriman yang tampil adalah contoh. Sinkronisasi antargawai perlu proyek Firebase dan aturan akses yang benar. Jangan masukkan data pelanggan, supir, atau pengiriman sungguhan sebelum autentikasi dan keamanan database disiapkan.", "Vehicle and shipment data shown are examples. Cross-device sync requires a Firebase project and correct access rules. Do not enter real customer, driver, or shipment data until authentication and database security are configured.", "Data kendaraan dan pengiriman yang tampil adalah contoh. Sinkronisasi antargawai perlu proyek Firebase dan aturan akses yang benar. Jangan masukkan data pelanggan, supir, atau pengiriman sungguhan sebelum autentikasi dan keamanan database disiapkan.", "表示される車両・配送データはサンプルです。端末間同期にはFirebaseプロジェクトと適切なアクセスルールが必要です。認証とデータベースのセキュリティを設定するまで、実際の顧客・運転手・配送データを入力しないでください。", "显示的车辆和货运数据均为示例。跨设备同步需要 Firebase 项目和正确的访问规则。在配置身份验证和数据库安全前，请勿输入真实客户、司机或货运数据。"],
  ["Data bawaan adalah demo, bukan kendaraan aktif. GPS perangkat baru dibagikan setelah supir memilih tugas dan mengaktifkan izin lokasi.", "Preset data is demo content, not an active vehicle. Device GPS is shared only after a driver selects a task and grants location permission.", "Data bawaan adalah demo, bukan kendaraan aktif. GPS perangkat baru dibagikan setelah supir memilih tugas dan mengaktifkan izin lokasi.", "初期データはデモであり、実際の車両ではありません。運転手が業務を選択し、位置情報を許可した後にのみGPSを共有します。", "预置数据仅为演示，并非运营车辆。司机选择任务并授予定位权限后，设备 GPS 才会共享。"],
  ["Masuk menggunakan akun Driver, lalu masukkan", "Sign in with your Driver account, then enter", "Masuk menggunakan akun Driver, lalu masukkan", "ドライバーアカウントでログインし、次を入力してください：", "使用司机账号登录，然后输入"],
  ["yang diberikan Admin. Kode ini membuka satu tugas dan tidak memerlukan kecocokan nama Driver.", "provided by Admin. This code opens one task and does not require the Driver's name to match.", "yang diberikan Admin. Kode ini membuka satu tugas dan tidak memerlukan kecocokan nama Driver.", "管理者から提供されたコード。このコードで1つの業務を開き、ドライバー名の一致は必要ありません。", "管理员提供的代码。此代码用于打开一个任务，无需匹配司机姓名。"],
  ["Masukkan kode dari Surat Jalan", "Enter the code from the delivery order", "Masukkan kode dari Surat Jalan", "配送伝票のコードを入力", "输入运单中的代码"],
  ["Kode diperlukan", "Code required", "Kode diperlukan", "コードが必要です", "需要代码"],
  ["Trip tidak dimuat dalam daftar. Masukkan kode rahasia yang diberikan Admin untuk membuka tugas.", "Trips are not listed. Enter the private code provided by Admin to open a task.", "Trip tidak dimuat dalam daftar. Masukkan kode rahasia yang diberikan Admin untuk membuka tugas.", "業務は一覧表示されません。管理者から提供された秘密コードを入力してください。", "行程不会列出。请输入管理员提供的专用代码以打开任务。"],
  ["Masuk & Mulai Tugas Trip", "Sign in & Start Trip", "Masuk & Mulai Tugas Trip", "ログインして運行を開始", "登录并开始行程"],
  ["Akses Trip", "Trip Access", "Akses Trip", "業務アクセス", "行程访问"],
  ["Edit Data Armada", "Edit Fleet Data", "Edit Data Armada", "車両データを編集", "编辑车队数据"],
  ["Ganti kode akses Driver", "Replace Driver access code", "Ganti kode akses Driver", "ドライバーアクセスコードを変更", "更换司机访问代码"],
  ["Simpan Perubahan", "Save Changes", "Simpan Perubahan", "変更を保存", "保存更改"],
  ["Sumber Data Armada & Supir", "Fleet & Driver Data Source", "Sumber Data Armada & Supir", "車両・ドライバーデータ", "车队和司机数据来源"],
  ["Pilih dari data Armada & Supir tersimpan", "Select saved fleet & driver data", "Pilih dari data Armada & Supir tersimpan", "保存済みの車両・ドライバーデータから選択", "选择已保存的车队和司机数据"],
  ["Masukkan data custom secara manual", "Enter custom data manually", "Masukkan data custom secara manual", "カスタムデータを手動入力", "手动输入自定义数据"],
  ["Armada terdaftar", "Registered fleet", "Armada terdaftar", "登録済み車両", "已登记车队"],
  ["Pilih armada dan supir", "Select a vehicle and driver", "Pilih armada dan supir", "車両とドライバーを選択", "选择车辆和司机"],
  ["Data terpilih disalin ke DO ini; mode manual tidak mengubah direktori armada.", "Selected data is copied to this DO; manual mode does not change the fleet directory.", "Data terpilih disalin ke DO ini; mode manual tidak mengubah direktori armada.", "選択したデータはこのDOにコピーされます。手動モードでは車両一覧は変更されません。", "所选数据会复制到此 DO；手动模式不会更改车队目录。"],
  ["Pilih titik muat di peta", "Choose loading point on map", "Pilih titik muat di peta", "地図で積込地点を選択", "在地图上选择装货点"],
  ["Buka Rute GPS ke Titik Tujuan", "Open GPS Route to Destination", "Buka Rute GPS ke Titik Tujuan", "目的地までのGPSルートを開く", "打开前往目的地的 GPS 路线"],
  ["Gunakan lokasi GPS HP dan titik muat, titik tambahan, serta tujuan yang ditentukan Admin. Rute dibuka di Google Maps.", "Uses phone GPS and the loading point, stops, and destination set by Admin. The route opens in Google Maps.", "Gunakan lokasi GPS HP dan titik muat, titik tambahan, serta tujuan yang ditentukan Admin. Rute dibuka di Google Maps.", "携帯電話のGPSと管理者が設定した積込地点、経由地点、目的地を使用します。Google マップでルートを開きます。", "使用手机 GPS 以及管理员设置的装货点、中途点和目的地。路线将在 Google 地图中打开。"],
  ["Hub Utama PT Artha Tama Logistik", "Main Hub — PT Artha Tama Logistik", "Hub Utama PT Artha Tama Logistik", "PT Artha Tama Logistik メイン拠点", "PT Artha Tama Logistik 主枢纽"],
  ["Dispatch Ops:", "Dispatch Ops:", "Dispatch Ops:", "配車オペレーション：", "调度运营："],
  ["GPS BELUM AKTIF", "GPS INACTIVE", "GPS BELUM AKTIF", "GPS未起動", "GPS 未启用"],
  ["Cloud Sync OK", "Cloud Sync OK", "Cloud Sync OK", "クラウド同期OK", "云同步正常"],
  ["Situs hanya menampilkan data", "This site displays data", "Situs hanya menampilkan data", "このサイトはデータを表示するだけです", "此网站仅显示数据"],
  ["PERUSAHAAN", "COMPANY", "PERUSAHAAN", "会社", "公司"],
  ["MONITORING PENGIRIMAN", "SHIPMENT MONITORING", "MONITORING PENGIRIMAN", "配送状況", "货运监控"],
  ["Perjalanan kiriman Anda,", "Your shipment's journey,", "Perjalanan kiriman Anda,", "お客様の貨物の動きを", "您的货运轨迹，"],
  ["terpantau langsung.", "tracked live.", "terpantau langsung.", "リアルタイムで確認。", "实时掌握。"],
  ["Lihat status perjalanan, estimasi tiba, dan pembaruan pengiriman untuk perusahaan yang ditautkan ke akun Anda.", "View trip status, estimated arrival, and shipment updates for the company linked to your account.", "Lihat status perjalanan, estimasi tiba, dan pembaruan pengiriman untuk perusahaan yang ditautkan ke akun Anda.", "アカウントに紐づく会社の運行状況、到着予定、配送更新を確認できます。", "查看与您账号关联公司的行程状态、预计到达时间和货运更新。"],
  ["Akses terbatas:", "Restricted access:", "Akses terbatas:", "アクセス制限：", "受限访问："],
  ["Keluar akun", "Sign out", "Keluar akun", "アカウントからログアウト", "退出账号"],
  ["Posisi pengiriman", "Shipment location", "Posisi pengiriman", "配送位置", "货运位置"],
  ["Dalam perjalanan", "In transit", "Dalam perjalanan", "輸送中", "运输中"],
  ["Proses bongkar", "Unloading", "Proses bongkar", "荷下ろし中", "卸货中"],
  ["Kendala", "Issue", "Kendala", "問題", "异常"],
  ["Selesai / standby", "Completed / standby", "Selesai / standby", "完了 / 待機中", "已完成 / 待命"],
  ["Pengiriman klien", "Client shipments", "Pengiriman klien", "クライアントの配送", "客户货运"],
  ["Detail perjalanan", "Trip details", "Detail perjalanan", "運行詳細", "行程详情"],
  ["Status dan riwayat pembaruan", "Status and update history", "Status dan riwayat pembaruan", "ステータスと更新履歴", "状态和更新记录"],
  ["Pilih pengiriman pada daftar untuk melihat detail perjalanannya.", "Select a shipment from the list to see its trip details.", "Pilih pengiriman pada daftar untuk melihat detail perjalanannya.", "一覧から配送を選択すると詳細を確認できます。", "从列表中选择货运以查看行程详情。"],
  ["Fleet Command Center", "Fleet Command Center", "Fleet Command Center", "Fleet Command Center", "Fleet Command Center"],
  ["Live Monitoring & Peta", "Live Monitoring & Map", "Live Monitoring & Peta", "ライブ監視と地図", "实时监控与地图"],
  ["Daftar Pengiriman & DO", "Shipments & Delivery Orders", "Daftar Pengiriman & DO", "配送一覧と配送伝票", "货运与运单列表"],
  ["Data Armada & Supir", "Fleet & Driver Data", "Data Armada & Supir", "車両・運転手データ", "车队与司机数据"],
  ["Laporan & Analitik", "Reports & Analytics", "Laporan & Analitik", "レポートと分析", "报告与分析"],
  ["Legenda Status Armada", "Fleet Status Legend", "Legenda Status Armada", "車両ステータス凡例", "车队状态图例"],
  ["Buat Pengiriman / DO Baru", "Create Shipment / New DO", "Buat Pengiriman / DO Baru", "配送 / 新規伝票を作成", "创建货运 / 新运单"],
  ["Kelola Akun", "Manage Accounts", "Kelola Akun", "アカウント管理", "管理账号"],
  ["Simulasi", "Simulation", "Simulasi", "シミュレーション", "模拟"],
  ["GPS HP", "Phone GPS", "GPS HP", "スマートフォンGPS", "手机 GPS"],
  ["GPS HP belum diaktifkan", "Phone GPS is not enabled", "GPS HP belum diaktifkan", "スマートフォンGPSは未有効", "手机 GPS 尚未启用"],
  ["Belum ada lokasi GPS", "No GPS location yet", "Belum ada lokasi GPS", "GPS位置情報がありません", "暂无 GPS 位置"],
  ["Ketuk", "Tap", "Ketuk", "タップ", "点击"],
  ["Kecepatan:", "Speed:", "Kecepatan:", "速度：", "速度："],
  ["Jalan", "Start", "Jalan", "開始", "开始"],
  ["Ganti Trip / Supir", "Change Trip / Driver", "Ganti Trip / Supir", "運行 / 運転手を変更", "更换行程 / 司机"],
  ["Pusatkan ke Posisi Truk", "Center on truck location", "Pusatkan ke Posisi Truk", "トラック位置に移動", "定位到卡车位置"],
  ["Status belum tersedia", "Status unavailable", "Status belum tersedia", "ステータス情報なし", "暂无状态"],
  ["Memuat daftar pengiriman…", "Loading shipment list…", "Memuat daftar pengiriman…", "配送一覧を読み込み中…", "正在加载货运列表…"],
  ["Memeriksa akun…", "Checking account…", "Memeriksa akun…", "アカウントを確認中…", "正在检查账号…"],
  ["Memeriksa konfigurasi sinkronisasi.", "Checking sync configuration.", "Memeriksa konfigurasi sinkronisasi.", "同期設定を確認中です。", "正在检查同步配置。"],
  ["Menunggu pengiriman akun klien.", "Waiting for client shipments.", "Menunggu pengiriman akun klien.", "クライアントの配送を待っています。", "正在等待客户货运。"],
  ["MENYIAPKAN", "INITIALIZING", "MENYIAPKAN", "準備中", "准备中"],
  ["Dalam Perjalanan", "In Transit", "Dalam Perjalanan", "輸送中", "运输中"],
  ["Selesai", "Completed", "Selesai", "完了", "已完成"],
  ["Siap", "Ready", "Siap", "準備完了", "就绪"],
  ["Email atau password salah.", "Incorrect email or password.", "Email atau password salah.", "メールアドレスまたはパスワードが違います。", "邮箱或密码错误。"],
  ["Format email tidak valid.", "Invalid email format.", "Format email tidak valid.", "メールアドレスの形式が正しくありません。", "邮箱格式无效。"],
  ["Terlalu banyak percobaan. Coba kembali nanti.", "Too many attempts. Try again later.", "Terlalu banyak percobaan. Coba kembali nanti.", "試行回数が多すぎます。しばらくしてから再試行してください。", "尝试次数过多，请稍后重试。"],
  ["Koneksi gagal. Periksa jaringan lalu coba lagi.", "Connection failed. Check your network and try again.", "Koneksi gagal. Periksa jaringan lalu coba lagi.", "接続に失敗しました。ネットワークを確認して再試行してください。", "连接失败，请检查网络后重试。"],
  ["Login gagal.", "Sign-in failed.", "Login gagal.", "ログインに失敗しました。", "登录失败。"],
  ["Sesi tidak valid atau role tidak sesuai. Masuk dengan akun yang benar.", "Session invalid or role mismatch. Sign in with the correct account.", "Sesi tidak valid atau role tidak sesuai. Masuk dengan akun yang benar.", "セッションが無効、または役割が一致しません。正しいアカウントでログインしてください。", "会话无效或角色不匹配。请使用正确账号登录。"],
  ["Masukkan email akun terlebih dahulu.", "Enter your account email first.", "Masukkan email akun terlebih dahulu.", "先にアカウントのメールアドレスを入力してください。", "请先输入账号邮箱。"],
  ["Jika akun terdaftar, tautan reset password akan dikirim ke email tersebut.", "If the account exists, a password reset link will be sent to that email.", "Jika akun terdaftar, tautan reset password akan dikirim ke email tersebut.", "アカウントが登録されている場合、パスワード再設定リンクをメールで送信します。", "如果账号已注册，密码重置链接将发送至该邮箱。"],
  ["Tidak dapat mengirim tautan reset password.", "Could not send the password reset link.", "Tidak dapat mengirim tautan reset password.", "パスワード再設定リンクを送信できません。", "无法发送密码重置链接。"],
  ["ADMINISTRASI AKUN", "ACCOUNT ADMINISTRATION", "ADMINISTRASI AKUN", "アカウント管理", "账号管理"],
  ["Portal aplikasi", "Application portal", "Portal aplikasi", "アプリポータル", "应用门户"],
  ["APLIKASI DRIVER ARTALOG", "ARTALOG DRIVER APP", "APLIKASI DRIVER ARTALOG", "ARTALOG 運転手アプリ", "ARTALOG 司机应用"],
  ["Contoh: TRIP-9550 atau DO-ATL-...", "Example: TRIP-9550 or DO-ATL-...", "Contoh: TRIP-9550 atau DO-ATL-...", "例：TRIP-9550 または DO-ATL-...", "示例：TRIP-9550 或 DO-ATL-..."],
  ["5 Trip", "5 Trips", "5 Trip", "5件の運行", "5 个行程"],
  ["Status dan riwayat pembaruan", "Status and update history", "Status dan riwayat pembaruan", "ステータスと更新履歴", "状态和更新记录"],
  ["MENYIAPKAN", "INITIALIZING", "MENYIAPKAN", "準備中", "准备中"],
  ["Memuat tanggal...", "Loading date...", "Memuat tanggal...", "日付を読み込み中...", "正在加载日期..."],
  ["Menu Navigasi", "Navigation Menu", "Menu Navigasi", "ナビゲーションメニュー", "导航菜单"],
  ["Command Menu", "Command Menu", "Command Menu", "コマンドメニュー", "指挥菜单"],
  ["DEMO • DATA CONTOH", "DEMO • SAMPLE DATA", "DEMO • DATA CONTOH", "デモ • サンプルデータ", "演示 • 示例数据"],
  ["SIMULASI GPS: PAUSE", "GPS SIMULATION: PAUSED", "SIMULASI GPS: PAUSE", "GPSシミュレーション：一時停止", "GPS 模拟：已暂停"],
  ["Fleet Command", "Fleet Command", "Fleet Command", "Fleet Command", "Fleet Command"],
  ["Kembali ke portal aplikasi", "Back to application portal", "Kembali ke portal aplikasi", "アプリポータルに戻る", "返回应用门户"],
  ["Sesi admin tidak ditemukan.", "Admin session not found.", "Sesi admin tidak ditemukan.", "管理者セッションが見つかりません。", "未找到管理员会话。"],
  ["Pilih aplikasi", "Choose an app", "Pilih aplikasi", "アプリを選択", "选择应用"],
  ["GPS memerlukan izin lokasi dan situs HTTPS. Pelacakan latar belakang dapat dibatasi oleh sistem operasi ponsel.", "GPS requires location permission and an HTTPS site. Background tracking may be limited by the phone's operating system.", "GPS memerlukan izin lokasi dan situs HTTPS. Pelacakan latar belakang dapat dibatasi oleh sistem operasi ponsel.", "GPSには位置情報の許可とHTTPSサイトが必要です。バックグラウンド追跡は端末のOSによって制限される場合があります。", "GPS 需要定位权限和 HTTPS 网站。后台跟踪可能受手机操作系统限制。"],
  ["Akun Klien hanya membaca pengiriman yang ditautkan ke nama perusahaannya. Pembatasan ini diperiksa oleh Firestore Rules, bukan oleh pilihan di halaman. Pastikan Firestore Rules dan role akun sudah disiapkan sebelum memakai data nyata.", "Client accounts can only read shipments linked to their company name. Firestore Rules enforce this restriction, not page settings. Ensure Firestore Rules and account roles are configured before using real data.", "Akun Klien hanya membaca pengiriman yang ditautkan ke nama perusahaannya. Pembatasan ini diperiksa oleh Firestore Rules, bukan oleh pilihan di halaman. Pastikan Firestore Rules dan role akun sudah disiapkan sebelum memakai data nyata.", "クライアントアカウントは会社名に紐づく配送のみ閲覧できます。この制限はページ設定ではなくFirestore Rulesで適用されます。実データを使う前にFirestore Rulesとアカウント権限を設定してください。", "客户账号只能读取关联到其公司名称的货运。此限制由 Firestore Rules 强制执行，而非页面设置。使用真实数据前，请先配置 Firestore Rules 和账号角色。"],
  ["Backup Data", "Back Up Data", "Backup Data", "データをバックアップ", "备份数据"],
  ["Unduh backup Firestore", "Download Firestore backup", "Unduh backup Firestore", "Firestoreバックアップをダウンロード", "下载 Firestore 备份"],
  ["Backup data bulanan", "Monthly data backup", "Backup data bulanan", "月次データバックアップ", "每月数据备份"],
  ["Pengingat ini tampil saat Admin membuka dashboard setiap bulan.", "This reminder appears when an Admin opens the dashboard each month.", "Pengingat ini tampil saat Admin membuka dashboard setiap bulan.", "毎月、管理者がダッシュボードを開いたときにこの通知が表示されます。", "管理员每月打开仪表板时会看到此提醒。"],
  ["Unduh salinan JSON seluruh koleksi Firestore ARTALOG: pengiriman (termasuk Recycle Bin dan e-POD), armada, peringatan, dan perusahaan.", "Download a JSON copy of all ARTALOG Firestore collections: shipments (including Recycle Bin and e-POD), fleet, alerts, and companies.", "Unduh salinan JSON seluruh koleksi Firestore ARTALOG: pengiriman (termasuk Recycle Bin dan e-POD), armada, peringatan, dan perusahaan.", "ARTALOGのFirestoreコレクション（Recycle Binとe-PODを含む配送、車両、アラート、会社）のJSONコピーをダウンロードします。", "下载 ARTALOG 所有 Firestore 集合的 JSON 副本：货运（包括回收站和电子签收）、车队、警报和公司。"],
  ["Backup berisi data pelanggan, lokasi, foto, dan tanda tangan. Simpan file dengan aman. Akun Firebase Authentication dan password tidak termasuk.", "The backup contains customer data, locations, photos, and signatures. Store the file securely. Firebase Authentication accounts and passwords are not included.", "Backup berisi data pelanggan, lokasi, foto, dan tanda tangan. Simpan file dengan aman. Akun Firebase Authentication dan password tidak termasuk.", "バックアップには顧客データ、位置情報、写真、署名が含まれます。ファイルを安全に保管してください。Firebase Authenticationのアカウントとパスワードは含まれません。", "备份包含客户数据、位置、照片和签名。请妥善保管文件。不包含 Firebase Authentication 账号和密码。"],
  ["Backup dibuat hanya saat tombol ditekan, menggunakan kuota pembacaan Firestore, dan diunduh ke perangkat ini. Browser tidak menjalankan backup saat dashboard tertutup.", "The backup is created only when the button is pressed, uses Firestore read quota, and downloads to this device. The browser cannot back up while the dashboard is closed.", "Backup dibuat hanya saat tombol ditekan, menggunakan kuota pembacaan Firestore, dan diunduh ke perangkat ini. Browser tidak menjalankan backup saat dashboard tertutup.", "バックアップはボタンを押したときのみ作成され、Firestoreの読み取り枠を使用してこの端末にダウンロードされます。ダッシュボードを閉じている間、ブラウザーはバックアップを実行しません。", "只有按下按钮时才会创建备份，使用 Firestore 读取配额并下载到此设备。仪表板关闭时，浏览器不会执行备份。"],
  ["Ingatkan nanti", "Remind me later", "Ingatkan nanti", "後で通知", "稍后提醒"],
  ["Unduh backup JSON", "Download JSON backup", "Unduh backup JSON", "JSONバックアップをダウンロード", "下载 JSON 备份"],
  ["Data pengiriman akan tampil setelah sinkronisasi tersambung dan perusahaan dipilih.", "Shipments will appear after sync connects and a company is selected.", "Data pengiriman akan tampil setelah sinkronisasi tersambung dan perusahaan dipilih.", "同期が接続され会社が選択されると配送が表示されます。", "同步连接并选择公司后，货运数据将显示。"]
];

const catalog = Object.fromEntries(rows.map(([source, en, id, ja, zh]) => [
  source,
  { en, id, ja, zh }
]));
const languageNames = { en: "English", id: "Indonesia", ja: "日本語", zh: "中文" };
const textSources = new WeakMap();
const attributeSources = new WeakMap();
let activeLanguage = "en";
let sourceTitle = document.title;
let renderedTitle = document.title;

function getLanguage() {
  try {
    const stored = localStorage.getItem("artalog_lang");
    return Object.prototype.hasOwnProperty.call(languageNames, stored) ? stored : "en";
  } catch (error) {
    console.warn("Fleet language preference could not be read:", error);
    return "en";
  }
}

function translated(source, language) {
  const phrase = source.trim();
  const translation = catalog[phrase] && catalog[phrase][language];
  if (!translation) return source;
  const start = source.indexOf(phrase);
  return source.slice(0, start) + translation + source.slice(start + phrase.length);
}

function translateTextNode(node) {
  const current = node.nodeValue;
  const previous = textSources.get(node);
  const source = previous && current === previous.rendered ? previous.source : current;
  const rendered = translated(source, activeLanguage);
  textSources.set(node, { source, rendered });
  if (rendered !== current) node.nodeValue = rendered;
}

function translateAttributes(element) {
  const tracked = attributeSources.get(element) || {};
  for (const name of ["placeholder", "title", "aria-label"]) {
    if (!element.hasAttribute(name)) continue;
    const current = element.getAttribute(name);
    const previous = tracked[name];
    const source = previous && current === previous.rendered ? previous.source : current;
    const rendered = translated(source, activeLanguage);
    tracked[name] = { source, rendered };
    if (rendered !== current) element.setAttribute(name, rendered);
  }
  attributeSources.set(element, tracked);
}

function translateTree(root) {
  if (root.nodeType === Node.TEXT_NODE) {
    if (root.parentElement && !["SCRIPT", "STYLE", "NOSCRIPT", "TITLE"].includes(root.parentElement.tagName)) translateTextNode(root);
    return;
  }
  if (root.nodeType !== Node.ELEMENT_NODE && root.nodeType !== Node.DOCUMENT_NODE) return;
  if (root.nodeType === Node.ELEMENT_NODE && root.hasAttribute("data-language-picker")) return;
  const walker = document.createTreeWalker(root, NodeFilter.SHOW_ELEMENT | NodeFilter.SHOW_TEXT);
  let node;
  while ((node = walker.nextNode())) {
    if (node.nodeType === Node.ELEMENT_NODE) {
      if (node.hasAttribute("data-language-picker") || node.closest("[data-language-picker]")) continue;
      translateAttributes(node);
      continue;
    }
    if (!node.parentElement || node.parentElement.closest("[data-language-picker]") || ["SCRIPT", "STYLE", "NOSCRIPT", "TITLE"].includes(node.parentElement.tagName)) continue;
    translateTextNode(node);
  }
  if (root.nodeType === Node.DOCUMENT_NODE) {
    if (document.title !== renderedTitle) sourceTitle = document.title;
    renderedTitle = translated(sourceTitle, activeLanguage);
    document.title = renderedTitle;
  }
}

function setLanguage(language) {
  if (!Object.prototype.hasOwnProperty.call(languageNames, language)) return;
  activeLanguage = language;
  document.documentElement.lang = language;
  try {
    localStorage.setItem("artalog_lang", language);
  } catch (error) {
    console.warn("Fleet language preference could not be saved:", error);
  }
  document.querySelectorAll("[data-language-picker] select").forEach((select) => {
    select.value = language;
  });
  translateTree(document);
}

function initializeLanguagePicker() {
  const mounts = [...document.querySelectorAll("[data-language-picker]")];
  if (!mounts.length) return;
  activeLanguage = getLanguage();
  for (const mount of mounts) {
    const select = document.createElement("select");
    select.className = "fleet-language-select";
    select.setAttribute("aria-label", "Language");
    for (const [value, label] of Object.entries(languageNames)) {
      const option = document.createElement("option");
      option.value = value;
      option.textContent = label;
      select.appendChild(option);
    }
    select.value = activeLanguage;
    select.addEventListener("change", () => setLanguage(select.value));
    mount.appendChild(select);
  }
  document.documentElement.lang = activeLanguage;
  translateTree(document);
  const observer = new MutationObserver((changes) => {
    for (const change of changes) {
      if (change.type === "characterData") translateTextNode(change.target);
      else if (change.type === "attributes") translateAttributes(change.target);
      else change.addedNodes.forEach(translateTree);
    }
  });
  observer.observe(document.body, { childList: true, characterData: true, attributes: true, attributeFilter: ["placeholder", "title", "aria-label"], subtree: true });
}

const style = document.createElement("style");
style.textContent = `
  [data-language-picker]{display:flex;align-items:center}
  .fleet-language-select{min-height:32px;max-width:112px;padding:0 8px;border:1px solid #94a3b8;border-radius:8px;background:#fff;color:#1e293b;font:600 11px/1.2 Inter,"Segoe UI",Arial,sans-serif}
  .fleet-language-dark .fleet-language-select{background:#1e293b;color:#f8fafc;border-color:#475569}
`;
document.head.appendChild(style);
initializeLanguagePicker();
