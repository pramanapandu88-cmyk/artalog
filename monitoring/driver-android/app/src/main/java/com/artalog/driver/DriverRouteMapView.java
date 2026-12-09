package com.artalog.driver;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.Button;
import android.widget.TextView;

import org.osmdroid.config.Configuration;
import org.osmdroid.tileprovider.tilesource.TileSourceFactory;
import org.osmdroid.util.GeoPoint;
import org.osmdroid.views.MapView;
import org.osmdroid.views.overlay.Marker;
import org.osmdroid.views.overlay.Polyline;

import java.util.ArrayList;
import java.util.List;

final class DriverRouteMapView extends FrameLayout {
    private final MapView map;
    private final TextView status;
    private final Button recenterButton;
    private final List<Marker> markers = new ArrayList<>();
    private Polyline routeLine;
    private String currentMessage = "Memuat peta dan rute...";
    private boolean hasInitialCenter;

    DriverRouteMapView(Context context) {
        super(context);
        setClipChildren(true);
        setClipToPadding(true);
        Configuration.getInstance().setUserAgentValue(context.getPackageName());
        map = new MapView(context);
        map.setClipChildren(true);
        map.setClipToPadding(true);
        map.setTileSource(TileSourceFactory.MAPNIK);
        map.setMultiTouchControls(true);
        map.setTilesScaledToDpi(true);
        map.getController().setZoom(10.0);
        addView(map, new FrameLayout.LayoutParams(
            LayoutParams.MATCH_PARENT,
            LayoutParams.MATCH_PARENT
        ));

        status = new TextView(context);
        status.setTextColor(Color.rgb(15, 42, 74));
        status.setTextSize(11);
        status.setGravity(Gravity.CENTER_VERTICAL);
        status.setPadding(dp(10), dp(6), dp(10), dp(6));
        status.setBackground(roundDrawable(Color.WHITE, 10));
        status.setElevation(dp(4));
        FrameLayout.LayoutParams statusParams = new FrameLayout.LayoutParams(
            LayoutParams.WRAP_CONTENT,
            LayoutParams.WRAP_CONTENT,
            Gravity.TOP | Gravity.START
        );
        statusParams.setMargins(dp(10), dp(10), dp(10), 0);
        addView(status, statusParams);

        recenterButton = new Button(context);
        recenterButton.setText("◎");
        recenterButton.setTextSize(20);
        recenterButton.setTextColor(Color.rgb(15, 42, 74));
        recenterButton.setAllCaps(false);
        recenterButton.setPadding(0, 0, 0, 0);
        recenterButton.setBackground(roundDrawable(Color.WHITE, 24));
        recenterButton.setElevation(dp(4));
        FrameLayout.LayoutParams recenterParams = new FrameLayout.LayoutParams(
            dp(44),
            dp(44),
            Gravity.TOP | Gravity.END
        );
        recenterParams.setMargins(0, dp(10), dp(10), 0);
        addView(recenterButton, recenterParams);

        TextView attribution = new TextView(context);
        attribution.setText("© OpenStreetMap contributors");
        attribution.setTextColor(Color.rgb(51, 65, 85));
        attribution.setTextSize(9);
        attribution.setPadding(dp(5), dp(3), dp(5), dp(3));
        attribution.setBackgroundColor(0xCCFFFFFF);
        FrameLayout.LayoutParams attributionParams = new FrameLayout.LayoutParams(
            LayoutParams.WRAP_CONTENT,
            LayoutParams.WRAP_CONTENT,
            Gravity.BOTTOM | Gravity.END
        );
        attributionParams.setMargins(0, 0, dp(6), dp(5));
        addView(attribution, attributionParams);
        setMessage(currentMessage);
    }

    void setOnRecenter(Runnable action) {
        recenterButton.setOnClickListener(view -> action.run());
    }

    void setMapData(
        List<GeoPoint> waypoints,
        List<String> waypointTitles,
        List<GeoPoint> routeGeometry,
        GeoPoint position,
        boolean livePosition,
        boolean fitRoute
    ) {
        map.getOverlays().remove(routeLine);
        routeLine = null;
        for (Marker marker : markers) map.getOverlays().remove(marker);
        markers.clear();

        if (routeGeometry != null && routeGeometry.size() > 1) {
            routeLine = new Polyline(map);
            routeLine.setPoints(routeGeometry);
            routeLine.setColor(Color.rgb(29, 78, 216));
            routeLine.setWidth(dp(5));
            map.getOverlays().add(routeLine);
        }

        if (waypoints != null) {
            for (int i = 0; i < waypoints.size(); i++) {
                GeoPoint point = waypoints.get(i);
                boolean origin = i == 0;
                boolean destination = i == waypoints.size() - 1;
                String title = origin
                    ? "Titik muat utama"
                    : destination
                        ? "Tujuan utama"
                        : "Titik perjalanan " + (i + 1);
                if (waypointTitles != null && i < waypointTitles.size()
                    && !waypointTitles.get(i).isEmpty()) {
                    title = waypointTitles.get(i);
                }
                Marker marker = marker(point, String.valueOf(i + 1), title,
                    origin ? Color.rgb(37, 99, 235)
                        : destination ? Color.rgb(15, 42, 74) : Color.rgb(245, 158, 11));
                map.getOverlays().add(marker);
                markers.add(marker);
            }
        }

        if (position != null) {
            Marker driver = marker(position, "T", livePosition ? "Posisi GPS aktif Driver" : "Posisi GPS terakhir Driver",
                livePosition ? Color.rgb(16, 185, 129) : Color.rgb(100, 116, 139));
            map.getOverlays().add(driver);
            markers.add(driver);
        }

        List<GeoPoint> bounds = routeGeometry != null && routeGeometry.size() > 1
            ? routeGeometry
            : waypoints;
        if (position != null && (bounds == null || bounds.isEmpty())) {
            bounds = new ArrayList<>();
            bounds.add(position);
        }
        if (bounds != null && !bounds.isEmpty() && (fitRoute || !hasInitialCenter)) {
            final List<GeoPoint> visiblePoints = new ArrayList<>(bounds);
            if (position != null) visiblePoints.add(position);
            post(() -> {
                if (visiblePoints.size() == 1) {
                    map.getController().setCenter(visiblePoints.get(0));
                    map.getController().setZoom(13.0);
                } else {
                    map.zoomToBoundingBox(org.osmdroid.util.BoundingBox.fromGeoPoints(visiblePoints), true, dp(32));
                }
                hasInitialCenter = true;
            });
        }
        map.invalidate();
    }

    void setMessage(String message) {
        currentMessage = message == null || message.trim().isEmpty()
            ? "Rute siap"
            : message;
        status.setText(currentMessage);
    }

    void recenter(GeoPoint position) {
        if (position != null) {
            map.getController().animateTo(position);
            map.getController().setZoom(13.0);
        }
    }

    void onResume() {
        map.onResume();
    }

    void onPause() {
        map.onPause();
    }

    private Marker marker(GeoPoint point, String label, String title, int color) {
        Marker marker = new Marker(map);
        marker.setPosition(point);
        marker.setTitle(title);
        marker.setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_CENTER);
        marker.setIcon(new TextMarkerDrawable(color, label, dp(28)));
        marker.setSnippet(label);
        return marker;
    }

    private GradientDrawable roundDrawable(int color, int radius) {
        GradientDrawable drawable = new GradientDrawable();
        drawable.setColor(color);
        drawable.setCornerRadius(dp(radius));
        return drawable;
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }

    private static final class TextMarkerDrawable extends Drawable {
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final int fillColor;
        private final String label;
        private final int size;

        TextMarkerDrawable(int fillColor, String label, int size) {
            this.fillColor = fillColor;
            this.label = label;
            this.size = size;
        }

        @Override
        public void draw(Canvas canvas) {
            Rect bounds = getBounds();
            float centerX = bounds.exactCenterX();
            float centerY = bounds.exactCenterY();
            paint.setStyle(Paint.Style.FILL);
            paint.setColor(Color.WHITE);
            canvas.drawCircle(centerX, centerY, size / 2f, paint);
            paint.setColor(fillColor);
            canvas.drawCircle(centerX, centerY, size / 2f - 2, paint);
            paint.setColor(Color.WHITE);
            paint.setTextAlign(Paint.Align.CENTER);
            paint.setTextSize(size * 0.42f);
            paint.setFakeBoldText(true);
            canvas.drawText(label, centerX, centerY - (paint.ascent() + paint.descent()) / 2f, paint);
        }

        @Override
        public void setAlpha(int alpha) {
            paint.setAlpha(alpha);
        }

        @Override
        public void setColorFilter(android.graphics.ColorFilter colorFilter) {
            paint.setColorFilter(colorFilter);
        }

        @Override
        public int getOpacity() {
            return PixelFormat.TRANSLUCENT;
        }

        @Override
        public int getIntrinsicWidth() {
            return size;
        }

        @Override
        public int getIntrinsicHeight() {
            return size;
        }
    }
}
