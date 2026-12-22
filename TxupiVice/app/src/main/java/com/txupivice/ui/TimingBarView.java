package com.txupivice.ui;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.os.SystemClock;
import android.util.AttributeSet;
import android.view.View;

/** Barra del minijuego de entreno: un cursor va y viene y hay que pararlo en la zona verde. */
public class TimingBarView extends View {
    private float zoneStart = 0.4f;
    private float zoneWidth = 0.2f;
    private float speed = 1f;        // recorridos por segundo
    private float pos = 0f;          // 0..1
    private boolean running = false;
    private long startMs;

    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF r = new RectF();
    private final float dp;

    public TimingBarView(Context context) {
        this(context, null);
    }

    public TimingBarView(Context context, AttributeSet attrs) {
        super(context, attrs);
        dp = getResources().getDisplayMetrics().density;
    }

    public void setZone(float start, float width) {
        zoneStart = start;
        zoneWidth = width;
        invalidate();
    }

    public void start(float speed) {
        this.speed = speed;
        startMs = SystemClock.uptimeMillis();
        running = true;
        invalidate();
    }

    /** Para el cursor y devuelve si ha caído dentro de la zona. */
    public boolean stop() {
        running = false;
        invalidate();
        return pos >= zoneStart && pos <= zoneStart + zoneWidth;
    }

    @Override
    protected void onDraw(Canvas c) {
        super.onDraw(c);
        if (running) {
            float x = (SystemClock.uptimeMillis() - startMs) / 1000f * speed;
            float m = x % 2f;
            pos = m < 1f ? m : 2f - m;
        }
        float w = getWidth();
        float h = getHeight();
        float radius = 8 * dp;

        paint.setStyle(Paint.Style.FILL);
        paint.setColor(0x4066765A);
        r.set(0, 0, w, h);
        c.drawRoundRect(r, radius, radius, paint);

        paint.setColor(0xBF3E8E41);
        r.set(w * zoneStart, 0, w * (zoneStart + zoneWidth), h);
        c.drawRoundRect(r, radius, radius, paint);

        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(2 * dp);
        paint.setColor(0xFF26331C);
        r.set(dp, dp, w - dp, h - dp);
        c.drawRoundRect(r, radius, radius, paint);

        paint.setStrokeWidth(5 * dp);
        float x = w * pos;
        c.drawLine(x, 0, x, h, paint);

        if (running) postInvalidateOnAnimation();
    }
}
