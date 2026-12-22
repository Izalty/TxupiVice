package com.txupivice.ui;

import android.content.Context;
import android.util.TypedValue;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.txupivice.R;

/** Pequeñas utilidades para crear vistas desde código. */
public final class Ui {
    private Ui() {
    }

    public static int dp(Context c, float v) {
        return Math.round(TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, v, c.getResources().getDisplayMetrics()));
    }

    /** Texto con estilo LCD. */
    public static TextView text(Context c, String s, float sp, boolean bold) {
        TextView t = new TextView(c, null, 0, bold ? R.style.Lcd_Bold : R.style.Lcd);
        t.setText(s);
        t.setTextSize(TypedValue.COMPLEX_UNIT_SP, sp);
        return t;
    }

    public static TextView small(Context c, String s) {
        TextView t = new TextView(c, null, 0, R.style.Lcd_Small);
        t.setText(s);
        return t;
    }

    /** Botón con estilo LCD. */
    public static Button button(Context c, String s, boolean filled, View.OnClickListener l) {
        Button b = new Button(c, null, 0, filled ? R.style.LcdButton_Filled : R.style.LcdButton);
        b.setText(s);
        b.setOnClickListener(l);
        return b;
    }

    public static void setEnabled(View v, boolean enabled) {
        v.setEnabled(enabled);
        v.setAlpha(enabled ? 1f : 0.35f);
    }

    public static LinearLayout.LayoutParams weight(float w) {
        return new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, w);
    }

    public static LinearLayout.LayoutParams matchWidth() {
        return new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
    }

    public static LinearLayout row(Context c) {
        LinearLayout r = new LinearLayout(c);
        r.setOrientation(LinearLayout.HORIZONTAL);
        return r;
    }

    public static View space(Context c, int dpHeight) {
        View v = new View(c);
        v.setLayoutParams(new LinearLayout.LayoutParams(1, dp(c, dpHeight)));
        return v;
    }

    /** "♥♥♡♡" */
    public static String hearts(int value, int max) {
        value = Math.max(0, Math.min(max, value));
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < value; i++) sb.append('♥');
        for (int i = value; i < max; i++) sb.append('♡');
        return sb.toString();
    }

    public static String repeat(String s, int n) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < n; i++) sb.append(s);
        return sb.toString();
    }

    public static String formatMinutes(long min) {
        long d = min / 1440;
        long h = (min % 1440) / 60;
        long m = min % 60;
        StringBuilder sb = new StringBuilder();
        if (d > 0) sb.append(d).append("d ");
        if (d > 0 || h > 0) sb.append(h).append("h ");
        sb.append(m).append("m");
        return sb.toString();
    }
}
