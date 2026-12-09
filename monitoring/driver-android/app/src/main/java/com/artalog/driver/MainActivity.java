package com.artalog.driver;

import android.Manifest;
import android.app.Activity;
import android.app.AlertDialog;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.pm.PackageManager;
import android.location.LocationManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.PowerManager;
import android.provider.Settings;
import android.view.View;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.webkit.ValueCallback;
import android.widget.Toast;

import androidx.webkit.JavaScriptReplyProxy;
import androidx.webkit.WebMessageCompat;
import androidx.webkit.WebViewAssetLoader;
import androidx.webkit.WebViewCompat;
import androidx.webkit.WebViewFeature;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public final class MainActivity extends Activity {
    private static final String APP_HOST = "appassets.androidplatform.net";
    private static final String START_URL =
        "https://appassets.androidplatform.net/assets/login.html?role=driver&native=1";
    private static final String PREFS = "artalog_driver_tracking";
    private static final String ACTION_GPS_STATUS = "com.artalog.driver.GPS_STATUS";
    private static final String NOTIFICATION_CHANNEL_ID = "driver_location";

    private static final int REQUEST_FOREGROUND_LOCATION = 100;
    private static final int REQUEST_BACKGROUND_LOCATION = 101;
    private static final int REQUEST_NOTIFICATION = 102;
    private static final int REQUEST_BACKGROUND_SETTINGS = 103;
    private static final int REQUEST_BATTERY_SETTINGS = 104;
    private static final int REQUEST_FILE_CHOOSER = 105;
    private static final int REQUEST_NOTIFICATION_SETTINGS = 106;
    private static final int REQUEST_LOCATION_SETTINGS = 107;

    private final ExecutorService networkExecutor = Executors.newSingleThreadExecutor();
    private final Map<String, JavaScriptReplyProxy> pendingStopReplies = new HashMap<>();
    private WebView webView;
    private JavaScriptReplyProxy pendingGpsStartReply;
    private String pendingGpsStartId;
    private ValueCallback<Uri[]> filePathCallback;
    private boolean receiverRegistered;

    private final BroadcastReceiver gpsStatusReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            if (intent == null) return;
            JSONObject detail = new JSONObject();
            try {
                detail.put("shipmentId", intent.getStringExtra("shipmentId"));
                detail.put("tracking", intent.getBooleanExtra("tracking", false));
                detail.put("gpsActive", intent.getBooleanExtra("gpsActive", false));
                double latitude = intent.getDoubleExtra("lat", Double.NaN);
                double longitude = intent.getDoubleExtra("lng", Double.NaN);
                detail.put("lat", Double.isFinite(latitude) ? latitude : JSONObject.NULL);
                detail.put("lng", Double.isFinite(longitude) ? longitude : JSONObject.NULL);
                detail.put("speed", intent.getIntExtra("speed", 0));
                detail.put("heading", intent.getIntExtra("heading", -1));
                detail.put("gpsUpdatedAt", intent.getLongExtra("gpsUpdatedAt", 0));
                detail.put("gpsLastSeenAt", intent.getLongExtra("gpsLastSeenAt", 0));
                String error = intent.getStringExtra("error");
                if (error != null) detail.put("error", error);
            } catch (JSONException ignored) {
                return;
            }

            dispatchGpsStatus(detail);

            String requestId = intent.getStringExtra("requestId");
            if (requestId != null) {
                JavaScriptReplyProxy reply = pendingStopReplies.remove(requestId);
                if (reply != null) {
                    if (intent.getBooleanExtra("success", true)) {
                        respond(reply, requestId, true, null, null);
                    } else {
                        respond(
                            reply,
                            requestId,
                            false,
                            null,
                            intent.getStringExtra("error")
                        );
                    }
                }
            }
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().getDecorView().setSystemUiVisibility(0);
        registerGpsReceiver();
        createWebView();
    }

    @Override
    protected void onDestroy() {
        if (receiverRegistered) {
            unregisterReceiver(gpsStatusReceiver);
            receiverRegistered = false;
        }
        networkExecutor.shutdown();
        if (filePathCallback != null) {
            filePathCallback.onReceiveValue(null);
            filePathCallback = null;
        }
        if (webView != null) {
            webView.destroy();
            webView = null;
        }
        super.onDestroy();
    }

    @Override
    public void onBackPressed() {
        if (webView != null && webView.canGoBack()) {
            webView.goBack();
            return;
        }
        super.onBackPressed();
    }

    private void createWebView() {
        webView = new WebView(this);
        webView.setOverScrollMode(View.OVER_SCROLL_NEVER);
        WebSettings settings = webView.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);
        settings.setDatabaseEnabled(true);
        settings.setAllowFileAccess(false);
        settings.setAllowContentAccess(true);
        settings.setJavaScriptCanOpenWindowsAutomatically(true);
        settings.setSupportMultipleWindows(true);
        settings.setMixedContentMode(WebSettings.MIXED_CONTENT_NEVER_ALLOW);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            settings.setSafeBrowsingEnabled(true);
        }

        WebViewAssetLoader assetLoader = new WebViewAssetLoader.Builder()
            .addPathHandler("/assets/", new WebViewAssetLoader.AssetsPathHandler(this))
            .build();

        webView.setWebViewClient(new WebViewClient() {
            @Override
            public android.webkit.WebResourceResponse shouldInterceptRequest(
                WebView view,
                WebResourceRequest request
            ) {
                return assetLoader.shouldInterceptRequest(request.getUrl());
            }

            @Override
            public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
                return handleNavigation(request.getUrl());
            }

            @Override
            public boolean shouldOverrideUrlLoading(WebView view, String url) {
                return handleNavigation(Uri.parse(url));
            }
        });

        webView.setWebChromeClient(new WebChromeClient() {
            @Override
            public boolean onShowFileChooser(
                WebView view,
                ValueCallback<Uri[]> callback,
                FileChooserParams fileChooserParams
            ) {
                if (filePathCallback != null) filePathCallback.onReceiveValue(null);
                filePathCallback = callback;
                try {
                    startActivityForResult(
                        fileChooserParams.createIntent(),
                        REQUEST_FILE_CHOOSER
                    );
                    return true;
                } catch (Exception error) {
                    filePathCallback.onReceiveValue(null);
                    filePathCallback = null;
                    Toast.makeText(
                        MainActivity.this,
                        "Kamera atau galeri tidak dapat dibuka.",
                        Toast.LENGTH_SHORT
                    ).show();
                    return false;
                }
            }

            @Override
            public boolean onCreateWindow(
                WebView view,
                boolean isDialog,
                boolean isUserGesture,
                android.os.Message resultMessage
            ) {
                WebView popup = new WebView(MainActivity.this);
                popup.setWebViewClient(new WebViewClient() {
                    @Override
                    public boolean shouldOverrideUrlLoading(WebView child, String url) {
                        openExternalUrl(Uri.parse(url));
                        child.destroy();
                        return true;
                    }
                });
                WebView.WebViewTransport transport =
                    (WebView.WebViewTransport) resultMessage.obj;
                transport.setWebView(popup);
                resultMessage.sendToTarget();
                return true;
            }
        });

        if (WebViewFeature.isFeatureSupported(WebViewFeature.WEB_MESSAGE_LISTENER)) {
            WebViewCompat.addWebMessageListener(
                webView,
                "NativeDriver",
                java.util.Collections.singleton("https://" + APP_HOST),
                (view, message, sourceOrigin, isMainFrame, replyProxy) -> {
                    if (!isMainFrame
                        || !"https".equals(sourceOrigin.getScheme())
                        || !APP_HOST.equals(sourceOrigin.getHost())) {
                        return;
                    }
                    handleNativeMessage(message, replyProxy);
                }
            );
        } else {
            Toast.makeText(
                this,
                "Perbarui Android System WebView untuk menjalankan aplikasi Driver.",
                Toast.LENGTH_LONG
            ).show();
        }

        setContentView(webView);
        webView.loadUrl(START_URL);
    }

    private boolean handleNavigation(Uri uri) {
        if ("https".equals(uri.getScheme()) && APP_HOST.equals(uri.getHost())) return false;
        if ("http".equals(uri.getScheme()) || "https".equals(uri.getScheme())
            || "mailto".equals(uri.getScheme()) || "tel".equals(uri.getScheme())
            || "geo".equals(uri.getScheme())) {
            openExternalUrl(uri);
            return true;
        }
        return true;
    }

    private void openExternalUrl(Uri uri) {
        try {
            startActivity(new Intent(Intent.ACTION_VIEW, uri));
        } catch (Exception error) {
            Toast.makeText(this, "Tidak ada aplikasi untuk membuka tautan ini.", Toast.LENGTH_SHORT)
                .show();
        }
    }

    private void handleNativeMessage(WebMessageCompat message, JavaScriptReplyProxy reply) {
        try {
            JSONObject request = new JSONObject(message.getData());
            String requestId = request.optString("id");
            String action = request.optString("action");
            JSONObject payload = request.optJSONObject("payload");
            if (requestId.isEmpty() || action.isEmpty()) {
                respond(reply, requestId, false, null, "Permintaan aplikasi tidak valid.");
                return;
            }

            switch (action) {
                case "signIn":
                    signIn(requestId, payload, reply);
                    break;
                case "setActiveTrip":
                    setActiveTrip(requestId, payload, reply);
                    break;
                case "startGps":
                    beginGpsStart(requestId, reply);
                    break;
                case "stopGps":
                    stopGps(requestId, reply);
                    break;
                case "getGpsState":
                    getGpsState(requestId, reply);
                    break;
                case "signOut":
                    signOut(requestId, reply);
                    break;
                default:
                    respond(reply, requestId, false, null, "Perintah aplikasi tidak dikenal.");
            }
        } catch (JSONException error) {
            respond(reply, "", false, null, "Format permintaan aplikasi tidak valid.");
        }
    }

    private void signIn(String requestId, JSONObject payload, JavaScriptReplyProxy reply) {
        String email = payload == null ? "" : payload.optString("email", "").trim();
        String password = payload == null ? "" : payload.optString("password", "");
        if (email.isEmpty() || password.isEmpty()) {
            respond(reply, requestId, false, null, "Email dan password harus diisi.");
            return;
        }

        networkExecutor.execute(() -> {
            try {
                DriverFirebaseRest.signIn(this, email, password);
                runOnUiThread(() -> respond(reply, requestId, true, true, null));
            } catch (IOException error) {
                String code = error instanceof DriverFirebaseRest.AuthException
                    ? ((DriverFirebaseRest.AuthException) error).code
                    : null;
                runOnUiThread(() -> respond(reply, requestId, false, code, error.getMessage()));
            }
        });
    }

    private void setActiveTrip(String requestId, JSONObject payload, JavaScriptReplyProxy reply) {
        String shipmentId = payload == null ? "" : payload.optString("shipmentId", "");
        String tripCode = payload == null ? "" : payload.optString("tripCode", "");
        android.content.SharedPreferences prefs = getSharedPreferences(PREFS, MODE_PRIVATE);
        boolean alreadyTracking = prefs.getBoolean("tracking_enabled", false);
        String currentShipmentId = prefs.getString("shipment_id", "");
        if (alreadyTracking && !shipmentId.equals(currentShipmentId)) {
            respond(
                reply,
                requestId,
                false,
                null,
                "Hentikan GPS aktif sebelum mengganti trip."
            );
            return;
        }

        networkExecutor.execute(() -> {
            try {
                DriverFirebaseRest.verifyClaimedTrip(this, shipmentId, tripCode);
                prefs.edit()
                    .putString("shipment_id", shipmentId)
                    .putString("trip_code", tripCode)
                    .apply();
                runOnUiThread(() -> respond(reply, requestId, true, true, null));
            } catch (IOException error) {
                runOnUiThread(() -> respond(reply, requestId, false, null, error.getMessage()));
            }
        });
    }

    private void beginGpsStart(String requestId, JavaScriptReplyProxy reply) {
        if (pendingGpsStartReply != null) {
            respond(reply, requestId, false, null, "Permintaan izin lokasi sedang diproses.");
            return;
        }

        android.content.SharedPreferences prefs = getSharedPreferences(PREFS, MODE_PRIVATE);
        if (prefs.getString("shipment_id", "").isEmpty()
            || prefs.getString("trip_code", "").isEmpty()) {
            respond(reply, requestId, false, null, "Masukkan kode Trip yang valid terlebih dahulu.");
            return;
        }

        pendingGpsStartId = requestId;
        pendingGpsStartReply = reply;
        continueGpsPermissionFlow();
    }

    private void continueGpsPermissionFlow() {
        if (pendingGpsStartReply == null) return;
        if (!hasForegroundLocationPermission()) {
            requestPermissions(
                new String[] {
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                },
                REQUEST_FOREGROUND_LOCATION
            );
            return;
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q
            && !hasBackgroundLocationPermission()) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                new AlertDialog.Builder(this)
                    .setTitle("Izinkan lokasi sepanjang waktu")
                    .setMessage(
                        "Agar GPS tetap mengirim lokasi saat aplikasi tidak dibuka, "
                            + "pilih Lokasi lalu Izinkan sepanjang waktu pada pengaturan aplikasi."
                    )
                    .setNegativeButton("Nanti", (dialog, which) ->
                        finishGpsStart(false, "Izin lokasi sepanjang waktu diperlukan untuk GPS background."))
                    .setPositiveButton("Buka Pengaturan", (dialog, which) -> openBackgroundSettings())
                    .setCancelable(false)
                    .show();
            } else {
                requestPermissions(
                    new String[] { Manifest.permission.ACCESS_BACKGROUND_LOCATION },
                    REQUEST_BACKGROUND_LOCATION
                );
            }
            return;
        }

        requestNotificationPermissionOrBatteryExemption();
    }

    private void openBackgroundSettings() {
        try {
            Intent intent = new Intent(
                Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                Uri.parse("package:" + getPackageName())
            );
            startActivityForResult(intent, REQUEST_BACKGROUND_SETTINGS);
        } catch (Exception error) {
            finishGpsStart(false, "Pengaturan izin lokasi tidak dapat dibuka.");
        }
    }

    private void requestNotificationPermissionOrBatteryExemption() {
        if (pendingGpsStartReply == null) return;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU
            && checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS)
                != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(
                new String[] { Manifest.permission.POST_NOTIFICATIONS },
                REQUEST_NOTIFICATION
            );
            return;
        }
        if (!hasNotificationPermission()) {
            showNotificationSettingsDialog();
            return;
        }
        if (!isGpsProviderEnabled()) {
            showLocationSettingsDialog();
            return;
        }
        requestBatteryExemptionOrStart();
    }

    private boolean isGpsProviderEnabled() {
        LocationManager manager = getSystemService(LocationManager.class);
        return manager != null && manager.isProviderEnabled(LocationManager.GPS_PROVIDER);
    }

    private void showLocationSettingsDialog() {
        if (pendingGpsStartReply == null) return;
        new AlertDialog.Builder(this)
            .setTitle("Nyalakan layanan Lokasi")
            .setMessage("GPS perangkat harus aktif agar posisi dapat dikirim ke Admin dan klien.")
            .setNegativeButton("Batal", (dialog, which) ->
                finishGpsStart(false, "Nyalakan layanan Lokasi perangkat untuk memulai GPS."))
            .setPositiveButton("Buka Pengaturan", (dialog, which) -> {
                try {
                    startActivityForResult(
                        new Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS),
                        REQUEST_LOCATION_SETTINGS
                    );
                } catch (Exception error) {
                    finishGpsStart(false, "Pengaturan Lokasi perangkat tidak dapat dibuka.");
                }
            })
            .setCancelable(false)
            .show();
    }

    private boolean hasNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU
            && checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS)
                != PackageManager.PERMISSION_GRANTED) {
            return false;
        }
        NotificationManager manager = getSystemService(NotificationManager.class);
        if (manager == null || !manager.areNotificationsEnabled()) return false;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = manager.getNotificationChannel(NOTIFICATION_CHANNEL_ID);
            return channel == null
                || channel.getImportance() != NotificationManager.IMPORTANCE_NONE;
        }
        return true;
    }

    private void showNotificationSettingsDialog() {
        if (pendingGpsStartReply == null) return;
        new AlertDialog.Builder(this)
            .setTitle("Izinkan notifikasi GPS")
            .setMessage("Notifikasi persisten diperlukan agar status GPS background terlihat dan dapat dihentikan.")
            .setNegativeButton("Batal", (dialog, which) ->
                finishGpsStart(false, "Aktifkan notifikasi ARTALOG Driver untuk memulai GPS."))
            .setPositiveButton("Buka Pengaturan", (dialog, which) -> openNotificationSettings())
            .setCancelable(false)
            .show();
    }

    private void openNotificationSettings() {
        try {
            Intent intent = new Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS)
                .putExtra(Settings.EXTRA_APP_PACKAGE, getPackageName());
            startActivityForResult(intent, REQUEST_NOTIFICATION_SETTINGS);
        } catch (Exception error) {
            finishGpsStart(false, "Pengaturan notifikasi tidak dapat dibuka.");
        }
    }

    private void requestBatteryExemptionOrStart() {
        if (pendingGpsStartReply == null) return;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            PowerManager powerManager = (PowerManager) getSystemService(POWER_SERVICE);
            if (powerManager != null && !powerManager.isIgnoringBatteryOptimizations(getPackageName())) {
                new AlertDialog.Builder(this)
                    .setTitle("Kurangi pembatasan baterai")
                    .setMessage(
                        "Android atau pengelola baterai perangkat dapat membatasi GPS. "
                            + "Izinkan ARTALOG Driver berjalan tanpa optimasi baterai untuk "
                            + "meningkatkan kestabilan. Pengaturan pabrikan mungkin tetap berlaku."
                    )
                    .setNegativeButton("Lewati", (dialog, which) -> startLocationService())
                    .setPositiveButton("Izinkan", (dialog, which) -> openBatterySettings())
                    .setCancelable(false)
                    .show();
                return;
            }
        }
        startLocationService();
    }

    private void openBatterySettings() {
        try {
            Intent intent = new Intent(
                Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS,
                Uri.parse("package:" + getPackageName())
            );
            startActivityForResult(intent, REQUEST_BATTERY_SETTINGS);
        } catch (Exception error) {
            Toast.makeText(
                this,
                "Pengaturan baterai tidak dapat dibuka; GPS berjalan dengan pengaturan bawaan.",
                Toast.LENGTH_LONG
            ).show();
            startLocationService();
        }
    }

    private void startLocationService() {
        if (pendingGpsStartReply == null) return;
        android.content.SharedPreferences prefs = getSharedPreferences(PREFS, MODE_PRIVATE);
        prefs.edit().putBoolean("tracking_enabled", true).apply();
        Intent serviceIntent = new Intent(this, BackgroundLocationService.class)
            .setAction(BackgroundLocationService.ACTION_START);
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                startForegroundService(serviceIntent);
            } else {
                startService(serviceIntent);
            }
            finishGpsStart(true, null);
        } catch (Exception error) {
            prefs.edit().putBoolean("tracking_enabled", false).apply();
            finishGpsStart(false, "Layanan GPS tidak dapat dimulai. Coba buka ulang aplikasi.");
        }
    }

    private void finishGpsStart(boolean success, String error) {
        if (pendingGpsStartReply == null) return;
        JavaScriptReplyProxy reply = pendingGpsStartReply;
        String requestId = pendingGpsStartId;
        pendingGpsStartReply = null;
        pendingGpsStartId = null;
        respond(reply, requestId, success, success, error);
    }

    private void stopGps(String requestId, JavaScriptReplyProxy reply) {
        pendingStopReplies.put(requestId, reply);
        Intent serviceIntent = new Intent(this, BackgroundLocationService.class)
            .setAction(BackgroundLocationService.ACTION_STOP)
            .putExtra("requestId", requestId);
        try {
            startService(serviceIntent);
        } catch (Exception error) {
            pendingStopReplies.remove(requestId);
            respond(reply, requestId, false, null, "GPS tidak dapat dihentikan dengan aman.");
        }
    }

    private void getGpsState(String requestId, JavaScriptReplyProxy reply) {
        android.content.SharedPreferences prefs = getSharedPreferences(PREFS, MODE_PRIVATE);
        boolean tracking = prefs.getBoolean("tracking_enabled", false);
        if (tracking) {
            if (hasForegroundLocationPermission()
                && hasBackgroundLocationPermission()
                && hasNotificationPermission()
                && isGpsProviderEnabled()) {
                Intent serviceIntent = new Intent(this, BackgroundLocationService.class)
                    .setAction(BackgroundLocationService.ACTION_START);
                try {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                        startForegroundService(serviceIntent);
                    } else {
                        startService(serviceIntent);
                    }
                } catch (Exception error) {
                    prefs.edit().putBoolean("tracking_enabled", false).apply();
                    tracking = false;
                }
            } else {
                prefs.edit().putBoolean("tracking_enabled", false).apply();
                startService(new Intent(this, BackgroundLocationService.class)
                    .setAction(BackgroundLocationService.ACTION_STOP));
                tracking = false;
            }
        }
        JSONObject state = new JSONObject();
        try {
            state.put("tracking", tracking);
            state.put("shipmentId", prefs.getString("shipment_id", ""));
            state.put("gpsActive", prefs.getBoolean("gps_active", false));
            state.put("lat", prefs.contains("last_lat")
                ? (double) prefs.getFloat("last_lat", 0)
                : JSONObject.NULL);
            state.put("lng", prefs.contains("last_lng")
                ? (double) prefs.getFloat("last_lng", 0)
                : JSONObject.NULL);
            state.put("speed", prefs.getInt("last_speed", 0));
            state.put("heading", prefs.getInt("last_heading", -1));
            state.put("gpsUpdatedAt", prefs.getLong("gps_updated_at", 0));
            state.put("gpsLastSeenAt", prefs.getLong("gps_last_seen_at", 0));
        } catch (JSONException error) {
            respond(reply, requestId, false, null, "Status GPS tidak dapat dibaca.");
            return;
        }
        respond(reply, requestId, true, state, null);
    }

    private void signOut(String requestId, JavaScriptReplyProxy reply) {
        android.content.SharedPreferences prefs = getSharedPreferences(PREFS, MODE_PRIVATE);
        if (prefs.getBoolean("tracking_enabled", false)) {
            respond(reply, requestId, false, null, "Hentikan GPS sebelum keluar dari akun.");
            return;
        }
        DriverFirebaseRest.clearSession(this);
        prefs.edit().remove("shipment_id").remove("trip_code").apply();
        respond(reply, requestId, true, true, null);
    }

    private boolean hasForegroundLocationPermission() {
        return checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION)
            == PackageManager.PERMISSION_GRANTED;
    }

    private boolean hasBackgroundLocationPermission() {
        return Build.VERSION.SDK_INT < Build.VERSION_CODES.Q
            || checkSelfPermission(Manifest.permission.ACCESS_BACKGROUND_LOCATION)
                == PackageManager.PERMISSION_GRANTED;
    }

    @Override
    public void onRequestPermissionsResult(
        int requestCode,
        String[] permissions,
        int[] grantResults
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (pendingGpsStartReply == null) return;

        if (requestCode == REQUEST_FOREGROUND_LOCATION) {
            if (hasForegroundLocationPermission()) {
                continueGpsPermissionFlow();
            } else {
                finishGpsStart(false, "Izin lokasi presisi diperlukan untuk mengirim GPS.");
            }
        } else if (requestCode == REQUEST_BACKGROUND_LOCATION) {
            if (hasBackgroundLocationPermission()) {
                requestNotificationPermissionOrBatteryExemption();
            } else {
                finishGpsStart(false, "Izin lokasi sepanjang waktu diperlukan untuk GPS background.");
            }
        } else if (requestCode == REQUEST_NOTIFICATION) {
            if (hasNotificationPermission()) {
                requestNotificationPermissionOrBatteryExemption();
            } else {
                showNotificationSettingsDialog();
            }
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == REQUEST_FILE_CHOOSER) {
            if (filePathCallback != null) {
                filePathCallback.onReceiveValue(
                    WebChromeClient.FileChooserParams.parseResult(resultCode, data)
                );
                filePathCallback = null;
            }
            return;
        }
        if (pendingGpsStartReply == null) return;
        if (requestCode == REQUEST_BACKGROUND_SETTINGS) {
            if (hasBackgroundLocationPermission()) {
                requestNotificationPermissionOrBatteryExemption();
            } else {
                finishGpsStart(false, "Izin lokasi sepanjang waktu belum diaktifkan.");
            }
        } else if (requestCode == REQUEST_NOTIFICATION_SETTINGS) {
            if (hasNotificationPermission()) {
                requestNotificationPermissionOrBatteryExemption();
            } else {
                finishGpsStart(false, "Aktifkan notifikasi ARTALOG Driver untuk memulai GPS.");
            }
        } else if (requestCode == REQUEST_LOCATION_SETTINGS) {
            if (isGpsProviderEnabled()) {
                requestBatteryExemptionOrStart();
            } else {
                finishGpsStart(false, "Layanan Lokasi perangkat belum dinyalakan.");
            }
        } else if (requestCode == REQUEST_BATTERY_SETTINGS) {
            startLocationService();
        }
    }

    private void registerGpsReceiver() {
        IntentFilter filter = new IntentFilter(ACTION_GPS_STATUS);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            registerReceiver(gpsStatusReceiver, filter, Context.RECEIVER_NOT_EXPORTED);
        } else {
            registerReceiver(gpsStatusReceiver, filter);
        }
        receiverRegistered = true;
    }

    private void dispatchGpsStatus(JSONObject detail) {
        if (webView == null) return;
        String script =
            "window.dispatchEvent(new CustomEvent('artalog-native-gps-update',{detail:"
                + detail + "}));";
        webView.post(() -> webView.evaluateJavascript(script, null));
    }

    private void respond(
        JavaScriptReplyProxy reply,
        String requestId,
        boolean success,
        Object result,
        String error
    ) {
        JSONObject response = new JSONObject();
        try {
            response.put("id", requestId);
            response.put("ok", success);
            if (success) {
                response.put("result", result == null ? JSONObject.NULL : result);
            } else {
                response.put("error", error == null ? "Permintaan gagal." : error);
                if (result instanceof String) response.put("code", result);
            }
            reply.postMessage(response.toString());
        } catch (JSONException ignored) {
            reply.postMessage("{\"id\":\"\",\"ok\":false,\"error\":\"Respons aplikasi tidak valid.\"}");
        }
    }

    private void respond(
        JavaScriptReplyProxy reply,
        String requestId,
        boolean success,
        boolean result,
        String error
    ) {
        respond(reply, requestId, success, Boolean.valueOf(result), error);
    }

    private void respond(
        JavaScriptReplyProxy reply,
        String requestId,
        boolean success,
        JSONObject result,
        String error
    ) {
        respond(reply, requestId, success, (Object) result, error);
    }
}
