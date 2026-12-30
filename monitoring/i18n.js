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
  ["Detail Muatan", "Cargo Details", "Detail Muatan", "貨物詳細", "货物详情"],
  ["Detail Barang & Muatan", "Cargo & Item Details", "Detail Barang & Muatan", "貨物・品目詳細", "货物与物品详情"],
  ["Detail barang dan muatan", "Cargo and item details", "Detail barang dan muatan", "貨物と品目の詳細", "货物和物品详情"],
  ["MANIFEST PENGIRIMAN", "SHIPMENT MANIFEST", "MANIFEST PENGIRIMAN", "配送マニフェスト", "货运清单"],
  ["Pilih satu pengiriman untuk melihat detail muatannya. DO lama tanpa rincian item tetap menampilkan deskripsi muatan.", "Select a shipment to view its cargo details. Legacy DOs without item details still show the cargo description.", "Pilih satu pengiriman untuk melihat detail muatannya. DO lama tanpa rincian item tetap menampilkan deskripsi muatan.", "配送を選択すると貨物詳細を表示します。明細のない旧DOは貨物説明を表示します。", "选择一笔货运以查看货物详情。没有物品明细的旧 DO 仍会显示货物描述。"],
  ["DO dipilih", "Selected DO", "DO dipilih", "選択中のDO", "已选 DO"],
  ["Pilih pengiriman", "Select shipment", "Pilih pengiriman", "配送を選択", "选择货运"],
  ["Pilih pengiriman untuk melihat muatan...", "Select a shipment to view cargo...", "Pilih pengiriman untuk melihat muatan...", "貨物を表示する配送を選択...", "选择货运以查看货物..."],
  ["Pilih pengiriman untuk melihat detail muatan.", "Select a shipment to view its cargo details.", "Pilih pengiriman untuk melihat detail muatan.", "貨物詳細を表示する配送を選択してください。", "请选择一笔货运以查看货物详情。"],
  ["Pilih satu DO dari daftar. Filter tanggal pada DO lama mengikuti bulan yang tercantum di nomor DO.", "Choose a DO from the list. Date filters for legacy DOs use the month in the DO number.", "Pilih satu DO dari daftar. Filter tanggal pada DO lama mengikuti bulan yang tercantum di nomor DO.", "一覧からDOを選択してください。旧DOの日付フィルターにはDO番号の月を使用します。", "请从列表中选择一个 DO。旧 DO 的日期筛选使用 DO 编号中的月份。"],
  ["Pilih satu DO untuk menampilkan rincian muatannya.", "Choose a DO to show its cargo details.", "Pilih satu DO untuk menampilkan rincian muatannya.", "貨物詳細を表示するDOを選択してください。", "选择一个 DO 以显示货物详情。"],
  ["Belum ada pengiriman dipilih. Pilih DO dari daftar untuk menampilkan rincian muatannya.", "No shipment is selected. Choose a DO from the list to show its cargo details.", "Belum ada pengiriman dipilih. Pilih DO dari daftar untuk menampilkan rincian muatannya.", "配送が選択されていません。一覧からDOを選択して貨物詳細を表示してください。", "尚未选择货运。请从列表中选择一个 DO 以显示货物详情。"],
  ["Daftar pengiriman", "Shipment list", "Daftar pengiriman", "配送一覧", "货运列表"],
  ["Tanggal DO", "DO date", "Tanggal DO", "DO日付", "DO 日期"],
  ["Tanggal DO dari", "DO date from", "Tanggal DO dari", "DO日付（開始）", "DO 日期起"],
  ["Tanggal DO sampai", "DO date to", "Tanggal DO sampai", "DO日付（終了）", "DO 日期止"],
  ["DO baru difilter berdasarkan tanggal dibuat. Untuk DO lama yang belum menyimpan tanggal, filter memakai bulan pada nomor DO.", "New DOs are filtered by creation date. Legacy DOs without a saved date use the month in the DO number.", "DO baru difilter berdasarkan tanggal dibuat. Untuk DO lama yang belum menyimpan tanggal, filter memakai bulan pada nomor DO.", "新しいDOは作成日で絞り込みます。日付が保存されていない旧DOにはDO番号の月を使用します。", "新 DO 按创建日期筛选。没有保存日期的旧 DO 使用 DO 编号中的月份。"],
  ["Tanggal DO tidak tersedia", "DO date unavailable", "Tanggal DO tidak tersedia", "DO日付はありません", "DO 日期不可用"],
  ["Deskripsi muatan tersedia", "Cargo description available", "Deskripsi muatan tersedia", "貨物説明あり", "货物描述可用"],
  ["Belum ada rincian barang", "No item details yet", "Belum ada rincian barang", "品目詳細はありません", "暂无物品详情"],
  ["Manifest untuk DO terpilih.", "Manifest for the selected DO.", "Manifest untuk DO terpilih.", "選択したDOのマニフェストです。", "所选 DO 的货物清单。"],
  ["Tidak ada pengiriman yang cocok dengan filter.", "No shipments match the filters.", "Tidak ada pengiriman yang cocok dengan filter.", "条件に一致する配送はありません。", "没有符合筛选条件的货运。"],
  ["Baris barang", "Item lines", "Baris barang", "品目行", "物品行"],
  ["baris barang terstruktur", "structured item lines", "baris barang terstruktur", "構造化品目行", "结构化物品行"],
  ["Total unit", "Total units", "Total unit", "合計数量", "总件数"],
  ["Pengiriman aktif", "Active shipments", "Pengiriman aktif", "進行中の配送", "进行中的货运"],
  ["Pengiriman selesai", "Completed shipments", "Pengiriman selesai", "完了した配送", "已完成货运"],
  ["Semua status", "All statuses", "Semua status", "すべての状況", "所有状态"],
  ["Cari DO, barang, SKU, atau tujuan", "Search DO, item, SKU, or destination", "Cari DO, barang, SKU, atau tujuan", "DO・品目・SKU・目的地を検索", "搜索 DO、物品、SKU 或目的地"],
  ["Filter status muatan", "Filter cargo status", "Filter status muatan", "貨物状況で絞り込む", "筛选货物状态"],
  ["Filter perusahaan muatan", "Filter cargo company", "Filter perusahaan muatan", "貨物会社で絞り込む", "筛选货物公司"],
  ["Cari DO, barang, SKU, atau tujuan...", "Search DO, item, SKU, or destination...", "Cari DO, barang, SKU, atau tujuan...", "DO・品目・SKU・目的地を検索...", "搜索 DO、物品、SKU 或目的地..."],
  ["Semua perusahaan", "All companies", "Semua perusahaan", "すべての会社", "所有公司"],
  ["DO & status", "DO & status", "DO & status", "DOと状況", "DO 与状态"],
  ["Pengirim / penerima", "Shipper / consignee", "Pengirim / penerima", "荷送人 / 荷受人", "发货方 / 收货方"],
  ["Barang / SKU", "Item / SKU", "Barang / SKU", "品目 / SKU", "物品 / SKU"],
  ["Jumlah", "Quantity", "Jumlah", "数量", "数量"],
  ["Berat", "Weight", "Berat", "重量", "重量"],
  ["Rute", "Route", "Rute", "ルート", "路线"],
  ["Pengirim:", "Shipper:", "Pengirim:", "荷送人：", "发货方："],
  ["Penerima:", "Consignee:", "Penerima:", "荷受人：", "收货方："],
  ["Pengirim", "Shipper", "Pengirim", "荷送人", "发货方"],
  ["Penerima", "Consignee", "Penerima", "荷受人", "收货方"],
  ["Berat muatan", "Cargo weight", "Berat muatan", "貨物重量", "货物重量"],
  ["Inventaris", "Inventory", "Inventaris", "在庫", "库存"],
  ["Rincian barang terstruktur belum tersedia.", "Structured item details are not available.", "Rincian barang terstruktur belum tersedia.", "品目の詳細情報はありません。", "暂无结构化物品详情。"],
  ["Belum ada deskripsi muatan.", "No cargo description is available.", "Belum ada deskripsi muatan.", "貨物の説明はありません。", "暂无货物描述。"],
  ["Rincian muatan belum tersedia", "Cargo details are not available", "Rincian muatan belum tersedia", "貨物詳細はありません", "暂无货物详情"],
  ["Tidak ada muatan yang cocok dengan filter.", "No cargo matches the selected filters.", "Tidak ada muatan yang cocok dengan filter.", "条件に一致する貨物はありません。", "没有符合筛选条件的货物。"],
  ["Belum ada pengiriman untuk ditampilkan.", "There are no shipments to display.", "Belum ada pengiriman untuk ditampilkan.", "表示する配送はありません。", "暂无可显示的货运。"],
  ["Inbound WMS · masuk ke gudang ARTALOG", "WMS inbound · received at ARTALOG warehouse", "Inbound WMS · masuk ke gudang ARTALOG", "WMS入庫 · ARTALOG倉庫で受領", "WMS 入库 · 到达 ARTALOG 仓库"],
  ["Outbound WMS · keluar dari gudang ARTALOG", "WMS outbound · dispatched from ARTALOG warehouse", "Outbound WMS · keluar dari gudang ARTALOG", "WMS出庫 · ARTALOG倉庫から出荷", "WMS 出库 · 从 ARTALOG 仓库发出"],
  ["Outbound WMS", "WMS outbound", "Outbound WMS", "WMS出庫", "WMS 出库"],
  ["Manifest saja · stok tidak berubah", "Manifest only · stock unchanged", "Manifest saja · stok tidak berubah", "マニフェストのみ · 在庫は変動しません", "仅货运清单 · 库存不变"],
  ["Rincian muatan akan tampil setelah sinkronisasi tersambung.", "Cargo details will appear after sync connects.", "Rincian muatan akan tampil setelah sinkronisasi tersambung.", "同期後に貨物詳細が表示されます。", "同步连接后将显示货物详情。"],
  ["Pilih pengiriman untuk melihat barang dan jumlah muatannya.", "Select a shipment to view its cargo and quantities.", "Pilih pengiriman untuk melihat barang dan jumlah muatannya.", "配送を選択すると貨物と数量を確認できます。", "选择货运以查看货物和数量。"],
  ["Pantau barang dalam setiap pengiriman.", "Track the cargo in every shipment.", "Pantau barang dalam setiap pengiriman.", "各配送の貨物を確認できます。", "查看每笔货运的货物。"],
  ["Lihat manifest, jumlah, SKU, berat, dan pihak terkait untuk pengiriman yang dapat diakses akun Anda.", "View manifests, quantities, SKUs, weights, and parties for shipments your account can access.", "Lihat manifest, jumlah, SKU, berat, dan pihak terkait untuk pengiriman yang dapat diakses akun Anda.", "アカウントでアクセスできる配送のマニフェスト、数量、SKU、重量、関係者を確認できます。", "查看账号可访问货运的清单、数量、SKU、重量和相关方。"],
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

const clientRows = [
  ["Portal Klien — ARTALOG", "Client Portal — ARTALOG", "Portal Klien — ARTALOG", "クライアントポータル — ARTALOG", "ARTALOG 客户门户"],
  ["Akses khusus klien", "Client access only", "Akses khusus klien", "クライアント専用アクセス", "客户专属入口"],
  ["Satu portal untuk", "One portal for", "Satu portal untuk", "ひとつのポータルで", "一个门户，连接"],
  ["gudang dan armada", "warehouse and fleet services", "gudang dan armada", "倉庫と車両サービス", "仓储与车队服务"],
  ["Anda.", "— all in one place.", "Anda.", "をご利用いただけます。", "为您提供服务。"],
  ["Pilih layanan ARTALOG yang ingin Anda buka. Gunakan akun Klien terdaftar untuk melihat informasi perusahaan Anda di WMS atau memantau perjalanan pengiriman di Fleet Monitoring.", "Choose an ARTALOG service. Use your registered Client account to view your company information in WMS or track deliveries in Fleet Monitoring.", "Pilih layanan ARTALOG yang ingin Anda buka. Gunakan akun Klien terdaftar untuk melihat informasi perusahaan Anda di WMS atau memantau perjalanan pengiriman di Fleet Monitoring.", "利用するARTALOGサービスを選択してください。登録済みのクライアントアカウントで、WMSの会社情報やFleet Monitoringの配送状況を確認できます。", "请选择要使用的 ARTALOG 服务。使用已注册的客户账号查看 WMS 公司信息或在 Fleet Monitoring 跟踪货运。"],
  ["Modul Gudang", "WAREHOUSE MODULE", "Modul Gudang", "倉庫モジュール", "仓储模块"],
  ["WMS Klien", "Client WMS", "WMS Klien", "クライアント向けWMS", "客户 WMS"],
  ["Warehouse Management System", "Warehouse Management System", "Warehouse Management System", "倉庫管理システム", "仓库管理系统"],
  ["Pantau stok dan ringkasan barang", "View stock and inventory summaries", "Pantau stok dan ringkasan barang", "在庫と商品概要を確認", "查看库存和商品摘要"],
  ["Lihat opname yang sudah diterapkan", "View applied stocktakes", "Lihat opname yang sudah diterapkan", "適用済みの棚卸結果を確認", "查看已应用的盘点结果"],
  ["Akses tagihan dan invoice perusahaan", "Access company bills and invoices", "Akses tagihan dan invoice perusahaan", "会社の請求と請求書を確認", "查看公司账单和发票"],
  ["Login ke WMS", "Sign in to WMS", "Login ke WMS", "WMSにログイン", "登录 WMS"],
  ["Modul Armada", "FLEET MODULE", "Modul Armada", "車両モジュール", "车队模块"],
  ["Monitoring perjalanan pengiriman", "Shipment tracking", "Monitoring perjalanan pengiriman", "配送状況のモニタリング", "货运跟踪"],
  ["Pantau posisi dan status pengiriman", "Track shipment location and status", "Pantau posisi dan status pengiriman", "配送位置と状況を確認", "跟踪货运位置和状态"],
  ["Lihat pembaruan perjalanan dan estimasi tiba", "View trip updates and estimated arrival", "Lihat pembaruan perjalanan dan estimasi tiba", "運行状況と到着予定を確認", "查看行程更新和预计到达时间"],
  ["Buka riwayat dan bukti serah-terima", "View history and proof of delivery", "Buka riwayat dan bukti serah-terima", "履歴と受け渡し証明を確認", "查看历史记录和交接凭证"],
  ["Login ke Fleet Monitoring", "Sign in to Fleet Monitoring", "Login ke Fleet Monitoring", "Fleet Monitoringにログイン", "登录 Fleet Monitoring"],
  ["Masuk menggunakan akun Klien", "Sign in with a Client account", "Masuk menggunakan akun Klien", "クライアントアカウントでログイン", "使用客户账号登录"],
  ["Data dibatasi sesuai perusahaan pada akun", "Data is limited to the company assigned to your account", "Data dibatasi sesuai perusahaan pada akun", "データはアカウントに紐づく会社に限定されます", "数据仅限于账号关联的公司"],
  ["Alur layanan klien", "Client service flow", "Alur layanan klien", "クライアントサービスの流れ", "客户服务流程"],
  ["WMS · INFORMASI GUDANG", "WMS · WAREHOUSE INFORMATION", "WMS · INFORMASI GUDANG", "WMS · 倉庫情報", "WMS · 仓储信息"],
  ["Data perusahaan klien", "Client company data", "Data perusahaan klien", "クライアント企業データ", "客户公司数据"],
  ["Ringkasan", "Summary", "Ringkasan", "概要", "摘要"],
  ["Opname", "Stocktake", "Opname", "棚卸", "盘点"],
  ["Teraplikasi", "Applied", "Teraplikasi", "適用済み", "已应用"],
  ["PILIH LAYANAN", "CHOOSE A SERVICE", "PILIH LAYANAN", "サービスを選択", "选择服务"],
  ["FLEET MONITORING", "FLEET MONITORING", "FLEET MONITORING", "車両モニタリング", "车队监控"],
  ["Informasi perjalanan pengiriman", "Shipment trip information", "Informasi perjalanan pengiriman", "配送状況", "货运行程信息"],
  ["ILUSTRASI ALUR", "FLOW ILLUSTRATION", "ILUSTRASI ALUR", "流れのイメージ", "流程示意图"],
  ["GUDANG", "WAREHOUSE", "GUDANG", "倉庫", "仓库"],
  ["TUJUAN KLIEN", "CLIENT DESTINATION", "TUJUAN KLIEN", "お届け先", "客户目的地"],
  ["Posisi", "Location", "Posisi", "位置", "位置"],
  ["Armada", "Fleet", "Armada", "車両", "车队"],
  ["Status", "Status", "Status", "状況", "状态"],
  ["Pengiriman", "Shipment", "Pengiriman", "配送", "货运"],
  ["Riwayat", "History", "Riwayat", "履歴", "历史记录"],
  ["Perjalanan", "Trip", "Perjalanan", "運行", "行程"],
  ["Widget ini ilustrasi layanan. Data aktual ditampilkan setelah Anda masuk.", "This widget illustrates the service. Actual data is shown after you sign in.", "Widget ini ilustrasi layanan. Data aktual ditampilkan setelah Anda masuk.", "このウィジェットはサービスのイメージです。実際のデータはログイン後に表示されます。", "此组件仅为服务示意。登录后将显示实际数据。"],
  ["Masuk menggunakan email dan password akun Klien Anda.", "Sign in with your Client account email and password.", "Masuk menggunakan email dan password akun Klien Anda.", "クライアントアカウントのメールアドレスとパスワードでログインしてください。", "请使用客户账号的邮箱和密码登录。"],
  ["Masukkan password", "Enter your password", "Masukkan password", "パスワードを入力", "请输入密码"],
  ["Lupa password?", "Forgot password?", "Lupa password?", "パスワードをお忘れですか？", "忘记密码？"],
  ["Tampilkan", "Show", "Tampilkan", "表示", "显示"],
  ["Sembunyikan", "Hide", "Sembunyikan", "非表示", "隐藏"],
  ["Masuk ke WMS", "Sign in to WMS", "Masuk ke WMS", "WMSにログイン", "登录 WMS"],
  ["Masuk ke Fleet Monitoring", "Sign in to Fleet Monitoring", "Masuk ke Fleet Monitoring", "Fleet Monitoringにログイン", "登录 Fleet Monitoring"],
  ["Akses hanya untuk akun Klien terdaftar pada perusahaan Anda.", "Access is limited to Client accounts registered for your company.", "Akses hanya untuk akun Klien terdaftar pada perusahaan Anda.", "アクセスできるのは貴社に登録されたクライアントアカウントのみです。", "仅限贵公司注册的客户账号访问。"],
  ["Jika email terdaftar, tautan reset password akan dikirim ke alamat tersebut.", "If the email is registered, a password reset link will be sent to it.", "Jika email terdaftar, tautan reset password akan dikirim ke alamat tersebut.", "登録済みのメールアドレスには、パスワード再設定リンクが送信されます。", "如果邮箱已注册，密码重置链接将发送至该地址。"],
  ["MODE KLIEN • ", "CLIENT MODE • ", "MODE KLIEN • ", "クライアントモード • ", "客户模式 • "],
  ["1. Dashboard", "1. Dashboard", "1. Dashboard", "1. ダッシュボード", "1. 仪表板"],
  ["2. Stok Gudang", "2. Warehouse Stock", "2. Stok Gudang", "2. 倉庫在庫", "2. 仓库库存"],
  ["3. Lembar Opname", "3. Stocktake Sheet", "3. Lembar Opname", "3. 棚卸シート", "3. 盘点表"],
  ["4. Riwayat Mutasi", "4. Inventory History", "4. Riwayat Mutasi", "4. 在庫移動履歴", "4. 库存变动记录"],
  ["5. Tagihan & Invoice", "5. Bills & Invoices", "5. Tagihan & Invoice", "5. 請求と請求書", "5. 账单与发票"],
  ["Ringkasan Gudang Perusahaan", "Company Warehouse Overview", "Ringkasan Gudang Perusahaan", "会社倉庫の概要", "公司仓库概览"],
  ["Pantau garis besar stok barang, hasil stock opname, dan status tagihan perusahaan Anda secara langsung.", "View your company's stock overview, stocktake results, and billing status in real time.", "Pantau garis besar stok barang, hasil stock opname, dan status tagihan perusahaan Anda secara langsung.", "会社の在庫概要、棚卸結果、請求状況をリアルタイムで確認できます。", "实时查看贵公司的库存概况、盘点结果和账单状态。"],
  ["Total Unit Stok", "Total Stock Units", "Total Unit Stok", "在庫総数", "库存总件数"],
  ["Saldo aktif di gudang", "Active warehouse balance", "Saldo aktif di gudang", "倉庫内の有効在庫", "仓库有效库存"],
  ["Total SKU Aktif", "Total Active SKUs", "Total SKU Aktif", "有効SKU合計", "有效 SKU 总数"],
  ["Total Volume", "Total Volume", "Total Volume", "総容積", "总体积"],
  ["Tagihan Aktif", "Outstanding Bills", "Tagihan Aktif", "未払い請求", "未结账单"],
  ["Inbound Hari Ini", "Inbound Today", "Inbound Hari Ini", "本日の入庫", "今日入库"],
  ["Outbound Hari Ini", "Outbound Today", "Outbound Hari Ini", "本日の出庫", "今日出库"],
  ["Garis Besar Stok Gudang", "Warehouse Stock Overview", "Garis Besar Stok Gudang", "倉庫在庫の概要", "仓库库存概况"],
  ["Ringkasan barang aktif milik perusahaan Anda", "Summary of your company's active items", "Ringkasan barang aktif milik perusahaan Anda", "貴社の有効商品の概要", "贵公司有效商品摘要"],
  ["Lihat Semua →", "View All →", "Lihat Semua →", "すべて表示 →", "查看全部 →"],
  ["Ringkasan Opname Terakhir", "Latest Stocktake Summary", "Ringkasan Opname Terakhir", "最新の棚卸概要", "最新盘点摘要"],
  ["Status kecocokan stok sistem & fisik", "System and physical stock match status", "Status kecocokan stok sistem & fisik", "システム在庫と実在庫の一致状況", "系统库存与实物库存匹配状态"],
  ["Lihat Lembar →", "View Sheet →", "Lihat Lembar →", "シートを表示 →", "查看盘点表 →"],
  ["Saldo hanya berubah melalui transaksi Inbound/Outbound atau Adjustment. Ekspor Daily Stok mengikuti filter tanggal dan format 15 sheet; ekspor laporan WMS lengkap tetap tersedia terpisah.", "Stock balances change only through inbound/outbound transactions or adjustments. Daily Stock exports follow the date filter and 15-sheet format; the full WMS report is available separately.", "Saldo hanya berubah melalui transaksi Inbound/Outbound atau Adjustment. Ekspor Daily Stok mengikuti filter tanggal dan format 15 sheet; ekspor laporan WMS lengkap tetap tersedia terpisah.", "在庫残高は入出庫または調整取引によってのみ変更されます。日次在庫の出力は日付フィルターと15シート形式に従い、WMS全体レポートは別途出力できます。", "库存余额仅通过入库/出库交易或调整更改。每日库存导出按日期筛选并采用 15 个工作表格式；完整 WMS 报告可单独导出。"],
  ["Stock Opname & Stock Adjustment", "Stocktake & Stock Adjustment", "Stock Opname & Stock Adjustment", "棚卸と在庫調整", "库存盘点与调整"],
  ["Pilih Tanggal Input untuk membuka catatan hari itu. Jika belum ada lembar, klik Buat / Lengkapi Lembar Opname; isi Stok Fisik dan alasan, lalu terapkan selisih ke stok & peta.", "Select an entry date to open that day's record. If no sheet exists, choose Create / Complete Stocktake Sheet, enter the physical stock and reason, then apply the difference to stock and the map.", "Pilih Tanggal Input untuk membuka catatan hari itu. Jika belum ada lembar, klik Buat / Lengkapi Lembar Opname; isi Stok Fisik dan alasan, lalu terapkan selisih ke stok & peta.", "入力日を選択して当日の記録を開きます。シートがない場合は「棚卸シートを作成／完成」を選び、実在庫と理由を入力して差異を在庫とマップに適用します。", "选择录入日期以打开当天记录。如果没有盘点表，请选择创建/补全盘点表，填写实物库存和原因，然后将差异应用到库存和地图。"],
  ["Mode Klien hanya menampilkan hasil opname setelah Admin menerapkan adjustment.", "Client mode only displays stocktake results after an Admin applies the adjustment.", "Mode Klien hanya menampilkan hasil opname setelah Admin menerapkan adjustment.", "クライアントモードでは、管理者が調整を適用した後の棚卸結果のみ表示されます。", "客户模式仅显示管理员应用调整后的盘点结果。"],
  ["Tagihan & Invoice Gudang", "Warehouse Bills & Invoices", "Tagihan & Invoice Gudang", "倉庫の請求と請求書", "仓储账单与发票"],
  ["Tagihan & Invoice Perusahaan Anda", "Your Company Bills & Invoices", "Tagihan & Invoice Perusahaan Anda", "貴社の請求と請求書", "贵公司的账单与发票"],
  ["Tagihan", "Bills", "Tagihan", "請求", "账单"],
  ["Invoice", "Invoice", "Invoice", "請求書", "发票"],
  ["Daftar & Riwayat Invoice", "Invoice List & History", "Daftar & Riwayat Invoice", "請求書一覧と履歴", "发票列表与历史记录"],
  ["Klik Cetak untuk membuka tampilan invoice siap cetak / PDF.", "Select Print to open a print-ready invoice or PDF view.", "Klik Cetak untuk membuka tampilan invoice siap cetak / PDF.", "「印刷」を選択すると、印刷またはPDF用の請求書が開きます。", "点击“打印”打开可打印或导出 PDF 的发票。"],
  ["No. Invoice", "Invoice No.", "No. Invoice", "請求書番号", "发票编号"],
  ["Jatuh Tempo", "Due Date", "Jatuh Tempo", "支払期限", "到期日"],
  ["Subtotal Periode", "Period Subtotal", "Subtotal Periode", "期間小計", "期间小计"],
  ["Total Pajak (PPN)", "Total Tax (VAT)", "Total Pajak (PPN)", "税額合計", "税额合计"],
  ["Grand Total Tagihan", "Grand Total Due", "Grand Total Tagihan", "請求総額", "应付总额"],
  ["Belum Lunas / Jatuh Tempo", "Unpaid / Overdue", "Belum Lunas / Jatuh Tempo", "未払い／期限超過", "未付/逾期"],
  ["Tidak ada tagihan yang perlu dibayar.", "There are no outstanding bills.", "Tidak ada tagihan yang perlu dibayar.", "お支払いが必要な請求はありません。", "没有待付款账单。"],
  ["Perusahaan Klien", "Client Company", "Perusahaan Klien", "クライアント企業", "客户公司"],
  ["Tanggal Input:", "Entry Date:", "Tanggal Input:", "入力日：", "录入日期："],
  ["Filter Periode:", "Period Filter:", "Filter Periode:", "期間フィルター：", "期间筛选："],
  ["Total SKU Diopname", "Total SKUs Counted", "Total SKU Diopname", "棚卸SKU合計", "盘点 SKU 总数"],
  ["Item Berselisih (Variance)", "Items with Variance", "Item Berselisih (Variance)", "差異のある商品", "存在差异的商品"],
  ["Net Adjustment (Unit)", "Net Adjustment (Units)", "Net Adjustment (Unit)", "純調整数（単位）", "净调整（件）"],
  ["Overall Utilization Gudang", "Overall Warehouse Utilization", "Overall Utilization Gudang", "倉庫全体の使用率", "仓库总体利用率"],
  ["Lembar Kerja Stock Opname, Selisih & Adjustment Stok", "Stocktake, Variance & Stock Adjustment Worksheet", "Lembar Kerja Stock Opname, Selisih & Adjustment Stok", "棚卸・差異・在庫調整ワークシート", "盘点、差异和库存调整工作表"],
  ["Belum ada stok aktif tercatat untuk perusahaan Anda.", "No active stock is recorded for your company yet.", "Belum ada stok aktif tercatat untuk perusahaan Anda.", "貴社の有効在庫はまだ記録されていません。", "贵公司尚无有效库存记录。"],
  ["Belum ada hasil stock opname tercatat.", "No stocktake results have been recorded yet.", "Belum ada hasil stock opname tercatat.", "棚卸結果はまだ記録されていません。", "尚未记录盘点结果。"],
  ["Tanggal opname terbaru", "Latest stocktake date", "Tanggal opname terbaru", "最新の棚卸日", "最近盘点日期"],
  ["Sesuai", "Matched", "Sesuai", "一致", "一致"],
  ["Ada selisih", "Variance found", "Ada selisih", "差異あり", "存在差异"],
  ["Total sistem:", "System total:", "Total sistem:", "システム合計：", "系统总数："],
  ["Total fisik:", "Physical total:", "Total fisik:", "実在庫合計：", "实物总数："],
  ["Pilih bahasa", "Choose language", "Pilih bahasa", "言語を選択", "选择语言"],
  ["Daftar Produk & Stok Gudang (Filter Multi-Dimensi & Sync Excel)", "Products & Warehouse Stock (Multi-Dimensional Filters & Excel Sync)", "Daftar Produk & Stok Gudang (Filter Multi-Dimensi & Sync Excel)", "商品・倉庫在庫（多次元フィルターとExcel同期）", "商品与仓库库存（多维筛选和 Excel 同步）"],
  ["Input Inbound", "Record Inbound", "Input Inbound", "入庫を登録", "录入入库"],
  ["Ekspor Daily Stok (.xlsx)", "Export Daily Stock (.xlsx)", "Ekspor Daily Stok (.xlsx)", "日次在庫を出力（.xlsx）", "导出每日库存（.xlsx）"],
  ["Ekspor Laporan WMS Lengkap (.xlsx)", "Export Full WMS Report (.xlsx)", "Ekspor Laporan WMS Lengkap (.xlsx)", "WMS全体レポートを出力（.xlsx）", "导出完整 WMS 报告（.xlsx）"],
  ["Periode Waktu:", "Time Period:", "Periode Waktu:", "期間：", "时间段："],
  ["Semua Waktu", "All Time", "Semua Waktu", "全期間", "所有时间"],
  ["Harian", "Daily", "Harian", "毎日", "每日"],
  ["Mingguan", "Weekly", "Mingguan", "毎週", "每周"],
  ["Bulanan", "Monthly", "Bulanan", "毎月", "每月"],
  ["Tahunan", "Yearly", "Tahunan", "毎年", "每年"],
  ["Rentang Manual", "Custom Range", "Rentang Manual", "カスタム期間", "自定义范围"],
  ["Tanggal Acuan:", "Reference Date:", "Tanggal Acuan:", "基準日：", "参考日期："],
  ["Dari:", "From:", "Dari:", "開始：", "从："],
  ["Sampai:", "To:", "Sampai:", "終了：", "至："],
  ["Rentang: Semua Periode Transaksi", "Range: All Transaction Periods", "Rentang: Semua Periode Transaksi", "期間：全取引期間", "范围：所有交易期间"],
  ["Tanggal awal tidak boleh setelah tanggal akhir.", "The start date must not be later than the end date.", "Tanggal awal tidak boleh setelah tanggal akhir.", "開始日は終了日より後にできません。", "开始日期不能晚于结束日期。"],
  ["Kategori Item", "Item Category", "Kategori Item", "商品カテゴリ", "商品类别"],
  ["Semua Kategori", "All Categories", "Semua Kategori", "すべてのカテゴリ", "所有类别"],
  ["Status / Kondisi Stok", "Stock Status / Condition", "Status / Kondisi Stok", "在庫状況", "库存状态/状况"],
  ["Semua Status", "All Statuses", "Semua Status", "すべての状況", "所有状态"],
  ["Normal / Baik", "Normal / Good", "Normal / Baik", "正常／良好", "正常/良好"],
  ["Overstack (Melebihi Batas)", "Overstack (Exceeds Limit)", "Overstack (Melebihi Batas)", "積み過ぎ（上限超過）", "超限堆放"],
  ["Siap Muat / Dispatch", "Ready to Load / Dispatch", "Siap Muat / Dispatch", "積込／出荷準備完了", "待装载/待发运"],
  ["Karantina / Hold", "Quarantine / Hold", "Karantina / Hold", "隔離／保留", "隔离/暂扣"],
  ["Aktivitas Periode", "Period Activity", "Aktivitas Periode", "期間中の活動", "期间活动"],
  ["Semua Saldo", "All Balances", "Semua Saldo", "すべての残高", "所有库存余额"],
  ["Hanya transaksi In/Out", "Inbound/Outbound Transactions Only", "Hanya transaksi In/Out", "入出庫取引のみ", "仅入库/出库交易"],
  ["Pencarian Cepat", "Quick Search", "Pencarian Cepat", "クイック検索", "快速搜索"],
  ["SKU, Barang, DO, PIC, X/Y...", "SKU, Item, DO, PIC, X/Y...", "SKU, Barang, DO, PIC, X/Y...", "SKU、商品、DO、担当者、X/Y...", "SKU、商品、DO、负责人、X/Y..."],
  ["Reset Semua Filter", "Reset All Filters", "Reset Semua Filter", "すべてのフィルターをリセット", "重置所有筛选"],
  ["SKU / Produk", "SKU / Product", "SKU / Produk", "SKU／商品", "SKU/商品"],
  ["Semua SKU & Produk", "All SKUs & Products", "Semua SKU & Produk", "すべてのSKUと商品", "所有 SKU 和商品"],
  ["SKU dengan Stok", "SKUs with Stock", "SKU dengan Stok", "在庫ありSKU", "有库存 SKU"],
  ["SKU tanpa Stok", "SKUs without Stock", "SKU tanpa Stok", "在庫なしSKU", "无库存 SKU"],
  ["Produk tanpa SKU", "Products without SKU", "Produk tanpa SKU", "SKUなし商品", "无 SKU 商品"],
  ["Filter stok mengikuti nilai Stok Akhir pada periode terpilih. Produk tanpa SKU tampil pada Semua atau Produk tanpa SKU.", "Stock filters use the ending stock for the selected period. Products without an SKU appear under All or Products without SKU.", "Filter stok mengikuti nilai Stok Akhir pada periode terpilih. Produk tanpa SKU tampil pada Semua atau Produk tanpa SKU.", "在庫フィルターは選択期間の期末在庫を使用します。SKUのない商品は「すべて」または「SKUなし商品」に表示されます。", "库存筛选按所选期间的期末库存计算。无 SKU 商品显示在“全部”或“无 SKU 商品”中。"],
  ["Stok Akhir:", "Ending Stock:", "Stok Akhir:", "期末在庫：", "期末库存："],
  ["Inbound:", "Inbound:", "Inbound:", "入庫：", "入库："],
  ["Outbound:", "Outbound:", "Outbound:", "出庫：", "出库："],
  ["Adjustment:", "Adjustment:", "Adjustment:", "調整：", "调整："],
  ["Total Volume:", "Total Volume:", "Total Volume:", "総容積：", "总体积："],
  ["Total Berat:", "Total Weight:", "Total Berat:", "総重量：", "总重量："],
  ["Ukuran tabel", "Table Size", "Ukuran tabel", "テーブルサイズ", "表格大小"],
  ["Perkecil tabel stok", "Zoom out stock table", "Perkecil tabel stok", "在庫表を縮小", "缩小库存表"],
  ["Perbesar tabel stok", "Zoom in stock table", "Perbesar tabel stok", "在庫表を拡大", "放大库存表"],
  ["Otomatis", "Auto Fit", "Otomatis", "自動調整", "自动适配"],
  ["Tanggal In/Out Terakhir", "Last Inbound/Outbound Date", "Tanggal In/Out Terakhir", "最終入出庫日", "最近入库/出库日期"],
  ["Perusahaan Klien & PIC", "Client Company & PIC", "Perusahaan Klien & PIC", "クライアント企業・担当者", "客户公司与负责人"],
  ["Kategori & Sub-Jenis", "Category & Subtype", "Kategori & Sub-Jenis", "カテゴリ・サブタイプ", "类别与子类型"],
  ["Nama Barang / SKU", "Item Name / SKU", "Nama Barang / SKU", "商品名／SKU", "商品名称/SKU"],
  ["Mode Periode Tagihan", "Billing Period Mode", "Mode Periode Tagihan", "請求期間モード", "账单期间模式"],
  ["Per Bulan Kalender", "Calendar Month", "Per Bulan Kalender", "暦月", "日历月"],
  ["Cut-off per Tanggal Tertentu", "Cut-off on a Specific Date", "Cut-off per Tanggal Tertentu", "指定日締め", "指定日期结算"],
  ["Rentang Tanggal Khusus", "Custom Date Range", "Rentang Tanggal Khusus", "カスタム日付範囲", "自定义日期范围"],
  ["Semua Periode", "All Periods", "Semua Periode", "すべての期間", "所有期间"],
  ["Bulan / Tahun", "Month / Year", "Bulan / Tahun", "月／年", "月/年"],
  ["Tanggal Cut-off (1–28)", "Cut-off Date (1–28)", "Tanggal Cut-off (1–28)", "締め日（1～28日）", "结算日（1–28）"],
  ["Menunggu Pembayaran", "Awaiting Payment", "Menunggu Pembayaran", "支払い待ち", "待付款"],
  ["Lunas", "Paid", "Lunas", "支払済み", "已付款"],
  ["Jatuh Tempo", "Overdue", "Jatuh Tempo", "期限超過", "已逾期"],
  ["Klik Cetak untuk membuka tampilan invoice siap cetak / PDF.", "Select Print to open a print-ready invoice or PDF view.", "Klik Cetak untuk membuka tampilan invoice siap cetak / PDF.", "「印刷」を選択すると、印刷またはPDF用の請求書が開きます。", "点击“打印”打开可打印或导出 PDF 的发票。"],
  ["Stok", "Stock", "Stok", "在庫", "库存"],
  ["ARMADA", "FLEET", "ARMADA", "車両", "车队"],
  ["Total Unit Stok", "Total Stock Units", "Total Unit Stok", "在庫総数", "库存总件数"],
  ["Saldo aktif di gudang", "Active warehouse balance", "Saldo aktif di gudang", "倉庫内の有効在庫", "仓库有效库存"],
  ["0 SKU bersaldo nol", "0 SKUs with zero balance", "0 SKU bersaldo nol", "残高ゼロのSKU：0", "零库存 SKU：0"],
  ["0 kg tercatat", "0 kg recorded", "0 kg tercatat", "記録済み重量：0 kg", "已记录重量：0 kg"],
  ["0 invoice belum lunas", "0 unpaid invoices", "0 invoice belum lunas", "未払い請求書：0件", "未付款发票：0 张"],
  ["Garis Besar Stok Gudang", "Warehouse Stock Overview", "Garis Besar Stok Gudang", "倉庫在庫の概要", "仓库库存概况"],
  ["Ringkasan barang aktif milik perusahaan Anda", "Summary of your company's active items", "Ringkasan barang aktif milik perusahaan Anda", "貴社の有効商品の概要", "贵公司有效商品摘要"],
  ["Ringkasan Opname Terakhir", "Latest Stocktake Summary", "Ringkasan Opname Terakhir", "最新の棚卸概要", "最新盘点摘要"],
  ["Status kecocokan stok sistem & fisik", "System and physical stock match status", "Status kecocokan stok sistem & fisik", "システム在庫と実在庫の一致状況", "系统库存与实物库存匹配状态"],
  ["Daftar Produk & Stok Gudang", "Products & Warehouse Stock", "Daftar Produk & Stok Gudang", "商品・倉庫在庫", "商品与仓库库存"],
  ["Nama Produk", "Product Name", "Nama Produk", "商品名", "商品名称"],
  ["Nama Barang", "Item Name", "Nama Barang", "商品名", "商品名称"],
  ["SKU", "SKU", "SKU", "SKU", "SKU"],
  ["Kategori", "Category", "Kategori", "カテゴリ", "类别"],
  ["Jumlah", "Quantity", "Jumlah", "数量", "数量"],
  ["Unit", "Unit", "Unit", "単位", "单位"],
  ["Lokasi", "Location", "Lokasi", "場所", "位置"],
  ["Status Stok", "Stock Status", "Status Stok", "在庫状況", "库存状态"],
  ["Tanggal", "Date", "Tanggal", "日付", "日期"],
  ["Perusahaan", "Company", "Perusahaan", "会社", "公司"],
  ["Tidak ada data", "No data", "Tidak ada data", "データがありません", "暂无数据"],
  ["Belum ada data", "No data yet", "Belum ada data", "データはまだありません", "暂无数据"],
  ["Memuat data…", "Loading data…", "Memuat data…", "データを読み込み中…", "正在加载数据…"],
  ["Total sistem:", "System total:", "Total sistem:", "システム合計：", "系统总数："],
  ["Total fisik:", "Physical total:", "Total fisik:", "実在庫合計：", "实物总数："],
  ["Lihat Semua →", "View All →", "Lihat Semua →", "すべて表示 →", "查看全部 →"],
  ["Lihat Lembar →", "View Sheet →", "Lihat Lembar →", "シートを表示 →", "查看盘点表 →"],
  ["Perusahaan Anda", "Your Company", "Perusahaan Anda", "貴社", "贵公司"],
  ["Keluar", "Sign out", "Keluar", "ログアウト", "退出"],
  ["Portal aplikasi", "Application portal", "Portal aplikasi", "アプリポータル", "应用门户"],
  ["Perjalanan kiriman Anda,", "Your shipment's journey,", "Perjalanan kiriman Anda,", "お客様の貨物の動きを", "您的货运轨迹，"],
  ["terpantau langsung.", "tracked live.", "terpantau langsung.", "リアルタイムで確認。", "实时掌握。"],
  ["Status dan riwayat pembaruan", "Status and update history", "Status dan riwayat pembaruan", "状況と更新履歴", "状态和更新记录"],
  ["Memeriksa akun…", "Checking account…", "Memeriksa akun…", "アカウントを確認中…", "正在检查账号…"],
  ["Memeriksa konfigurasi sinkronisasi.", "Checking sync configuration.", "Memeriksa konfigurasi sinkronisasi.", "同期設定を確認中です。", "正在检查同步配置。"],
  ["Menunggu pengiriman akun klien.", "Waiting for client shipments.", "Menunggu pengiriman akun klien.", "クライアントの配送を待っています。", "正在等待客户货运。"],
  ["Memuat daftar pengiriman…", "Loading shipment list…", "Memuat daftar pengiriman…", "配送一覧を読み込み中…", "正在加载货运列表…"],
  ["Lupa password?", "Forgot password?", "Lupa password?", "パスワードをお忘れですか？", "忘记密码？"],
  ["Format email tidak valid.", "Invalid email format.", "Format email tidak valid.", "メールアドレスの形式が正しくありません。", "邮箱格式无效。"],
  ["Email atau password salah.", "Incorrect email or password.", "Email atau password salah.", "メールアドレスまたはパスワードが違います。", "邮箱或密码错误。"],
  ["Terlalu banyak percobaan. Coba kembali nanti.", "Too many attempts. Try again later.", "Terlalu banyak percobaan. Coba kembali nanti.", "試行回数が多すぎます。しばらくしてから再試行してください。", "尝试次数过多，请稍后重试。"],
  ["Koneksi gagal. Periksa jaringan lalu coba lagi.", "Connection failed. Check your network and try again.", "Koneksi gagal. Periksa jaringan lalu coba lagi.", "接続に失敗しました。ネットワークを確認して再試行してください。", "连接失败，请检查网络后重试。"],
  ["Status belum tersedia", "Status unavailable", "Status belum tersedia", "状況を取得できません", "状态不可用"],
  ["Dalam Perjalanan", "In Transit", "Dalam Perjalanan", "輸送中", "运输中"],
  ["Selesai", "Completed", "Selesai", "完了", "已完成"],
  ["Selesai / standby", "Completed / standby", "Selesai / standby", "完了／待機中", "已完成/待命"],
  ["Dalam perjalanan", "In transit", "Dalam perjalanan", "輸送中", "运输中"],
  ["Proses bongkar", "Unloading", "Proses bongkar", "荷下ろし中", "卸货中"],
  ["Kendala", "Issue", "Kendala", "問題", "异常"],
  ["Pilih pengiriman pada daftar untuk melihat detail perjalanannya.", "Select a shipment from the list to see its trip details.", "Pilih pengiriman pada daftar untuk melihat detail perjalanannya.", "一覧から配送を選択すると詳細を確認できます。", "从列表中选择货运以查看行程详情。"],
  ["Akses terbatas:", "Restricted access:", "Akses terbatas:", "アクセス制限：", "受限访问："],
  ["Pengiriman berjalan", "Active shipments", "Pengiriman berjalan", "進行中の配送", "进行中的货运"],
  ["Riwayat pengiriman selesai", "Completed shipment history", "Riwayat pengiriman selesai", "完了した配送履歴", "已完成货运记录"],
  ["Detail perjalanan", "Trip details", "Detail perjalanan", "運行詳細", "行程详情"],
  ["Posisi pengiriman", "Shipment location", "Posisi pengiriman", "配送位置", "货运位置"],
  ["Pengiriman klien", "Client shipments", "Pengiriman klien", "クライアントの配送", "客户货运"],
  ["Keluar akun", "Sign out", "Keluar akun", "アカウントからログアウト", "退出账号"],
  ["Perusahaan", "Company", "Perusahaan", "会社", "公司"],
  ["PT Artha Tama Logistik (ARTALOG). Hak cipta dilindungi.", "PT Artha Tama Logistik (ARTALOG). All rights reserved.", "PT Artha Tama Logistik (ARTALOG). Hak cipta dilindungi.", "PT Artha Tama Logistik (ARTALOG)。無断転載を禁じます。", "PT Artha Tama Logistik (ARTALOG)。版权所有。"],
  ["Akun belum memiliki hak akses Klien. Hubungi administrator.", "This account does not have Client access. Contact your administrator.", "Akun belum memiliki hak akses Klien. Hubungi administrator.", "このアカウントにはクライアント権限がありません。管理者にお問い合わせください。", "此账号没有客户访问权限。请联系管理员。"],
  ["Akun ini tidak memiliki akses Klien.", "This account does not have Client access.", "Akun ini tidak memiliki akses Klien.", "このアカウントにはクライアントアクセス権がありません。", "此账号没有客户访问权限。"],
  ["Hubungi CS", "Contact support", "Hubungi CS", "サポートに連絡", "联系客户支持"],
  ["Bantuan", "Help", "Bantuan", "ヘルプ", "帮助"],
  ["Hak cipta dilindungi.", "All rights reserved.", "Hak cipta dilindungi.", "無断転載を禁じます。", "版权所有。"],
  ["Edit Detail", "Edit Details", "Edit Detail", "詳細を編集", "编辑详情"],
  ["Edit Detail Pengiriman", "Edit Shipment Details", "Edit Detail Pengiriman", "配送詳細を編集", "编辑货运详情"],
  ["Perubahan hanya menyimpan kolom yang diedit; status, GPS, dan riwayat perjalanan tidak ditimpa. DO terhubung WMS tetap mengelola SKU dan jumlah melalui transaksi WMS.", "Only edited fields are saved; status, GPS, and trip history are preserved. WMS-linked delivery orders continue to manage SKUs and quantities through WMS transactions.", "Perubahan hanya menyimpan kolom yang diedit; status, GPS, dan riwayat perjalanan tidak ditimpa. DO terhubung WMS tetap mengelola SKU dan jumlah melalui transaksi WMS.", "編集した項目のみ保存され、ステータス、GPS、運行履歴は保持されます。WMS連携の配送伝票では、SKUと数量は引き続きWMS取引で管理されます。", "仅保存已编辑的字段；状态、GPS 和行程历史不会被覆盖。关联 WMS 的运单仍通过 WMS 交易管理 SKU 和数量。"],
  ["Perusahaan penerima *", "Consignee company *", "Perusahaan penerima *", "荷受会社 *", "收货公司 *"],
  ["Perusahaan pengirim", "Shipper company", "Perusahaan pengirim", "荷送会社", "发货公司"],
  ["Nama PIC penerima *", "Consignee contact *", "Nama PIC penerima *", "荷受担当者 *", "收货联系人 *"],
  ["Telepon klien *", "Client phone *", "Telepon klien *", "クライアント電話番号 *", "客户电话 *"],
  ["Alamat muat *", "Loading address *", "Alamat muat *", "積込先住所 *", "装货地址 *"],
  ["Alamat tujuan *", "Destination address *", "Alamat tujuan *", "配送先住所 *", "目的地地址 *"],
  ["Jenis armada *", "Vehicle type *", "Jenis armada *", "車両タイプ *", "车辆类型 *"],
  ["Nomor polisi *", "License plate *", "Nomor polisi *", "ナンバープレート *", "车牌号 *"],
  ["Nama pengemudi *", "Driver name *", "Nama pengemudi *", "ドライバー名 *", "司机姓名 *"],
  ["Telepon pengemudi *", "Driver phone *", "Telepon pengemudi *", "ドライバー電話番号 *", "司机电话 *"],
  ["Rincian barang / manifest", "Cargo details / manifest", "Rincian barang / manifest", "貨物詳細 / マニフェスト", "货物详情 / 清单"],
  ["SKU, jumlah, satuan, dan berat per unit untuk DO non-WMS.", "SKU, quantity, unit, and per-unit weight for non-WMS delivery orders.", "SKU, jumlah, satuan, dan berat per unit untuk DO non-WMS.", "WMS未連携の配送伝票用のSKU、数量、単位、単位重量。", "适用于非 WMS 运单的 SKU、数量、单位和单位重量。"],
  ["Tambah barang", "Add item", "Tambah barang", "品目を追加", "添加货物"],
  ["Ringkasan muatan", "Cargo summary", "Ringkasan muatan", "貨物概要", "货物摘要"],
  ["Berat total (kg) *", "Total weight (kg) *", "Berat total (kg) *", "総重量 (kg) *", "总重量 (kg) *"],
  ["Berat Total (kg) — opsional", "Total weight (kg) — optional", "Berat Total (kg) — opsional", "総重量 (kg) — 任意", "总重量 (kg) — 可选"],
  ["Berat total (kg) — opsional", "Total weight (kg) — optional", "Berat total (kg) — opsional", "総重量 (kg) — 任意", "总重量 (kg) — 可选"],
  ["Otomatis dari rincian barang", "Calculated from item details", "Otomatis dari rincian barang", "品目詳細から自動計算", "根据货物详情自动计算"],
  ["Dihitung otomatis jika berat per unit semua barang tersedia. Jika tidak, isi manual atau biarkan kosong.", "Calculated automatically when unit weights are available for every item. Otherwise, enter a weight manually or leave it blank.", "Dihitung otomatis jika berat per unit semua barang tersedia. Jika tidak, isi manual atau biarkan kosong.", "すべての品目の単位重量がある場合は自動計算されます。それ以外は手入力するか、空欄にしてください。", "所有货物都有单位重量时将自动计算。否则可手动填写或留空。"],
  ["Nama barang", "Item name", "Nama barang", "品目名", "货物名称"],
  ["Jumlah", "Quantity", "Jumlah", "数量", "数量"],
  ["Satuan", "Unit", "Satuan", "単位", "单位"],
  ["Rincian barang opsional. Tanpa koneksi WMS, data ini hanya untuk dokumen dan pemantauan; stok gudang tidak berubah.", "Cargo details are optional. Without WMS integration, this data is for documents and monitoring only; warehouse stock is unchanged.", "Rincian barang opsional. Tanpa koneksi WMS, data ini hanya untuk dokumen dan pemantauan; stok gudang tidak berubah.", "品目詳細は任意です。WMS連携がない場合、このデータは書類とモニタリングのみで使用され、倉庫在庫は変動しません。", "货物详情为可选。未关联 WMS 时，此数据仅用于单据和监控，不会改变仓库库存。"],
  ["Pilih perusahaan", "Select a company", "Pilih perusahaan", "会社を選択", "选择公司"],
  ["Tidak ada", "None", "Tidak ada", "なし", "无"],
  ["Pilih titik peta", "Choose map point", "Pilih titik peta", "地図上の地点を選択", "选择地图位置"],
  ["Batal", "Cancel", "Batal", "キャンセル", "取消"],
  ["Simpan perubahan", "Save changes", "Simpan perubahan", "変更を保存", "保存更改"],
  ["Pilih pengiriman untuk melihat muatan", "Select a shipment to view cargo", "Pilih pengiriman untuk melihat muatan", "貨物を表示する配送を選択", "选择货运以查看货物"],
  ["Pilih nomor DO di bawah. Rincian barang untuk pengiriman itu akan muncul di bagian berikutnya.", "Choose a delivery order below. Its item details will appear in the section below.", "Pilih nomor DO di bawah. Rincian barang untuk pengiriman itu akan muncul di bagian berikutnya.", "下から配送伝票番号を選択してください。品目の詳細は下のセクションに表示されます。", "请在下方选择运单号。该运单的货物详情将显示在下方。"],
  ["Pilih salah satu pengiriman...", "Choose a shipment...", "Pilih salah satu pengiriman...", "配送を選択...", "选择一笔货运..."],
  ["Belum ada pengiriman dipilih. Pilih DO di atas untuk menampilkan rincian muatannya.", "No shipment selected. Choose a delivery order above to view its cargo details.", "Belum ada pengiriman dipilih. Pilih DO di atas untuk menampilkan rincian muatannya.", "配送が選択されていません。上から配送伝票を選択して貨物詳細を表示してください。", "尚未选择货运。请在上方选择运单以查看货物详情。"],
  ["Tidak ada pengiriman yang dapat ditampilkan.", "No shipments are available to display.", "Tidak ada pengiriman yang dapat ditampilkan.", "表示できる配送はありません。", "没有可显示的货运。"],
];

const catalog = Object.fromEntries(rows.map(([source, en, id, ja, zh]) => [
  source,
  { en, id, ja, zh }
]));
const clientCatalog = Object.fromEntries(clientRows.map(([source, en, id, ja, zh]) => [
  source,
  { en, id, ja, zh }
]));
const clientPrefixRows = clientRows.filter(([source]) => source.endsWith(" "));
const dynamicPatterns = [
  [/^([\d.,]+) SKU bersaldo nol$/, {
    en: "$1 SKUs with zero balance",
    id: "$1 SKU bersaldo nol",
    ja: "残高ゼロのSKU：$1",
    zh: "零库存 SKU：$1"
  }],
  [/^([\d.,]+) kg tercatat$/, {
    en: "$1 kg recorded",
    id: "$1 kg tercatat",
    ja: "記録済み重量：$1 kg",
    zh: "已记录重量：$1 kg"
  }],
  [/^([\d.,]+) invoice belum lunas$/, {
    en: "$1 unpaid invoices",
    id: "$1 invoice belum lunas",
    ja: "未払い請求書：$1件",
    zh: "未付款发票：$1 张"
  }],
  [/^([\d.,]+) SKU • ([\d.,]+) kendaraan$/, {
    en: "$1 SKUs • $2 vehicles",
    id: "$1 SKU • $2 kendaraan",
    ja: "SKU $1件 • 車両 $2台",
    zh: "$1 个 SKU • $2 辆车"
  }],
  [/^([\d.,]+) unit$/, {
    en: "$1 units",
    id: "$1 unit",
    ja: "$1個",
    zh: "$1 件"
  }],
  [/^Menampilkan ([\d.,]+) dari ([\d.,]+) stok$/, {
    en: "Showing $1 of $2 stock items",
    id: "Menampilkan $1 dari $2 stok",
    ja: "$2件中$1件の在庫を表示",
    zh: "显示 $2 项库存中的 $1 项"
  }],
  [/^([\d.,]+) dari ([\d.,]+) pengiriman tersedia$/, {
    en: "$1 of $2 shipments available",
    id: "$1 dari $2 pengiriman tersedia",
    ja: "全$2件中$1件の配送",
    zh: "共 $2 笔，可选 $1 笔"
  }],
  [/^([\d.,]+) baris barang$/, {
    en: "$1 item lines",
    id: "$1 baris barang",
    ja: "品目 $1行",
    zh: "$1 行物品"
  }],
  [/^Bulan DO (\d{4}-\d{2})$/, {
    en: "DO month $1",
    id: "Bulan DO $1",
    ja: "DO対象月 $1",
    zh: "DO 月份 $1"
  }],
  [/^Terpilih: (.+)\. Rincian muatan ditampilkan di bawah\.$/, {
    en: "Selected: $1. Cargo details are shown below.",
    id: "Terpilih: $1. Rincian muatan ditampilkan di bawah.",
    ja: "選択中: $1。貨物詳細は下に表示されています。",
    zh: "已选择：$1。货物详情显示在下方。"
  }],
  [/^RINCIAN BARANG · ([\d.,]+) ITEM$/, {
    en: "CARGO DETAILS · $1 ITEMS",
    id: "RINCIAN BARANG · $1 ITEM",
    ja: "貨物詳細 · $1品目",
    zh: "货物详情 · $1 项"
  }],
  [/^© (\d{4}) PT Artha Tama Logistik \(ARTALOG\)\. Hak cipta dilindungi\.$/, {
    en: "© $1 PT Artha Tama Logistik (ARTALOG). All rights reserved.",
    id: "© $1 PT Artha Tama Logistik (ARTALOG). Hak cipta dilindungi.",
    ja: "© $1 PT Artha Tama Logistik (ARTALOG). 無断転載を禁じます。",
    zh: "© $1 PT Artha Tama Logistik (ARTALOG)。版权所有。"
  }]
];
const languageNames = { en: "English", id: "Indonesia", ja: "日本語", zh: "中文" };
const textSources = new WeakMap();
const attributeSources = new WeakMap();
let activeLanguage = "en";
let sourceTitle = document.title;
let renderedTitle = document.title;

function isClientExperience() {
  return location.pathname.endsWith("/client-portal.html")
    || location.pathname.endsWith("/client.html")
    || document.body.classList.contains("client-readonly-mode");
}

function getLanguage() {
  try {
    const stored = localStorage.getItem("artalog_lang");
    return Object.prototype.hasOwnProperty.call(languageNames, stored) ? stored : "en";
  } catch (error) {
    console.warn("ARTALOG language preference could not be read:", error);
    return "en";
  }
}

function translated(source, language) {
  const phrase = source.trim();
  const clientExperience = isClientExperience();
  const translationSet = (clientExperience && clientCatalog[phrase]) || catalog[phrase];
  const translation = translationSet && translationSet[language];
  const start = source.indexOf(phrase);
  if (translation) return source.slice(0, start) + translation + source.slice(start + phrase.length);
  if (!clientExperience) return source;
  for (const [prefix, en, id, ja, zh] of clientPrefixRows) {
    const sourcePrefix = prefix.trimEnd();
    if (!phrase.startsWith(sourcePrefix)) continue;
    const translatedPrefix = { en, id, ja, zh }[language];
    return source.slice(0, start) + translatedPrefix + source.slice(start + sourcePrefix.length);
  }
  for (const [pattern, translations] of dynamicPatterns) {
    const match = phrase.match(pattern);
    if (!match) continue;
    const rendered = translations[language].replace(/\$(\d+)/g, (_, index) => match[Number(index)] || "");
    return source.slice(0, start) + rendered + source.slice(start + phrase.length);
  }
  return source;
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
    console.warn("ARTALOG language preference could not be saved:", error);
  }
  document.querySelectorAll("[data-language-picker] select").forEach((select) => {
    select.value = language;
  });
  document.querySelectorAll("[data-language-option]").forEach((button) => {
    const isActive = button.dataset.languageOption === language;
    button.classList.toggle("is-active", isActive);
    button.setAttribute("aria-pressed", String(isActive));
  });
  translateTree(document);
}

let floatingPickerSequence = 0;

function addFloatingPicker(mount) {
  mount.setAttribute("role", "group");
  mount.setAttribute("aria-label", "Language switcher");
  const optionsId = `artalog-language-options-${++floatingPickerSequence}`;
  const toggle = document.createElement("button");
  toggle.type = "button";
  toggle.className = "artalog-language-toggle";
  toggle.setAttribute("aria-label", "Choose language");
  toggle.setAttribute("aria-expanded", "false");
  toggle.setAttribute("aria-controls", optionsId);
  toggle.title = "Choose language";

  const icon = document.createElementNS("http://www.w3.org/2000/svg", "svg");
  icon.setAttribute("viewBox", "0 0 24 24");
  icon.setAttribute("aria-hidden", "true");
  icon.classList.add("artalog-language-icon");
  const globe = document.createElementNS("http://www.w3.org/2000/svg", "circle");
  globe.setAttribute("cx", "12");
  globe.setAttribute("cy", "12");
  globe.setAttribute("r", "9");
  const longitude = document.createElementNS("http://www.w3.org/2000/svg", "path");
  longitude.setAttribute("d", "M3 12h18M12 3a15 15 0 0 1 0 18M12 3a15 15 0 0 0 0 18");
  icon.append(globe, longitude);
  toggle.appendChild(icon);
  mount.appendChild(toggle);

  const options = document.createElement("div");
  options.id = optionsId;
  options.className = "artalog-language-options";
  options.setAttribute("role", "group");
  options.setAttribute("aria-label", "Choose a language");
  options.hidden = true;

  const setOptionsOpen = (isOpen) => {
    options.hidden = !isOpen;
    toggle.setAttribute("aria-expanded", String(isOpen));
    mount.classList.toggle("is-open", isOpen);
  };
  toggle.addEventListener("click", () => {
    setOptionsOpen(options.hidden);
  });
  document.addEventListener("pointerdown", (event) => {
    if (!mount.contains(event.target)) setOptionsOpen(false);
  });
  document.addEventListener("keydown", (event) => {
    if (event.key === "Escape" && !options.hidden) {
      setOptionsOpen(false);
      toggle.focus();
    }
  });

  for (const [language, name] of Object.entries(languageNames)) {
    const button = document.createElement("button");
    button.type = "button";
    button.className = "artalog-language-button";
    button.dataset.languageOption = language;
    button.setAttribute("aria-label", name);
    button.setAttribute("aria-pressed", String(language === activeLanguage));
    button.classList.toggle("is-active", language === activeLanguage);
    button.textContent = name;
    button.addEventListener("click", () => {
      setLanguage(language);
      setOptionsOpen(false);
      toggle.focus();
    });
    options.appendChild(button);
  }
  mount.appendChild(options);
}

function initializeLanguagePicker() {
  const mounts = [...document.querySelectorAll("[data-language-picker]")];
  if (!mounts.length) return;
  activeLanguage = getLanguage();
  for (const mount of mounts) {
    if (mount.dataset.languagePicker === "floating") {
      addFloatingPicker(mount);
      continue;
    }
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
  [data-language-picker="floating"]{position:fixed;left:16px;bottom:24px;z-index:50;gap:4px;padding:4px;border:1px solid rgba(226,232,240,.9);border-radius:9999px;background:rgba(255,255,255,.95);backdrop-filter:blur(12px);box-shadow:0 12px 28px rgba(15,23,42,.16);transition:box-shadow .3s ease}
  [data-language-picker="floating"]:hover{box-shadow:0 20px 40px rgba(15,23,42,.22)}
  [data-language-picker="floating"][data-language-role="client"]{display:none}
  body.client-readonly-mode [data-language-picker="floating"][data-language-role="client"]{display:inline-flex;left:17rem}
  .artalog-language-toggle{display:grid;place-items:center;width:36px;height:36px;padding:0;border:0;border-radius:50%;background:transparent;cursor:pointer}
  .artalog-language-toggle:hover{background:#eff6ff}
  .artalog-language-toggle:focus-visible{outline:2px solid #0284c7;outline-offset:2px}
  .artalog-language-icon{width:20px;height:20px;fill:none;stroke:#1d4ed8;stroke-width:1.8;stroke-linecap:round;stroke-linejoin:round}
  .artalog-language-options{display:flex;align-items:center;gap:2px}
  .artalog-language-options[hidden]{display:none}
  .artalog-language-button{border:0;border-radius:9999px;background:transparent;color:#475569;padding:6px 10px;font:700 12px/1.2 Inter,"Segoe UI",Arial,sans-serif;cursor:pointer;transition:background-color .2s ease,color .2s ease}
  .artalog-language-button:hover{color:#1d4ed8}
  .artalog-language-button:focus-visible{outline:2px solid #0284c7;outline-offset:2px}
  .artalog-language-button.is-active{background:#1d4ed8;color:#fff;box-shadow:0 1px 3px rgba(15,23,42,.16)}
  @media(min-width:640px){[data-language-picker="floating"]{left:24px;padding:6px}}
  @media(max-width:1023px){body.client-readonly-mode [data-language-picker="floating"][data-language-role="client"]{left:16px}}
  .fleet-language-select{min-height:32px;max-width:112px;padding:0 8px;border:1px solid #94a3b8;border-radius:8px;background:#fff;color:#1e293b;font:600 11px/1.2 Inter,"Segoe UI",Arial,sans-serif}
  .fleet-language-dark .fleet-language-select{background:#1e293b;color:#f8fafc;border-color:#475569}
`;
document.head.appendChild(style);
initializeLanguagePicker();
