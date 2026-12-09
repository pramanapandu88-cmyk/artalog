package com.artalog.driver;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.View;

import java.io.ByteArrayOutputStream;
import java.io.IOException;

final class SignaturePadView extends View {
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint hintPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path path = new Path();
    private Bitmap bitmap;
    private Canvas drawingCanvas;
    private boolean hasSignature;

    SignaturePadView(Context context) {
        super(context);
        initialize();
    }

    SignaturePadView(Context context, AttributeSet attrs) {
        super(context, attrs);
        initialize();
    }

    private void initialize() {
        setBackgroundColor(Color.WHITE);
        paint.setColor(Color.rgb(15, 23, 42));
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(4f);
        paint.setStrokeCap(Paint.Cap.ROUND);
        paint.setStrokeJoin(Paint.Join.ROUND);
        hintPaint.setColor(Color.rgb(148, 163, 184));
        hintPaint.setTextSize(15f);
        hintPaint.setTextAlign(Paint.Align.CENTER);
    }

    @Override
    protected void onSizeChanged(int width, int height, int oldWidth, int oldHeight) {
        super.onSizeChanged(width, height, oldWidth, oldHeight);
        if (width <= 0 || height <= 0 || bitmap != null) return;
        bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888);
        drawingCanvas = new Canvas(bitmap);
        drawingCanvas.drawColor(Color.WHITE);
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        if (bitmap != null) canvas.drawBitmap(bitmap, 0, 0, null);
        canvas.drawPath(path, paint);
        if (!hasSignature) {
            canvas.drawText(
                "Goreskan tanda tangan di area ini",
                getWidth() / 2f,
                getHeight() / 2f - (hintPaint.ascent() + hintPaint.descent()) / 2f,
                hintPaint
            );
        }
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        float x = event.getX();
        float y = event.getY();
        switch (event.getActionMasked()) {
            case MotionEvent.ACTION_DOWN:
                path.moveTo(x, y);
                invalidate();
                return true;
            case MotionEvent.ACTION_MOVE:
                path.lineTo(x, y);
                hasSignature = true;
                invalidate();
                return true;
            case MotionEvent.ACTION_UP:
                if (drawingCanvas != null) drawingCanvas.drawPath(path, paint);
                path.reset();
                performClick();
                invalidate();
                return true;
            default:
                return true;
        }
    }

    @Override
    public boolean performClick() {
        super.performClick();
        return true;
    }

    boolean hasSignature() {
        return hasSignature;
    }

    String getSignatureBase64() throws IOException {
        if (bitmap == null) throw new IOException("Area tanda tangan belum siap.");
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        if (!bitmap.compress(Bitmap.CompressFormat.PNG, 100, output)) {
            throw new IOException("Tanda tangan tidak dapat disimpan.");
        }
        return android.util.Base64.encodeToString(output.toByteArray(), android.util.Base64.NO_WRAP);
    }

    void clear() {
        path.reset();
        hasSignature = false;
        if (drawingCanvas != null) drawingCanvas.drawColor(Color.WHITE);
        invalidate();
    }
}
