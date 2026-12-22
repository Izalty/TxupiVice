package com.txupivice.pages;

import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.LinearLayout;

import com.txupivice.Game;
import com.txupivice.MainActivity;
import com.txupivice.ui.ShellButton;
import com.txupivice.ui.Ui;

/** Una "página" que se muestra en la pantalla LCD, con sus botones en la carcasa. */
public abstract class LcdPage {
    protected final MainActivity act;
    protected final Game game;
    protected final View view;

    protected LcdPage(MainActivity act, int layoutRes) {
        this.act = act;
        this.game = act.game();
        this.view = LayoutInflater.from(act).inflate(layoutRes, act.lcd(), false);
    }

    public View view() {
        return view;
    }

    /** Se llama al mostrarla y después cada segundo. */
    public abstract void refresh();

    /** Botón atrás. Devuelve false para salir de la app. */
    public boolean onBack() {
        act.goHome();
        return true;
    }

    /** Botones de la carcasa. Por defecto, solo "Volver". */
    public void buildControls(LinearLayout controls) {
        LinearLayout row = Ui.row(act);
        row.setGravity(Gravity.CENTER);
        row.addView(new ShellButton(act, "◀", "Volver", v -> onBack()));
        controls.addView(row, Ui.matchWidth());
    }

    public void onLeave() {
    }

    @SuppressWarnings("unchecked")
    protected <T extends View> T find(int id) {
        return (T) view.findViewById(id);
    }
}
