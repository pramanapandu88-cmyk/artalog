# Artalog Driver for Android

The APK uses the supplied ARTALOG Driver prototype as its local application UI. The simulator controls are removed, sample shipment content is replaced with the signed-in Driver's live Trip data, and the UI's actions call the native Android/Firebase features. The HTML, application bridge, compiled Tailwind stylesheet, and required icon fonts are bundled with the APK; startup does not depend on browser hosting or remote UI scripts/styles.

The encrypted Firebase refresh token keeps the Driver signed in across app restarts. A temporary network failure keeps the session and provides a retry screen; the session is cleared only when the Driver chooses **Keluar akun**, or Firebase invalidates the account session. Passwords are never stored.

The home screen shows an OpenStreetMap route map with the Driver position and planned loading, intermediate, and unloading points. The native map is clipped to its visible map area, follows the app viewport, and hides behind confirmation/loading overlays so it cannot cover logout or trip-change controls. It uses the same Valhalla truck-routing endpoint as the web pages, prioritizes the latest GPS position, and keeps the last position visible when GPS is unavailable. The location service requests both the GPS satellite and Android network providers; Wi-Fi/cellular location can provide an indoor fallback, but its accuracy depends on device reception and may be lower than satellite GPS. The status shows the location source and reported accuracy. GPS is green only after a recent fix has been acknowledged by Firestore; it is amber while the device is searching for a fix or waiting for sync, and red when GPS is stopped or synchronization fails. The home GPS card includes a refresh action that reloads Trip data and requests a fresh location fix. Checkpoint actions follow the web Driver flow, from loading and departure through each stop, unloading, and e-POD. The app respects Android status-bar, camera-cutout, and navigation-bar insets. Internet access is required for map tiles and route calculations. OpenStreetMap attribution is shown on the map. Turn-by-turn navigation can be opened in Google Maps.

## Build

Requirements: JDK 17, Android SDK Platform 35, and Android Build Tools 35.0.0.

```powershell
.\gradlew.bat assembleDebug
```

The debug APK is written to `app\build\outputs\apk\debug\app-debug.apk`.
This debug build is signed with the development key and is intended for testing, not Play Store or production distribution.

The local UI stylesheet can be regenerated with Tailwind CSS 3.4.17:

```powershell
npx --yes tailwindcss@3.4.17 --config tailwind.config.cjs --input tailwind.input.css --output app\src\main\assets\driver-app.css --minify
```

## Driver setup

1. Install the APK and sign in using a Firebase account with the `driver` role.
2. Enter the trip code issued by Admin.
3. Tap **Aktifkan GPS HP** and grant location access (precise is preferred; approximate location can use the network fallback) and **Allow all the time**.
4. Turn on the device's Location/GPS setting when prompted.
5. Allow notifications (required for the persistent GPS status). If prompted, exempt ARTALOG Driver from battery optimization.
6. Keep the persistent ARTALOG Driver notification visible while tracking.

The service requests updates about every 30 seconds from both Android's GPS and network providers without a minimum movement distance. This keeps the location heartbeat fresh while the vehicle is stationary and can provide a lower-accuracy Wi-Fi/cellular location when a warehouse roof blocks satellite signals. If no recent fix arrives for 90 seconds, the app marks the fix stale, keeps the last position, and waits for a new one; use the refresh action to request a new fix and sync. Android and device manufacturers can still stop or restrict an app, including after force-stop, reboot, low-memory events, or aggressive battery management.

## Firestore rules

Deploy the updated `monitoring\firestore.rules` before using background GPS. Driver updates are restricted to the shipment linked to that driver's claimed trip code and the GPS/telemetry fields allowed by the rules. Deploying rules is a separate Firebase operation and is not performed by the local APK build.

The refresh token is encrypted with Android Keystore and is not stored as a password. Firebase ID tokens are validated by Firebase/Firestore; the APK does not contain a server credential.
