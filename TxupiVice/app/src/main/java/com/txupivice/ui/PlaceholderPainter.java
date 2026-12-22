package com.txupivice.ui;

import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RadialGradient;
import android.graphics.RectF;
import android.graphics.Shader;

import com.txupivice.data.FormDef;

/**
 * Txupi provisional dibujado por código, para cuando todavía no hay sprite 3D.
 * Cambia de tamaño con la etapa y de accesorios con la variante.
 */
public final class PlaceholderPainter {
    private PlaceholderPainter() {
    }

    private static final int INK = 0xFF26331C;
    private static final int SIL = 0xD926331C;
    private static final int GOLD = 0xFFFFC107;

    private static final Paint FILL = new Paint(Paint.ANTI_ALIAS_FLAG);
    private static final Paint STROKE = new Paint(Paint.ANTI_ALIAS_FLAG);
    private static final RectF R = new RectF();

    static {
        FILL.setStyle(Paint.Style.FILL);
        STROKE.setStyle(Paint.Style.STROKE);
        STROKE.setStrokeCap(Paint.Cap.ROUND);
        STROKE.setStrokeJoin(Paint.Join.ROUND);
    }

    public static int lerp(int a, int b, float t) {
        int ar = Color.alpha(a), rr = Color.red(a), gr = Color.green(a), br = Color.blue(a);
        return Color.argb(
                Math.round(ar + (Color.alpha(b) - ar) * t),
                Math.round(rr + (Color.red(b) - rr) * t),
                Math.round(gr + (Color.green(b) - gr) * t),
                Math.round(br + (Color.blue(b) - br) * t));
    }

    public static int darken(int c, float t) {
        return lerp(c, Color.BLACK, t);
    }

    public static int lighten(int c, float t) {
        return lerp(c, Color.WHITE, t);
    }

    private static void oval(Canvas c, float l, float t, float w, float h, int color) {
        FILL.setShader(null);
        FILL.setColor(color);
        R.set(l, t, l + w, t + h);
        c.drawOval(R, FILL);
    }

    private static void ovalStroke(Canvas c, float l, float t, float w, float h, int color, float sw) {
        STROKE.setColor(color);
        STROKE.setStrokeWidth(sw);
        R.set(l, t, l + w, t + h);
        c.drawOval(R, STROKE);
    }

    private static void path(Canvas c, Path p, int fill, int stroke, float sw) {
        FILL.setShader(null);
        FILL.setColor(fill);
        c.drawPath(p, FILL);
        STROKE.setColor(stroke);
        STROKE.setStrokeWidth(sw);
        c.drawPath(p, STROKE);
    }

    private static void line(Canvas c, float x0, float y0, float x1, float y1, int color, float sw) {
        STROKE.setColor(color);
        STROKE.setStrokeWidth(sw);
        c.drawLine(x0, y0, x1, y1, STROKE);
    }

    public static void draw(Canvas c, FormDef form, float w, float h, boolean asleep, boolean silhouette) {
        float cx = w / 2f;
        int base = form.color;
        String v = form.variant;
        float stroke = w * 0.014f;

        if (form.stage == 0) { // huevo
            float l = w * 0.27f, t = h * 0.18f, ew = w * 0.46f, eh = h * 0.68f;
            oval(c, l, t, ew, eh, silhouette ? SIL : 0xFFFFF8E1);
            if (!silhouette) {
                FILL.setColor(base);
                c.drawCircle(w * 0.42f, h * 0.38f, w * 0.07f, FILL);
                c.drawCircle(w * 0.58f, h * 0.55f, w * 0.05f, FILL);
                c.drawCircle(w * 0.44f, h * 0.70f, w * 0.06f, FILL);
                oval(c, w * 0.34f, h * 0.25f, w * 0.08f, h * 0.12f, 0x99FFFFFF);
            }
            ovalStroke(c, l, t, ew, eh, silhouette ? SIL : darken(base, 0.55f), stroke);
            return;
        }

        float scale = form.stage == 1 ? 0.42f : form.stage == 2 ? 0.56f : form.stage == 3 ? 0.7f : 0.8f;
        float bw = w * scale;
        float bh = h * scale * 0.86f;
        float top = h * 0.9f - bh;
        float left = cx - bw / 2f;
        boolean dark = v.equals("dark") || v.equals("chaos");
        int bodyCol = dark ? lerp(base, Color.BLACK, 0.45f) : v.equals("lazy") ? lerp(base, Color.GRAY, 0.55f) : base;
        int outline = silhouette ? SIL : darken(base, 0.6f);
        int body = silhouette ? SIL : bodyCol;
        int accent = silhouette ? SIL : darken(bodyCol, 0.25f);

        // aura de los definitivos
        if (form.stage >= 4 && !silhouette && !v.equals("lazy")) {
            float r = bw * 0.85f;
            int auraCol = dark ? 0x807B1FA2 : 0x80FFC107;
            FILL.setShader(new RadialGradient(cx, top + bh / 2f, r, auraCol, Color.TRANSPARENT, Shader.TileMode.CLAMP));
            c.drawCircle(cx, top + bh / 2f, r, FILL);
            FILL.setShader(null);
        }

        // accesorios por detrás del cuerpo
        switch (v) {
            case "power":
            case "titan": // cuernos
                for (int s = -1; s <= 1; s += 2) {
                    Path p = new Path();
                    p.moveTo(cx + s * bw * 0.18f, top + bh * 0.12f);
                    p.lineTo(cx + s * bw * 0.36f, top - bh * 0.28f);
                    p.lineTo(cx + s * bw * 0.38f, top + bh * 0.2f);
                    p.close();
                    path(c, p, silhouette ? SIL : 0xFFFFF3E0, outline, stroke);
                }
                break;
            case "speed":
            case "bolt": // alas
                for (int s = -1; s <= 1; s += 2) {
                    Path p = new Path();
                    p.moveTo(cx + s * bw * 0.4f, top + bh * 0.35f);
                    p.lineTo(cx + s * bw * 0.85f, top + bh * 0.05f);
                    p.lineTo(cx + s * bw * 0.7f, top + bh * 0.35f);
                    p.lineTo(cx + s * bw * 0.9f, top + bh * 0.45f);
                    p.lineTo(cx + s * bw * 0.42f, top + bh * 0.6f);
                    p.close();
                    path(c, p, silhouette ? SIL : lighten(bodyCol, 0.35f), outline, stroke);
                }
                break;
            case "mind":
            case "genius": // antena
                line(c, cx, top + bh * 0.05f, cx + bw * 0.1f, top - bh * 0.3f, outline, stroke * 1.5f);
                FILL.setColor(silhouette ? SIL : GOLD);
                c.drawCircle(cx + bw * 0.1f, top - bh * 0.34f, bw * 0.08f, FILL);
                break;
            case "dark":
            case "chaos": { // pinchos
                Path p = new Path();
                float x0 = cx - bw * 0.36f;
                p.moveTo(x0, top + bh * 0.2f);
                int n = 5;
                for (int i = 0; i < n; i++) {
                    p.lineTo(x0 + bw * 0.72f * (i + 0.5f) / n, top - bh * 0.22f);
                    p.lineTo(x0 + bw * 0.72f * (i + 1f) / n, top + bh * 0.2f);
                }
                p.close();
                path(c, p, accent, outline, stroke);
                break;
            }
            default:
                break;
        }

        // pies
        for (int s = -1; s <= 1; s += 2) {
            float fw = bw * 0.26f;
            oval(c, cx + s * bw * 0.22f - fw / 2f, top + bh * 0.88f, fw, bh * 0.16f, accent);
        }
        // cuerpo
        oval(c, left, top, bw, bh, body);
        if (!silhouette) {
            oval(c, left + bw * 0.22f, top + bh * 0.48f, bw * 0.56f, bh * 0.42f, 0x38FFFFFF);
            oval(c, left + bw * 0.16f, top + bh * 0.10f, bw * 0.18f, bh * 0.12f, 0x73FFFFFF);
        }
        ovalStroke(c, left, top, bw, bh, outline, stroke);
        if (silhouette) return;

        // ojos
        float eyeY = top + bh * 0.4f;
        float eyeDx = bw * 0.17f;
        float eyeR = bw * 0.085f;
        boolean sleepy = asleep || v.equals("lazy");
        for (int s = -1; s <= 1; s += 2) {
            float ex = cx + s * eyeDx;
            if (sleepy) {
                line(c, ex - eyeR, eyeY, ex + eyeR, eyeY, INK, stroke * 1.6f);
            } else {
                FILL.setColor(Color.WHITE);
                c.drawCircle(ex, eyeY, eyeR, FILL);
                FILL.setColor(INK);
                c.drawCircle(ex + eyeR * 0.15f, eyeY + eyeR * 0.1f, eyeR * 0.55f, FILL);
                FILL.setColor(Color.WHITE);
                c.drawCircle(ex + eyeR * 0.3f, eyeY - eyeR * 0.2f, eyeR * 0.18f, FILL);
                if (dark) { // cejas de enfado
                    line(c, ex - s * eyeR * 1.2f, eyeY - eyeR * 1.5f, ex + s * eyeR * 0.9f, eyeY - eyeR * 0.9f, INK, stroke * 1.6f);
                }
            }
        }
        if (v.equals("genius")) { // gafas
            STROKE.setColor(INK);
            STROKE.setStrokeWidth(stroke);
            for (int s = -1; s <= 1; s += 2) c.drawCircle(cx + s * eyeDx, eyeY, eyeR * 1.35f, STROKE);
            line(c, cx - eyeDx + eyeR * 1.35f, eyeY, cx + eyeDx - eyeR * 1.35f, eyeY, INK, stroke);
        }
        // mofletes
        if (form.stage <= 2) {
            for (int s = -1; s <= 1; s += 2) {
                oval(c, cx + s * bw * 0.3f - bw * 0.06f, eyeY + bh * 0.1f, bw * 0.12f, bh * 0.06f, 0x55FF4081);
            }
        }
        // boca
        float mw = bw * 0.2f;
        float my = eyeY + bh * 0.13f;
        STROKE.setColor(INK);
        STROKE.setStrokeWidth(stroke * 1.4f);
        if (dark) {
            R.set(cx - mw / 2f, my + bh * 0.04f, cx + mw / 2f, my + bh * 0.14f);
            c.drawArc(R, 200f, 140f, false, STROKE);
        } else if (asleep) {
            FILL.setColor(INK);
            c.drawCircle(cx, my + bh * 0.04f, bw * 0.03f, FILL);
        } else {
            R.set(cx - mw / 2f, my - bh * 0.02f, cx + mw / 2f, my + bh * 0.08f);
            c.drawArc(R, 20f, 140f, false, STROKE);
        }
        // corona de los definitivos "buenos"
        if (v.equals("titan") || v.equals("bolt") || v.equals("genius")) {
            float cw = bw * 0.42f;
            float cy = top - bh * 0.02f;
            Path p = new Path();
            p.moveTo(cx - cw / 2f, cy);
            p.lineTo(cx - cw / 2f, cy - bh * 0.16f);
            p.lineTo(cx - cw / 4f, cy - bh * 0.07f);
            p.lineTo(cx, cy - bh * 0.2f);
            p.lineTo(cx + cw / 4f, cy - bh * 0.07f);
            p.lineTo(cx + cw / 2f, cy - bh * 0.16f);
            p.lineTo(cx + cw / 2f, cy);
            p.close();
            path(c, p, GOLD, outline, stroke);
        }
    }
}
