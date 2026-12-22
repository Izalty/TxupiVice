package com.txupivice.pages;

import android.widget.Button;
import android.widget.TextView;

import com.txupivice.MainActivity;
import com.txupivice.R;
import com.txupivice.data.Pet;
import com.txupivice.data.StatType;
import com.txupivice.ui.TxupiView;
import com.txupivice.ui.Ui;

public class TrainSelectPage extends LcdPage {
    private final TxupiView sprite;
    private final TextView energy;
    private final Button[] buttons = new Button[4];

    public TrainSelectPage(MainActivity act) {
        super(act, R.layout.page_train_select);
        sprite = find(R.id.sprite);
        energy = find(R.id.energy);
        int[] ids = {R.id.btnFuerza, R.id.btnDefensa, R.id.btnVelocidad, R.id.btnMente};
        for (StatType t : StatType.values()) {
            Button b = find(ids[t.ordinal()]);
            b.setOnClickListener(v -> act.showPage(new TrainingPage(act, t)));
            buttons[t.ordinal()] = b;
        }
    }

    @Override
    public void refresh() {
        Pet p = game.pet();
        if (p == null) return;
        sprite.setForm(game.form());
        energy.setText("Energía: " + Ui.repeat("⚡", p.energy) + "  (cada entreno gasta 1)");
        for (StatType t : StatType.values()) {
            buttons[t.ordinal()].setText(t.emoji + " " + t.label + "\n" + p.stats.get(t));
        }
    }
}
