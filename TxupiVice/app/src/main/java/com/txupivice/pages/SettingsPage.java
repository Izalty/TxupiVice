package com.txupivice.pages;

import android.app.AlertDialog;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.txupivice.MainActivity;
import com.txupivice.R;
import com.txupivice.ui.Ui;

public class SettingsPage extends LcdPage {
    private static final int[] SPEEDS = {1, 10, 60, 600};
    private final Button[] speedButtons = new Button[SPEEDS.length];
    private final LinearLayout speedRow;

    public SettingsPage(MainActivity act) {
        super(act, R.layout.page_list);
        ((TextView) find(R.id.pageTitle)).setText("AJUSTES");
        LinearLayout content = find(R.id.content);

        content.addView(Ui.text(act, "Tu nombre de domador", 13, true));
        EditText name = new EditText(act);
        name.setSingleLine(true);
        name.setText(game.state().playerName);
        name.setTextColor(0xFF26331C);
        name.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int a, int b, int c) { }
            @Override public void onTextChanged(CharSequence s, int a, int b, int c) { }
            @Override public void afterTextChanged(Editable s) { game.setPlayerName(s.toString()); }
        });
        content.addView(name, Ui.matchWidth());

        content.addView(Ui.space(act, 12));
        content.addView(Ui.text(act, "Velocidad del tiempo", 13, true));
        content.addView(Ui.small(act, "x1 = tiempo real (como un digivice de verdad). Las demás sirven para probar."));
        speedRow = Ui.row(act);
        speedRow.setPadding(0, Ui.dp(act, 6), 0, 0);
        content.addView(speedRow, Ui.matchWidth());
        buildSpeedButtons();

        content.addView(Ui.space(act, 16));
        content.addView(Ui.text(act, "Generación actual: " + game.state().generation, 13, false));
        content.addView(Ui.space(act, 6));
        Button retire = Ui.button(act, "🥚 Retirar Txupi y elegir nuevo huevo", false, v -> confirmRetire());
        Ui.setEnabled(retire, game.pet() != null);
        content.addView(retire, Ui.matchWidth());

        content.addView(Ui.space(act, 16));
        content.addView(Ui.text(act, "🏛️ SALÓN DE LA FAMA", 13, true));
        if (game.state().hallOfFame.isEmpty()) content.addView(Ui.small(act, "Aún vacío."));
        for (String h : game.state().hallOfFame) content.addView(Ui.text(act, "• " + h, 12, false));

        content.addView(Ui.space(act, 16));
        content.addView(Ui.text(act, "📷 Sprites de tus amigos", 13, true));
        content.addView(Ui.small(act, "Pon los renders 3D (PNG con fondo transparente) en app/src/main/assets/txupis/ con el id de cada forma, p. ej. txupiko_novato.png, y edita assets/txupis.json para cambiar nombres, amigos y evoluciones."));
    }

    private void buildSpeedButtons() {
        speedRow.removeAllViews();
        for (int i = 0; i < SPEEDS.length; i++) {
            int x = SPEEDS[i];
            Button b = Ui.button(act, "x" + x, game.state().timeScale == x, v -> {
                game.setTimeScale(x);
                buildSpeedButtons();
            });
            LinearLayout.LayoutParams lp = Ui.weight(1);
            lp.setMargins(Ui.dp(act, 3), 0, Ui.dp(act, 3), 0);
            speedRow.addView(b, lp);
            speedButtons[i] = b;
        }
    }

    private void confirmRetire() {
        new AlertDialog.Builder(act)
                .setTitle("¿Retirar a " + game.form().name + "?")
                .setMessage("Pasará al Salón de la Fama y empezarás con un huevo nuevo. La Txupidex se conserva.")
                .setPositiveButton("Retirar", (d, w) -> {
                    game.retire();
                    act.goHome();
                })
                .setNegativeButton("Cancelar", null)
                .show();
    }

    @Override
    public void refresh() {
    }
}
