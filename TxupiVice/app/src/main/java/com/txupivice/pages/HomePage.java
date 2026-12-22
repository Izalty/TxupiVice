package com.txupivice.pages;

import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.txupivice.MainActivity;
import com.txupivice.R;
import com.txupivice.data.FormDef;
import com.txupivice.data.LineDef;
import com.txupivice.data.Pet;
import com.txupivice.game.GameEngine;
import com.txupivice.ui.ShellButton;
import com.txupivice.ui.TxupiView;
import com.txupivice.ui.Ui;

/** Pantalla principal: tu Txupi, sus necesidades y los botones de acción. */
public class HomePage extends LcdPage {
    private final TxupiView sprite;
    private final TextView name, subtitle, status, hunger, happy, energy, poop, zzz, message;
    private final View night;
    private ShellButton btnFood, btnClean, btnLight, btnHeal;

    public HomePage(MainActivity act) {
        super(act, R.layout.page_home);
        sprite = find(R.id.sprite);
        name = find(R.id.name);
        subtitle = find(R.id.subtitle);
        status = find(R.id.status);
        hunger = find(R.id.hunger);
        happy = find(R.id.happy);
        energy = find(R.id.energy);
        poop = find(R.id.poop);
        zzz = find(R.id.zzz);
        message = find(R.id.message);
        night = find(R.id.night);
    }

    @Override
    public boolean onBack() {
        return false; // salir de la app
    }

    @Override
    public void buildControls(LinearLayout c) {
        LinearLayout r1 = Ui.row(act);
        btnFood = add(r1, "🍙", "Comer", v -> {
            if (game.checkFeed() == null) act.showPage(new FoodPage(act));
            else refresh();
        });
        add(r1, "🏋️", "Entrenar", v -> {
            if (game.checkTrain() == null) act.showPage(new TrainSelectPage(act));
            else refresh();
        });
        add(r1, "⚔️", "Combatir", v -> {
            if (game.startCpuBattle() == null) act.showPage(new BattlePage(act));
            else refresh();
        });
        btnClean = add(r1, "🧹", "Limpiar", v -> { game.clean(); refresh(); });
        btnLight = add(r1, "💡", "Luz", v -> { game.toggleLight(); refresh(); });

        LinearLayout r2 = Ui.row(act);
        btnHeal = add(r2, "💊", "Curar", v -> { game.heal(); refresh(); });
        add(r2, "📊", "Estado", v -> act.showPage(new StatsPage(act)));
        add(r2, "🤝", "Amigos", v -> act.showPage(new FriendsPage(act)));
        add(r2, "📖", "Txupidex", v -> act.showPage(new DexPage(act)));
        add(r2, "⚙️", "Ajustes", v -> act.showPage(new SettingsPage(act)));

        c.addView(r1, Ui.matchWidth());
        LinearLayout.LayoutParams lp = Ui.matchWidth();
        lp.topMargin = Ui.dp(act, 6);
        c.addView(r2, lp);
    }

    private ShellButton add(LinearLayout row, String emoji, String label, View.OnClickListener l) {
        ShellButton b = new ShellButton(act, emoji, label, l);
        row.addView(b, Ui.weight(1));
        return b;
    }

    @Override
    public void refresh() {
        Pet p = game.pet();
        if (p == null) return;
        FormDef form = game.form();
        LineDef line = game.line();
        boolean blink = (System.currentTimeMillis() / 600) % 2 == 0;

        sprite.setForm(form);
        sprite.setAsleep(p.asleep);
        name.setText(form.name);
        subtitle.setText(form.stageName() + " · Txupi de " + line.friend);
        status.setText((p.isCalling() && blink ? "❗" : "") + (p.sick ? "🤒" : ""));

        if (form.stage > 0) {
            hunger.setText("🍙 " + Ui.hearts(p.hunger, 4));
            happy.setText("😊 " + Ui.hearts(p.happy, 4));
            int max = GameEngine.maxEnergy(form.stage);
            energy.setText("⚡ " + Ui.repeat("■", p.energy) + Ui.repeat("□", Math.max(0, max - p.energy)));
        } else {
            hunger.setText("Está a punto de eclosionar...");
            happy.setText("");
            energy.setText("");
        }
        poop.setText(Ui.repeat("💩", p.poop));
        night.setVisibility(p.asleep ? View.VISIBLE : View.GONE);
        zzz.setVisibility(p.asleep ? View.VISIBLE : View.GONE);
        zzz.setText(blink ? "Z z z" : "z Z z");

        String msg = game.message();
        message.setVisibility(msg != null ? View.VISIBLE : View.GONE);
        if (msg != null) message.setText(msg);

        if (btnFood != null) {
            btnFood.setAlert(p.hunger == 0 && form.stage > 0);
            btnClean.setAlert(p.poop >= 3);
            btnHeal.setAlert(p.sick);
            btnLight.setEmoji(p.asleep ? "🌙" : "💡");
        }
    }
}
