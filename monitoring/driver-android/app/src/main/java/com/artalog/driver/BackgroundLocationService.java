package com.artalog.driver;

import android.Manifest;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.content.pm.ServiceInfo;
import android.location.Location;
import android.location.LocationListener;
import android.location.LocationManager;
import android.os.Bundle;
import android.os.Build;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import android.util.Log;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public final class BackgroundLocationService extends Service {
    static final String ACTION_START = "com.artalog.driver.START_GPS";
    static final String ACTION_STOP = "com.artalog.driver.STOP_GPS";
    static final String ACTION_REFRESH = "com.artalog.driver.REFRESH_GPS";

    private static final String CHANNEL_ID = "driver_location";
    private static final int NOTIFICATION_ID = 2301;
    private static final String PREFS = "artalog_driver_tracking";
    private static final String TAG = "ArtalogDriverGps";
    private static final long GPS_STALE_AFTER_MS = 90_000L;
    private static final long GPS_WATCHDOG_INTERVAL_MS = 30_000L;
    private static final long MAX_LOCATION_AGE_MS = 60_000L;
    private static final long LOCATION_TIME_TOLERANCE_MS = 5_000L;

    private final ExecutorService networkExecutor = Executors.newSingleThreadExecutor();
    private final Handler mainHandler = new Handler(Looper.getMainLooper());
    private final Runnable locationWatchdog = new Runnable() {
        @Override
        public void run() {
            if (stopped || !preferences().getBoolean("tracking_enabled", false)) return;
            SharedPreferences prefs = preferences();
            long lastSeen = prefs.getLong("gps_last_seen_at", 0);
            if (prefs.getBoolean("gps_active", false)
                && lastSeen > 0
                && System.currentTimeMillis() - lastSeen > GPS_STALE_AFTER_MS) {
                markGpsSignalLost();
            }
            mainHandler.postDelayed(this, GPS_WATCHDOG_INTERVAL_MS);
        }
    };
    private LocationManager locationManager;
    private LocationListener locationListener;
    private boolean locationUpdatesRequested;
    private boolean startValidationPending;
    private boolean pendingLocationRefresh;
    private boolean stopped;

    @Override
    public void onCreate() {
        super.onCreate();
        locationManager = getSystemService(LocationManager.class);
        locationListener = new LocationListener() {
            @Override
            public void onLocationChanged(Location location) {
                onLocation(location);
            }

            @Override
            public void onProviderEnabled(String provider) {
                if (isLocationProvider(provider) && !stopped) {
                    updateNotification("Lokasi aktif - mencari posisi");
                    broadcastStatus(null, null, null);
                    if (locationUpdatesRequested) requestCurrentLocation();
                }
            }

            @Override
            public void onProviderDisabled(String provider) {
                if (isLocationProvider(provider)) onLocationProviderDisabled();
            }

            @Override
            public void onStatusChanged(String provider, int status, Bundle extras) {
            }
        };
        createNotificationChannel();
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        String action = intent == null ? ACTION_START : intent.getAction();
        if (ACTION_STOP.equals(action)) {
            stopTracking(intent == null ? null : intent.getStringExtra("requestId"));
            return START_NOT_STICKY;
        }

        SharedPreferences prefs = preferences();
        if (intent == null && !prefs.getBoolean("tracking_enabled", false)) {
            stopSelf(startId);
            return START_NOT_STICKY;
        }
        if (ACTION_REFRESH.equals(action)) pendingLocationRefresh = true;

        stopped = false;
        try {
            startAsForeground();
        } catch (RuntimeException error) {
            failStart("Android tidak dapat menampilkan notifikasi GPS.");
            return START_NOT_STICKY;
        }

        if (!startValidationPending && !locationUpdatesRequested) {
            validateTripAndStart();
        } else if (pendingLocationRefresh && locationUpdatesRequested) {
            pendingLocationRefresh = false;
            requestCurrentLocation();
        }
        return START_STICKY;
    }

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }

    @Override
    public void onDestroy() {
        stopped = true;
        mainHandler.removeCallbacks(locationWatchdog);
        removeLocationUpdates();
        networkExecutor.shutdown();
        super.onDestroy();
    }

    private void validateTripAndStart() {
        SharedPreferences prefs = preferences();
        String shipmentId = prefs.getString("shipment_id", "");
        String tripCode = prefs.getString("trip_code", "");
        if (shipmentId.isEmpty() || tripCode.isEmpty()) {
            failStart("Kode Trip Driver tidak tersedia. Masukkan kembali kode Trip.");
            return;
        }
        if (!hasLocationPermissions()) {
            failStart("Izin lokasi dicabut. Aktifkan kembali izin lokasi sepanjang waktu.");
            return;
        }

        startValidationPending = true;
        networkExecutor.execute(() -> {
            try {
                DriverFirebaseRest.verifyClaimedTrip(this, shipmentId, tripCode);
                mainHandler.post(() -> requestLocationUpdates(shipmentId));
            } catch (IOException error) {
                mainHandler.post(() -> failStart(error.getMessage()));
            }
        });
    }

    private boolean isLocationProvider(String provider) {
        return LocationManager.GPS_PROVIDER.equals(provider)
            || LocationManager.NETWORK_PROVIDER.equals(provider);
    }

    private List<String> enabledLocationProviders() {
        List<String> providers = new ArrayList<>();
        if (locationManager == null) return providers;
        addEnabledProvider(providers, LocationManager.GPS_PROVIDER);
        addEnabledProvider(providers, LocationManager.NETWORK_PROVIDER);
        return providers;
    }

    private void addEnabledProvider(List<String> providers, String provider) {
        try {
            if (locationManager.isProviderEnabled(provider)) providers.add(provider);
        } catch (SecurityException error) {
            Log.w(TAG, "Status provider lokasi tidak dapat diperiksa: " + provider, error);
        }
    }

    private void requestLocationUpdates(String shipmentId) {
        if (stopped) return;
        startValidationPending = false;
        if (!hasLocationPermissions()) {
            failStart("Izin lokasi dicabut sebelum GPS dapat dimulai.");
            return;
        }

        try {
            List<String> providers = enabledLocationProviders();
            if (providers.isEmpty()) {
                failStart("Nyalakan layanan Lokasi perangkat untuk mengaktifkan GPS.");
                return;
            }
            boolean requested = false;
            for (String provider : providers) {
                try {
                    locationManager.requestLocationUpdates(
                        provider,
                        30_000L,
                        0f,
                        locationListener,
                        Looper.getMainLooper()
                    );
                    requested = true;
                } catch (SecurityException | IllegalArgumentException error) {
                    Log.w(TAG, "Provider lokasi tidak dapat digunakan: " + provider, error);
                }
            }
            if (!requested) {
                failStart("GPS dan lokasi jaringan tidak dapat dimulai. Periksa izin dan layanan Lokasi perangkat.");
                return;
            }
            locationUpdatesRequested = true;
            preferences().edit().putBoolean("tracking_enabled", true).apply();
            mainHandler.removeCallbacks(locationWatchdog);
            mainHandler.postDelayed(locationWatchdog, GPS_WATCHDOG_INTERVAL_MS);
            updateNotification("Lokasi aktif - menunggu pembaruan");
            broadcastStatus(null, null, null);
            if (pendingLocationRefresh) {
                pendingLocationRefresh = false;
                requestCurrentLocation();
            }
        } catch (SecurityException | IllegalArgumentException error) {
            failStart("Izin lokasi tidak tersedia. Aktifkan izin lokasi sepanjang waktu.");
        }
    }

    private void requestCurrentLocation() {
        if (stopped || !preferences().getBoolean("tracking_enabled", false)) return;
        if (locationManager == null) {
            broadcastStatus(null, null, "Layanan Lokasi perangkat tidak aktif.");
            return;
        }
        List<String> providers = enabledLocationProviders();
        if (providers.isEmpty()) {
            broadcastStatus(null, null, "Layanan Lokasi perangkat tidak aktif.");
            return;
        }
        boolean requested = false;
        for (String provider : providers) {
            try {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                    locationManager.getCurrentLocation(
                        provider,
                        null,
                        command -> mainHandler.post(command),
                        location -> {
                            if (location != null) {
                                onLocation(location);
                            } else {
                                updateNotification("Lokasi aktif - masih mencari koordinat");
                                broadcastStatus(null, null, null);
                            }
                        }
                    );
                } else {
                    locationManager.requestSingleUpdate(
                        provider,
                        locationListener,
                        Looper.getMainLooper()
                    );
                }
                requested = true;
            } catch (SecurityException | IllegalArgumentException error) {
                Log.w(TAG, "Permintaan lokasi gagal untuk provider: " + provider, error);
            }
        }
        if (!requested) {
            Log.e(TAG, "Permintaan lokasi perangkat tidak dapat dilakukan.");
            broadcastStatus(null, null, "Izin atau layanan lokasi perangkat tidak tersedia untuk permintaan lokasi.");
        }
    }

    private void onLocationProviderDisabled() {
        if (stopped || !preferences().getBoolean("tracking_enabled", false)) return;
        if (!enabledLocationProviders().isEmpty()) {
            broadcastStatus(null, null, null);
            if (locationUpdatesRequested) requestCurrentLocation();
            return;
        }
        String shipmentId = preferences().getString("shipment_id", "");
        preferences().edit()
            .putBoolean("gps_active", false)
            .putLong("gps_updated_at", System.currentTimeMillis())
            .apply();
        updateNotification("Layanan Lokasi dimatikan pada perangkat");
        broadcastStatus(null, null, "Nyalakan layanan Lokasi perangkat agar GPS dapat berlanjut.");
        if (!shipmentId.isEmpty()) {
            networkExecutor.execute(() -> {
                try {
                    DriverFirebaseRest.writeGpsInactive(this, shipmentId);
                    preferences().edit()
                        .putLong("gps_synced_at", System.currentTimeMillis())
                        .remove("gps_sync_error_message")
                        .apply();
                    mainHandler.post(() -> broadcastStatus(null, null, null));
                } catch (IOException error) {
                    Log.e(TAG, "Status GPS yang dimatikan tidak dapat disinkronkan.", error);
                    preferences().edit()
                        .putString("gps_sync_error_message", error.getMessage())
                        .apply();
                    mainHandler.post(() -> broadcastStatus(null, null, error.getMessage()));
                }
            });
        }
    }

    private void markGpsSignalLost() {
        SharedPreferences prefs = preferences();
        String shipmentId = prefs.getString("shipment_id", "");
        prefs.edit()
            .putBoolean("gps_active", false)
            .putString("gps_sync_error_message", "Tidak ada pembaruan koordinat GPS dalam 90 detik.")
            .apply();
        updateNotification("GPS hilang - mengirim posisi terakhir");
        broadcastStatus(null, null, "GPS tidak mengirim lokasi baru. Panel menampilkan posisi terakhir.");
        if (shipmentId.isEmpty()) return;

        networkExecutor.execute(() -> {
            try {
                DriverFirebaseRest.writeGpsInactive(this, shipmentId);
                prefs.edit()
                    .putLong("gps_synced_at", System.currentTimeMillis())
                    .remove("gps_sync_error_message")
                    .apply();
                mainHandler.post(() -> broadcastStatus(null, null, null));
            } catch (IOException error) {
                Log.e(TAG, "Status GPS hilang gagal disinkronkan.", error);
                prefs.edit()
                    .putString("gps_sync_error_message", error.getMessage())
                    .apply();
                mainHandler.post(() -> broadcastStatus(null, null, error.getMessage()));
            }
        });
    }

    private void onLocation(Location location) {
        if (stopped || !preferences().getBoolean("tracking_enabled", false)) return;
        long now = System.currentTimeMillis();
        long fixTime = location.getTime();
        if (fixTime <= 0 || fixTime > now + LOCATION_TIME_TOLERANCE_MS
            || now - fixTime > MAX_LOCATION_AGE_MS) {
            Log.w(TAG, "Abaikan koordinat GPS/jaringan yang sudah kedaluwarsa.");
            return;
        }
        SharedPreferences prefs = preferences();
        long previousFixTime = prefs.getLong("gps_fix_time", 0);
        float accuracyMeters = location.hasAccuracy() && Float.isFinite(location.getAccuracy())
            ? location.getAccuracy()
            : -1f;
        float previousAccuracyMeters = prefs.getFloat("gps_accuracy_m", -1f);
        if (previousFixTime > 0 && fixTime < previousFixTime - LOCATION_TIME_TOLERANCE_MS) return;
        if (previousFixTime > 0
            && Math.abs(fixTime - previousFixTime) <= LOCATION_TIME_TOLERANCE_MS
            && accuracyMeters >= 0
            && previousAccuracyMeters >= 0
            && accuracyMeters > previousAccuracyMeters * 2) {
            return;
        }
        double latitude = location.getLatitude();
        double longitude = location.getLongitude();
        int speedKmh = location.hasSpeed()
            ? Math.round(location.getSpeed() * 3.6f)
            : 0;
        boolean hasHeading = location.hasBearing();
        int heading = hasHeading ? Math.round(location.getBearing()) : -1;
        String shipmentId = preferences().getString("shipment_id", "");
        if (shipmentId.isEmpty()) return;

        prefs.edit()
            .putBoolean("gps_active", true)
            .putFloat("last_lat", (float) latitude)
            .putFloat("last_lng", (float) longitude)
            .putInt("last_speed", speedKmh)
            .putInt("last_heading", heading)
            .putLong("gps_updated_at", now)
            .putLong("gps_last_seen_at", now)
            .putLong("gps_fix_time", fixTime)
            .putFloat("gps_accuracy_m", accuracyMeters)
            .putString("gps_provider", location.getProvider() == null ? "" : location.getProvider())
            .remove("gps_sync_error_message")
            .apply();

        broadcastStatus(null, location, null);
        updateNotification("Lokasi aktif - pembaruan berjalan");
        networkExecutor.execute(() -> {
            try {
                DriverFirebaseRest.writeGpsUpdate(
                    this,
                    shipmentId,
                    latitude,
                    longitude,
                    speedKmh,
                    heading,
                    hasHeading
                );
                preferences().edit()
                    .putLong("gps_synced_at", System.currentTimeMillis())
                    .remove("gps_sync_error_message")
                    .apply();
                mainHandler.post(() -> {
                    broadcastStatus(null, location, null);
                    updateNotification("Lokasi tersinkron ke Admin & Klien");
                });
            } catch (IOException error) {
                Log.e(TAG, "Lokasi gagal disinkronkan ke Firestore.", error);
                preferences().edit()
                    .putString("gps_sync_error_message", error.getMessage())
                    .apply();
                broadcastStatus(null, null, error.getMessage());
                updateNotification("Lokasi tersimpan - sinkronisasi menunggu jaringan");
                if (error instanceof DriverFirebaseRest.AuthException) {
                    String code = ((DriverFirebaseRest.AuthException) error).code;
                    if ("firebase/PERMISSION_DENIED".equals(code)
                        || "auth/session-expired".equals(code)
                        || "auth/role-mismatch".equals(code)) {
                        mainHandler.post(() -> failStart(
                            "Firebase menolak pembaruan GPS. Periksa sesi Driver dan Firestore Rules."
                        ));
                    }
                }
            }
        });
    }

    private void stopTracking(String requestId) {
        stopped = true;
        SharedPreferences prefs = preferences();
        String shipmentId = prefs.getString("shipment_id", "");
        prefs.edit()
            .putBoolean("tracking_enabled", false)
            .putBoolean("gps_active", false)
            .putLong("gps_updated_at", System.currentTimeMillis())
            .apply();

        mainHandler.removeCallbacks(locationWatchdog);
        removeLocationUpdates();
        stopForeground(STOP_FOREGROUND_REMOVE);

        if (shipmentId.isEmpty()) {
            broadcastStatus(requestId, null, null, true);
            stopSelf();
            return;
        }

        networkExecutor.execute(() -> {
            boolean success = true;
            String errorMessage = null;
            try {
                DriverFirebaseRest.writeGpsInactive(this, shipmentId);
                prefs.edit()
                    .putLong("gps_synced_at", System.currentTimeMillis())
                    .remove("gps_sync_error_message")
                    .apply();
            } catch (IOException error) {
                success = false;
                errorMessage = error.getMessage();
                prefs.edit().putString("gps_sync_error_message", errorMessage).apply();
                Log.e(TAG, "Status GPS berhenti gagal disinkronkan.", error);
            }
            boolean finalSuccess = success;
            String finalErrorMessage = errorMessage;
            mainHandler.post(() -> {
                broadcastStatus(requestId, null, finalErrorMessage, finalSuccess);
                stopSelf();
            });
        });
    }

    private void failStart(String message) {
        stopped = true;
        startValidationPending = false;
        SharedPreferences prefs = preferences();
        String shipmentId = prefs.getString("shipment_id", "");
        prefs.edit()
            .putBoolean("tracking_enabled", false)
            .putBoolean("gps_active", false)
            .apply();
        mainHandler.removeCallbacks(locationWatchdog);
        removeLocationUpdates();
        stopForeground(STOP_FOREGROUND_REMOVE);
        broadcastStatus(null, null, message);
        if (shipmentId.isEmpty()) {
            stopSelf();
            return;
        }
        networkExecutor.execute(() -> {
            try {
                DriverFirebaseRest.writeGpsInactive(this, shipmentId);
                prefs.edit()
                    .putLong("gps_synced_at", System.currentTimeMillis())
                    .remove("gps_sync_error_message")
                    .apply();
                mainHandler.post(() -> broadcastStatus(null, null, null));
            } catch (IOException error) {
                Log.e(TAG, "Status GPS tidak dapat diperbarui ke Firestore.", error);
                prefs.edit().putString("gps_sync_error_message", error.getMessage()).apply();
                mainHandler.post(() -> broadcastStatus(null, null, error.getMessage()));
            } finally {
                stopSelf();
            }
        });
    }

    private void removeLocationUpdates() {
        if (locationManager != null && locationListener != null && locationUpdatesRequested) {
            locationManager.removeUpdates(locationListener);
        }
        locationUpdatesRequested = false;
    }

    private boolean hasLocationPermissions() {
        boolean foreground = checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION)
                == PackageManager.PERMISSION_GRANTED
            || checkSelfPermission(Manifest.permission.ACCESS_COARSE_LOCATION)
                == PackageManager.PERMISSION_GRANTED;
        boolean background = Build.VERSION.SDK_INT < Build.VERSION_CODES.Q
            || checkSelfPermission(Manifest.permission.ACCESS_BACKGROUND_LOCATION)
                == PackageManager.PERMISSION_GRANTED;
        return foreground && background;
    }

    private void startAsForeground() {
        Notification notification = buildNotification("Mengaktifkan GPS perangkat...");
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            startForeground(
                NOTIFICATION_ID,
                notification,
                ServiceInfo.FOREGROUND_SERVICE_TYPE_LOCATION
            );
        } else {
            startForeground(NOTIFICATION_ID, notification);
        }
    }

    private Notification buildNotification(String status) {
        Intent openApp = new Intent(this, NativeDriverActivity.class);
        PendingIntent contentIntent = PendingIntent.getActivity(
            this,
            1,
            openApp,
            PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );
        Intent stopIntent = new Intent(this, BackgroundLocationService.class)
            .setAction(ACTION_STOP);
        PendingIntent stopPendingIntent = PendingIntent.getService(
            this,
            2,
            stopIntent,
            PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );

        Notification.Builder builder = Build.VERSION.SDK_INT >= Build.VERSION_CODES.O
            ? new Notification.Builder(this, CHANNEL_ID)
            : new Notification.Builder(this);
        builder
            .setSmallIcon(R.drawable.ic_driver_notification)
            .setContentTitle("Artalog Driver")
            .setContentText(status)
            .setContentIntent(contentIntent)
            .setCategory(Notification.CATEGORY_SERVICE)
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .setVisibility(Notification.VISIBILITY_PRIVATE)
            .addAction(new Notification.Action.Builder(
                0,
                "Hentikan GPS",
                stopPendingIntent
            ).build());
        return builder.build();
    }

    private void updateNotification(String status) {
        NotificationManager manager = getSystemService(NotificationManager.class);
        if (manager != null) manager.notify(NOTIFICATION_ID, buildNotification(status));
    }

    private void createNotificationChannel() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return;
        NotificationChannel channel = new NotificationChannel(
            CHANNEL_ID,
            "Lokasi Driver",
            NotificationManager.IMPORTANCE_LOW
        );
        channel.setDescription("Status GPS dan lokasi aktif ARTALOG Driver");
        channel.setShowBadge(false);
        NotificationManager manager = getSystemService(NotificationManager.class);
        if (manager != null) manager.createNotificationChannel(channel);
    }

    private void broadcastStatus(String requestId, Location location, String error) {
        broadcastStatus(requestId, location, error, error == null);
    }

    private void broadcastStatus(
        String requestId,
        Location location,
        String error,
        boolean success
    ) {
        SharedPreferences prefs = preferences();
        Intent status = new Intent("com.artalog.driver.GPS_STATUS")
            .setPackage(getPackageName())
            .putExtra("shipmentId", prefs.getString("shipment_id", ""))
            .putExtra("tracking", prefs.getBoolean("tracking_enabled", false))
            .putExtra("gpsActive", prefs.getBoolean("gps_active", false))
            .putExtra("lat", location == null
                ? (double) prefs.getFloat("last_lat", Float.NaN)
                : location.getLatitude())
            .putExtra("lng", location == null
                ? (double) prefs.getFloat("last_lng", Float.NaN)
                : location.getLongitude())
            .putExtra("speed", location == null
                ? prefs.getInt("last_speed", 0)
                : location.hasSpeed() ? Math.round(location.getSpeed() * 3.6f) : 0)
            .putExtra("heading", location == null
                ? prefs.getInt("last_heading", -1)
                : location.hasBearing() ? Math.round(location.getBearing()) : -1)
            .putExtra("gpsUpdatedAt", prefs.getLong("gps_updated_at", 0))
            .putExtra("gpsLastSeenAt", prefs.getLong("gps_last_seen_at", 0))
            .putExtra("success", success);
        if (requestId != null) status.putExtra("requestId", requestId);
        if (error != null) status.putExtra("error", error);
        sendBroadcast(status);
    }

    private SharedPreferences preferences() {
        return getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }
}
