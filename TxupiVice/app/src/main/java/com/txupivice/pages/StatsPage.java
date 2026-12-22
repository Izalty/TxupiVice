package com.txupivice.pages;

import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;

import com.txupivice.MainActivity;
import com.txupivice.R;
import com.txupivice.data.FormDef;
import com.txupivice.data.LineDef;
import com.txupivice.data.Pet;
import com.txupivice.data.StatType;
import com.txupivice.game.GameEngine;
import com.txupivice.ui.TxupiView;
import com.txupivice.ui.Ui;

/** Ficha completa del Txupi. */
public class StatsPage extends LcdPage {
    private final TxupiView sprite;
    private final TextView header, care, record, evolution;
    private final View[] statRows = new View[4];

    public StatsPage(MainActivity act) {
        super(act, R.layout.page_list);
        ((TextView) find(R.id.pageTitle)).setText("ESTADO");
        LinearLayout content = find(R.id.content);

        LinearLayout top = Ui.row(act);
        top.setGravity(Gravity.CENTER_VERTICAL);
        sprite = new TxupiView(act);
        int s = Ui.dp(act, 84);
        top.addView(sprite, new LinearLayout.LayoutParams(s, s));
        header = Ui.text(act, "", 13, false);
        header.setPadding(Ui.dp(act, 8), 0, 0, 0);
        top.addView(header, Ui.weight(1));
        content.addView(top);

        care = Ui.text(act, "", 14, false);
        care.setPadding(0, Ui.dp(act, 8), 0, Ui.dp(act, 8));
        content.addView(care);

        LayoutInflater inf = LayoutInflater.from(act);
        for (StatType t : StatType.values()) {
            View row = inf.inflate(R.layout.stat_row, content, false);
            ((TextView) row.findViewById(R.id.label)).setText(t.emoji + " " + t.label);
            statRows[t.ordinal()] = row;
            content.addView(row);
        }
        record = Ui.text(act, "", 14, false);
        record.setPadding(0, Ui.dp(act, 8), 0, Ui.dp(act, 8));
        content.addView(record);
        evolution = Ui.text(act, "", 14, true);
        content.addView(evolution);
        content.addView(Ui.small(act, "Lo que entrenes, cómo lo cuides y los combates que ganes deciden en qué evoluciona. Mira las pistas en la Txupidex."));
    }

    @Override
    public void refresh() {
        Pet p = game.pet();
        if (p == null) return;
        FormDef form = game.form();
        LineDef line = game.line();
        sprite.setForm(form);
        header.setText(form.name + "\n" + form.stageName() + " · " + line.name + "\nTxupi de " + line.friend + "\nAtaque: " + form.attack);
        care.setText("🍙 Hambre   " + Ui.hearts(p.hunger, 4)
                + "\n😊 Ánimo    " + Ui.hearts(p.happy, 4)
                + "\n⚡ Energía  " + p.energy + "/" + GameEngine.maxEnergy(form.stage)
                + "\n⚖️ Peso     " + p.weight + " g"
                + "\n🎂 Edad     " + Ui.formatMinutes(p.ageMin)
                + (p.sick ? "\n🤒 ¡Está enfermo!" : ""));
        int max = 100;
        for (StatType t : StatType.values()) max = Math.max(max, p.stats.get(t));
        for (StatType t : StatType.values()) {
            View row = statRows[t.ordinal()];
            ProgressBar bar = row.findViewById(R.id.bar);
            bar.setMax(max);
            bar.setProgress(p.stats.get(t));
            ((TextView) row.findViewById(R.id.value)).setText(String.valueOf(p.stats.get(t)));
        }
        StatType dom = p.stats.dominant();
        record.setText("Stat principal: " + dom.label + " " + dom.emoji
                + "\n🏆 Victorias  " + p.wins + " / " + p.battles + " combates"
                + "\n🏋️ Entrenos   " + p.trainings
                + "\n⚠️ Errores de cuidado  " + p.careMistakes);
        long left = GameEngine.minutesToEvolve(p, game.dex);
        if (left < 0) {
            evolution.setText("✨ Forma definitiva alcanzada");
        } else {
            int scale = game.state().timeScale;
            evolution.setText("✨ Próxima evolución en ~" + Ui.formatMinutes((left + scale - 1) / scale));
        }
    }
}
