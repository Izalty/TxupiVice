package com.txupivice.ui;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Camera;
import android.graphics.Canvas;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffColorFilter;
import android.graphics.RectF;
import android.os.SystemClock;
import android.util.AttributeSet;
import android.view.View;

import com.txupivice.data.FormDef;

/**
 * Dibuja un Txupi. Si está animado respira, bota y gira un poco sobre el eje Y
 * (con android.graphics.Camera), para que los renders 3D de tus amigos parezcan vivos.
 */
public class TxupiView extends View {
    private FormDef form;
    private Bitmap bitmap;
    private boolean asleep;
    private boolean silhouette;
    private boolean flip;
    private boolean animated = true;

    private final long start = SystemClock.uptimeMillis();
    private final Paint bmpPaint = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
    private final Paint shadowPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Camera camera = new Camera();
    private final Matrix matrix = new Matrix();
    private final RectF rect = new RectF();

    public TxupiView(Context context) {
        this(context, null);
    }

    public TxupiView(Context context, AttributeSet attrs) {
        super(context, attrs);
        shadowPaint.setColor(0x2E000000);
    }

    public void setForm(FormDef f) {
        if (f == form) return;
        form = f;
        bitmap = f == null ? null : SpriteCache.get(getContext(), f);
        invalidate();
    }

    public void setAsleep(boolean v) {
        if (asleep != v) { asleep = v; invalidate(); }
    }

    public void setSilhouette(boolean v) {
        if (silhouette != v) { silhouette = v; invalidate(); }
    }

    public void setFlip(boolean v) {
        if (flip != v) { flip = v; invalidate(); }
    }

    public void setAnimated(boolean v) {
        if (animated != v) { animated = v; invalidate(); }
    }

    /** Onda triangular 0..1..0 suavizada. */
    private static float wave(long t, float periodMs) {
        float x = (t / periodMs) % 2f;
        float tri = x < 1f ? x : 2f - x;
        return tri * tri * (3f - 2f * tri);
    }

    @Override
    protected void onDraw(Canvas c) {
        super.onDraw(c);
        if (form == null) return;
        float bounce = 0f;
        float sway = 0f;
        if (animated) {
            long t = SystemClock.uptimeMillis() - start;
            bounce = wave(t, asleep ? 1800f : 650f) * (asleep ? 0.3f : 1f);
            sway = asleep ? 0f : wave(t, 2600f) * 2f - 1f;
        }

        float w = getWidth();
        float h = getHeight();
        float side = Math.min(w, h);
        float left = (w - side) / 2f;
        float top = (h - side) / 2f;
        float cx = w / 2f;
        float bottom = top + side;

        // sombra en el suelo
        float sw = side * (0.5f - bounce * 0.08f);
        rect.set(cx - sw / 2f, top + side * 0.9f, cx + sw / 2f, top + side * 0.97f);
        c.drawOval(rect, shadowPaint);

        int save = c.save();
        c.translate(0, -bounce * side * 0.06f);
        // giro 3D sobre el eje vertical
        camera.save();
        camera.setLocation(0, 0, -Math.max(8f, side / 72f * 3f));
        camera.rotateY(sway * 16f);
        camera.getMatrix(matrix);
        camera.restore();
        matrix.preTranslate(-cx, -bottom);
        matrix.postTranslate(cx, bottom);
        c.concat(matrix);
        c.scale((flip ? -1f : 1f) * (1f - bounce * 0.02f), 1f + bounce * 0.03f, cx, bottom);

        if (bitmap != null) {
            float scale = Math.min(side / bitmap.getWidth(), side / bitmap.getHeight());
            float bw = bitmap.getWidth() * scale;
            float bh = bitmap.getHeight() * scale;
            rect.set(cx - bw / 2f, bottom - bh, cx + bw / 2f, bottom);
            bmpPaint.setColorFilter(silhouette ? new PorterDuffColorFilter(0xD926331C, PorterDuff.Mode.SRC_IN) : null);
            bmpPaint.setAlpha(asleep && !silhouette ? 204 : 255);
            c.drawBitmap(bitmap, null, rect, bmpPaint);
        } else {
            c.translate(left, top);
            PlaceholderPainter.draw(c, form, side, side, asleep, silhouette);
        }
        c.restoreToCount(save);

        if (animated && isShown()) postInvalidateOnAnimation();
    }
}
