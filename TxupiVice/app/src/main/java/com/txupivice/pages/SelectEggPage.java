package com.txupivice.pages;

import android.view.Gravity;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.txupivice.MainActivity;
import com.txupivice.R;
import com.txupivice.data.LineDef;
import com.txupivice.ui.TxupiView;
import com.txupivice.ui.Ui;

/** Elegir huevo: uno por cada amigo (línea de la Txupidex). */
public class SelectEggPage extends LcdPage {

    public SelectEggPage(MainActivity act) {
        super(act, R.layout.page_list);
        ((TextView) find(R.id.pageTitle)).setText("ELIGE UN HUEVO");
        LinearLayout content = find(R.id.content);
        for (LineDef line : game.dex.lines) {
            LinearLayout card = Ui.row(act);
            card.setGravity(Gravity.CENTER_VERTICAL);
            card.setBackgroundResource(R.drawable.card);
            int pad = Ui.dp(act, 8);
            card.setPadding(pad, pad, pad, pad);
            card.setClickable(true);
            card.setOnClickListener(v -> {
                game.chooseEgg(line);
                act.goHome();
            });

            TxupiView egg = new TxupiView(act);
            egg.setForm(game.dex.form(line.eggFormId));
            int s = Ui.dp(act, 76);
            card.addView(egg, new LinearLayout.LayoutParams(s, s));

            LinearLayout texts = new LinearLayout(act);
            texts.setOrientation(LinearLayout.VERTICAL);
            texts.setPadding(Ui.dp(act, 8), 0, 0, 0);
            texts.addView(Ui.text(act, line.name, 16, true));
            texts.addView(Ui.small(act, "Txupi de " + line.friend));
            texts.addView(Ui.text(act, line.description, 12, false));
            card.addView(texts, Ui.weight(1));

            LinearLayout.LayoutParams lp = Ui.matchWidth();
            lp.bottomMargin = Ui.dp(act, 10);
            content.addView(card, lp);
        }
    }

    @Override
    public void refresh() {
    }

    @Override
    public boolean onBack() {
        if (game.pet() == null) return false;
        act.goHome();
        return true;
    }

    @Override
    public void buildControls(LinearLayout controls) {
        if (game.pet() != null) {
            super.buildControls(controls);
            return;
        }
        TextView t = Ui.text(act, "Elige el huevo del Txupi que quieres criar", 13, false);
        t.setTextColor(0xFFFFFFFF);
        t.setGravity(Gravity.CENTER);
        int pad = Ui.dp(act, 18);
        t.setPadding(0, pad, 0, pad);
        controls.addView(t, Ui.matchWidth());
    }
}
