package com.artalog.driver;

import android.Manifest;
import android.annotation.SuppressLint;
import android.app.Activity;
import android.app.AlertDialog;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.drawable.GradientDrawable;
import android.location.LocationManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.PowerManager;
import android.provider.Settings;
import android.text.InputType;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Spinner;
import android.widget.ArrayAdapter;
import android.widget.TextView;
import android.widget.Toast;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Locale;
import java.util.TimeZone;
import java.util.UUID;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public final class NativeDriverActivity extends Activity {
    private static final String PREFS = "artalog_driver_tracking";
    private static final String ACTION_GPS_STATUS = "com.artalog.driver.GPS_STATUS";
    private static final int REQUEST_FINE_LOCATION = 201;
    private static final int REQUEST_BACKGROUND_LOCATION = 202;
    private static final int REQUEST_NOTIFICATIONS = 203;
    private static final int REQUEST_LOCATION_SETTINGS = 204;
    private static final int REQUEST_BACKGROUND_SETTINGS = 205;
    private static final int REQUEST_BATTERY_SETTINGS = 206;
    private static final int REQUEST_PHOTO = 207;
    private static final int NAVY = Color.rgb(15, 23, 42);
    private static final int ORANGE = Color.rgb(234, 88, 12);
    private static final int MUTED = Color.rgb(100, 116, 139);

    private final ExecutorService io = Executors.newSingleThreadExecutor();
    private final Handler main = new Handler(Looper.getMainLooper());
    private final Runnable pollTask = new Runnable() {
        @Override
        public void run() {
            if (user != null && shipment != null && !isFinishing()) {
                refreshShipment(false);
                main.postDelayed(this, 30_000L);
            }
        }
    };

    private FrameLayout root;
    private JSONObject user;
    private JSONObject shipment;
    private JSONArray alerts = new JSONArray();
    private int selectedTab;
    private boolean requestInProgress;
    private boolean refreshInProgress;
    private boolean pendingLogout;
    private boolean pendingTripChange;
    private String pendingStopId;
    private boolean receiverRegistered;
    private String photoDataUrl;
    private ImageView photoPreview;
    private SignaturePadView signaturePad;
    private EditText receiverNameInput;
    private EditText epodNotesInput;
    private Spinner receiverRoleInput;
    private Spinner conditionInput;
    private Spinner incidentTypeInput;
    private EditText incidentNoteInput;
    private TextView gpsStatusView;
    private TextView gpsCoordsView;
    private TextView gpsSpeedView;
    private Button gpsToggleButton;
    private RouteOverviewView routeOverviewView;
    private EditText loginEmailInput;
    private EditText loginPasswordInput;
    private EditText tripCodeInput;
    private TextView syncStatusView;
    private String pendingErrorMessage;

    private final BroadcastReceiver gpsReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            if (intent == null) return;
            if (shipment != null
                && intent.getStringExtra("shipmentId") != null
                && intent.getStringExtra("shipmentId").equals(shipment.optString("id"))) {
                try {
                    if (intent.hasExtra("lat") && Double.isFinite(intent.getDoubleExtra("lat", Double.NaN))) {
                        shipment.put("lat", intent.getDoubleExtra("lat", 0));
                        shipment.put("lng", intent.getDoubleExtra("lng", 0));
                    }
                    shipment.put("speed", intent.getIntExtra("speed", 0));
                    shipment.put("gpsActive", intent.getBooleanExtra("gpsActive", false));
                } catch (JSONException error) {
                    showToast("Data GPS dari layanan Android tidak valid.", Toast.LENGTH_SHORT);
                }
                updateGpsViews();
            }
            String requestId = intent.getStringExtra("requestId");
            if (pendingStopId != null && pendingStopId.equals(requestId)) {
                if (pendingLogout) finishManualLogout(intent.getStringExtra("error"));
                else if (pendingTripChange) finishTripChange(intent.getStringExtra("error"));
            }
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        root = new FrameLayout(this);
        root.setBackgroundColor(Color.rgb(248, 250, 252));
        registerGpsReceiver();
        restoreSession();
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (user != null && shipment != null) {
            main.removeCallbacks(pollTask);
            main.postDelayed(pollTask, 8_000L);
            updateGpsViews();
        }
    }

    @Override
    protected void onPause() {
        main.removeCallbacks(pollTask);
        super.onPause();
    }

    @Override
    protected void onDestroy() {
        main.removeCallbacks(pollTask);
        if (receiverRegistered) {
            unregisterReceiver(gpsReceiver);
            receiverRegistered = false;
        }
        io.shutdown();
        super.onDestroy();
    }

    @Override
    public void onBackPressed() {
        if (user != null && shipment == null) {
            showTripCodeScreen(null);
            return;
        }
        if (shipment != null && selectedTab != 0) {
            showTab(0);
            return;
        }
        super.onBackPressed();
    }

    private SharedPreferences prefs() {
        return getSharedPreferences(PREFS, MODE_PRIVATE);
    }

    private void restoreSession() {
        if (requestInProgress) return;
        requestInProgress = true;
        showLoading("Memeriksa sesi Driver...");
        if (!DriverFirebaseRest.hasStoredSession(this)) {
            requestInProgress = false;
            showLoginScreen(null);
            return;
        }
        io.execute(() -> {
            try {
                JSONObject restoredUser = DriverFirebaseRest.restoreSession(this);
                String shipmentId = prefs().getString("shipment_id", "");
                String tripCode = prefs().getString("trip_code", "");
                JSONObject restoredShipment = null;
                String tripError = null;
                if (!shipmentId.isEmpty() && !tripCode.isEmpty()) {
                    try {
                        restoredShipment = DriverFirebaseRest.loadClaimedTrip(
                            this,
                            shipmentId,
                            tripCode
                        );
                    } catch (IOException error) {
                        tripError = error.getMessage();
                    }
                }
                JSONObject finalShipment = restoredShipment;
                String finalTripError = tripError;
                main.post(() -> {
                    requestInProgress = false;
                    user = restoredUser;
                    if (finalShipment != null) {
                        shipment = finalShipment;
                        showDriverScreen();
                        loadAlerts();
                    } else {
                        showTripCodeScreen(finalTripError);
                    }
                });
            } catch (IOException error) {
                boolean sessionExpired = error instanceof DriverFirebaseRest.AuthException
                    && ("auth/session-expired".equals(((DriverFirebaseRest.AuthException) error).code)
                        || "auth/role-mismatch".equals(((DriverFirebaseRest.AuthException) error).code));
                if (sessionExpired) DriverFirebaseRest.clearSession(this);
                main.post(() -> {
                    requestInProgress = false;
                    if (sessionExpired) {
                        showLoginScreen("Sesi Driver berakhir. Silakan masuk kembali.");
                    } else {
                        showLoginScreen(
                            DriverFirebaseRest.hasStoredSession(this)
                                ? "Sesi tersimpan belum dapat diperiksa. Periksa koneksi, lalu coba lagi."
                                : "Sesi aman tidak tersedia. Silakan masuk kembali."
                        );
                    }
                });
            }

        });
    }

    private void showLoading(String message) {
        LinearLayout page = pageColumn();
        page.setGravity(Gravity.CENTER);
        TextView title = text("ARTALOG DRIVER", 20, Color.WHITE, true);
        TextView detail = text(message, 14, Color.rgb(203, 213, 225), false);
        page.addView(title);
        addSpace(page, 10);
        page.addView(detail);
        setContentView(page);
    }

    private void showLoginScreen(String message) {
        user = null;
        shipment = null;
        LinearLayout page = pageColumn();
        ScrollView scroll = new ScrollView(this);
        LinearLayout content = vertical();
        content.setPadding(dp(22), dp(40), dp(22), dp(28));
        TextView brand = text("ARTALOG", 14, Color.rgb(253, 186, 116), true);
        TextView heading = text("Artalog Driver", 28, Color.WHITE, true);
        TextView description = text(
            "Masuk dengan akun Driver untuk membuka Trip dan menyinkronkan lokasi perjalanan.",
            14,
            Color.rgb(203, 213, 225),
            false
        );
        content.addView(brand);
        addSpace(content, 8);
        content.addView(heading);
        addSpace(content, 8);
        content.addView(description);
        addSpace(content, 28);
        if (message != null) content.addView(messageCard(message, Color.rgb(254, 243, 199)));
        if (DriverFirebaseRest.hasStoredSession(this)) {
            addSpace(content, 4);
            content.addView(actionButton("Coba pulihkan sesi tersimpan", Color.rgb(3, 105, 161), this::restoreSession));
            addSpace(content, 6);
        }
        loginEmailInput = input("Email", InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS);
        loginPasswordInput = input("Password", InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
        content.addView(loginEmailInput);
        addSpace(content, 12);
        content.addView(loginPasswordInput);
        addSpace(content, 16);
        content.addView(actionButton("Masuk sebagai Driver", ORANGE, this::signIn));
        Button resetPassword = new Button(this);
        resetPassword.setText("Lupa password?");
        resetPassword.setTextSize(13);
        resetPassword.setAllCaps(false);
        resetPassword.setTextColor(Color.rgb(253, 186, 116));
        resetPassword.setBackgroundColor(Color.TRANSPARENT);
        resetPassword.setOnClickListener(view -> showPasswordResetDialog());
        content.addView(resetPassword);
        TextView footer = text(
            "Sesi tersimpan secara aman di perangkat dan tetap aktif sampai Anda memilih Keluar akun.",
            12,
            Color.rgb(148, 163, 184),
            false
        );
        footer.setPadding(0, dp(18), 0, 0);
        content.addView(footer);
        scroll.addView(content);
        page.addView(scroll, new LinearLayout.LayoutParams(-1, -1));
        page.setBackgroundColor(NAVY);
        setContentView(page);
    }

    private void signIn() {
        if (requestInProgress) return;
        String email = loginEmailInput == null ? "" : loginEmailInput.getText().toString().trim();
        String password = loginPasswordInput == null ? "" : loginPasswordInput.getText().toString();
        if (email.isEmpty() || password.isEmpty()) {
            showToast("Email dan password harus diisi.", Toast.LENGTH_SHORT);
            return;
        }
        requestInProgress = true;
        showLoading("Memverifikasi akun Driver...");
        io.execute(() -> {
            try {
                DriverFirebaseRest.signIn(this, email, password);
                JSONObject restoredUser = DriverFirebaseRest.restoreSession(this);
                main.post(() -> {
                    requestInProgress = false;
                    user = restoredUser;
                    restoreSavedTripOrShowEntry();
                });
            } catch (IOException error) {
                main.post(() -> {
                    requestInProgress = false;
                    showLoginScreen(error.getMessage());
                });
            }
        });
    }

    private void showPasswordResetDialog() {
        EditText email = input("Email akun Driver", InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS);
        if (loginEmailInput != null) email.setText(loginEmailInput.getText());
        new AlertDialog.Builder(this)
            .setTitle("Reset password")
            .setMessage("Firebase akan mengirim tautan pemulihan ke email akun.")
            .setView(email)
            .setNegativeButton("Batal", null)
            .setPositiveButton("Kirim tautan", (dialog, which) -> {
                String address = email.getText().toString().trim();
                io.execute(() -> {
                    try {
                        DriverFirebaseRest.sendPasswordReset(address);
                        main.post(() -> showToast("Jika email terdaftar, tautan reset akan dikirim.", Toast.LENGTH_LONG));
                    } catch (IOException error) {
                        main.post(() -> showToast(error.getMessage(), Toast.LENGTH_LONG));
                    }
                });
            })
            .show();
    }

    private void restoreSavedTripOrShowEntry() {
        String shipmentId = prefs().getString("shipment_id", "");
        String tripCode = prefs().getString("trip_code", "");
        if (shipmentId.isEmpty() || tripCode.isEmpty()) {
            showTripCodeScreen(null);
            return;
        }
        showLoading("Memulihkan Trip terakhir...");
        io.execute(() -> {
            try {
                JSONObject loaded = DriverFirebaseRest.loadClaimedTrip(this, shipmentId, tripCode);
                main.post(() -> {
                    shipment = loaded;
                    showDriverScreen();
                    loadAlerts();
                });
            } catch (IOException error) {
                main.post(() -> showTripCodeScreen(
                    "Akun tetap tersimpan. Trip terakhir tidak dapat dipulihkan: " + error.getMessage()
                ));
            }
        });
    }

    private void showTripCodeScreen(String message) {
        if (user == null) {
            showLoginScreen(message);
            return;
        }
        LinearLayout page = pageColumn();
        page.addView(topBar("ARTALOG DRIVER", "Keluar akun", this::askLogout));
        ScrollView scroll = new ScrollView(this);
        LinearLayout content = vertical();
        content.setPadding(dp(18), dp(20), dp(18), dp(22));
        content.addView(text("Halo, " + displayUser(), 21, NAVY, true));
        content.addView(text("Masukkan kode Trip yang diberikan Admin.", 14, MUTED, false));
        addSpace(content, 18);
        if (message != null) content.addView(messageCard(message, Color.rgb(254, 243, 199)));
        tripCodeInput = input("TRIP-XXXXXXXXXXXXXXXX", InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_CAP_CHARACTERS);
        tripCodeInput.setSingleLine(true);
        content.addView(tripCodeInput);
        addSpace(content, 12);
        content.addView(actionButton("Buka Trip", ORANGE, this::claimTrip));
        addSpace(content, 16);
        content.addView(messageCard(
            "Kode Trip hanya dapat dipakai oleh satu akun Driver. Trip dan sesi akun akan otomatis dipulihkan saat aplikasi dibuka kembali.",
            Color.rgb(239, 246, 255)
        ));
        scroll.addView(content);
        page.addView(scroll, new LinearLayout.LayoutParams(-1, 0, 1));
        setContentView(page);
    }

    private void claimTrip() {
        if (requestInProgress) return;
        String code = tripCodeInput == null
            ? ""
            : tripCodeInput.getText().toString().toUpperCase(Locale.ROOT).replaceAll("\\s+", "");
        if (!code.matches("TRIP-[A-HJ-NP-Z2-9]{16}")) {
            showToast("Masukkan kode Trip yang valid.", Toast.LENGTH_SHORT);
            return;
        }
        String oldTrip = prefs().getString("trip_code", "");
        if (prefs().getBoolean("tracking_enabled", false) && !code.equals(oldTrip)) {
            showToast("Hentikan GPS aktif sebelum mengganti Trip.", Toast.LENGTH_LONG);
            return;
        }
        requestInProgress = true;
        showLoading("Memverifikasi kode dan memuat DO...");
        io.execute(() -> {
            try {
                JSONObject loaded = DriverFirebaseRest.claimTrip(this, code);
                prefs().edit()
                    .putString("shipment_id", loaded.optString("id"))
                    .putString("trip_code", code)
                    .apply();
                main.post(() -> {
                    requestInProgress = false;
                    shipment = loaded;
                    selectedTab = 0;
                    showDriverScreen();
                    loadAlerts();
                });
            } catch (IOException error) {
                main.post(() -> {
                    requestInProgress = false;
                    showTripCodeScreen(error.getMessage());
                });
            }
        });
    }

    private void showDriverScreen() {
        if (shipment == null) {
            showTripCodeScreen(null);
            return;
        }
        LinearLayout page = pageColumn();
        String title = shipment.optString("nopol", "Trip Aktif");
        String sub = shipment.optString("doNumber", "");
        page.addView(topBar(title, "Keluar", this::askLogout, sub));

        FrameLayout contentFrame = new FrameLayout(this);
        ScrollView scroll = new ScrollView(this);
        LinearLayout content = vertical();
        content.setPadding(dp(14), dp(12), dp(14), dp(16));
        if (selectedTab == 0) buildHomeTab(content);
        else if (selectedTab == 1) buildDocumentTab(content);
        else if (selectedTab == 2) buildEpodTab(content);
        else buildHelpTab(content);
        scroll.addView(content);
        contentFrame.addView(scroll);
        page.addView(contentFrame, new LinearLayout.LayoutParams(-1, 0, 1));
        page.addView(bottomTabs());
        setContentView(page);
        updateGpsViews();
        resumeGpsServiceIfNeeded();
        main.removeCallbacks(pollTask);
        main.postDelayed(pollTask, 30_000L);
    }

    private void buildHomeTab(LinearLayout content) {
        String status = shipment.optString("status", "Menunggu");
        content.addView(cardTitle("Status Perjalanan", status));
        TextView routeStatus = text(
            "Tahap perjalanan akan tersinkron ke Admin dan Klien.",
            12,
            MUTED,
            false
        );
        content.addView(routeStatus);
        addSpace(content, 12);

        LinearLayout gpsCard = card();
        gpsCard.addView(text("GPS PERANGKAT", 11, MUTED, true));
        gpsStatusView = text(gpsStatusLabel(), 18, gpsActive() ? Color.rgb(5, 150, 105) : ORANGE, true);
        gpsCard.addView(gpsStatusView);
        gpsCoordsView = text(coordinates(), 13, NAVY, true);
        gpsCard.addView(gpsCoordsView);
        gpsSpeedView = text("Kecepatan: " + shipment.optInt("speed", 0) + " km/j", 13, MUTED, false);
        gpsCard.addView(gpsSpeedView);
        addSpace(gpsCard, 10);
        gpsToggleButton = actionButton(
            prefs().getBoolean("tracking_enabled", false) ? "Hentikan GPS" : "Aktifkan GPS",
            prefs().getBoolean("tracking_enabled", false) ? Color.rgb(185, 28, 28) : Color.rgb(5, 150, 105),
            this::toggleGps
        );
        gpsCard.addView(gpsToggleButton);
        content.addView(gpsCard);
        addSpace(content, 12);

        content.addView(sectionTitle("Rute dan tujuan"));
        routeOverviewView = new RouteOverviewView(this, shipment);
        content.addView(routeOverviewView);
        addSpace(content, 10);
        content.addView(actionButton("Buka rute di Google Maps", Color.rgb(3, 105, 161), this::openRoute));
        addSpace(content, 14);

        LinearLayout details = card();
        details.addView(text(shipment.optString("destination", "Tujuan belum diatur"), 17, NAVY, true));
        details.addView(text("PIC: " + shipment.optString("clientPic", "-"), 13, MUTED, false));
        details.addView(text(
            shipment.optString("vehicleType", "-") + " • " + shipment.optString("nopol", "-"),
            13,
            MUTED,
            false
        ));
        double weight = shipment.optDouble("weightKg", 0);
        details.addView(text(
            String.format(Locale.getDefault(), "%.2f ton • %s", weight / 1000.0, shipment.optString("cargoDesc", "-")),
            13,
            MUTED,
            false
        ));
        addSpace(details, 8);
        details.addView(actionButton("Ganti Trip", Color.rgb(71, 85, 105), this::changeTrip));
        content.addView(details);
        addSpace(content, 12);
        content.addView(sectionTitle("Checkpoint perjalanan"));
        Checkpoint checkpoint = getCheckpoint();
        content.addView(actionButton(checkpoint.label, ORANGE, this::advanceCheckpoint));
        addSpace(content, 12);
        content.addView(sectionTitle("Riwayat checkpoint"));
        appendTimeline(content);
    }

    private void buildDocumentTab(LinearLayout content) {
        content.addView(sectionTitle("Surat Jalan Digital"));
        LinearLayout document = card();
        document.addView(text(shipment.optString("doNumber", "-"), 23, NAVY, true));
        document.addView(text("Kode Trip • " + shipment.optString("tripCode", "-"), 13, ORANGE, true));
        addSpace(document, 10);
        addDetail(document, "Klien", shipment.optString("clientName", shipment.optString("destination", "-")));
        addDetail(document, "PIC penerima", shipment.optString("clientPic", "-")
            + " • " + shipment.optString("clientPhone", "-"));
        addDetail(document, "Alamat muat", shipment.optString("origin", "-"));
        addDetail(document, "Alamat bongkar", shipment.optString("destination", "-"));
        addDetail(document, "Armada", shipment.optString("vehicleType", "-")
            + " • " + shipment.optString("nopol", "-"));
        addDetail(document, "Muatan", String.format(
            Locale.getDefault(),
            "%.2f ton (%s kg)",
            shipment.optDouble("weightKg", 0) / 1000.0,
            shipment.optString("weightKg", "0")
        ));
        addDetail(document, "Deskripsi", shipment.optString("cargoDesc", "-"));
        addDetail(document, "Instruksi", "Pastikan segel tetap utuh. Ambil foto bongkar dan tanda tangan PIC pada e-POD.");
        content.addView(document);
    }

    private void buildEpodTab(LinearLayout content) {
        content.addView(sectionTitle("Bukti Pengiriman (e-POD)"));
        content.addView(text(
            shipment.has("epod") && shipment.opt("epod") instanceof JSONObject
                ? "e-POD sudah dikirim."
                : "Lengkapi foto bukti bongkar dan tanda tangan penerima.",
            13,
            MUTED,
            false
        ));
        addSpace(content, 12);
        receiverNameInput = input("Nama penerima barang", InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_CAP_WORDS);
        receiverNameInput.setText(shipment.optString("clientPic", ""));
        content.addView(receiverNameInput);
        addSpace(content, 8);
        receiverRoleInput = spinner(new String[] {
            "Kepala Gudang / Warehouse Supervisor",
            "Admin Receiving / QC",
            "PIC Penerima / Logistik",
            "Security / Pos Gerbang"
        });
        content.addView(receiverRoleInput);
        addSpace(content, 12);
        content.addView(sectionTitle("Foto bukti bongkar"));
        photoPreview = new ImageView(this);
        photoPreview.setBackground(roundDrawable(Color.rgb(226, 232, 240), 14));
        photoPreview.setScaleType(ImageView.ScaleType.CENTER_CROP);
        LinearLayout.LayoutParams imageParams = new LinearLayout.LayoutParams(-1, dp(180));
        photoPreview.setLayoutParams(imageParams);
        if (photoDataUrl != null) setPhotoPreview();
        else if (shipment.opt("epod") instanceof JSONObject) {
            String savedPhoto = ((JSONObject) shipment.opt("epod")).optString("photoDataUrl", "");
            Bitmap bitmap = decodeDataUrl(savedPhoto);
            if (bitmap != null) photoPreview.setImageBitmap(bitmap);
        }
        content.addView(photoPreview);
        addSpace(content, 8);
        content.addView(actionButton("Ambil foto / pilih dari galeri", NAVY, this::choosePhotoSource));
        addSpace(content, 14);
        content.addView(sectionTitle("Tanda tangan penerima"));
        if (signaturePad == null) signaturePad = new SignaturePadView(this);
        if (signaturePad.getParent() instanceof ViewGroup) {
            ((ViewGroup) signaturePad.getParent()).removeView(signaturePad);
        }
        signaturePad.setBackground(roundDrawable(Color.WHITE, 12));
        LinearLayout.LayoutParams signatureParams = new LinearLayout.LayoutParams(-1, dp(170));
        content.addView(signaturePad, signatureParams);
        addSpace(content, 8);
        content.addView(actionButton("Hapus tanda tangan", Color.rgb(185, 28, 28), () -> signaturePad.clear()));
        addSpace(content, 12);
        conditionInput = spinner(new String[] {"Lengkap & Baik", "Ada Catatan Khusus"});
        content.addView(conditionInput);
        addSpace(content, 8);
        epodNotesInput = input("Catatan tambahan (opsional)", InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_MULTI_LINE);
        epodNotesInput.setMinLines(2);
        epodNotesInput.setGravity(Gravity.TOP | Gravity.START);
        content.addView(epodNotesInput);
        addSpace(content, 12);
        content.addView(actionButton("Kirim e-POD & selesaikan pengiriman", Color.rgb(5, 150, 105), this::submitEpod));
    }

    private void buildHelpTab(LinearLayout content) {
        content.addView(sectionTitle("Bantuan dan laporan"));
        content.addView(messageCard(
            "Laporan akan diteruskan ke Dispatch Ops ARTALOG beserta data Trip dan lokasi terakhir.",
            Color.rgb(239, 246, 255)
        ));
        incidentTypeInput = spinner(new String[] {
            "Kendala Lapangan",
            "Kemacetan",
            "Kendala Kendaraan",
            "Kendala Muatan",
            "Kendala Lokasi"
        });
        content.addView(incidentTypeInput);
        addSpace(content, 8);
        incidentNoteInput = input("Jelaskan kendala (opsional)", InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_MULTI_LINE);
        incidentNoteInput.setMinLines(2);
        incidentNoteInput.setGravity(Gravity.TOP | Gravity.START);
        content.addView(incidentNoteInput);
        addSpace(content, 10);
        content.addView(actionButton("Kirim laporan kendala", NAVY, () -> sendIncidentReport(false)));
        addSpace(content, 10);
        content.addView(actionButton("SOS DARURAT", Color.rgb(220, 38, 38), this::confirmSos));
        addSpace(content, 10);
        content.addView(actionButton("Hubungi Dispatch Ops via WhatsApp", Color.rgb(5, 150, 105), this::openWhatsApp));
        addSpace(content, 16);
        content.addView(sectionTitle("Riwayat laporan"));
        if (alerts.length() == 0) {
            content.addView(text("Belum ada laporan untuk Trip ini.", 13, MUTED, false));
        } else {
            for (int i = 0; i < alerts.length(); i++) {
                JSONObject alert = alerts.optJSONObject(i);
                if (alert == null) continue;
                LinearLayout row = card();
                row.addView(text(alert.optString("title", "Laporan"), 15,
                    "critical".equals(alert.optString("severity")) ? Color.rgb(185, 28, 28) : NAVY,
                    true));
                row.addView(text(alert.optString("time", ""), 11, MUTED, false));
                row.addView(text(alert.optString("detail", ""), 13, NAVY, false));
                content.addView(row);
                addSpace(content, 8);
            }
        }
    }

    private void appendTimeline(LinearLayout content) {
        JSONArray timeline = shipment.optJSONArray("timeline");
        if (timeline == null || timeline.length() == 0) {
            content.addView(text("Belum ada checkpoint.", 13, MUTED, false));
            return;
        }
        for (int i = timeline.length() - 1; i >= 0; i--) {
            JSONObject item = timeline.optJSONObject(i);
            if (item == null) continue;
            LinearLayout row = card();
            row.addView(text(item.optString("time", ""), 11, ORANGE, true));
            row.addView(text(item.optString("title", ""), 14, NAVY, true));
            row.addView(text(item.optString("desc", ""), 12, MUTED, false));
            content.addView(row);
            addSpace(content, 7);
        }
    }

    private void advanceCheckpoint() {
        Checkpoint step = getCheckpoint();
        if (step.toEpod) {
            showTab(2);
            return;
        }
        try {
            JSONArray timeline = timeline();
            String note = hasLocation()
                ? String.format(Locale.US, "GPS: %.4f, %.4f", shipment.optDouble("lat"), shipment.optDouble("lng"))
                : "Lokasi GPS belum tersedia";
            JSONObject event = new JSONObject()
                .put("time", nowTime())
                .put("title", step.title)
                .put("desc", step.description + " (" + note + ")")
                .put("done", true);
            timeline.put(event);
            JSONObject updates = new JSONObject()
                .put("status", step.status)
                .put("timelineJson", timeline.toString());
            if (step.routeIndex >= 0) updates.put("routeIndex", step.routeIndex);
            if ("Dalam Perjalanan".equals(step.status)) {
                updates.put("engineStatus", "ON • Normal");
            } else if ("Proses Bongkar".equals(step.status)) {
                updates.put("speed", 0);
                updates.put("engineStatus", "IDLE • Bongkar di Lokasi");
            }
            pushShipmentUpdates(updates, "Checkpoint berhasil dikirim ke Admin.");
        } catch (JSONException error) {
            showToast("Checkpoint tidak dapat disiapkan.", Toast.LENGTH_LONG);
        }
    }

    private Checkpoint getCheckpoint() {
        Checkpoint result = new Checkpoint();
        String status = shipment.optString("status", "");
        JSONArray timeline = shipment.optJSONArray("timeline");
        if ("Selesai".equals(status)) {
            result.label = "Pengiriman selesai • lihat e-POD";
            result.toEpod = true;
            return result;
        }
        if ("Proses Bongkar".equals(status)) {
            boolean unloadingStarted = timelineContains(timeline, "proses bongkar muat");
            if (!unloadingStarted) {
                result.status = "Proses Bongkar";
                result.title = "Proses Bongkar Muat Dimulai";
                result.description = "Tim gudang penerima melakukan pembongkaran muatan";
                result.label = "Mulai proses bongkar";
            } else {
                result.label = "Selesaikan pengiriman • isi e-POD";
                result.toEpod = true;
            }
            return result;
        }
        if ("Dalam Perjalanan".equals(status)) {
            JSONArray waypoints = shipment.optJSONArray("waypoints");
            int last = waypoints == null ? 0 : waypoints.length() - 1;
            int current = Math.max(0, Math.min(shipment.optInt("routeIndex", 0), last));
            int next = current + 1;
            JSONArray stops = shipment.optJSONArray("stops");
            if (last > 1 && next < last) {
                JSONObject stop = stops == null ? null : stops.optJSONObject(next - 1);
                boolean loading = stop != null && "muat".equals(stop.optString("type"));
                result.status = "Dalam Perjalanan";
                result.routeIndex = next;
                result.title = "Konfirmasi " + (loading ? "muat" : "bongkar") + " di titik " + (next + 1);
                result.description = (loading ? "Pemuatan tambahan di " : "Pembongkaran tambahan di ")
                    + (stop == null ? "titik " + (next + 1) : stop.optString("address", "titik " + (next + 1)));
                result.label = result.title;
            } else {
                result.status = "Proses Bongkar";
                result.title = last > 1
                    ? "Tiba di tujuan utama (titik " + (last + 1) + ")"
                    : "Tiba di Lokasi Tujuan";
                result.description = "Armada tiba di tujuan utama: " + shipment.optString("destination", "");
                result.label = result.title;
            }
            return result;
        }
        if (!timelineContains(timeline, "mulai muat")) {
            result.status = "Standby Pool";
            result.title = "Mulai Muat / Siap Berangkat";
            result.description = "Pengecekan muatan dan segel di " + shipment.optString("origin", "");
            result.label = result.title;
        } else {
            result.status = "Dalam Perjalanan";
            result.title = "Berangkat dari Hub (In Transit)";
            result.description = "Armada berangkat menuju " + shipment.optString("destination", "");
            result.label = result.title;
        }
        return result;
    }

    private void submitEpod() {
        if (requestInProgress) return;
        String receiver = receiverNameInput == null ? "" : receiverNameInput.getText().toString().trim();
        if (receiver.isEmpty()) {
            showToast("Nama penerima wajib diisi.", Toast.LENGTH_SHORT);
            return;
        }
        if (photoDataUrl == null || photoDataUrl.isEmpty()) {
            showToast("Ambil atau pilih foto bukti bongkar terlebih dahulu.", Toast.LENGTH_SHORT);
            return;
        }
        if (signaturePad == null || !signaturePad.hasSignature()) {
            showToast("Minta penerima menandatangani bukti pengiriman.", Toast.LENGTH_SHORT);
            return;
        }
        try {
            String role = receiverRoleInput.getSelectedItem().toString();
            String condition = conditionInput.getSelectedItem().toString();
            String time = nowTime();
            String signature = "data:image/png;base64," + signaturePad.getSignatureBase64();
            JSONObject epod = new JSONObject()
                .put("receiverName", receiver + " (" + role + ")")
                .put("receiverRole", role)
                .put("condition", condition)
                .put("notes", epodNotesInput.getText().toString().trim())
                .put("photoNote", "Foto bukti bongkar • Kondisi: " + condition)
                .put("photoDataUrl", photoDataUrl)
                .put("signatureDataUrl", signature)
                .put("signedAt", time)
                .put("coords", hasLocation()
                    ? String.format(Locale.US, "%.4f, %.4f", shipment.optDouble("lat"), shipment.optDouble("lng"))
                    : JSONObject.NULL)
                .put("verified", true);
            JSONArray timeline = timeline();
            timeline.put(new JSONObject()
                .put("time", time)
                .put("title", "Pengiriman Selesai & e-POD Terkirim (Delivered)")
                .put("desc", "Diterima oleh " + receiver + " (" + role + ") — Kondisi: " + condition)
                .put("completedAt", new Date().toInstant().toString())
                .put("done", true));
            JSONObject updates = new JSONObject()
                .put("status", "Selesai")
                .put("speed", 0)
                .put("engineStatus", "OFF • Selesai Pengiriman")
                .put("eta", "Terkirim (" + time + ")")
                .put("epodJson", epod.toString())
                .put("timelineJson", timeline.toString());
            pushShipmentUpdates(updates, "e-POD terkirim dan status DO diperbarui.");
        } catch (JSONException | IOException error) {
            showToast(error.getMessage() == null ? "e-POD tidak dapat disiapkan." : error.getMessage(), Toast.LENGTH_LONG);
        }
    }

    private void choosePhotoSource() {
        String[] options = {"Kamera", "Pilih dari galeri"};
        new AlertDialog.Builder(this)
            .setTitle("Foto bukti pengiriman")
            .setItems(options, (dialog, which) -> {
                Intent intent = which == 0
                    ? new Intent("android.media.action.IMAGE_CAPTURE")
                    : new Intent(Intent.ACTION_GET_CONTENT).setType("image/*");
                try {
                    startActivityForResult(intent, REQUEST_PHOTO);
                } catch (Exception error) {
                    showToast("Kamera atau galeri tidak tersedia.", Toast.LENGTH_LONG);
                }
            })
            .show();
    }

    private void onPhotoResult(int resultCode, Intent data) {
        if (resultCode != RESULT_OK || data == null) return;
        try {
            Bitmap bitmap = null;
            Object thumbnail = data.getExtras() == null ? null : data.getExtras().get("data");
            if (thumbnail instanceof Bitmap) {
                bitmap = (Bitmap) thumbnail;
            } else if (data.getData() != null) {
                try (InputStream input = getContentResolver().openInputStream(data.getData())) {
                    bitmap = BitmapFactory.decodeStream(input);
                }
            }
            if (bitmap == null) throw new IOException("Foto tidak dapat dibaca.");
            photoDataUrl = compressPhoto(bitmap);
            if (photoPreview != null) setPhotoPreview();
            bitmap.recycle();
        } catch (IOException error) {
            showToast(error.getMessage(), Toast.LENGTH_LONG);
        }
    }

    private String compressPhoto(Bitmap source) throws IOException {
        int maxDimension = 480;
        float scale = Math.min(1f, (float) maxDimension / Math.max(source.getWidth(), source.getHeight()));
        int width = Math.max(1, Math.round(source.getWidth() * scale));
        int height = Math.max(1, Math.round(source.getHeight() * scale));
        Bitmap resized = Bitmap.createScaledBitmap(source, width, height, true);
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        if (!resized.compress(Bitmap.CompressFormat.JPEG, 62, output)) {
            throw new IOException("Foto tidak dapat dikompres.");
        }
        if (resized != source) resized.recycle();
        return "data:image/jpeg;base64,"
            + android.util.Base64.encodeToString(output.toByteArray(), android.util.Base64.NO_WRAP);
    }

    private void setPhotoPreview() {
        if (photoPreview == null || photoDataUrl == null) return;
        Bitmap bitmap = decodeDataUrl(photoDataUrl);
        if (bitmap != null) photoPreview.setImageBitmap(bitmap);
    }

    private Bitmap decodeDataUrl(String value) {
        int comma = value.indexOf(',');
        if (comma < 0) return null;
        try {
            byte[] bytes = android.util.Base64.decode(value.substring(comma + 1), android.util.Base64.DEFAULT);
            return BitmapFactory.decodeByteArray(bytes, 0, bytes.length);
        } catch (IllegalArgumentException error) {
            return null;
        }
    }

    private void confirmSos() {
        new AlertDialog.Builder(this)
            .setTitle("Kirim sinyal SOS?")
            .setMessage("Status Trip akan berubah menjadi Kendala dan Dispatch Ops menerima laporan darurat dengan lokasi terakhir.")
            .setNegativeButton("Batal", null)
            .setPositiveButton("Kirim SOS", (dialog, which) -> sendIncidentReport(true))
            .show();
    }

    private void sendIncidentReport(boolean sos) {
        if (requestInProgress || shipment == null) return;
        try {
            String time = nowTime();
            String category = sos
                ? "DARURAT / SOS (Kecelakaan / Keamanan)"
                : incidentTypeInput.getSelectedItem().toString();
            String note = incidentNoteInput == null ? "" : incidentNoteInput.getText().toString().trim();
            String detail = (note.isEmpty() ? "Laporan dari aplikasi Driver." : note)
                + " | Posisi GPS: " + coordinates() + " (Supir: "
                + shipment.optString("driverName", displayUser()) + ")";
            String id = "ALT-" + System.currentTimeMillis();
            JSONObject alert = new JSONObject()
                .put("id", id)
                .put("shipmentId", shipment.optString("id"))
                .put("tripCode", shipment.optString("tripCode"))
                .put("ownerUid", user.optString("uid"))
                .put("severity", sos ? "critical" : "warning")
                .put("nopol", shipment.optString("nopol"))
                .put("doNumber", shipment.optString("doNumber"))
                .put("driver", shipment.optString("driverName", displayUser()))
                .put("title", category)
                .put("detail", detail)
                .put("time", time)
                .put("lat", shipment.opt("lat") == null ? JSONObject.NULL : shipment.opt("lat"))
                .put("lng", shipment.opt("lng") == null ? JSONObject.NULL : shipment.opt("lng"))
                .put("resolved", false);
            JSONArray timeline = timeline();
            timeline.put(new JSONObject()
                .put("time", time)
                .put("title", sos ? "SINYAL DARURAT SOS DIKIRIM" : "Laporan Kendala: " + category)
                .put("desc", detail)
                .put("done", true));
            JSONObject updates = new JSONObject().put("timelineJson", timeline.toString());
            if (sos) {
                updates.put("status", "Kendala")
                    .put("speed", 0)
                    .put("engineStatus", "ALERT SOS • Butuh Bantuan Segera");
            }
            requestInProgress = true;
            showLoading("Mengirim laporan ke Dispatch Ops...");
            io.execute(() -> {
                try {
                    DriverFirebaseRest.createAlert(this, alert);
                    DriverFirebaseRest.updateShipment(this, shipment.optString("id"), updates);
                    JSONObject fresh = DriverFirebaseRest.loadClaimedTrip(
                        this,
                        shipment.optString("id"),
                        shipment.optString("tripCode")
                    );
                    main.post(() -> {
                        requestInProgress = false;
                        shipment = fresh;
                        loadAlerts();
                        showDriverScreen();
                        showToast(sos ? "Sinyal SOS terkirim." : "Laporan kendala terkirim.", Toast.LENGTH_LONG);
                    });
                } catch (IOException error) {
                    main.post(() -> {
                        requestInProgress = false;
                        showDriverScreen();
                        showToast("Laporan gagal disinkronkan: " + error.getMessage(), Toast.LENGTH_LONG);
                    });
                }
            });
        } catch (JSONException error) {
            showToast("Laporan tidak dapat disiapkan.", Toast.LENGTH_LONG);
        }
    }

    private void pushShipmentUpdates(JSONObject updates, String successMessage) {
        if (requestInProgress || shipment == null) return;
        String shipmentId = shipment.optString("id");
        String tripCode = shipment.optString("tripCode");
        requestInProgress = true;
        showLoading("Menyinkronkan perubahan ke Admin...");
        io.execute(() -> {
            try {
                DriverFirebaseRest.updateShipment(this, shipmentId, updates);
                JSONObject fresh = DriverFirebaseRest.loadClaimedTrip(this, shipmentId, tripCode);
                main.post(() -> {
                    requestInProgress = false;
                    shipment = fresh;
                    showDriverScreen();
                    showToast(successMessage, Toast.LENGTH_LONG);
                });
            } catch (IOException error) {
                main.post(() -> {
                    requestInProgress = false;
                    showDriverScreen();
                    showToast("Perubahan belum tersinkron: " + error.getMessage(), Toast.LENGTH_LONG);
                });
            }
        });
    }

    private void refreshShipment(boolean showErrors) {
        if (requestInProgress || refreshInProgress || shipment == null) return;
        refreshInProgress = true;
        String id = shipment.optString("id");
        String code = shipment.optString("tripCode");
        io.execute(() -> {
            try {
                JSONObject latest = DriverFirebaseRest.loadClaimedTrip(this, id, code);
                main.post(() -> {
                    refreshInProgress = false;
                    if (shipment == null || !id.equals(shipment.optString("id"))) return;
                    shipment = latest;
                    if (selectedTab != 2) showDriverScreen();
                });
            } catch (IOException error) {
                main.post(() -> {
                    refreshInProgress = false;
                    if (showErrors) showToast("Sinkronisasi gagal: " + error.getMessage(), Toast.LENGTH_LONG);
                });
            }
        });
    }

    private void loadAlerts() {
        io.execute(() -> {
            try {
                JSONArray loaded = DriverFirebaseRest.loadDriverAlerts(this);
                main.post(() -> {
                    alerts = loaded;
                    if (shipment != null && selectedTab == 3) showDriverScreen();
                });
            } catch (IOException error) {
                main.post(() -> {
                    if (shipment != null && selectedTab == 3) {
                        showToast("Riwayat laporan belum dapat dimuat.", Toast.LENGTH_LONG);
                    }
                });
            }
        });
    }

    private void toggleGps() {
        if (prefs().getBoolean("tracking_enabled", false)) {
            stopGps();
        } else {
            beginGpsPermissionFlow();
        }
    }

    private void beginGpsPermissionFlow() {
        if (shipment == null) return;
        if (checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[] {
                Manifest.permission.ACCESS_FINE_LOCATION,
                Manifest.permission.ACCESS_COARSE_LOCATION
            }, REQUEST_FINE_LOCATION);
            return;
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q
            && checkSelfPermission(Manifest.permission.ACCESS_BACKGROUND_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                new AlertDialog.Builder(this)
                    .setTitle("Izinkan lokasi sepanjang waktu")
                    .setMessage("Pilih Lokasi lalu Izinkan sepanjang waktu agar GPS tetap aktif saat aplikasi tertutup.")
                    .setNegativeButton("Nanti", null)
                    .setPositiveButton("Buka pengaturan", (dialog, which) -> {
                        Intent settings = new Intent(
                            Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                            Uri.parse("package:" + getPackageName())
                        );
                        startActivityForResult(settings, REQUEST_BACKGROUND_SETTINGS);
                    })
                    .show();
            } else {
                requestPermissions(
                    new String[] {Manifest.permission.ACCESS_BACKGROUND_LOCATION},
                    REQUEST_BACKGROUND_LOCATION
                );
            }
            return;
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU
            && checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(
                new String[] {Manifest.permission.POST_NOTIFICATIONS},
                REQUEST_NOTIFICATIONS
            );
            return;
        }
        LocationManager manager = getSystemService(LocationManager.class);
        if (manager == null || !manager.isProviderEnabled(LocationManager.GPS_PROVIDER)) {
            new AlertDialog.Builder(this)
                .setTitle("Nyalakan layanan Lokasi")
                .setMessage("GPS perangkat harus aktif agar posisi dapat dikirim ke Admin dan Klien.")
                .setNegativeButton("Batal", null)
                .setPositiveButton("Buka pengaturan", (dialog, which) ->
                    startActivityForResult(new Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS), REQUEST_LOCATION_SETTINGS))
                .show();
            return;
        }
        promptBatteryExemption();
    }

    private void promptBatteryExemption() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            PowerManager power = (PowerManager) getSystemService(POWER_SERVICE);
            if (power != null && !power.isIgnoringBatteryOptimizations(getPackageName())) {
                new AlertDialog.Builder(this)
                    .setTitle("Izinkan GPS berjalan di background")
                    .setMessage("Pengecualian optimasi baterai membantu menjaga GPS aktif. Kebijakan perangkat tetap dapat membatasi aplikasi.")
                    .setNegativeButton("Lewati", (dialog, which) -> startGpsService())
                    .setPositiveButton("Izinkan", (dialog, which) -> {
                        try {
                            startActivityForResult(
                                new Intent(
                                    Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS,
                                    Uri.parse("package:" + getPackageName())
                                ),
                                REQUEST_BATTERY_SETTINGS
                            );
                        } catch (Exception error) {
                            startGpsService();
                        }
                    })
                    .show();
                return;
            }
        }
        startGpsService();
    }

    private void startGpsService() {
        prefs().edit().putBoolean("tracking_enabled", true).apply();
        Intent service = new Intent(this, BackgroundLocationService.class)
            .setAction(BackgroundLocationService.ACTION_START);
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) startForegroundService(service);
            else startService(service);
            updateGpsViews();
            showToast("GPS sedang dinyalakan.", Toast.LENGTH_SHORT);
        } catch (Exception error) {
            prefs().edit().putBoolean("tracking_enabled", false).apply();
            showToast("Layanan GPS tidak dapat dimulai: " + error.getMessage(), Toast.LENGTH_LONG);
        }
    }

    private void resumeGpsServiceIfNeeded() {
        if (!prefs().getBoolean("tracking_enabled", false)) return;
        if (checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION)
                != PackageManager.PERMISSION_GRANTED
            || (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q
                && checkSelfPermission(Manifest.permission.ACCESS_BACKGROUND_LOCATION)
                    != PackageManager.PERMISSION_GRANTED)) {
            prefs().edit().putBoolean("tracking_enabled", false).putBoolean("gps_active", false).apply();
            updateGpsViews();
            showToast("Izin lokasi berubah. Aktifkan kembali GPS untuk melanjutkan.", Toast.LENGTH_LONG);
            return;
        }
        Intent service = new Intent(this, BackgroundLocationService.class)
            .setAction(BackgroundLocationService.ACTION_START);
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) startForegroundService(service);
            else startService(service);
        } catch (Exception error) {
            prefs().edit().putBoolean("tracking_enabled", false).apply();
            updateGpsViews();
            showToast("Layanan GPS tidak dapat dipulihkan: " + error.getMessage(), Toast.LENGTH_LONG);
        }
    }

    private void stopGps() {
        String requestId = UUID.randomUUID().toString();
        Intent service = new Intent(this, BackgroundLocationService.class)
            .setAction(BackgroundLocationService.ACTION_STOP)
            .putExtra("requestId", requestId);
        try {
            startService(service);
            prefs().edit().putBoolean("tracking_enabled", false).apply();
            updateGpsViews();
        } catch (Exception error) {
            showToast("GPS belum dapat dihentikan: " + error.getMessage(), Toast.LENGTH_LONG);
        }
    }

    private void askLogout() {
        new AlertDialog.Builder(this)
            .setTitle("Keluar akun Driver?")
            .setMessage("Sesi tersimpan akan dihapus. GPS aktif akan dihentikan terlebih dahulu.")
            .setNegativeButton("Batal", null)
            .setPositiveButton("Keluar akun", (dialog, which) -> logout())
            .show();
    }

    private void logout() {
        if (prefs().getBoolean("tracking_enabled", false)) {
            pendingLogout = true;
            pendingStopId = UUID.randomUUID().toString();
            Intent service = new Intent(this, BackgroundLocationService.class)
                .setAction(BackgroundLocationService.ACTION_STOP)
                .putExtra("requestId", pendingStopId);
            try {
                startService(service);
                showLoading("Menghentikan GPS dan keluar akun...");
            } catch (Exception error) {
                pendingLogout = false;
                showToast("GPS tidak dapat dihentikan. Akun belum dikeluarkan.", Toast.LENGTH_LONG);
            }
            return;
        }
        finishManualLogout(null);
    }

    private void changeTrip() {
        new AlertDialog.Builder(this)
            .setTitle("Ganti Trip?")
            .setMessage("Trip saat ini akan dilepas dari aplikasi. Riwayat dan akun tetap tersimpan.")
            .setNegativeButton("Batal", null)
            .setPositiveButton("Lanjutkan", (dialog, which) -> {
                if (!prefs().getBoolean("tracking_enabled", false)) {
                    finishTripChange(null);
                    return;
                }
                pendingTripChange = true;
                pendingStopId = UUID.randomUUID().toString();
                Intent service = new Intent(this, BackgroundLocationService.class)
                    .setAction(BackgroundLocationService.ACTION_STOP)
                    .putExtra("requestId", pendingStopId);
                try {
                    startService(service);
                    showLoading("Menghentikan GPS sebelum mengganti Trip...");
                } catch (Exception error) {
                    pendingTripChange = false;
                    pendingStopId = null;
                    showToast("GPS tidak dapat dihentikan. Trip belum diganti.", Toast.LENGTH_LONG);
                }
            })
            .show();
    }

    private void finishTripChange(String stopError) {
        pendingTripChange = false;
        pendingStopId = null;
        clearActiveTrip();
        shipment = null;
        photoDataUrl = null;
        signaturePad = null;
        showTripCodeScreen(null);
        if (stopError != null) {
            showToast("GPS dihentikan, tetapi status terakhir belum tersinkron: " + stopError, Toast.LENGTH_LONG);
        }
    }

    private void finishManualLogout(String stopError) {
        pendingLogout = false;
        pendingStopId = null;
        DriverFirebaseRest.clearSession(this);
        clearActiveTrip();
        user = null;
        shipment = null;
        photoDataUrl = null;
        signaturePad = null;
        showLoginScreen(null);
        if (stopError != null) {
            showToast("Sesi keluar. Status GPS terakhir belum tersinkron: " + stopError, Toast.LENGTH_LONG);
        }
    }

    private void clearActiveTrip() {
        prefs().edit()
            .remove("shipment_id")
            .remove("trip_code")
            .apply();
    }

    @SuppressLint("UnspecifiedRegisterReceiverFlag")
    private void registerGpsReceiver() {
        IntentFilter filter = new IntentFilter(ACTION_GPS_STATUS);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            registerReceiver(gpsReceiver, filter, Context.RECEIVER_NOT_EXPORTED);
        } else {
            registerReceiver(gpsReceiver, filter);
        }
        receiverRegistered = true;
    }

    private void showTab(int tab) {
        selectedTab = tab;
        showDriverScreen();
    }

    private LinearLayout bottomTabs() {
        LinearLayout tabs = new LinearLayout(this);
        tabs.setOrientation(LinearLayout.HORIZONTAL);
        tabs.setPadding(dp(5), dp(5), dp(5), dp(5));
        tabs.setBackgroundColor(Color.WHITE);
        String[] names = {"Beranda", "Surat Jalan", "e-POD", "Bantuan"};
        for (int i = 0; i < names.length; i++) {
            final int index = i;
            Button tab = new Button(this);
            tab.setText(names[i]);
            tab.setTextSize(10);
            tab.setAllCaps(false);
            tab.setTextColor(selectedTab == i ? ORANGE : MUTED);
            tab.setBackgroundColor(Color.TRANSPARENT);
            tab.setOnClickListener(view -> showTab(index));
            tabs.addView(tab, new LinearLayout.LayoutParams(0, dp(48), 1));
        }
        return tabs;
    }

    private View topBar(String title, String action, Runnable onAction) {
        return topBar(title, action, onAction, "");
    }

    private View topBar(String title, String action, Runnable onAction, String subtitle) {
        LinearLayout bar = new LinearLayout(this);
        bar.setGravity(Gravity.CENTER_VERTICAL);
        bar.setPadding(dp(16), dp(12), dp(12), dp(12));
        bar.setBackgroundColor(NAVY);
        LinearLayout titles = vertical();
        TextView name = text(title, 16, Color.WHITE, true);
        titles.addView(name);
        if (!subtitle.isEmpty()) titles.addView(text(subtitle, 11, Color.rgb(203, 213, 225), false));
        bar.addView(titles, new LinearLayout.LayoutParams(0, -2, 1));
        Button button = new Button(this);
        button.setText(action);
        button.setTextSize(11);
        button.setAllCaps(false);
        button.setTextColor(Color.WHITE);
        button.setBackground(roundDrawable(Color.rgb(51, 65, 85), 12));
        button.setOnClickListener(view -> onAction.run());
        bar.addView(button, new LinearLayout.LayoutParams(-2, dp(42)));
        return bar;
    }

    private LinearLayout pageColumn() {
        LinearLayout page = vertical();
        page.setBackgroundColor(Color.rgb(248, 250, 252));
        return page;
    }

    private LinearLayout vertical() {
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        return layout;
    }

    private LinearLayout card() {
        LinearLayout layout = vertical();
        layout.setPadding(dp(15), dp(14), dp(15), dp(14));
        layout.setBackground(roundDrawable(Color.WHITE, 18));
        layout.setElevation(dp(1));
        return layout;
    }

    private LinearLayout cardTitle(String title, String value) {
        LinearLayout wrap = card();
        wrap.addView(text(title.toUpperCase(Locale.ROOT), 11, MUTED, true));
        wrap.addView(text(value, 20, NAVY, true));
        return wrap;
    }

    private TextView sectionTitle(String value) {
        TextView view = text(value, 16, NAVY, true);
        view.setPadding(dp(2), dp(2), 0, dp(8));
        return view;
    }

    private TextView text(String value, int size, int color, boolean bold) {
        TextView view = new TextView(this);
        view.setText(value);
        view.setTextSize(size);
        view.setTextColor(color);
        if (bold) view.setTypeface(android.graphics.Typeface.DEFAULT, android.graphics.Typeface.BOLD);
        view.setPadding(0, dp(2), 0, dp(2));
        return view;
    }

    private View messageCard(String value, int color) {
        TextView view = text(value, 13, NAVY, false);
        view.setPadding(dp(12), dp(11), dp(12), dp(11));
        view.setBackground(roundDrawable(color, 12));
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(-1, -2);
        params.bottomMargin = dp(12);
        view.setLayoutParams(params);
        return view;
    }

    private EditText input(String hint, int inputType) {
        EditText edit = new EditText(this);
        edit.setSingleLine(inputType != (InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_MULTI_LINE));
        edit.setHint(hint);
        edit.setTextSize(15);
        edit.setTextColor(NAVY);
        edit.setHintTextColor(MUTED);
        edit.setInputType(inputType);
        edit.setPadding(dp(14), dp(11), dp(14), dp(11));
        edit.setBackground(roundDrawable(Color.WHITE, 12));
        return edit;
    }

    private Button actionButton(String title, int color, Runnable action) {
        Button button = new Button(this);
        button.setText(title);
        button.setTextColor(Color.WHITE);
        button.setTextSize(14);
        button.setAllCaps(false);
        button.setTypeface(android.graphics.Typeface.DEFAULT, android.graphics.Typeface.BOLD);
        button.setBackground(roundDrawable(color, 14));
        button.setOnClickListener(view -> action.run());
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(-1, dp(50));
        params.topMargin = dp(2);
        params.bottomMargin = dp(2);
        button.setLayoutParams(params);
        return button;
    }

    private Spinner spinner(String[] options) {
        Spinner spinner = new Spinner(this);
        ArrayAdapter<String> adapter = new ArrayAdapter<>(
            this,
            android.R.layout.simple_spinner_item,
            options
        );
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinner.setAdapter(adapter);
        spinner.setBackground(roundDrawable(Color.WHITE, 12));
        return spinner;
    }

    private void addDetail(LinearLayout parent, String label, String value) {
        TextView row = text(label + "\n" + value, 13, NAVY, false);
        row.setPadding(0, dp(7), 0, dp(7));
        parent.addView(row);
    }

    private GradientDrawable roundDrawable(int color, int radius) {
        GradientDrawable drawable = new GradientDrawable();
        drawable.setColor(color);
        drawable.setCornerRadius(dp(radius));
        return drawable;
    }

    private void addSpace(LinearLayout parent, int height) {
        View space = new View(this);
        parent.addView(space, new LinearLayout.LayoutParams(1, dp(height)));
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }

    private void updateGpsViews() {
        if (shipment == null || gpsStatusView == null) return;
        gpsStatusView.setText(gpsStatusLabel());
        gpsStatusView.setTextColor(gpsActive() ? Color.rgb(5, 150, 105) : ORANGE);
        gpsCoordsView.setText(coordinates());
        gpsSpeedView.setText("Kecepatan: " + shipment.optInt("speed", 0) + " km/j");
        if (gpsToggleButton != null) {
            gpsToggleButton.setText(prefs().getBoolean("tracking_enabled", false) ? "Hentikan GPS" : "Aktifkan GPS");
        }
        if (routeOverviewView != null) routeOverviewView.invalidate();
    }

    private String gpsStatusLabel() {
        if (gpsActive()) return "GPS AKTIF • Sinkron";
        return prefs().getBoolean("tracking_enabled", false)
            ? "GPS MENUNGGU POSISI"
            : "GPS BELUM AKTIF";
    }

    private boolean gpsActive() {
        return shipment != null && shipment.optBoolean("gpsActive", false);
    }

    private boolean hasLocation() {
        return shipment != null
            && shipment.has("lat")
            && shipment.has("lng")
            && Double.isFinite(shipment.optDouble("lat", Double.NaN))
            && Double.isFinite(shipment.optDouble("lng", Double.NaN));
    }

    private String coordinates() {
        return hasLocation()
            ? String.format(Locale.US, "%.5f, %.5f", shipment.optDouble("lat"), shipment.optDouble("lng"))
            : "Menunggu koordinat GPS";
    }

    private JSONArray timeline() throws JSONException {
        JSONArray items = shipment.optJSONArray("timeline");
        return items == null ? new JSONArray() : new JSONArray(items.toString());
    }

    private boolean timelineContains(JSONArray items, String text) {
        if (items == null) return false;
        for (int i = 0; i < items.length(); i++) {
            JSONObject item = items.optJSONObject(i);
            if (item != null && item.optString("title").toLowerCase(Locale.ROOT).contains(text)) return true;
        }
        return false;
    }

    private String displayUser() {
        if (shipment != null && !shipment.optString("driverName", "").isEmpty()) {
            return shipment.optString("driverName");
        }
        if (user != null && !user.optString("email", "").isEmpty()) return user.optString("email");
        return "Driver";
    }

    private String nowTime() {
        SimpleDateFormat format = new SimpleDateFormat("HH:mm 'WIB'", new Locale("id", "ID"));
        format.setTimeZone(TimeZone.getTimeZone("Asia/Jakarta"));
        return format.format(new Date());
    }

    private void openRoute() {
        if (!hasLocation()) {
            showToast("Aktifkan GPS dan tunggu sampai koordinat tampil.", Toast.LENGTH_LONG);
            return;
        }
        JSONArray points = shipment.optJSONArray("waypoints");
        if (points == null || points.length() < 2) {
            showToast("Titik muat dan tujuan belum lengkap. Hubungi Admin.", Toast.LENGTH_LONG);
            return;
        }
        try {
            JSONArray destination = points.getJSONArray(points.length() - 1);
            StringBuilder url = new StringBuilder("https://www.google.com/maps/dir/?api=1");
            url.append("&origin=").append(shipment.optDouble("lat")).append(",").append(shipment.optDouble("lng"));
            url.append("&destination=").append(destination.getDouble(0)).append(",").append(destination.getDouble(1));
            url.append("&travelmode=driving");
            if (points.length() > 2) {
                StringBuilder waypoints = new StringBuilder();
                for (int i = 1; i < points.length() - 1; i++) {
                    if (waypoints.length() > 0) waypoints.append("|");
                    JSONArray point = points.getJSONArray(i);
                    waypoints.append(point.getDouble(0)).append(",").append(point.getDouble(1));
                }
                url.append("&waypoints=").append(Uri.encode(waypoints.toString()));
            }
            startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(url.toString())));
        } catch (Exception error) {
            showToast("Rute tidak dapat dibuka: " + error.getMessage(), Toast.LENGTH_LONG);
        }
    }

    private void openWhatsApp() {
        String location = hasLocation()
            ? "https://maps.google.com/?q=" + shipment.optDouble("lat") + "," + shipment.optDouble("lng")
            : "Lokasi GPS belum tersedia";
        String message = "Halo Dispatch Ops PT Artha Tama Logistik (ARTALOG),\n"
            + "Laporan Driver:\n"
            + "Nama: " + shipment.optString("driverName", displayUser()) + "\n"
            + "Armada: " + shipment.optString("nopol") + " (" + shipment.optString("vehicleType") + ")\n"
            + "DO / Trip: " + shipment.optString("doNumber") + " / " + shipment.optString("tripCode") + "\n"
            + "Status: " + shipment.optString("status") + "\n"
            + "Lokasi: " + location;
        Uri uri = Uri.parse("https://wa.me/6282122358349?text=" + Uri.encode(message));
        try {
            startActivity(new Intent(Intent.ACTION_VIEW, uri));
        } catch (Exception error) {
            showToast("WhatsApp tidak dapat dibuka.", Toast.LENGTH_LONG);
        }
    }

    private void showToast(String message, int duration) {
        Toast.makeText(this, message, duration).show();
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == REQUEST_FINE_LOCATION
            && checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED) {
            beginGpsPermissionFlow();
        } else if (requestCode == REQUEST_BACKGROUND_LOCATION
            && checkSelfPermission(Manifest.permission.ACCESS_BACKGROUND_LOCATION) == PackageManager.PERMISSION_GRANTED) {
            beginGpsPermissionFlow();
        } else if (requestCode == REQUEST_NOTIFICATIONS
            && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU
            && checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED) {
            beginGpsPermissionFlow();
        } else if (requestCode == REQUEST_FINE_LOCATION
            || requestCode == REQUEST_BACKGROUND_LOCATION
            || requestCode == REQUEST_NOTIFICATIONS) {
            showToast("Izin diperlukan agar GPS dapat berjalan di background.", Toast.LENGTH_LONG);
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == REQUEST_PHOTO) {
            onPhotoResult(resultCode, data);
        } else if (requestCode == REQUEST_BACKGROUND_SETTINGS
            || requestCode == REQUEST_LOCATION_SETTINGS
            || requestCode == REQUEST_BATTERY_SETTINGS) {
            beginGpsPermissionFlow();
        }
    }

    private final class RouteOverviewView extends View {
        private final JSONObject trip;
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);

        RouteOverviewView(Context context, JSONObject trip) {
            super(context);
            this.trip = trip;
            setBackground(roundDrawable(Color.rgb(239, 246, 255), 16));
            setLayoutParams(new LinearLayout.LayoutParams(-1, dp(180)));
        }

        @Override
        protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            JSONArray points = trip.optJSONArray("waypoints");
            if (points == null || points.length() < 2) {
                paint.setColor(MUTED);
                paint.setTextSize(dp(14));
                canvas.drawText("Titik rute belum tersedia", dp(16), getHeight() / 2f, paint);
                return;
            }
            float left = dp(28);
            float right = getWidth() - dp(28);
            float top = dp(28);
            float bottom = getHeight() - dp(30);
            ArrayList<float[]> coords = new ArrayList<>();
            double minLat = Double.MAX_VALUE;
            double maxLat = -Double.MAX_VALUE;
            double minLng = Double.MAX_VALUE;
            double maxLng = -Double.MAX_VALUE;
            for (int i = 0; i < points.length(); i++) {
                JSONArray point = points.optJSONArray(i);
                if (point == null || point.length() < 2) continue;
                double lat = point.optDouble(0, Double.NaN);
                double lng = point.optDouble(1, Double.NaN);
                if (!Double.isFinite(lat) || !Double.isFinite(lng)) continue;
                coords.add(new float[] {(float) lat, (float) lng});
                minLat = Math.min(minLat, lat);
                maxLat = Math.max(maxLat, lat);
                minLng = Math.min(minLng, lng);
                maxLng = Math.max(maxLng, lng);
            }
            if (coords.size() < 2) return;
            double latSpan = Math.max(0.001, maxLat - minLat);
            double lngSpan = Math.max(0.001, maxLng - minLng);
            Path route = new Path();
            for (int i = 0; i < coords.size(); i++) {
                float[] point = coords.get(i);
                float x = left + (float) ((point[1] - minLng) / lngSpan) * (right - left);
                float y = bottom - (float) ((point[0] - minLat) / latSpan) * (bottom - top);
                if (i == 0) route.moveTo(x, y);
                else route.lineTo(x, y);
            }
            paint.setColor(Color.rgb(2, 132, 199));
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(dp(4));
            paint.setStrokeCap(Paint.Cap.ROUND);
            canvas.drawPath(route, paint);
            paint.setStyle(Paint.Style.FILL);
            for (int i = 0; i < coords.size(); i++) {
                float[] point = coords.get(i);
                float x = left + (float) ((point[1] - minLng) / lngSpan) * (right - left);
                float y = bottom - (float) ((point[0] - minLat) / latSpan) * (bottom - top);
                paint.setColor(i == coords.size() - 1 ? ORANGE : Color.rgb(37, 99, 235));
                canvas.drawCircle(x, y, dp(10), paint);
                paint.setColor(Color.WHITE);
                paint.setTextSize(dp(10));
                paint.setTextAlign(Paint.Align.CENTER);
                canvas.drawText(String.valueOf(i + 1), x, y + dp(3), paint);
            }
            if (hasLocation()) {
                float x = left + (float) ((shipment.optDouble("lng") - minLng) / lngSpan) * (right - left);
                float y = bottom - (float) ((shipment.optDouble("lat") - minLat) / latSpan) * (bottom - top);
                if (x >= left && x <= right && y >= top && y <= bottom) {
                    paint.setColor(Color.rgb(5, 150, 105));
                    canvas.drawCircle(x, y, dp(8), paint);
                }
            }
        }
    }

    private static final class Checkpoint {
        String status;
        String title;
        String description;
        String label;
        int routeIndex = -1;
        boolean toEpod;
    }
}
