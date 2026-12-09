package com.artalog.driver;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import org.osmdroid.util.GeoPoint;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

final class TruckRouteClient {
    private static final String ROUTE_ENDPOINT = "https://valhalla1.openstreetmap.de/route?json=";
    private static final int MAX_ROUTE_POINTS = 50;

    private TruckRouteClient() {}

    static List<GeoPoint> getTruckRoute(List<GeoPoint> locations) throws IOException {
        if (locations == null || locations.size() < 2 || locations.size() > MAX_ROUTE_POINTS) {
            throw new IOException("Rute harus memiliki 2 sampai 50 titik.");
        }

        JSONObject request = new JSONObject();
        JSONArray stops = new JSONArray();
        try {
            for (GeoPoint point : locations) {
                if (point == null
                    || !Double.isFinite(point.getLatitude())
                    || !Double.isFinite(point.getLongitude())
                    || point.getLatitude() < -90 || point.getLatitude() > 90
                    || point.getLongitude() < -180 || point.getLongitude() > 180) {
                    throw new IOException("Koordinat rute tidak valid.");
                }
                stops.put(new JSONObject()
                    .put("lat", point.getLatitude())
                    .put("lon", point.getLongitude()));
            }
            request.put("locations", stops);
            request.put("costing", "truck");
            request.put("units", "kilometers");
        } catch (JSONException error) {
            throw new IOException("Permintaan rute tidak dapat disiapkan.", error);
        }

        HttpURLConnection connection = null;
        try {
            String encoded = URLEncoder.encode(request.toString(), "UTF-8");
            connection = (HttpURLConnection) new URL(ROUTE_ENDPOINT + encoded).openConnection();
            connection.setRequestMethod("GET");
            connection.setConnectTimeout(20_000);
            connection.setReadTimeout(20_000);
            connection.setRequestProperty("Accept", "application/json");
            connection.setRequestProperty("User-Agent", "ArtalogDriver/1.3.0 (Android)");

            int status = connection.getResponseCode();
            InputStream stream = status >= 200 && status < 300
                ? connection.getInputStream()
                : connection.getErrorStream();
            String response = readBody(stream);
            if (status < 200 || status >= 300) {
                throw new IOException("Layanan rute menolak permintaan (" + status + ").");
            }
            return decodeGeometry(new JSONObject(response));
        } catch (JSONException error) {
            throw new IOException("Respons rute tidak valid.", error);
        } finally {
            if (connection != null) connection.disconnect();
        }
    }

    private static String readBody(InputStream stream) throws IOException {
        if (stream == null) return "";
        StringBuilder body = new StringBuilder();
        try (BufferedReader reader = new BufferedReader(
            new InputStreamReader(stream, StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                body.append(line);
            }
        }
        return body.toString();
    }

    private static List<GeoPoint> decodeGeometry(JSONObject response) throws IOException {
        JSONObject trip = response.optJSONObject("trip");
        JSONArray legs = trip == null ? null : trip.optJSONArray("legs");
        if (legs == null) {
            throw new IOException(response.optString("status_message", "Layanan rute tidak mengembalikan geometri."));
        }

        List<GeoPoint> geometry = new ArrayList<>();
        for (int i = 0; i < legs.length(); i++) {
            JSONObject leg = legs.optJSONObject(i);
            String shape = leg == null ? "" : leg.optString("shape", "");
            if (shape.isEmpty()) continue;
            List<GeoPoint> points = decodePolyline(shape);
            for (int j = geometry.isEmpty() ? 0 : 1; j < points.size(); j++) {
                geometry.add(points.get(j));
            }
        }
        if (geometry.size() < 2) {
            throw new IOException("Layanan rute tidak mengembalikan jalur yang dapat ditampilkan.");
        }
        return geometry;
    }

    private static List<GeoPoint> decodePolyline(String encoded) throws IOException {
        List<GeoPoint> points = new ArrayList<>();
        int index = 0;
        int latitude = 0;
        int longitude = 0;

        while (index < encoded.length()) {
            int[] latitudeResult = decodeValue(encoded, index);
            index = latitudeResult[1];
            latitude += (latitudeResult[0] & 1) != 0
                ? ~(latitudeResult[0] >> 1)
                : latitudeResult[0] >> 1;

            int[] longitudeResult = decodeValue(encoded, index);
            index = longitudeResult[1];
            longitude += (longitudeResult[0] & 1) != 0
                ? ~(longitudeResult[0] >> 1)
                : longitudeResult[0] >> 1;

            points.add(new GeoPoint(latitude / 1_000_000d, longitude / 1_000_000d));
        }
        return points;
    }

    private static int[] decodeValue(String encoded, int index) throws IOException {
        int result = 0;
        int shift = 0;
        int value;
        do {
            if (index >= encoded.length() || shift > 30) {
                throw new IOException("Geometri rute terpotong atau tidak valid.");
            }
            value = encoded.charAt(index++) - 63;
            if (value < 0 || value > 63) {
                throw new IOException("Geometri rute tidak valid.");
            }
            result |= (value & 0x1f) << shift;
            shift += 5;
        } while (value >= 0x20);
        return new int[] {result, index};
    }
}
