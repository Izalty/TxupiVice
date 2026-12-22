package com.txupivice.pages;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.txupivice.MainActivity;
import com.txupivice.R;
import com.txupivice.ui.Ui;

/**
 * Combates con amigos sin servidor: compartes tu código por WhatsApp/Telegram
 * y pegas el suyo para luchar contra su Txupi.
 */
public class FriendsPage extends LcdPage {
    private final EditText input;
    private final TextView error;

    public FriendsPage(MainActivity act) {
        super(act, R.layout.page_list);
        ((TextView) find(R.id.pageTitle)).setText("COMBATE CON AMIGOS");
        LinearLayout content = find(R.id.content);
        ClipboardManager clipboard = (ClipboardManager) act.getSystemService(Context.CLIPBOARD_SERVICE);

        content.addView(Ui.text(act, "1. Comparte tu código por WhatsApp/Telegram.\n2. Tu amigo lo pega en su TxupiVice y lucha contra tu Txupi.\n3. Pega aquí el suyo para luchar tú contra el de él.", 12, false));
        content.addView(Ui.space(act, 12));
        content.addView(Ui.text(act, "TU CÓDIGO", 13, true));

        String code = game.myFriendCode();
        if (code == null) {
            content.addView(Ui.small(act, "Tu Txupi tiene que salir del huevo primero."));
        } else {
            TextView codeView = Ui.text(act, code, 10, false);
            codeView.setTextIsSelectable(true);
            content.addView(codeView);
            content.addView(Ui.space(act, 6));
            LinearLayout row = Ui.row(act);
            Button share = Ui.button(act, "📤 Compartir", false, v -> {
                String msg = "¡Te reto con mi Txupi " + game.form().name + "! Abre TxupiVice → Amigos y pega este código:\n" + code;
                Intent send = new Intent(Intent.ACTION_SEND);
                send.setType("text/plain");
                send.putExtra(Intent.EXTRA_TEXT, msg);
                act.startActivity(Intent.createChooser(send, "Compartir código"));
            });
            Button copy = Ui.button(act, "📋 Copiar", false, null);
            copy.setOnClickListener(v -> {
                clipboard.setPrimaryClip(ClipData.newPlainText("TxupiVice", code));
                copy.setText("✅ Copiado");
            });
            LinearLayout.LayoutParams lp = Ui.weight(1);
            lp.rightMargin = Ui.dp(act, 4);
            row.addView(share, lp);
            LinearLayout.LayoutParams lp2 = Ui.weight(1);
            lp2.leftMargin = Ui.dp(act, 4);
            row.addView(copy, lp2);
            content.addView(row, Ui.matchWidth());
        }

        content.addView(Ui.space(act, 16));
        content.addView(Ui.text(act, "CÓDIGO DE TU AMIGO", 13, true));
        input = new EditText(act);
        input.setHint("TXP1-...");
        input.setTextColor(0xFF26331C);
        input.setHintTextColor(0xFF66765A);
        input.setTextSize(12);
        input.setMaxLines(4);
        content.addView(input, Ui.matchWidth());

        LinearLayout row2 = Ui.row(act);
        Button paste = Ui.button(act, "📥 Pegar", false, v -> {
            ClipData clip = clipboard.getPrimaryClip();
            if (clip != null && clip.getItemCount() > 0) {
                CharSequence t = clip.getItemAt(0).coerceToText(act);
                if (t != null) input.setText(t);
            }
        });
        Button fight = Ui.button(act, "⚔️ ¡Combatir!", true, v -> startFight());
        LinearLayout.LayoutParams lp = Ui.weight(1);
        lp.rightMargin = Ui.dp(act, 4);
        row2.addView(paste, lp);
        LinearLayout.LayoutParams lp2 = Ui.weight(1);
        lp2.leftMargin = Ui.dp(act, 4);
        row2.addView(fight, lp2);
        content.addView(row2, Ui.matchWidth());

        error = Ui.text(act, "", 12, false);
        error.setTextColor(0xFFC62828);
        content.addView(error);

        input.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int a, int b, int c) { }
            @Override public void onTextChanged(CharSequence s, int a, int b, int c) { error.setText(""); }
            @Override public void afterTextChanged(Editable s) { }
        });
    }

    private void startFight() {
        String text = input.getText().toString();
        if (text.trim().isEmpty()) {
            error.setText("Pega primero el código de tu amigo.");
            return;
        }
        String err = game.startFriendBattle(text);
        if (err != null) error.setText(err);
        else act.showPage(new BattlePage(act));
    }

    @Override
    public void refresh() {
    }
}
