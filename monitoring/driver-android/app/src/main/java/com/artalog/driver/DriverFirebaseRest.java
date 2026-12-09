package com.artalog.driver;

import android.content.Context;
import android.content.SharedPreferences;
import android.security.keystore.KeyGenParameterSpec;
import android.security.keystore.KeyProperties;
import android.util.Base64;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.security.KeyStore;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Set;

import javax.crypto.Cipher;
import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import javax.crypto.spec.GCMParameterSpec;

final class DriverFirebaseRest {
    private static final String PROJECT_ID = "artalog-33305";
    private static final String API_KEY = "AIzaSyDKa-EzLsYNF5mWn7T9tBiLdc_SKF7Eo7Q";
    private static final String APP_ID = "artalog-ops-v1";
    private static final String AUTH_KEY = "artalog_driver_refresh";
    private static final String KEYSTORE_ALIAS = "artalog_driver_refresh_key";
    private static final Object TOKEN_LOCK = new Object();
    private static String cachedIdToken;
    private static long cachedIdTokenExpiresAt;

    interface ResultCallback {
        void onComplete(boolean success, String message);
    }

    private DriverFirebaseRest() {
    }

    static void signIn(Context context, String email, String password) throws IOException {
        JSONObject body = new JSONObject();
        try {
            body.put("email", email);
            body.put("password", password);
            body.put("returnSecureToken", true);
        } catch (JSONException error) {
            throw new IOException("Tidak dapat menyiapkan permintaan login.", error);
        }

        JSONObject response = request(
            "POST",
            "https://identitytoolkit.googleapis.com/v1/accounts:signInWithPassword?key=" + API_KEY,
            null,
            body
        );
        String idToken = response.optString("idToken");
        String refreshToken = response.optString("refreshToken");
        if (idToken.isEmpty() || refreshToken.isEmpty()) {
            throw new IOException("Firebase tidak mengembalikan sesi login yang valid.");
        }

        TokenClaims claims = readClaims(idToken);
        if (!"driver".equals(claims.role)) {
            clearSession(context);
            throw new AuthException("auth/role-mismatch", "Akun ini tidak memiliki akses Driver.");
        }

        TokenStore.saveRefreshToken(context, refreshToken);
        synchronized (TOKEN_LOCK) {
            cachedIdToken = idToken;
            cachedIdTokenExpiresAt = System.currentTimeMillis() + seconds(response, "expiresIn") * 1000L;
        }
    }

    private static void putJson(JSONObject object, String key, Object value) throws IOException {
        try {
            object.put(key, value);
        } catch (JSONException error) {
            throw new IOException("Data Firebase tidak valid.", error);
        }
    }

    static void clearSession(Context context) {
        TokenStore.clear(context);
        synchronized (TOKEN_LOCK) {
            cachedIdToken = null;
            cachedIdTokenExpiresAt = 0;
        }
    }

    static JSONObject restoreSession(Context context) throws IOException {
        TokenClaims claims = readClaims(getIdToken(context));
        if (!"driver".equals(claims.role) || claims.uid.isEmpty()) {
            clearSession(context);
            throw new AuthException("auth/role-mismatch", "Akun ini tidak memiliki akses Driver.");
        }
        try {
            return new JSONObject()
                .put("uid", claims.uid)
                .put("email", claims.email);
        } catch (JSONException error) {
            throw new IOException("Profil akun Driver tidak valid.", error);
        }
    }

    static boolean hasStoredSession(Context context) {
        return TokenStore.hasRefreshToken(context);
    }

    static void sendPasswordReset(String email) throws IOException {
        if (email == null || email.trim().isEmpty()) {
            throw new IOException("Masukkan email akun Driver terlebih dahulu.");
        }
        JSONObject body = new JSONObject();
        try {
            body.put("requestType", "PASSWORD_RESET");
            body.put("email", email.trim());
        } catch (JSONException error) {
            throw new IOException("Permintaan reset password tidak dapat disiapkan.", error);
        }
        request(
            "POST",
            "https://identitytoolkit.googleapis.com/v1/accounts:sendOobCode?key=" + API_KEY,
            null,
            body
        );
    }

    static void verifyClaimedTrip(Context context, String shipmentId, String tripCode) throws IOException {
        if (!shipmentId.matches("[A-Za-z0-9_-]{1,1500}")
            || !tripCode.matches("TRIP-[A-HJ-NP-Z2-9]{16}")) {
            throw new IOException("Kode Trip atau ID pengiriman tidak valid.");
        }

        String idToken = getIdToken(context);
        TokenClaims claims = readClaims(idToken);
        if (!"driver".equals(claims.role) || claims.uid.isEmpty()) {
            throw new AuthException("auth/role-mismatch", "Sesi ini tidak memiliki akses Driver.");
        }

        JSONObject codeDocument = getDocument(
            idToken,
            "artalog_trip_codes/" + encodePathSegment(tripCode)
        );
        JSONObject codeFields = codeDocument.optJSONObject("fields");
        if (codeFields == null
            || !shipmentId.equals(readString(codeFields, "shipmentId"))
            || !claims.uid.equals(readString(codeFields, "claimedByUid"))) {
            throw new IOException("Kode Trip belum diklaim oleh akun Driver ini.");
        }

        JSONObject shipmentDocument = getDocument(
            idToken,
            "artalog_shipments/" + encodePathSegment(shipmentId)
        );
        JSONObject shipmentFields = shipmentDocument.optJSONObject("fields");
        JSONObject deletedAt = shipmentFields == null ? null : shipmentFields.optJSONObject("deletedAt");
        if (shipmentFields == null
            || !tripCode.equals(readString(shipmentFields, "tripCode"))
            || (deletedAt != null && !deletedAt.has("nullValue"))) {
            throw new IOException("Trip tidak aktif atau pengiriman sudah diarsipkan.");
        }
    }

    static JSONObject claimTrip(Context context, String tripCode) throws IOException {
        if (!tripCode.matches("TRIP-[A-HJ-NP-Z2-9]{16}")) {
            throw new IOException("Format kode Trip tidak valid.");
        }
        String idToken = getIdToken(context);
        TokenClaims claims = requireDriver(idToken);
        JSONObject codeDocument = getDocument(
            idToken,
            "artalog_trip_codes/" + encodePathSegment(tripCode)
        );
        JSONObject codeFields = codeDocument.optJSONObject("fields");
        if (codeFields == null) throw new IOException("Kode Trip tidak ditemukan atau sudah diganti.");
        String shipmentId = readString(codeFields, "shipmentId");
        String claimedByUid = readString(codeFields, "claimedByUid");
        if (shipmentId.isEmpty()) throw new IOException("Kode Trip tidak terhubung ke DO.");
        if (!claimedByUid.isEmpty() && !claims.uid.equals(claimedByUid)) {
            throw new IOException("Kode Trip sudah diklaim oleh akun Driver lain. Hubungi Admin.");
        }
        if (claimedByUid.isEmpty()) claimTripCode(idToken, tripCode, claims.uid);
        return loadClaimedTrip(context, shipmentId, tripCode);
    }

    static JSONObject loadClaimedTrip(Context context, String shipmentId, String tripCode)
        throws IOException {
        verifyClaimedTrip(context, shipmentId, tripCode);
        String idToken = getIdToken(context);
        JSONObject document = getDocument(
            idToken,
            "artalog_shipments/" + encodePathSegment(shipmentId)
        );
        JSONObject rawFields = document.optJSONObject("fields");
        if (rawFields == null) throw new IOException("Data DO kosong atau tidak dapat dibaca.");
        JSONObject shipment = new JSONObject();
        Iterator<String> keys = rawFields.keys();
        while (keys.hasNext()) {
            String key = keys.next();
            JSONObject field = rawFields.optJSONObject(key);
            if (field == null) throw new IOException("Format data DO tidak valid.");
            putJson(shipment, key, decodeValue(field));
        }
        putJson(shipment, "id", shipmentId);
        putJson(shipment, "tripCode", tripCode);
        decodeJsonField(shipment, "waypointsJson", "waypoints");
        decodeJsonField(shipment, "stopsJson", "stops");
        decodeJsonField(shipment, "timelineJson", "timeline");
        decodeJsonField(shipment, "epodJson", "epod");
        if (!shipment.has("timeline") || !(shipment.opt("timeline") instanceof JSONArray)) {
            putJson(shipment, "timeline", new JSONArray());
        }
        if (!shipment.has("stops") || !(shipment.opt("stops") instanceof JSONArray)) {
            putJson(shipment, "stops", new JSONArray());
        }
        if (!shipment.has("waypoints") || !(shipment.opt("waypoints") instanceof JSONArray)) {
            putJson(shipment, "waypoints", new JSONArray());
        }
        return shipment;
    }

    static void updateShipment(Context context, String shipmentId, JSONObject updates)
        throws IOException {
        Set<String> allowedFields = new HashSet<>(Arrays.asList(
            "status", "speed", "heading", "engineStatus", "eta", "routeIndex",
            "timelineJson", "epodJson"
        ));
        if (updates.length() == 0) return;
        JSONObject fields = new JSONObject();
        JSONArray mask = new JSONArray();
        Iterator<String> keys = updates.keys();
        try {
            while (keys.hasNext()) {
                String key = keys.next();
                if (!allowedFields.contains(key)) {
                    throw new IOException("Pembaruan DO berisi kolom yang tidak diizinkan.");
                }
                fields.put(key, encodeValue(updates.get(key)));
                mask.put(key);
            }
        } catch (JSONException error) {
            throw new IOException("Data pembaruan DO tidak valid.", error);
        }
        commitUpdate(
            context,
            "artalog_shipments",
            shipmentId,
            fields,
            mask,
            null
        );
    }

    static void createAlert(Context context, JSONObject alert) throws IOException {
        String id = alert.optString("id", "");
        if (!id.matches("ALT-[0-9]{10,20}")) throw new IOException("ID laporan tidak valid.");
        JSONObject fields = new JSONObject();
        Iterator<String> keys = alert.keys();
        try {
            while (keys.hasNext()) {
                String key = keys.next();
                fields.put(key, encodeValue(alert.get(key)));
            }
        } catch (JSONException error) {
            throw new IOException("Data laporan tidak valid.", error);
        }
        String idToken = getIdToken(context);
        JSONObject write = new JSONObject();
        JSONObject update = new JSONObject();
        JSONObject requestBody = new JSONObject();
        try {
            update.put("name", documentName("artalog_alerts", id));
            update.put("fields", fields);
            write.put("update", update);
            write.put("currentDocument", new JSONObject().put("exists", false));
            requestBody.put("writes", new JSONArray().put(write));
        } catch (JSONException error) {
            throw new IOException("Tidak dapat menyiapkan laporan.", error);
        }
        request(
            "POST",
            "https://firestore.googleapis.com/v1/projects/" + PROJECT_ID
                + "/databases/(default)/documents:commit",
            idToken,
            requestBody
        );
    }

    static JSONArray loadDriverAlerts(Context context) throws IOException {
        String idToken = getIdToken(context);
        TokenClaims claims = requireDriver(idToken);
        JSONObject query = new JSONObject();
        JSONObject structuredQuery = new JSONObject();
        JSONObject from = new JSONObject();
        JSONObject where = new JSONObject();
        JSONObject fieldFilter = new JSONObject();
        JSONObject field = new JSONObject();
        JSONObject value = new JSONObject();
        try {
            from.put("collectionId", "artalog_alerts");
            field.put("fieldPath", "ownerUid");
            value.put("stringValue", claims.uid);
            fieldFilter.put("field", field);
            fieldFilter.put("op", "EQUAL");
            fieldFilter.put("value", value);
            where.put("fieldFilter", fieldFilter);
            structuredQuery.put("from", new JSONArray().put(from));
            structuredQuery.put("where", where);
            query.put("structuredQuery", structuredQuery);
        } catch (JSONException error) {
            throw new IOException("Tidak dapat menyiapkan permintaan riwayat laporan.", error);
        }

        JSONArray response = requestArray(
            "POST",
            "https://firestore.googleapis.com/v1/projects/" + PROJECT_ID
                + "/databases/(default)/documents/artifacts/" + APP_ID
                + "/public/data:runQuery",
            idToken,
            query
        );
        JSONArray alerts = new JSONArray();
        for (int i = 0; i < response.length(); i++) {
            JSONObject row = response.optJSONObject(i);
            JSONObject document = row == null ? null : row.optJSONObject("document");
            if (document == null) continue;
            JSONObject fields = document.optJSONObject("fields");
            if (fields == null) continue;
            JSONObject alert = new JSONObject();
            Iterator<String> keys = fields.keys();
            while (keys.hasNext()) {
                String key = keys.next();
                JSONObject encodedField = fields.optJSONObject(key);
                if (encodedField == null) throw new IOException("Format riwayat laporan tidak valid.");
                putJson(alert, key, decodeValue(encodedField));
            }
            String name = document.optString("name", "");
            int slash = name.lastIndexOf('/');
            if (slash >= 0) putJson(alert, "id", name.substring(slash + 1));
            alerts.put(alert);
        }
        return alerts;
    }

    private static TokenClaims requireDriver(String idToken) throws IOException {
        TokenClaims claims = readClaims(idToken);
        if (!"driver".equals(claims.role) || claims.uid.isEmpty()) {
            throw new AuthException("auth/role-mismatch", "Sesi ini tidak memiliki akses Driver.");
        }
        return claims;
    }

    private static void claimTripCode(String idToken, String tripCode, String uid)
        throws IOException {
        JSONObject fields = new JSONObject();
        JSONObject write = new JSONObject();
        JSONObject update = new JSONObject();
        JSONObject mask = new JSONObject();
        JSONObject requestBody = new JSONObject();
        try {
            fields.put("claimedByUid", new JSONObject().put("stringValue", uid));
            update.put("name", documentName("artalog_trip_codes", tripCode));
            update.put("fields", fields);
            mask.put("fieldPaths", new JSONArray().put("claimedByUid"));
            write.put("update", update);
            write.put("updateMask", mask);
            write.put("updateTransforms", new JSONArray().put(
                new JSONObject()
                    .put("fieldPath", "claimedAt")
                    .put("setToServerValue", "REQUEST_TIME")
            ));
            write.put("currentDocument", new JSONObject().put("exists", true));
            requestBody.put("writes", new JSONArray().put(write));
        } catch (JSONException error) {
            throw new IOException("Tidak dapat menyiapkan klaim kode Trip.", error);
        }
        request(
            "POST",
            "https://firestore.googleapis.com/v1/projects/" + PROJECT_ID
                + "/databases/(default)/documents:commit",
            idToken,
            requestBody
        );
    }

    private static void decodeJsonField(JSONObject shipment, String source, String target)
        throws IOException {
        String value = shipment.optString(source, "");
        if (value.isEmpty()) return;
        try {
            Object parsed = value.startsWith("[") ? new JSONArray(value) : new JSONObject(value);
            shipment.put(target, parsed);
        } catch (JSONException error) {
            throw new IOException("Data " + target + " pada DO tidak valid.", error);
        }
    }

    private static JSONObject encodeValue(Object value) throws IOException {
        try {
            if (value == null || value == JSONObject.NULL) return new JSONObject().put("nullValue", JSONObject.NULL);
            if (value instanceof String) return new JSONObject().put("stringValue", value);
            if (value instanceof Boolean) return new JSONObject().put("booleanValue", value);
            if (value instanceof Integer || value instanceof Long) {
                return new JSONObject().put("integerValue", String.valueOf(value));
            }
            if (value instanceof Number) return new JSONObject().put("doubleValue", value);
            if (value instanceof JSONObject) {
                JSONObject fields = new JSONObject();
                JSONObject object = (JSONObject) value;
                Iterator<String> keys = object.keys();
                while (keys.hasNext()) {
                    String key = keys.next();
                    fields.put(key, encodeValue(object.get(key)));
                }
                return new JSONObject().put("mapValue", new JSONObject().put("fields", fields));
            }
            if (value instanceof JSONArray) {
                JSONArray values = new JSONArray();
                JSONArray array = (JSONArray) value;
                for (int i = 0; i < array.length(); i++) values.put(encodeValue(array.get(i)));
                return new JSONObject().put("arrayValue", new JSONObject().put("values", values));
            }
            throw new IOException("Tipe data Firestore tidak didukung.");
        } catch (JSONException error) {
            throw new IOException("Data Firestore tidak valid.", error);
        }
    }

    private static Object decodeValue(JSONObject value) throws IOException {
        if (value.has("stringValue")) return value.optString("stringValue", "");
        if (value.has("booleanValue")) return value.optBoolean("booleanValue");
        if (value.has("integerValue")) {
            try {
                return Long.parseLong(value.optString("integerValue"));
            } catch (NumberFormatException error) {
                throw new IOException("Angka Firestore tidak valid.", error);
            }
        }
        if (value.has("doubleValue")) return value.optDouble("doubleValue");
        if (value.has("timestampValue")) return value.optString("timestampValue", "");
        if (value.has("nullValue")) return JSONObject.NULL;
        JSONObject mapValue = value.optJSONObject("mapValue");
        if (mapValue != null) {
            JSONObject result = new JSONObject();
            JSONObject fields = mapValue.optJSONObject("fields");
            if (fields != null) {
                Iterator<String> keys = fields.keys();
                while (keys.hasNext()) {
                    String key = keys.next();
                    JSONObject field = fields.optJSONObject(key);
                    if (field == null) throw new IOException("Map Firestore tidak valid.");
                    putJson(result, key, decodeValue(field));
                }
            }
            return result;
        }
        JSONObject arrayValue = value.optJSONObject("arrayValue");
        if (arrayValue != null) {
            JSONArray result = new JSONArray();
            JSONArray values = arrayValue.optJSONArray("values");
            if (values != null) {
                for (int i = 0; i < values.length(); i++) {
                    JSONObject item = values.optJSONObject(i);
                    if (item == null) throw new IOException("Array Firestore tidak valid.");
                    result.put(decodeValue(item));
                }
            }
            return result;
        }
        throw new IOException("Respons Firestore berisi tipe data yang tidak didukung.");
    }

    private static void commitUpdate(
        Context context,
        String collection,
        String documentId,
        JSONObject fields,
        JSONArray fieldPaths,
        JSONArray transforms
    ) throws IOException {
        JSONObject update = new JSONObject();
        JSONObject mask = new JSONObject();
        JSONObject write = new JSONObject();
        JSONObject requestBody = new JSONObject();
        try {
            update.put("name", documentName(collection, documentId));
            update.put("fields", fields);
            mask.put("fieldPaths", fieldPaths);
            write.put("update", update);
            write.put("updateMask", mask);
            if (transforms != null && transforms.length() > 0) {
                write.put("updateTransforms", transforms);
            }
            requestBody.put("writes", new JSONArray().put(write));
        } catch (JSONException error) {
            throw new IOException("Tidak dapat menyiapkan pembaruan Firestore.", error);
        }
        request(
            "POST",
            "https://firestore.googleapis.com/v1/projects/" + PROJECT_ID
                + "/databases/(default)/documents:commit",
            getIdToken(context),
            requestBody
        );
    }

    static void writeGpsUpdate(
        Context context,
        String shipmentId,
        double latitude,
        double longitude,
        int speedKmh,
        int heading,
        boolean hasHeading
    ) throws IOException {
        JSONObject fields = new JSONObject();
        JSONObject mask = new JSONObject();
        JSONArray fieldPaths = new JSONArray();
        JSONArray transforms = new JSONArray();
        JSONObject write = new JSONObject();
        JSONObject update = new JSONObject();
        JSONObject requestBody = new JSONObject();
        String documentName = documentName("artalog_shipments", shipmentId);

        try {
            fields.put("lat", new JSONObject().put("doubleValue", latitude));
            fields.put("lng", new JSONObject().put("doubleValue", longitude));
            fields.put("speed", new JSONObject().put("integerValue", String.valueOf(speedKmh)));
            fields.put("gpsActive", new JSONObject().put("booleanValue", true));
            fieldPaths.put("lat");
            fieldPaths.put("lng");
            fieldPaths.put("speed");
            fieldPaths.put("gpsActive");
            if (hasHeading) {
                fields.put("heading", new JSONObject().put("integerValue", String.valueOf(heading)));
                fieldPaths.put("heading");
            }

            update.put("name", documentName);
            update.put("fields", fields);
            mask.put("fieldPaths", fieldPaths);
            write.put("update", update);
            write.put("updateMask", mask);
            transforms.put(new JSONObject()
                .put("fieldPath", "gpsUpdatedAt")
                .put("setToServerValue", "REQUEST_TIME"));
            transforms.put(new JSONObject()
                .put("fieldPath", "gpsLastSeenAt")
                .put("setToServerValue", "REQUEST_TIME"));
            write.put("updateTransforms", transforms);
            requestBody.put("writes", new JSONArray().put(write));
        } catch (JSONException error) {
            throw new IOException("Tidak dapat menyiapkan pembaruan GPS.", error);
        }

        request(
            "POST",
            "https://firestore.googleapis.com/v1/projects/" + PROJECT_ID
                + "/databases/(default)/documents:commit",
            getIdToken(context),
            requestBody
        );
    }

    static void writeGpsInactive(Context context, String shipmentId) throws IOException {
        JSONObject fields = new JSONObject();
        JSONObject mask = new JSONObject();
        JSONArray transforms = new JSONArray();
        JSONObject write = new JSONObject();
        JSONObject update = new JSONObject();
        JSONObject requestBody = new JSONObject();

        try {
            fields.put("gpsActive", new JSONObject().put("booleanValue", false));
            update.put("name", documentName("artalog_shipments", shipmentId));
            update.put("fields", fields);
            mask.put("fieldPaths", new JSONArray().put("gpsActive"));
            write.put("update", update);
            write.put("updateMask", mask);
            transforms.put(new JSONObject()
                .put("fieldPath", "gpsUpdatedAt")
                .put("setToServerValue", "REQUEST_TIME"));
            write.put("updateTransforms", transforms);
            requestBody.put("writes", new JSONArray().put(write));
        } catch (JSONException error) {
            throw new IOException("Tidak dapat menyiapkan status GPS.", error);
        }

        request(
            "POST",
            "https://firestore.googleapis.com/v1/projects/" + PROJECT_ID
                + "/databases/(default)/documents:commit",
            getIdToken(context),
            requestBody
        );
    }

    private static String getIdToken(Context context) throws IOException {
        synchronized (TOKEN_LOCK) {
            if (cachedIdToken != null
                && cachedIdTokenExpiresAt > System.currentTimeMillis() + 120_000L) {
                return cachedIdToken;
            }

            String refreshToken = TokenStore.readRefreshToken(context);
            if (refreshToken.isEmpty()) {
                throw new AuthException("auth/session-expired", "Sesi Driver berakhir. Masuk kembali.");
            }

            String form = "grant_type=refresh_token&refresh_token="
                + URLEncoder.encode(refreshToken, "UTF-8");
            JSONObject response = requestForm(
                "https://securetoken.googleapis.com/v1/token?key=" + API_KEY,
                form
            );
            String idToken = response.optString("id_token");
            String nextRefreshToken = response.optString("refresh_token");
            if (idToken.isEmpty() || nextRefreshToken.isEmpty()) {
                throw new AuthException("auth/session-expired", "Sesi Driver berakhir. Masuk kembali.");
            }

            TokenClaims claims = readClaims(idToken);
            if (!"driver".equals(claims.role)) {
                clearSession(context);
                throw new AuthException("auth/role-mismatch", "Sesi ini tidak memiliki akses Driver.");
            }

            TokenStore.saveRefreshToken(context, nextRefreshToken);
            cachedIdToken = idToken;
            cachedIdTokenExpiresAt = System.currentTimeMillis()
                + seconds(response, "expires_in") * 1000L;
            return cachedIdToken;
        }
    }

    private static JSONObject getDocument(String idToken, String collectionAndId) throws IOException {
        String path = "artifacts/" + APP_ID + "/public/data/" + collectionAndId;
        return request(
            "GET",
            "https://firestore.googleapis.com/v1/projects/" + PROJECT_ID
                + "/databases/(default)/documents/" + path,
            idToken,
            null
        );
    }

    private static String documentName(String collection, String documentId) throws IOException {
        if (!documentId.matches("[A-Za-z0-9_-]{1,1500}")) {
            throw new IOException("ID pengiriman tidak valid.");
        }
        return "projects/" + PROJECT_ID + "/databases/(default)/documents/artifacts/"
            + APP_ID + "/public/data/" + collection + "/" + documentId;
    }

    private static String encodePathSegment(String value) throws IOException {
        try {
            return URLEncoder.encode(value, "UTF-8").replace("+", "%20");
        } catch (RuntimeException error) {
            throw new IOException("Path Firebase tidak valid.", error);
        }
    }

    private static JSONObject requestForm(String url, String form) throws IOException {
        HttpURLConnection connection = openConnection(url, "POST", null);
        connection.setRequestProperty("Content-Type", "application/x-www-form-urlencoded");
        return readResponse(connection, form.getBytes(StandardCharsets.UTF_8));
    }

    private static JSONObject request(
        String method,
        String url,
        String bearerToken,
        JSONObject body
    ) throws IOException {
        HttpURLConnection connection = openConnection(url, method, bearerToken);
        byte[] bodyBytes = body == null ? null : body.toString().getBytes(StandardCharsets.UTF_8);
        return readResponse(connection, bodyBytes);
    }

    private static JSONArray requestArray(
        String method,
        String url,
        String bearerToken,
        JSONObject body
    ) throws IOException {
        HttpURLConnection connection = openConnection(url, method, bearerToken);
        byte[] bodyBytes = body == null ? null : body.toString().getBytes(StandardCharsets.UTF_8);
        try {
            if (bodyBytes != null) {
                try (OutputStream output = connection.getOutputStream()) {
                    output.write(bodyBytes);
                }
            }
            int status = connection.getResponseCode();
            InputStream stream = status >= 200 && status < 300
                ? connection.getInputStream()
                : connection.getErrorStream();
            String text = stream == null ? "" : readText(stream);
            if (status < 200 || status >= 300) throw firebaseError(status, text);
            try {
                return text.isEmpty() ? new JSONArray() : new JSONArray(text);
            } catch (JSONException error) {
                throw new IOException("Respons daftar Firestore tidak valid.", error);
            }
        } finally {
            connection.disconnect();
        }
    }

    private static HttpURLConnection openConnection(String url, String method, String bearerToken)
        throws IOException {
        HttpURLConnection connection = (HttpURLConnection) new URL(url).openConnection();
        connection.setRequestMethod(method);
        connection.setConnectTimeout(15_000);
        connection.setReadTimeout(20_000);
        connection.setUseCaches(false);
        connection.setRequestProperty("Accept", "application/json");
        if (bearerToken != null) {
            connection.setRequestProperty("Authorization", "Bearer " + bearerToken);
        }
        if ("POST".equals(method)) {
            connection.setDoOutput(true);
            if (connection.getRequestProperty("Content-Type") == null) {
                connection.setRequestProperty("Content-Type", "application/json; charset=utf-8");
            }
        }
        return connection;
    }

    private static JSONObject readResponse(HttpURLConnection connection, byte[] requestBody)
        throws IOException {
        try {
            if (requestBody != null) {
                try (OutputStream output = connection.getOutputStream()) {
                    output.write(requestBody);
                }
            }

            int status = connection.getResponseCode();
            InputStream stream = status >= 200 && status < 300
                ? connection.getInputStream()
                : connection.getErrorStream();
            String responseText = stream == null ? "" : readText(stream);
            if (status < 200 || status >= 300) {
                throw firebaseError(status, responseText);
            }
            if (responseText.isEmpty()) return new JSONObject();
            try {
                return new JSONObject(responseText);
            } catch (JSONException error) {
                throw new IOException("Respons Firebase tidak valid.", error);
            }
        } finally {
            connection.disconnect();
        }
    }

    private static IOException firebaseError(int status, String responseText) {
        String code = "HTTP_" + status;
        String message = "Permintaan Firebase gagal. Periksa jaringan dan coba lagi.";
        try {
            JSONObject root = new JSONObject(responseText);
            JSONObject error = root.optJSONObject("error");
            if (error != null) {
                String raw = error.optString("message", "");
                if (!raw.isEmpty()) {
                    code = raw.split(":", 2)[0].trim();
                    message = friendlyAuthError(code, raw);
                }
            }
        } catch (JSONException ignored) {
            if (status == 403) {
                message = "Akses ditolak oleh Firestore Rules. Hubungi administrator.";
            }
        }
        return new AuthException(mapAuthCode(code), message);
    }

    private static String friendlyAuthError(String code, String raw) {
        switch (code) {
            case "INVALID_LOGIN_CREDENTIALS":
            case "EMAIL_NOT_FOUND":
            case "INVALID_PASSWORD":
                return "Email atau password salah.";
            case "INVALID_EMAIL":
                return "Format email tidak valid.";
            case "USER_DISABLED":
                return "Akun Driver dinonaktifkan. Hubungi administrator.";
            case "TOO_MANY_ATTEMPTS_TRY_LATER":
                return "Terlalu banyak percobaan. Coba kembali nanti.";
            case "INVALID_REFRESH_TOKEN":
            case "TOKEN_EXPIRED":
            case "USER_NOT_FOUND":
                return "Sesi Driver berakhir. Masuk kembali.";
            default:
                return raw.isEmpty() ? "Permintaan Firebase gagal." : raw;
        }
    }

    private static String mapAuthCode(String code) {
        switch (code) {
            case "INVALID_LOGIN_CREDENTIALS":
            case "EMAIL_NOT_FOUND":
            case "INVALID_PASSWORD":
                return "auth/invalid-credential";
            case "INVALID_EMAIL":
                return "auth/invalid-email";
            case "TOO_MANY_ATTEMPTS_TRY_LATER":
                return "auth/too-many-requests";
            case "INVALID_REFRESH_TOKEN":
            case "TOKEN_EXPIRED":
            case "USER_NOT_FOUND":
                return "auth/session-expired";
            default:
                return code.startsWith("auth/") ? code : "firebase/" + code;
        }
    }

    private static String readText(InputStream input) throws IOException {
        try (InputStream stream = input; ByteArrayOutputStream output = new ByteArrayOutputStream()) {
            byte[] buffer = new byte[4096];
            int read;
            while ((read = stream.read(buffer)) != -1) {
                output.write(buffer, 0, read);
            }
            return output.toString(StandardCharsets.UTF_8.name());
        }
    }

    private static long seconds(JSONObject object, String key) {
        try {
            return Long.parseLong(object.optString(key, "3600"));
        } catch (NumberFormatException ignored) {
            return 3600;
        }
    }

    private static String readString(JSONObject fields, String key) {
        JSONObject value = fields.optJSONObject(key);
        return value == null ? "" : value.optString("stringValue", "");
    }

    private static TokenClaims readClaims(String idToken) throws IOException {
        String[] parts = idToken.split("\\.");
        if (parts.length != 3) throw new IOException("Token Firebase tidak valid.");
        try {
            byte[] decoded = Base64.decode(
                parts[1],
                Base64.URL_SAFE | Base64.NO_PADDING | Base64.NO_WRAP
            );
            JSONObject json = new JSONObject(new String(decoded, StandardCharsets.UTF_8));
            if (!PROJECT_ID.equals(json.optString("aud"))
                || !("https://securetoken.google.com/" + PROJECT_ID).equals(json.optString("iss"))
                || json.optLong("exp", 0) <= System.currentTimeMillis() / 1000L) {
                throw new IOException("Sesi Firebase tidak valid atau sudah berakhir.");
            }
            return new TokenClaims(
                json.optString("role"),
                json.optString("sub"),
                json.optString("email")
            );
        } catch (IllegalArgumentException | JSONException error) {
            throw new IOException("Token Firebase tidak dapat dibaca.", error);
        }
    }

    private static final class TokenClaims {
        final String role;
        final String uid;
        final String email;

        TokenClaims(String role, String uid, String email) {
            this.role = role;
            this.uid = uid;
            this.email = email;
        }
    }

    static final class AuthException extends IOException {
        final String code;

        AuthException(String code, String message) {
            super(message);
            this.code = code;
        }
    }

    private static final class TokenStore {
        private static final String PREFS = "artalog_driver_secure_session";

        static synchronized void saveRefreshToken(Context context, String token) throws IOException {
            try {
                Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
                cipher.init(Cipher.ENCRYPT_MODE, getOrCreateKey());
                byte[] encrypted = cipher.doFinal(token.getBytes(StandardCharsets.UTF_8));
                byte[] iv = cipher.getIV();
                byte[] combined = Arrays.copyOf(iv, iv.length + encrypted.length);
                System.arraycopy(encrypted, 0, combined, iv.length, encrypted.length);
                boolean saved = preferences(context).edit()
                    .putString(AUTH_KEY, Base64.encodeToString(combined, Base64.NO_WRAP))
                    .commit();
                if (!saved) throw new IOException("Sesi aman tidak dapat ditulis ke perangkat.");
            } catch (Exception error) {
                throw new IOException("Sesi aman tidak dapat disimpan di perangkat.", error);
            }
        }

        static synchronized String readRefreshToken(Context context) throws IOException {
            String encoded = preferences(context).getString(AUTH_KEY, "");
            if (encoded.isEmpty()) return "";
            try {
                byte[] combined = Base64.decode(encoded, Base64.NO_WRAP);
                Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
                cipher.init(
                    Cipher.DECRYPT_MODE,
                    getOrCreateKey(),
                    new GCMParameterSpec(128, Arrays.copyOfRange(combined, 0, 12))
                );
                byte[] plaintext = cipher.doFinal(Arrays.copyOfRange(combined, 12, combined.length));
                return new String(plaintext, StandardCharsets.UTF_8);
            } catch (Exception error) {
                clear(context);
                throw new IOException("Sesi aman tidak dapat dibuka. Masuk kembali.", error);
            }
        }

        static synchronized boolean hasRefreshToken(Context context) {
            return !preferences(context).getString(AUTH_KEY, "").isEmpty();
        }

        static synchronized void clear(Context context) {
            preferences(context).edit().remove(AUTH_KEY).apply();
        }

        private static SharedPreferences preferences(Context context) {
            return context.getApplicationContext().getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        }

        private static SecretKey getOrCreateKey() throws Exception {
            KeyStore keyStore = KeyStore.getInstance("AndroidKeyStore");
            keyStore.load(null);
            if (keyStore.containsAlias(KEYSTORE_ALIAS)) {
                return (SecretKey) keyStore.getKey(KEYSTORE_ALIAS, null);
            }

            KeyGenerator generator = KeyGenerator.getInstance(
                KeyProperties.KEY_ALGORITHM_AES,
                "AndroidKeyStore"
            );
            generator.init(new KeyGenParameterSpec.Builder(
                KEYSTORE_ALIAS,
                KeyProperties.PURPOSE_ENCRYPT | KeyProperties.PURPOSE_DECRYPT
            )
                .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                .setRandomizedEncryptionRequired(true)
                .build());
            return generator.generateKey();
        }
    }
}
