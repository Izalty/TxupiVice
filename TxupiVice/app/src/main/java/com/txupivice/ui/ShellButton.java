package com.txupivice.ui;

import android.content.Context;
import android.graphics.Color;
import android.graphics.Typeface;
import android.util.TypedValue;
import android.view.Gravity;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.txupivice.R;

/** Botón redondo "físico" de la carcasa del TxupiVice, con emoji y etiqueta. */
public class ShellButton extends LinearLayout {
    private final TextView circle;
    private boolean alert;

    public ShellButton(Context context, String emoji, String label, OnClickListener onClick) {
        super(context);
        setOrientation(VERTICAL);
        setGravity(Gravity.CENTER_HORIZONTAL);
        int pad = Ui.dp(context, 4);
        setPadding(0, pad, 0, pad);

        circle = new TextView(context);
        int size = Ui.dp(context, 46);
        LayoutParams lp = new LayoutParams(size, size);
        circle.setLayoutParams(lp);
        circle.setGravity(Gravity.CENTER);
        circle.setText(emoji);
        circle.setTextSize(TypedValue.COMPLEX_UNIT_SP, 21);
        circle.setBackgroundResource(R.drawable.shell_button);
        circle.setElevation(Ui.dp(context, 4));
        addView(circle);

        TextView text = new TextView(context);
        text.setText(label);
        text.setTextColor(Color.WHITE);
        text.setTextSize(TypedValue.COMPLEX_UNIT_SP, 10);
        text.setTypeface(Typeface.DEFAULT_BOLD);
        text.setMaxLines(1);
        text.setPadding(0, Ui.dp(context, 3), 0, 0);
        addView(text);

        setClickable(true);
        setFocusable(true);
        setOnClickListener(onClick);
        circle.setDuplicateParentStateEnabled(true);
    }

    public void setAlert(boolean a) {
        if (alert == a) return;
        alert = a;
        circle.setBackgroundResource(a ? R.drawable.shell_button_alert : R.drawable.shell_button);
    }

    public void setEmoji(String emoji) {
        circle.setText(emoji);
    }

    @Override
    public void setEnabled(boolean enabled) {
        super.setEnabled(enabled);
        setAlpha(enabled ? 1f : 0.4f);
    }
}
