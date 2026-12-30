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
import android.graphics.Color;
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
import android.text.method.HideReturnsTransformationMethod;
import android.text.method.PasswordTransformationMethod;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowInsets;
import android.webkit.JavascriptInterface;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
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
import org.osmdroid.util.GeoPoint;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.text.SimpleDateFormat;
import java.time.Instant;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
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
    private static final int BRAND_NAVY = Color.rgb(15, 42, 74);
    private static final int BRAND_BLUE = Color.rgb(29, 78, 216);
    private static final int BRAND_AMBER = Color.rgb(245, 158, 11);
    private static final int BRAND_GREEN = Color.rgb(16, 185, 129);
    private static final int BRAND_RED = Color.rgb(220, 38, 38);
    private static final int ORANGE = Color.rgb(234, 88, 12);
    private static final int MUTED = Color.rgb(100, 116, 139);

    private final ExecutorService io = Executors.newSingleThreadExecutor();
    private final ExecutorService routeIo = Executors.newSingleThreadExecutor();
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
    private EditText receiverRoleInput;
    private Spinner conditionInput;
    private Spinner incidentTypeInput;
    private EditText incidentNoteInput;
    private TextView gpsStatusView;
    private TextView gpsCoordsView;
    private TextView gpsSpeedView;
    private Button gpsToggleButton;
    private DriverRouteMapView driverRouteMapView;
    private final List<GeoPoint> routeGeometry = new ArrayList<>();
    private String lastRouteContext = "";
    private GeoPoint lastRoutedPosition;
    private long lastRouteRequestAt;
    private int routeRenderId;
    private boolean routeRequestPending;
    private EditText loginEmailInput;
    private EditText loginPasswordInput;
    private EditText tripCodeInput;
    private TextView syncStatusView;
    private String pendingErrorMessage;
    private WebView webView;
    private boolean webPageReady;
    private String webScreen = "login";
    private String webLoadingMessage;
    private boolean webSessionRecovery;
    private String webTripError;
    private AlertDialog routeMapDialog;
    private int homeMapLeft = -1;
    private int homeMapTop = -1;
    private int homeMapWidth = -1;
    private int homeMapHeight = -1;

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
                    shipment.put("gpsUpdatedAt", intent.getLongExtra("gpsUpdatedAt", 0));
                    shipment.put("gpsLastSeenAt", intent.getLongExtra("gpsLastSeenAt", 0));
                } catch (JSONException error) {
                    showToast("Data GPS dari layanan Android tidak valid.", Toast.LENGTH_SHORT);
                }
                updateGpsViews();
                updateRouteMap(false);
            }
            String gpsError = intent.getStringExtra("error");
            if (gpsError != null && !gpsError.isEmpty()) {
                pendingErrorMessage = "GPS belum tersinkron ke server: " + gpsError;
                if (shipment != null) showDriverScreen();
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
        webView = new WebView(this);
        WebSettings settings = webView.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);
        settings.setAllowFileAccess(true);
        settings.setAllowContentAccess(false);
        settings.setMixedContentMode(WebSettings.MIXED_CONTENT_NEVER_ALLOW);
        settings.setSupportZoom(false);
        webView.setOverScrollMode(View.OVER_SCROLL_NEVER);
        webView.addJavascriptInterface(new DriverWebBridge(), "Artalog");
        webView.setWebChromeClient(new WebChromeClient());
        webView.setWebViewClient(new WebViewClient() {
            @Override
            public void onPageFinished(WebView view, String url) {
                if (!"file:///android_asset/driver-app.html".equals(url)) return;
                webPageReady = true;
                pushWebState();
            }

            @Override
            public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
                Uri uri = request.getUrl();
                if ("file".equals(uri.getScheme())
                    && "file:///android_asset/driver-app.html".equals(uri.toString())) {
                    return false;
                }
                if ("https".equals(uri.getScheme())) {
                    try {
                        startActivity(new Intent(Intent.ACTION_VIEW, uri));
                    } catch (android.content.ActivityNotFoundException error) {
                        showToast("Tautan tidak dapat dibuka.", Toast.LENGTH_LONG);
                    }
                }
                return true;
            }
        });
        root = new FrameLayout(this);
        root.setClipChildren(true);
        root.setClipToPadding(true);
        root.setBackgroundColor(BRAND_NAVY);
        root.setOnApplyWindowInsetsListener((view, insets) -> {
            int topInset;
            int bottomInset;
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                android.graphics.Insets systemInsets = insets.getInsets(
                    WindowInsets.Type.statusBars()
                        | WindowInsets.Type.navigationBars()
                        | WindowInsets.Type.displayCutout()
                );
                topInset = systemInsets.top;
                bottomInset = systemInsets.bottom;
            } else {
                topInset = insets.getSystemWindowInsetTop();
                bottomInset = insets.getSystemWindowInsetBottom();
            }
            view.setPadding(0, topInset, 0, bottomInset);
            return insets;
        });
        root.addView(webView, new FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.MATCH_PARENT
        ));
        setContentView(root);
        root.requestApplyInsets();
        webView.loadUrl("file:///android_asset/driver-app.html");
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
        if (webView != null) webView.onResume();
        if (driverRouteMapView != null) driverRouteMapView.onResume();
    }

    @Override
    protected void onPause() {
        main.removeCallbacks(pollTask);
        if (webView != null) webView.onPause();
        if (driverRouteMapView != null) driverRouteMapView.onPause();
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
        routeIo.shutdownNow();
        if (webView != null) {
            webView.removeJavascriptInterface("Artalog");
            webView.destroy();
            webView = null;
        }
        if (driverRouteMapView != null) driverRouteMapView.onPause();
        super.onDestroy();
    }

    @Override
    public void onBackPressed() {
        if (routeMapDialog != null && routeMapDialog.isShowing()) {
            routeMapDialog.dismiss();
            return;
        }
        if (webPageReady) {
            webView.evaluateJavascript("window.handleAndroidBack && window.handleAndroidBack()", result -> {
                if (!"true".equals(result)) handleNativeBack();
            });
            return;
        }
        handleNativeBack();
    }

    private void handleNativeBack() {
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
                        if (DriverFirebaseRest.hasStoredSession(this)) {
                            showSessionRecoveryScreen(
                                "Sesi tetap tersimpan, tetapi belum dapat diverifikasi. Periksa koneksi lalu coba lagi."
                            );
                        } else {
                            showLoginScreen("Sesi aman tidak tersedia. Silakan masuk kembali.");
                        }
                    }
                });
            }

        });
    }

    private final class DriverWebBridge {
        @JavascriptInterface
        public void pageReady() {
            runOnUiThread(() -> {
                webPageReady = true;
                pushWebState();
            });
        }

        @JavascriptInterface
        public void signIn(String email, String password) {
            runOnUiThread(() -> NativeDriverActivity.this.signIn(email, password));
        }

        @JavascriptInterface
        public void restoreSession() {
            runOnUiThread(NativeDriverActivity.this::restoreSession);
        }

        @JavascriptInterface
        public void claimTrip(String code) {
            runOnUiThread(() -> NativeDriverActivity.this.claimTrip(code));
        }

        @JavascriptInterface
        public void toggleGps() {
            runOnUiThread(NativeDriverActivity.this::toggleGps);
        }

        @JavascriptInterface
        public void requestGpsPermission() {
            runOnUiThread(NativeDriverActivity.this::beginGpsPermissionFlow);
        }

        @JavascriptInterface
        public void refresh() {
            runOnUiThread(() -> {
                refreshShipment(true);
                updateGpsViews();
                if (!prefs().getBoolean("tracking_enabled", false)) return;
                Intent refreshIntent = new Intent(
                    NativeDriverActivity.this,
                    BackgroundLocationService.class
                ).setAction(BackgroundLocationService.ACTION_REFRESH);
                try {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                        startForegroundService(refreshIntent);
                    } else {
                        startService(refreshIntent);
                    }
                } catch (IllegalStateException | SecurityException error) {
                    showToast("GPS tidak dapat di-refresh: " + error.getMessage(), Toast.LENGTH_LONG);
                }
            });
        }

        @JavascriptInterface
        public void checkpoint() {
            runOnUiThread(NativeDriverActivity.this::advanceCheckpoint);
        }

        @JavascriptInterface
        public void openRouteMap() {
            runOnUiThread(NativeDriverActivity.this::showRouteMap);
        }

        @JavascriptInterface
        public void openNavigationRoute() {
            runOnUiThread(NativeDriverActivity.this::openRoute);
        }

        @JavascriptInterface
        public void updateHomeMapBounds(double left, double top, double width, double height, double scale) {
            runOnUiThread(() -> NativeDriverActivity.this.updateHomeMapBounds(left, top, width, height, scale));
        }

        @JavascriptInterface
        public void changeTrip() {
            runOnUiThread(NativeDriverActivity.this::changeTripFromWeb);
        }

        @JavascriptInterface
        public void logout() {
            runOnUiThread(NativeDriverActivity.this::logout);
        }

        @JavascriptInterface
        public void resetPassword() {
            runOnUiThread(NativeDriverActivity.this::showPasswordResetDialog);
        }

        @JavascriptInterface
        public void choosePhoto() {
            runOnUiThread(NativeDriverActivity.this::choosePhotoSource);
        }

        @JavascriptInterface
        public void submitEpod(String payload) {
            runOnUiThread(() -> submitEpodFromWeb(payload));
        }

        @JavascriptInterface
        public void report(String category, String note) {
            runOnUiThread(() -> sendIncidentReport(false, category, note));
        }

        @JavascriptInterface
        public void sendSos() {
            runOnUiThread(() -> sendIncidentReport(true, "", ""));
        }

        @JavascriptInterface
        public void openWhatsApp() {
            runOnUiThread(NativeDriverActivity.this::openWhatsApp);
        }

        @JavascriptInterface
        public void dial(String phone) {
            runOnUiThread(() -> dialPhone(phone));
        }

        @JavascriptInterface
        public void copy(String label, String value) {
            runOnUiThread(() -> copyToClipboard(label, value));
        }

        @JavascriptInterface
        public void navigate(String screen) {
            runOnUiThread(() -> {
                if (shipment == null) return;
                if ("suratjalan".equals(screen)) selectedTab = 1;
                else if ("epod".equals(screen)) selectedTab = 2;
                else if ("help".equals(screen)) selectedTab = 3;
                else if ("home".equals(screen)) selectedTab = 0;
                else return;
                webScreen = screen;
            });
        }
    }

    private void runWebScript(String script) {
        if (webView == null || !webPageReady) return;
        webView.post(() -> webView.evaluateJavascript(script, null));
    }

    private void showWebError(String message, String screen) {
        runWebScript("window.showNativeError("
            + JSONObject.quote(message) + "," + JSONObject.quote(screen) + ");");
    }

    private void showLoading(String message) {
        webLoadingMessage = message;
        pushWebState();
    }

    private void showLoginScreen(String message) {
        user = null;
        shipment = null;
        webScreen = "login";
        webSessionRecovery = DriverFirebaseRest.hasStoredSession(this);
        webTripError = null;
        webLoadingMessage = null;
        pendingErrorMessage = message;
        pushWebState();
    }

    private void showSessionRecoveryScreen(String message) {
        user = null;
        webScreen = "login";
        webSessionRecovery = true;
        webLoadingMessage = null;
        pendingErrorMessage = message;
        pushWebState();
    }

    private void pushWebState() {
        if (webView == null || !webPageReady) return;
        JSONObject state = new JSONObject();
        try {
            state.put("screen", webScreen);
            state.put("loading", webLoadingMessage != null);
            state.put("loadingMessage", webLoadingMessage == null ? "" : webLoadingMessage);
            state.put("sessionRecovery", webSessionRecovery);
            state.put("error", pendingErrorMessage == null ? "" : pendingErrorMessage);
            state.put("tripError", webTripError == null ? "" : webTripError);
            state.put("user", user == null ? JSONObject.NULL : user);
            state.put("shipment", shipment == null ? JSONObject.NULL : shipment);
            state.put("alerts", alerts);
            state.put("savedTripCode", prefs().getString("trip_code", ""));
            state.put("driverDisplayName", displayUser());
            state.put("gpsActive", gpsActive());
            state.put("trackingEnabled", prefs().getBoolean("tracking_enabled", false));
            state.put("gpsStatus", gpsStatusLabel());
            state.put("gpsSyncStatus", gpsSyncStatus());
            state.put("gpsConnected", gpsActive());
            state.put("gpsIndicatorState", gpsIndicatorState());
            state.put("coordinates", coordinates());
            state.put("speed", shipment == null ? 0 : shipment.optInt("speed", 0));
            GeoPoint position = getDriverPosition();
            state.put("latitude", position == null ? JSONObject.NULL : position.getLatitude());
            state.put("longitude", position == null ? JSONObject.NULL : position.getLongitude());
            Checkpoint checkpoint = shipment == null ? null : getCheckpoint();
            state.put("checkpoint", checkpoint == null
                ? JSONObject.NULL
                : checkpoint.title == null ? checkpoint.label : checkpoint.title);
            state.put("checkpointLabel", checkpoint == null ? "" : checkpoint.label);
        } catch (JSONException error) {
            showToast("Data tampilan aplikasi tidak dapat disiapkan.", Toast.LENGTH_LONG);
            return;
        }
        String script = "window.applyNativeState(" + state + ");";
        webView.post(() -> webView.evaluateJavascript(script, null));
    }

    private void signIn() {
        String email = loginEmailInput == null ? "" : loginEmailInput.getText().toString().trim();
        String password = loginPasswordInput == null ? "" : loginPasswordInput.getText().toString();
        signIn(email, password);
    }

    private void signIn(String email, String password) {
        if (requestInProgress) return;
        if (email.isEmpty() || password.isEmpty()) {
            showWebError("Email dan password harus diisi.", "login");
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
                    if (DriverFirebaseRest.hasStoredSession(this)) {
                        showSessionRecoveryScreen(error.getMessage());
                    } else {
                        showLoginScreen(error.getMessage());
                    }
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
        webScreen = "tripcode";
        webTripError = message;
        webLoadingMessage = null;
        pendingErrorMessage = null;
        webSessionRecovery = false;
        pushWebState();
    }

    private void claimTrip() {
        String code = tripCodeInput == null
            ? ""
            : tripCodeInput.getText().toString().toUpperCase(Locale.ROOT).replaceAll("\\s+", "");
        claimTrip(code);
    }

    private void claimTrip(String submittedCode) {
        if (requestInProgress) return;
        String code = submittedCode == null
            ? ""
            : submittedCode.toUpperCase(Locale.ROOT).replaceAll("\\s+", "");
        if (!code.matches("TRIP-[A-HJ-NP-Z2-9]{16}")) {
            showWebError("Masukkan kode Trip yang valid.", "tripcode");
            return;
        }
        String oldTrip = prefs().getString("trip_code", "");
        if (prefs().getBoolean("tracking_enabled", false) && !code.equals(oldTrip)) {
            showWebError("Hentikan GPS aktif sebelum mengganti Trip.", "tripcode");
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
                    .remove("last_lat")
                    .remove("last_lng")
                    .remove("gps_last_seen_at")
                    .remove("gps_updated_at")
                    .remove("gps_synced_at")
                    .remove("gps_sync_error_message")
                    .apply();
                main.post(() -> {
                    requestInProgress = false;
                    resetRouteState();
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
        webScreen = selectedTab == 1 ? "suratjalan"
            : selectedTab == 2 ? "epod"
            : selectedTab == 3 ? "help"
            : "home";
        webLoadingMessage = null;
        webTripError = null;
        webSessionRecovery = false;
        pushWebState();
        updateRouteMap(false);
        resumeGpsServiceIfNeeded();
        main.removeCallbacks(pollTask);
        main.postDelayed(pollTask, 30_000L);
    }

    private void buildHomeTab(LinearLayout content) {
        String status = shipment.optString("status", "Menunggu");
        LinearLayout tripSummary = card();
        LinearLayout summaryHeader = new LinearLayout(this);
        summaryHeader.setGravity(Gravity.CENTER_VERTICAL);
        TextView statusPill = text("●  " + status, 12, BRAND_NAVY, true);
        statusPill.setPadding(dp(10), dp(6), dp(10), dp(6));
        statusPill.setBackground(roundDrawable(Color.rgb(254, 243, 199), 18));
        summaryHeader.addView(statusPill, new LinearLayout.LayoutParams(0, -2, 1));
        Button changeTrip = new Button(this);
        changeTrip.setText("Ganti Trip");
        changeTrip.setTextSize(11);
        changeTrip.setAllCaps(false);
        changeTrip.setTextColor(NAVY);
        changeTrip.setBackground(roundDrawable(Color.rgb(241, 245, 249), 12));
        changeTrip.setOnClickListener(view -> changeTrip());
        summaryHeader.addView(changeTrip, new LinearLayout.LayoutParams(-2, dp(40)));
        tripSummary.addView(summaryHeader);
        addSpace(tripSummary, 12);
        tripSummary.addView(text("NOMOR DELIVERY ORDER (DO)", 10, MUTED, true));
        LinearLayout doRow = new LinearLayout(this);
        doRow.setGravity(Gravity.CENTER_VERTICAL);
        TextView doNumber = text(shipment.optString("doNumber", "—"), 15, BRAND_NAVY, true);
        doNumber.setTypeface(android.graphics.Typeface.MONOSPACE, android.graphics.Typeface.BOLD);
        doRow.addView(doNumber, new LinearLayout.LayoutParams(0, -2, 1));
        TextView copyDo = text("Salin", 11, BRAND_BLUE, true);
        copyDo.setPadding(dp(8), dp(7), dp(8), dp(7));
        copyDo.setOnClickListener(view -> {
            android.content.ClipboardManager clipboard = (android.content.ClipboardManager)
                getSystemService(CLIPBOARD_SERVICE);
            clipboard.setPrimaryClip(android.content.ClipData.newPlainText(
                "Nomor DO",
                shipment.optString("doNumber", "")
            ));
            showToast("Nomor DO disalin.", Toast.LENGTH_SHORT);
        });
        doRow.addView(copyDo);
        tripSummary.addView(doRow);
        addSpace(tripSummary, 6);
        tripSummary.addView(text(
            shipment.optString("origin", "Titik muat")
                + "  →  " + shipment.optString("destination", "Tujuan"),
            12,
            MUTED,
            false
        ));
        content.addView(tripSummary);
        addSpace(content, 12);

        content.addView(sectionTitle("Rute perjalanan"));
        if (driverRouteMapView == null) {
            driverRouteMapView = new DriverRouteMapView(this);
            driverRouteMapView.setOnRecenter(this::recenterRouteMap);
            driverRouteMapView.onResume();
        }
        if (driverRouteMapView.getParent() instanceof ViewGroup) {
            ((ViewGroup) driverRouteMapView.getParent()).removeView(driverRouteMapView);
        }
        LinearLayout.LayoutParams mapParams = new LinearLayout.LayoutParams(-1, dp(245));
        content.addView(driverRouteMapView, mapParams);
        addSpace(content, 8);
        content.addView(actionButton("Buka navigasi di Google Maps", BRAND_BLUE, this::openRoute));
        addSpace(content, 12);

        LinearLayout gpsCard = card();
        LinearLayout gpsHeader = new LinearLayout(this);
        gpsHeader.setGravity(Gravity.CENTER_VERTICAL);
        TextView gpsDot = text("●", 20, gpsActive() ? BRAND_GREEN : BRAND_AMBER, true);
        gpsHeader.addView(gpsDot);
        LinearLayout gpsLabels = vertical();
        gpsLabels.setPadding(dp(8), 0, dp(6), 0);
        gpsLabels.addView(text("Status Pelacakan GPS", 14, NAVY, true));
        gpsStatusView = text(gpsStatusLabel(), 12, gpsActive() ? BRAND_GREEN : BRAND_AMBER, true);
        gpsLabels.addView(gpsStatusView);
        gpsHeader.addView(gpsLabels, new LinearLayout.LayoutParams(0, -2, 1));
        gpsToggleButton = actionButton(
            prefs().getBoolean("tracking_enabled", false) ? "Hentikan GPS" : "Aktifkan GPS",
            prefs().getBoolean("tracking_enabled", false) ? BRAND_RED : BRAND_GREEN,
            this::toggleGps
        );
        gpsToggleButton.setTextSize(11);
        gpsHeader.addView(gpsToggleButton, new LinearLayout.LayoutParams(-2, dp(44)));
        gpsCard.addView(gpsHeader);
        addSpace(gpsCard, 10);
        LinearLayout gpsMetrics = new LinearLayout(this);
        gpsMetrics.setPadding(dp(10), dp(9), dp(10), dp(9));
        gpsMetrics.setBackground(roundDrawable(Color.rgb(248, 250, 252), 12));
        LinearLayout coordsColumn = vertical();
        coordsColumn.addView(text("KOORDINAT TERKINI", 9, MUTED, true));
        gpsCoordsView = text(coordinates(), 12, NAVY, true);
        gpsCoordsView.setTypeface(android.graphics.Typeface.MONOSPACE, android.graphics.Typeface.BOLD);
        coordsColumn.addView(gpsCoordsView);
        gpsMetrics.addView(coordsColumn, new LinearLayout.LayoutParams(0, -2, 1));
        View divider = new View(this);
        divider.setBackgroundColor(Color.rgb(226, 232, 240));
        LinearLayout.LayoutParams dividerParams = new LinearLayout.LayoutParams(dp(1), dp(38));
        dividerParams.setMargins(dp(8), 0, dp(8), 0);
        gpsMetrics.addView(divider, dividerParams);
        LinearLayout speedColumn = vertical();
        speedColumn.addView(text("KECEPATAN ARMADA", 9, MUTED, true));
        gpsSpeedView = text(shipment.optInt("speed", 0) + " km/j", 14, BRAND_NAVY, true);
        speedColumn.addView(gpsSpeedView);
        gpsMetrics.addView(speedColumn, new LinearLayout.LayoutParams(0, -2, 1));
        gpsCard.addView(gpsMetrics);
        content.addView(gpsCard);
        addSpace(content, 12);

        LinearLayout details = card();
        LinearLayout detailsHeader = new LinearLayout(this);
        detailsHeader.setGravity(Gravity.CENTER_VERTICAL);
        detailsHeader.addView(sectionTitle("Informasi Armada & Muatan"),
            new LinearLayout.LayoutParams(0, -2, 1));
        TextView plate = text(shipment.optString("nopol", "—"), 11, Color.WHITE, true);
        plate.setPadding(dp(8), dp(5), dp(8), dp(5));
        plate.setBackground(roundDrawable(NAVY, 8));
        detailsHeader.addView(plate);
        details.addView(detailsHeader);
        addDetail(details, "Tujuan bongkar", shipment.optString("clientName", shipment.optString("destination", "—"))
            + "\n" + shipment.optString("destinationAddress", shipment.optString("destination", "—")));
        addDetail(details, "PIC penerima", shipment.optString("clientPic", "—"));
        addDetail(details, "Jenis kendaraan", shipment.optString("vehicleType", "—"));
        addDetail(details, "Berat muatan", formatShipmentWeight(shipment));
        addDetail(details, "Jenis muatan", shipment.optString("cargoDesc", "—"));
        content.addView(details);
        addSpace(content, 12);
        content.addView(sectionTitle("Status & Riwayat Checkpoint"));
        Checkpoint checkpoint = getCheckpoint();
        content.addView(actionButton("＋  " + checkpoint.label, BRAND_BLUE, this::advanceCheckpoint));
        addSpace(content, 12);
        content.addView(text("Riwayat checkpoint", 13, NAVY, true));
        appendTimeline(content);
    }

    private void buildDocumentTab(LinearLayout content) {
        content.addView(sectionTitle("Dokumen Muatan Digital"));
        LinearLayout document = card();
        document.setPadding(dp(16), dp(16), dp(16), dp(18));
        TextView heading = text("SURAT JALAN", 20, BRAND_NAVY, true);
        document.addView(heading);
        TextView verified = text("●  Data Trip terverifikasi dari server", 11, BRAND_GREEN, true);
        document.addView(verified);
        addSpace(document, 12);
        addDetail(document, "Nomor DO", shipment.optString("doNumber", "—"));
        addDetail(document, "Kode Trip", shipment.optString("tripCode", "—"));
        addDetail(document, "Klien", shipment.optString("clientName", shipment.optString("destination", "-")));
        LinearLayout picRow = new LinearLayout(this);
        picRow.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout picDetails = vertical();
        picDetails.addView(text("PIC penerima", 11, MUTED, false));
        picDetails.addView(text(
            shipment.optString("clientPic", "—") + " • " + shipment.optString("clientPhone", "—"),
            13,
            NAVY,
            true
        ));
        picRow.addView(picDetails, new LinearLayout.LayoutParams(0, -2, 1));
        Button callPic = new Button(this);
        callPic.setText("Hubungi");
        callPic.setTextSize(11);
        callPic.setAllCaps(false);
        callPic.setTextColor(Color.WHITE);
        callPic.setBackground(roundDrawable(BRAND_GREEN, 10));
        callPic.setOnClickListener(view -> {
            String phone = shipment.optString("clientPhone", "").replaceAll("[^+0-9]", "");
            if (phone.isEmpty()) {
                showToast("Nomor PIC tidak tersedia.", Toast.LENGTH_SHORT);
                return;
            }
            startActivity(new Intent(Intent.ACTION_DIAL, Uri.parse("tel:" + phone)));
        });
        picRow.addView(callPic, new LinearLayout.LayoutParams(-2, dp(40)));
        document.addView(picRow);
        addSpace(document, 6);
        addDetail(document, "Alamat muat", shipment.optString("origin", "-"));
        addDetail(document, "Alamat bongkar", shipment.optString("destinationAddress", shipment.optString("destination", "-")));
        addDetail(document, "Armada & nomor polisi", shipment.optString("vehicleType", "-")
            + " • " + shipment.optString("nopol", "-"));
        addDetail(document, "Berat muatan", formatShipmentWeight(shipment));
        addDetail(document, "Deskripsi muatan", shipment.optString("cargoDesc", "-"));
        String instructions = shipment.optString("driverInstructions", "").trim();
        addDetail(document, "Instruksi khusus", instructions.isEmpty()
            ? "Tidak ada instruksi khusus pada data DO."
            : instructions);
        content.addView(document);
    }

    private void buildEpodTab(LinearLayout content) {
        JSONObject submittedEpod = shipment.optJSONObject("epod");
        if (submittedEpod != null && submittedEpod.optBoolean("verified", false)) {
            content.addView(sectionTitle("Bukti Pengiriman"));
            LinearLayout receipt = card();
            receipt.setBackground(roundDrawable(Color.WHITE, 18));
            TextView success = text("✓  e-POD Terkirim & Terverifikasi", 17, BRAND_GREEN, true);
            receipt.addView(success);
            receipt.addView(text(
                "Bukti pengiriman telah tersimpan pada data DO di server ARTALOG.",
                12,
                MUTED,
                false
            ));
            addSpace(receipt, 10);
            addDetail(receipt, "Waktu penyelesaian", submittedEpod.optString("signedAt", "—"));
            addDetail(receipt, "Nomor DO", shipment.optString("doNumber", "—"));
            addDetail(receipt, "Kondisi barang", submittedEpod.optString("condition", "—"));
            addDetail(receipt, "Diterima oleh", submittedEpod.optString("receiverName", shipment.optString("clientPic", "—")));
            addDetail(receipt, "Jabatan", submittedEpod.optString("receiverRole", "—"));
            String photo = submittedEpod.optString("photoDataUrl", "");
            Bitmap submittedPhoto = photo.isEmpty() ? null : decodeDataUrl(photo);
            if (submittedPhoto != null) {
                ImageView image = new ImageView(this);
                image.setImageBitmap(submittedPhoto);
                image.setScaleType(ImageView.ScaleType.CENTER_CROP);
                LinearLayout.LayoutParams imageParams = new LinearLayout.LayoutParams(-1, dp(150));
                imageParams.topMargin = dp(8);
                receipt.addView(image, imageParams);
            }
            String signatureData = submittedEpod.optString("signatureDataUrl", "");
            Bitmap submittedSignature = signatureData.isEmpty() ? null : decodeDataUrl(signatureData);
            if (submittedSignature != null) {
                receipt.addView(text("Tanda tangan penerima", 12, NAVY, true));
                ImageView signature = new ImageView(this);
                signature.setImageBitmap(submittedSignature);
                signature.setScaleType(ImageView.ScaleType.FIT_CENTER);
                signature.setBackground(roundDrawable(Color.rgb(248, 250, 252), 10));
                LinearLayout.LayoutParams signatureParams = new LinearLayout.LayoutParams(-1, dp(96));
                signatureParams.topMargin = dp(8);
                receipt.addView(signature, signatureParams);
            }
            addSpace(receipt, 10);
            receipt.addView(actionButton("Kembali ke Beranda Trip", BRAND_NAVY, () -> showTab(0)));
            content.addView(receipt);
            return;
        }

        content.addView(sectionTitle("Serah Terima & e-POD"));
        content.addView(text(
            "Lengkapi data penerima, foto bongkar, dan tanda tangan digital.",
            13,
            MUTED,
            false
        ));
        addSpace(content, 12);
        receiverNameInput = input("Nama lengkap penerima *", InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_CAP_WORDS);
        receiverNameInput.setText(shipment.optString("clientPic", ""));
        content.addView(receiverNameInput);
        addSpace(content, 8);
        receiverRoleInput = input("Jabatan / bagian penerima *", InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_CAP_WORDS);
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
        content.addView(actionButton("Ambil foto / pilih dari galeri", BRAND_BLUE, this::choosePhotoSource));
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
        content.addView(actionButton("Kirim / selesaikan pengiriman", BRAND_GREEN, this::submitEpod));
    }

    private void buildHelpTab(LinearLayout content) {
        content.addView(sectionTitle("Bantuan & Laporan"));
        content.addView(actionButton("TOMBOL DARURAT (SOS)", BRAND_RED, this::confirmSos));
        addSpace(content, 8);
        content.addView(actionButton("Hubungi Dispatch Ops via WhatsApp", BRAND_GREEN, this::openWhatsApp));
        addSpace(content, 12);
        content.addView(messageCard(
            "Laporan akan diteruskan ke Dispatch Ops ARTALOG beserta data Trip dan lokasi terakhir.",
            Color.rgb(239, 246, 255)
        ));
        incidentTypeInput = spinner(new String[] {
            "Kemacetan Parah / Pengalihan Rute",
            "Antrean Bongkar Lama di Lokasi",
            "Kendala Armada / Teknis Mesin",
            "Dokumen / Alamat Tidak Sesuai",
            "Lainnya"
        });
        content.addView(text("Jenis kendala", 12, NAVY, true));
        content.addView(incidentTypeInput);
        addSpace(content, 8);
        content.addView(text("Keterangan detail", 12, NAVY, true));
        incidentNoteInput = input("Jelaskan kendala (opsional)", InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_MULTI_LINE);
        incidentNoteInput.setMinLines(2);
        incidentNoteInput.setGravity(Gravity.TOP | Gravity.START);
        content.addView(incidentNoteInput);
        addSpace(content, 10);
        content.addView(actionButton("Kirim laporan kendala", BRAND_BLUE, () -> sendIncidentReport(false)));
        addSpace(content, 16);
        content.addView(sectionTitle("Riwayat laporan"));
        if (alerts.length() == 0) {
            content.addView(text("Belum ada laporan untuk Trip ini.", 13, MUTED, false));
        } else {
            for (int i = 0; i < alerts.length(); i++) {
                JSONObject alert = alerts.optJSONObject(i);
                if (alert == null) continue;
                LinearLayout row = card();
                String urgency = "critical".equals(alert.optString("severity")) ? "URGENT" : "LAPORAN";
                row.addView(text(urgency + "  •  " + alert.optString("time", ""), 10,
                    "critical".equals(alert.optString("severity")) ? BRAND_RED : BRAND_BLUE,
                    true));
                row.addView(text(alert.optString("title", "Laporan"), 14, NAVY, true));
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
            GeoPoint position = getDriverPosition();
            String note = position != null
                ? String.format(Locale.US, "GPS: %.4f, %.4f", position.getLatitude(), position.getLongitude())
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
        String receiver = receiverNameInput == null ? "" : receiverNameInput.getText().toString();
        String role = receiverRoleInput == null ? "" : receiverRoleInput.getText().toString();
        String condition = conditionInput == null || conditionInput.getSelectedItem() == null
            ? ""
            : conditionInput.getSelectedItem().toString();
        String notes = epodNotesInput == null ? "" : epodNotesInput.getText().toString();
        String signature = "";
        try {
            if (signaturePad != null && signaturePad.hasSignature()) {
                signature = "data:image/png;base64," + signaturePad.getSignatureBase64();
            }
        } catch (IOException error) {
            showWebError("Tanda tangan tidak dapat dibaca.", "epod");
            return;
        }
        submitEpodData(receiver, role, condition, notes, photoDataUrl, signature);
    }

    private void submitEpodFromWeb(String payload) {
        try {
            JSONObject form = new JSONObject(payload);
            submitEpodData(
                form.optString("receiverName"),
                form.optString("receiverRole"),
                form.optString("condition"),
                form.optString("notes"),
                form.optString("photoDataUrl"),
                form.optString("signatureDataUrl")
            );
        } catch (JSONException error) {
            showWebError("Form e-POD tidak valid.", "epod");
        }
    }

    private void submitEpodData(
        String receiverValue,
        String roleValue,
        String conditionValue,
        String notesValue,
        String photoValue,
        String signatureValue
    ) {
        if (requestInProgress) return;
        String receiver = receiverValue == null ? "" : receiverValue.trim();
        if (receiver.isEmpty()) {
            showWebError("Nama penerima wajib diisi.", "epod");
            return;
        }
        String role = roleValue == null ? "" : roleValue.trim();
        if (role.isEmpty()) {
            showWebError("Jabatan atau bagian penerima wajib diisi.", "epod");
            return;
        }
        if (photoValue == null || !photoValue.startsWith("data:image/")) {
            showWebError("Ambil atau pilih foto bukti bongkar terlebih dahulu.", "epod");
            return;
        }
        if (signatureValue == null || !signatureValue.startsWith("data:image/")) {
            showWebError("Minta penerima menandatangani bukti pengiriman.", "epod");
            return;
        }
        try {
            String condition = conditionValue == null || conditionValue.trim().isEmpty()
                ? "Lengkap & Baik"
                : conditionValue;
            String time = nowTime();
            JSONObject epod = new JSONObject()
                .put("receiverName", receiver)
                .put("receiverRole", role)
                .put("condition", condition)
                .put("notes", notesValue == null ? "" : notesValue.trim())
                .put("photoNote", "Foto bukti bongkar • Kondisi: " + condition)
                .put("photoDataUrl", photoValue)
                .put("signatureDataUrl", signatureValue)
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
        } catch (JSONException error) {
            showWebError(
                error.getMessage() == null ? "e-POD tidak dapat disiapkan." : error.getMessage(),
                "epod"
            );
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
            runWebScript("window.setNativePhoto(" + JSONObject.quote(photoDataUrl) + ");");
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
        String category = incidentTypeInput == null || incidentTypeInput.getSelectedItem() == null
            ? ""
            : incidentTypeInput.getSelectedItem().toString();
        String note = incidentNoteInput == null ? "" : incidentNoteInput.getText().toString();
        sendIncidentReport(sos, category, note);
    }

    private void sendIncidentReport(boolean sos, String submittedCategory, String submittedNote) {
        if (requestInProgress || shipment == null) return;
        try {
            String time = nowTime();
            String category = sos
                ? "DARURAT / SOS (Kecelakaan / Keamanan)"
                : (submittedCategory == null || submittedCategory.trim().isEmpty()
                    ? "Laporan Kendala"
                    : submittedCategory.trim());
            String note = submittedNote == null ? "" : submittedNote.trim();
            String detail = (note.isEmpty() ? "Laporan dari aplikasi Driver." : note)
                + " | Posisi GPS: " + coordinates() + " (Supir: "
                + shipment.optString("driverName", displayUser()) + ")";
            GeoPoint position = getDriverPosition();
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
                .put("lat", position == null ? JSONObject.NULL : position.getLatitude())
                .put("lng", position == null ? JSONObject.NULL : position.getLongitude())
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
                        pendingErrorMessage = null;
                        shipment = fresh;
                        loadAlerts();
                        showDriverScreen();
                        showToast(sos ? "Sinyal SOS terkirim." : "Laporan kendala terkirim.", Toast.LENGTH_LONG);
                    });
                } catch (IOException error) {
                    main.post(() -> {
                        requestInProgress = false;
                        pendingErrorMessage = "Laporan gagal disinkronkan: " + error.getMessage();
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
                    pendingErrorMessage = null;
                    shipment = fresh;
                    showDriverScreen();
                    showToast(successMessage, Toast.LENGTH_LONG);
                });
            } catch (IOException error) {
                main.post(() -> {
                    requestInProgress = false;
                    pendingErrorMessage = "Perubahan belum tersinkron: " + error.getMessage();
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
                    pendingErrorMessage = null;
                    shipment = latest;
                    if (selectedTab != 2) showDriverScreen();
                });
            } catch (IOException error) {
                main.post(() -> {
                    refreshInProgress = false;
                    if (showErrors) {
                        pendingErrorMessage = "Sinkronisasi gagal: " + error.getMessage();
                        showDriverScreen();
                    }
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
                        pendingErrorMessage = "Riwayat laporan belum dapat dimuat: " + error.getMessage();
                        showDriverScreen();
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
        if (!hasForegroundLocationPermission()) {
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
        if (!hasEnabledLocationProvider(manager)) {
            new AlertDialog.Builder(this)
                .setTitle("Nyalakan layanan Lokasi")
                .setMessage("Layanan Lokasi perangkat harus aktif agar GPS atau lokasi jaringan dapat dikirim ke Admin dan Klien.")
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

    private boolean hasForegroundLocationPermission() {
        return checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION)
                == PackageManager.PERMISSION_GRANTED
            || checkSelfPermission(Manifest.permission.ACCESS_COARSE_LOCATION)
                == PackageManager.PERMISSION_GRANTED;
    }

    private boolean hasEnabledLocationProvider(LocationManager manager) {
        return manager != null
            && (manager.isProviderEnabled(LocationManager.GPS_PROVIDER)
                || manager.isProviderEnabled(LocationManager.NETWORK_PROVIDER));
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
        if (!hasForegroundLocationPermission()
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

    private void changeTripFromWeb() {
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
    }

    private void showRouteMap() {
        if (shipment == null) return;
        selectedTab = 0;
        webScreen = "home";
        pushWebState();
        runWebScript(
            "var map=document.getElementById('native-home-map');"
                + "if(map)map.scrollIntoView({behavior:'smooth',block:'center'});"
        );
        main.postDelayed(this::recenterRouteMap, 350L);
    }

    private void updateHomeMapBounds(
        double left,
        double top,
        double width,
        double height,
        double scale
    ) {
        if (root == null || shipment == null || !"home".equals(webScreen)
            || !Double.isFinite(left) || !Double.isFinite(top)
            || !Double.isFinite(width) || !Double.isFinite(height)
            || width <= 0 || height <= 0) {
            if (driverRouteMapView != null) driverRouteMapView.setVisibility(View.GONE);
            return;
        }

        double pixelScale = Double.isFinite(scale) && scale >= 1 && scale <= 5
            ? scale
            : getResources().getDisplayMetrics().density;
        int mapLeft = Math.max(0, (int) Math.round(left * pixelScale));
        int mapTop = Math.max(0, (int) Math.round(top * pixelScale));
        int availableWidth = Math.max(0, root.getWidth() - root.getPaddingLeft() - root.getPaddingRight() - mapLeft);
        int availableHeight = Math.max(0, root.getHeight() - root.getPaddingTop() - root.getPaddingBottom() - mapTop);
        int mapWidth = Math.min(availableWidth, (int) Math.round(width * pixelScale));
        int mapHeight = Math.min(availableHeight, (int) Math.round(height * pixelScale));
        if (mapWidth <= 0 || mapHeight <= 0) {
            if (driverRouteMapView != null) driverRouteMapView.setVisibility(View.GONE);
            return;
        }

        if (driverRouteMapView == null) {
            driverRouteMapView = new DriverRouteMapView(this);
            driverRouteMapView.setOnRecenter(this::recenterRouteMap);
            driverRouteMapView.onResume();
            root.addView(driverRouteMapView, new FrameLayout.LayoutParams(
                mapWidth,
                mapHeight,
                Gravity.TOP | Gravity.START
            ));
            homeMapLeft = -1;
            updateRouteMap(true);
        } else if (driverRouteMapView.getParent() != root) {
            if (driverRouteMapView.getParent() instanceof ViewGroup) {
                ((ViewGroup) driverRouteMapView.getParent()).removeView(driverRouteMapView);
            }
            root.addView(driverRouteMapView, new FrameLayout.LayoutParams(
                mapWidth,
                mapHeight,
                Gravity.TOP | Gravity.START
            ));
            homeMapLeft = -1;
            homeMapTop = -1;
            homeMapWidth = -1;
            homeMapHeight = -1;
        }

        driverRouteMapView.setVisibility(View.VISIBLE);
        if (mapLeft != homeMapLeft || mapTop != homeMapTop
            || mapWidth != homeMapWidth || mapHeight != homeMapHeight) {
            FrameLayout.LayoutParams params = new FrameLayout.LayoutParams(
                mapWidth,
                mapHeight,
                Gravity.TOP | Gravity.START
            );
            params.leftMargin = mapLeft;
            params.topMargin = mapTop;
            driverRouteMapView.setLayoutParams(params);
            homeMapLeft = mapLeft;
            homeMapTop = mapTop;
            homeMapWidth = mapWidth;
            homeMapHeight = mapHeight;
        }
    }

    private void finishTripChange(String stopError) {
        pendingTripChange = false;
        pendingStopId = null;
        clearActiveTrip();
        resetRouteState();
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
        resetRouteState();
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
            .remove("last_lat")
            .remove("last_lng")
            .remove("gps_last_seen_at")
            .remove("gps_updated_at")
            .remove("gps_synced_at")
            .remove("gps_sync_error_message")
            .apply();
    }

    private void resetRouteState() {
        routeRenderId++;
        routeRequestPending = false;
        lastRouteContext = "";
        lastRoutedPosition = null;
        lastRouteRequestAt = 0;
        routeGeometry.clear();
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
        tabs.setPadding(dp(5), dp(5), dp(5), dp(7));
        tabs.setBackgroundColor(Color.WHITE);
        String[] names = {"Beranda", "Surat Jalan", "e-POD", "Bantuan"};
        String[] glyphs = {"⌂", "▤", "✓", "?"};
        for (int i = 0; i < names.length; i++) {
            final int index = i;
            LinearLayout tab = vertical();
            tab.setGravity(Gravity.CENTER);
            tab.setPadding(dp(2), dp(4), dp(2), dp(3));
            tab.setBackground(roundDrawable(
                selectedTab == i ? Color.rgb(239, 246, 255) : Color.WHITE,
                12
            ));
            tab.addView(text(glyphs[i], 18, selectedTab == i ? BRAND_BLUE : MUTED, true));
            tab.addView(text(names[i], 10, selectedTab == i ? BRAND_BLUE : MUTED, selectedTab == i));
            tab.setContentDescription(names[i]);
            tab.setOnClickListener(view -> showTab(index));
            tabs.addView(tab, new LinearLayout.LayoutParams(0, dp(54), 1));
        }
        return tabs;
    }

    private View topBar(String title, String action, Runnable onAction) {
        return topBar(title, action, onAction, "");
    }

    private View topBar(String title, String action, Runnable onAction, String subtitle) {
        LinearLayout bar = new LinearLayout(this);
        bar.setGravity(Gravity.CENTER_VERTICAL);
        bar.setPadding(dp(14), dp(10), dp(10), dp(10));
        bar.setBackgroundColor(BRAND_NAVY);
        ImageView logo = new ImageView(this);
        logo.setImageResource(R.drawable.artalog_launcher_foreground);
        logo.setScaleType(ImageView.ScaleType.FIT_CENTER);
        logo.setPadding(dp(6), dp(6), dp(6), dp(6));
        logo.setBackground(roundDrawable(Color.WHITE, 11));
        bar.addView(logo, new LinearLayout.LayoutParams(dp(42), dp(42)));
        LinearLayout titles = vertical();
        titles.setPadding(dp(10), 0, dp(6), 0);
        String identity = shipment == null
            ? "ARTALOG DRIVER"
            : shipment.optString("tripCode", title)
                + "  •  " + shipment.optString("nopol", "Armada");
        titles.addView(text(identity, 12, Color.rgb(253, 230, 138), true));
        String driver = shipment == null
            ? displayUser() + " • Driver"
            : shipment.optString("driverName", displayUser()) + " • ARTALOG Driver";
        titles.addView(text(driver, 10, Color.rgb(219, 234, 254), false));
        bar.addView(titles, new LinearLayout.LayoutParams(0, -2, 1));
        Button button = new Button(this);
        button.setText(action);
        button.setTextSize(10);
        button.setAllCaps(false);
        button.setTextColor(Color.WHITE);
        button.setBackground(roundDrawable(0x334A6B90, 12));
        button.setOnClickListener(view -> onAction.run());
        bar.addView(button, new LinearLayout.LayoutParams(-2, dp(40)));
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
        TextView view = text(value, 15, BRAND_NAVY, true);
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
        GradientDrawable background = roundDrawable(Color.WHITE, 12);
        background.setStroke(dp(1), Color.rgb(203, 213, 225));
        edit.setBackground(background);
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

    private String formatShipmentWeight(JSONObject source) {
        if (source == null || !source.has("weightKg") || source.isNull("weightKg")) return "—";
        double weightKg = source.optDouble("weightKg", Double.NaN);
        if (Double.isNaN(weightKg) || Double.isInfinite(weightKg) || weightKg <= 0) return "—";
        return String.format(Locale.getDefault(), "%,.0f kg", weightKg);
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
        pushWebState();
        updateRouteMap(false);
    }

    private String gpsSourceLabel() {
        String provider = prefs().getString("gps_provider", "");
        if (LocationManager.NETWORK_PROVIDER.equals(provider)) return "jaringan";
        if (LocationManager.GPS_PROVIDER.equals(provider)) return "satelit";
        return "perangkat";
    }

    private String gpsAccuracyLabel() {
        float accuracy = prefs().getFloat("gps_accuracy_m", -1f);
        return Float.isFinite(accuracy) && accuracy >= 0
            ? "±" + Math.round(accuracy) + " m"
            : "akurasi belum diketahui";
    }

    private String gpsStatusLabel() {
        if (gpsActive()) {
            return "Lokasi " + gpsSourceLabel() + " aktif • " + gpsAccuracyLabel() + " • tersinkron";
        }
        String syncError = prefs().getString("gps_sync_error_message", "");
        if (!syncError.isEmpty()
            && !syncError.startsWith("Tidak ada pembaruan koordinat GPS")) {
            return "GPS tidak tersinkron • posisi terakhir";
        }
        if (gpsSearching()) {
            long lastSeen = prefs().getLong("gps_last_seen_at", 0);
            return prefs().getBoolean("gps_active", false)
                && lastSeen > 0
                && isTimestampFresh(lastSeen)
                ? "Lokasi diterima • menunggu sinkronisasi"
                : "Mencari sinyal GPS/jaringan • posisi terakhir";
        }
        if (prefs().getBoolean("tracking_enabled", false)) {
            long lastSeen = prefs().getLong("gps_last_seen_at", 0);
            if (prefs().getBoolean("gps_active", false)
                && lastSeen > 0
                && isTimestampFresh(lastSeen)) {
                return "GPS aktif • belum tersinkron ke server";
            }
            return getDriverPosition() == null
                ? "GPS menunggu posisi"
                : "GPS hilang • posisi terakhir";
        }
        return getDriverPosition() == null
            ? "GPS belum aktif"
            : "GPS tidak aktif • posisi terakhir";
    }

    private String gpsSyncStatus() {
        if (gpsActive()) {
            return "Lokasi via " + gpsSourceLabel() + " (" + gpsAccuracyLabel()
                + ") dikonfirmasi server dan tersedia di panel Admin & Klien.";
        }
        String syncError = prefs().getString("gps_sync_error_message", "");
        if (!syncError.isEmpty()
            && !syncError.startsWith("Tidak ada pembaruan koordinat GPS")) {
            return "Belum tersinkron ke Admin & Klien: " + syncError;
        }
        if (gpsSearching()) {
            long lastSeen = prefs().getLong("gps_last_seen_at", 0);
            return prefs().getBoolean("gps_active", false)
                && lastSeen > 0
                && isTimestampFresh(lastSeen)
                ? "Koordinat diterima; menunggu konfirmasi sinkronisasi."
                : "GPS/jaringan perangkat aktif; menunggu koordinat baru. Tekan Refresh untuk mencoba lagi.";
        }
        if (prefs().getBoolean("tracking_enabled", false)) {
            long lastSeen = prefs().getLong("gps_last_seen_at", 0);
            if (prefs().getBoolean("gps_active", false)
                && lastSeen > 0
                && isTimestampFresh(lastSeen)) {
                return "Menunggu konfirmasi sinkronisasi lokasi ke Admin & Klien.";
            }
        }
        return getDriverPosition() == null
            ? "Belum ada posisi yang dikirim ke panel Admin & Klien."
            : "Panel Admin & Klien menggunakan koordinat posisi terakhir.";
    }

    private String gpsIndicatorState() {
        if (gpsActive()) return "active";
        return gpsSearching() ? "searching" : "lost";
    }

    private boolean gpsSearching() {
        if (!prefs().getBoolean("tracking_enabled", false)) return false;
        String syncError = prefs().getString("gps_sync_error_message", "");
        if (!syncError.isEmpty()
            && !syncError.startsWith("Tidak ada pembaruan koordinat GPS")) {
            return false;
        }
        if (!hasForegroundLocationPermission()) {
            return false;
        }
        LocationManager locationManager = getSystemService(LocationManager.class);
        return hasEnabledLocationProvider(locationManager);
    }

    private boolean gpsActive() {
        if (shipment == null) return false;
        if (!prefs().getString("gps_sync_error_message", "").isEmpty()) return false;
        if (prefs().getBoolean("tracking_enabled", false)) {
            long localUpdate = prefs().getLong("gps_last_seen_at", 0);
            long syncedAt = prefs().getLong("gps_synced_at", 0);
            return prefs().getBoolean("gps_active", false)
                && localUpdate > 0
                && isTimestampFresh(localUpdate)
                && syncedAt >= localUpdate
                && isTimestampFresh(syncedAt)
                && prefs().getString("gps_sync_error_message", "").isEmpty();
        }
        if (!hasShipmentPosition() || !shipment.optBoolean("gpsActive", true)) return false;
        Long timestamp = getShipmentGpsTimestampMillis();
        return timestamp != null && isTimestampFresh(timestamp);
    }

    private boolean hasLocation() {
        return getDriverPosition() != null;
    }

    private String coordinates() {
        GeoPoint position = getDriverPosition();
        return position == null
            ? "Menunggu koordinat GPS"
            : String.format(Locale.US, "%.5f, %.5f", position.getLatitude(), position.getLongitude());
    }

    private boolean hasShipmentPosition() {
        if (shipment == null || !shipment.has("lat") || !shipment.has("lng")) return false;
        double latitude = shipment.optDouble("lat", Double.NaN);
        double longitude = shipment.optDouble("lng", Double.NaN);
        return Double.isFinite(latitude) && Double.isFinite(longitude)
            && latitude >= -90 && latitude <= 90
            && longitude >= -180 && longitude <= 180;
    }

    private GeoPoint getDriverPosition() {
        if (shipment == null) return null;
        float localLatitude = prefs().getFloat("last_lat", Float.NaN);
        float localLongitude = prefs().getFloat("last_lng", Float.NaN);
        long localTimestamp = prefs().getLong("gps_last_seen_at", 0);
        Long serverTimestamp = getShipmentGpsTimestampMillis();
        if (Float.isFinite(localLatitude)
            && Float.isFinite(localLongitude)
            && (serverTimestamp == null || localTimestamp > serverTimestamp)) {
            return new GeoPoint(localLatitude, localLongitude);
        }
        if (hasShipmentPosition()) {
            return new GeoPoint(shipment.optDouble("lat"), shipment.optDouble("lng"));
        }
        return Float.isFinite(localLatitude) && Float.isFinite(localLongitude)
            ? new GeoPoint(localLatitude, localLongitude)
            : null;
    }

    private Long getShipmentGpsTimestampMillis() {
        if (shipment == null) return null;
        Object raw = shipment.opt("gpsUpdatedAt");
        if (raw == null || raw == JSONObject.NULL || raw.toString().isEmpty()) {
            raw = shipment.opt("gpsLastSeenAt");
        }
        if (raw instanceof Number) return ((Number) raw).longValue();
        if (raw == null || raw == JSONObject.NULL) return null;
        try {
            return Instant.parse(raw.toString()).toEpochMilli();
        } catch (DateTimeParseException ignored) {
            return null;
        }
    }

    private boolean isTimestampFresh(long timestamp) {
        long age = System.currentTimeMillis() - timestamp;
        return age >= -30_000L && age <= 90_000L;
    }

    private List<GeoPoint> getWaypoints() {
        List<GeoPoint> result = new ArrayList<>();
        JSONArray points = shipment == null ? null : shipment.optJSONArray("waypoints");
        if (points == null) return result;
        for (int i = 0; i < points.length(); i++) {
            JSONArray point = points.optJSONArray(i);
            if (point == null || point.length() < 2) continue;
            double latitude = point.optDouble(0, Double.NaN);
            double longitude = point.optDouble(1, Double.NaN);
            if (!Double.isFinite(latitude) || !Double.isFinite(longitude)
                || latitude < -90 || latitude > 90 || longitude < -180 || longitude > 180) {
                continue;
            }
            result.add(new GeoPoint(latitude, longitude));
        }
        return result;
    }

    private List<String> getWaypointTitles(List<GeoPoint> waypoints) {
        List<String> titles = new ArrayList<>();
        if (waypoints.isEmpty()) return titles;
        titles.add("Titik muat utama: " + shipment.optString("origin", "—"));
        JSONArray stops = shipment.optJSONArray("stops");
        for (int i = 1; i < waypoints.size() - 1; i++) {
            JSONObject stop = stops == null ? null : stops.optJSONObject(i - 1);
            if (stop == null) {
                titles.add("Titik perjalanan " + (i + 1));
            } else {
                String type = "muat".equals(stop.optString("type"))
                    ? "Titik muat tambahan"
                    : "Titik bongkar tambahan";
                titles.add(type + ": " + stop.optString("address", "—"));
            }
        }
        titles.add("Tujuan utama: " + shipment.optString(
            "destinationAddress",
            shipment.optString("destination", "—")
        ));
        return titles;
    }

    private void updateRouteMap(boolean recenter) {
        if (driverRouteMapView == null || shipment == null) return;
        List<GeoPoint> waypoints = getWaypoints();
        List<String> waypointTitles = getWaypointTitles(waypoints);
        int routeIndex = Math.max(0, Math.min(shipment.optInt("routeIndex", 0), Math.max(waypoints.size() - 1, 0)));
        GeoPoint position = getDriverPosition();
        boolean livePosition = gpsActive();
        List<GeoPoint> routePoints = new ArrayList<>();
        if (position != null) {
            routePoints.add(position);
            for (int i = Math.min(routeIndex + 1, waypoints.size()); i < waypoints.size(); i++) {
                routePoints.add(waypoints.get(i));
            }
        } else {
            for (int i = routeIndex; i < waypoints.size(); i++) {
                routePoints.add(waypoints.get(i));
            }
        }

        StringBuilder contextBuilder = new StringBuilder(shipment.optString("id"))
            .append('|').append(livePosition).append('|').append(routeIndex);
        for (GeoPoint waypoint : waypoints) {
            contextBuilder.append('|')
                .append(String.format(Locale.US, "%.5f,%.5f", waypoint.getLatitude(), waypoint.getLongitude()));
        }
        String routeContext = contextBuilder.toString();
        boolean contextChanged = !routeContext.equals(lastRouteContext);
        boolean fitRoute = lastRouteContext.isEmpty() || (contextChanged && routeGeometry.isEmpty());
        double movedMeters = position == null || lastRoutedPosition == null
            ? 0
            : position.distanceToAsDouble(lastRoutedPosition);
        boolean retryDue = System.currentTimeMillis() - lastRouteRequestAt >= 30_000L;
        boolean shouldRefresh = contextChanged
            || movedMeters >= 150
            || (retryDue && (livePosition || routeGeometry.isEmpty()));
        if (contextChanged) routeGeometry.clear();
        driverRouteMapView.setMapData(
            waypoints,
            waypointTitles,
            routeGeometry,
            position,
            livePosition,
            recenter || fitRoute
        );
        driverRouteMapView.setMessage(position == null
            ? "Rute dari titik perjalanan"
            : livePosition ? "GPS AKTIF • Rute menuju titik berikutnya" : "GPS HILANG • Posisi terakhir");

        if (routePoints.size() < 2) {
            routeGeometry.clear();
            routeRequestPending = false;
            driverRouteMapView.setMapData(
                waypoints,
                waypointTitles,
                routeGeometry,
                position,
                livePosition,
                recenter || fitRoute
            );
            driverRouteMapView.setMessage("Titik rute belum lengkap");
            return;
        }
        if (!shouldRefresh || (routeRequestPending && !contextChanged)) return;

        int renderId = ++routeRenderId;
        String shipmentId = shipment.optString("id");
        lastRouteContext = routeContext;
        lastRoutedPosition = position;
        lastRouteRequestAt = System.currentTimeMillis();
        routeRequestPending = true;
        driverRouteMapView.setMessage("Menghitung rute truk...");
        routeIo.execute(() -> {
            try {
                List<GeoPoint> geometry = TruckRouteClient.getTruckRoute(routePoints);
                main.post(() -> {
                    if (renderId != routeRenderId || driverRouteMapView == null || shipment == null
                        || !shipmentId.equals(shipment.optString("id"))) return;
                    routeGeometry.clear();
                    routeGeometry.addAll(geometry);
                    routeRequestPending = false;
                    driverRouteMapView.setMapData(
                        waypoints,
                        waypointTitles,
                        routeGeometry,
                        position,
                        livePosition,
                        recenter || fitRoute
                    );
                    driverRouteMapView.setMessage(livePosition
                        ? "Rute truk aktif • titik berikutnya"
                        : "Rute truk • posisi GPS terakhir");
                });
            } catch (IOException error) {
                main.post(() -> {
                    if (renderId != routeRenderId || driverRouteMapView == null || shipment == null
                        || !shipmentId.equals(shipment.optString("id"))) return;
                    routeRequestPending = false;
                    driverRouteMapView.setMessage("Rute API gagal: " + error.getMessage());
                });
            }
        });
    }

    private void recenterRouteMap() {
        if (driverRouteMapView == null) return;
        GeoPoint position = getDriverPosition();
        if (position == null) {
            List<GeoPoint> waypoints = getWaypoints();
            int index = Math.max(0, Math.min(
                shipment == null ? 0 : shipment.optInt("routeIndex", 0),
                Math.max(waypoints.size() - 1, 0)
            ));
            if (!waypoints.isEmpty()) position = waypoints.get(index);
        }
        driverRouteMapView.recenter(position);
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
        List<GeoPoint> points = getWaypoints();
        if (points.size() < 2) {
            showToast("Titik muat dan tujuan belum lengkap. Hubungi Admin.", Toast.LENGTH_LONG);
            return;
        }
        try {
            int routeIndex = Math.max(0, Math.min(shipment.optInt("routeIndex", 0), points.size() - 1));
            GeoPoint position = getDriverPosition();
            GeoPoint origin = position == null ? points.get(routeIndex) : position;
            GeoPoint destination = points.get(points.size() - 1);
            StringBuilder url = new StringBuilder("https://www.google.com/maps/dir/?api=1");
            url.append("&origin=").append(origin.getLatitude()).append(",").append(origin.getLongitude());
            url.append("&destination=").append(destination.getLatitude()).append(",").append(destination.getLongitude());
            url.append("&travelmode=driving");
            if (routeIndex + 1 < points.size() - 1) {
                StringBuilder waypoints = new StringBuilder();
                for (int i = routeIndex + 1; i < points.size() - 1; i++) {
                    if (waypoints.length() > 0) waypoints.append("|");
                    GeoPoint point = points.get(i);
                    waypoints.append(point.getLatitude()).append(",").append(point.getLongitude());
                }
                url.append("&waypoints=").append(Uri.encode(waypoints.toString()));
            }
            startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(url.toString())));
        } catch (android.content.ActivityNotFoundException error) {
            showToast("Aplikasi peta untuk membuka navigasi tidak tersedia.", Toast.LENGTH_LONG);
        } catch (Exception error) {
            showToast("Rute tidak dapat dibuka: " + error.getMessage(), Toast.LENGTH_LONG);
        }
    }

    private void openWhatsApp() {
        GeoPoint position = getDriverPosition();
        String location = position != null
            ? "https://maps.google.com/?q=" + position.getLatitude() + "," + position.getLongitude()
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

    private void dialPhone(String value) {
        String phone = value == null ? "" : value.replaceAll("[^+0-9]", "");
        if (phone.isEmpty()) {
            showToast("Nomor PIC tidak tersedia.", Toast.LENGTH_SHORT);
            return;
        }
        try {
            startActivity(new Intent(Intent.ACTION_DIAL, Uri.parse("tel:" + Uri.encode(phone))));
        } catch (android.content.ActivityNotFoundException error) {
            showToast("Aplikasi telepon tidak tersedia.", Toast.LENGTH_LONG);
        }
    }

    private void copyToClipboard(String label, String value) {
        if (value == null || value.isEmpty()) {
            showToast("Data yang akan disalin tidak tersedia.", Toast.LENGTH_SHORT);
            return;
        }
        android.content.ClipboardManager clipboard = (android.content.ClipboardManager)
            getSystemService(CLIPBOARD_SERVICE);
        if (clipboard == null) {
            showToast("Clipboard perangkat tidak tersedia.", Toast.LENGTH_LONG);
            return;
        }
        clipboard.setPrimaryClip(android.content.ClipData.newPlainText(label, value));
        showToast(label + " disalin.", Toast.LENGTH_SHORT);
    }

    private void showToast(String message, int duration) {
        if (webPageReady) {
            runWebScript("window.showToast("
                + JSONObject.quote(message == null ? "" : message)
                + ",'info');");
        } else {
            Toast.makeText(this, message, duration).show();
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == REQUEST_FINE_LOCATION
            && hasForegroundLocationPermission()) {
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

    private static final class Checkpoint {
        String status;
        String title;
        String description;
        String label;
        int routeIndex = -1;
        boolean toEpod;
    }
}
