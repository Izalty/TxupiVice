package com.txupivice.pages;

import android.animation.ObjectAnimator;
import android.content.res.ColorStateList;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;

import com.txupivice.MainActivity;
import com.txupivice.R;
import com.txupivice.game.BattleEngine;
import com.txupivice.game.BattleState;
import com.txupivice.game.Fighter;
import com.txupivice.game.Move;
import com.txupivice.ui.ShellButton;
import com.txupivice.ui.TxupiView;
import com.txupivice.ui.Ui;

/** Combate por turnos. Los movimientos se eligen con los botones de la carcasa. */
public class BattlePage extends LcdPage {
    private final TxupiView enemySprite, playerSprite;
    private final View enemyInfo, playerInfo;
    private final TextView big, line1, line2;
    private ShellButton btnSpecial;
    private boolean controlsFinished = false;

    public BattlePage(MainActivity act) {
        super(act, R.layout.page_battle);
        enemySprite = find(R.id.enemySprite);
        playerSprite = find(R.id.playerSprite);
        enemyInfo = find(R.id.enemyInfo);
        playerInfo = find(R.id.playerInfo);
        big = find(R.id.big);
        line1 = find(R.id.line1);
        line2 = find(R.id.line2);
        enemySprite.setFlip(true);
    }

    @Override
    public void buildControls(LinearLayout c) {
        BattleState b = game.battle();
        LinearLayout row = Ui.row(act);
        if (b == null || b.finished) {
            controlsFinished = true;
            row.setGravity(android.view.Gravity.CENTER);
            row.addView(new ShellButton(act, "✅", "Continuar", v -> onBack()));
        } else {
            for (Move m : Move.NORMAL) {
                row.addView(new ShellButton(act, m.emoji, m.label, v -> play(m)), Ui.weight(1));
            }
            btnSpecial = new ShellButton(act, Move.ESPECIAL.emoji, Move.ESPECIAL.label, v -> play(Move.ESPECIAL));
            row.addView(btnSpecial, Ui.weight(1));
            row.addView(new ShellButton(act, "🏃", "Huir", v -> onBack()), Ui.weight(1));
        }
        c.addView(row, Ui.matchWidth());
    }

    private void play(Move m) {
        BattleState b = game.battle();
        if (b == null || b.finished) return;
        game.battleMove(m);
        if (b.lastDmgToEnemy > 0) shake(enemySprite);
        if (b.lastDmgToPlayer > 0) shake(playerSprite);
        if (b.finished) act.rebuildControls();
        refresh();
    }

    private static void shake(View v) {
        ObjectAnimator.ofFloat(v, "translationX", 0, 16, -16, 16, -16, 8, 0).setDuration(320).start();
    }

    @Override
    public boolean onBack() {
        game.endBattle(); // si no ha terminado, es una huida
        act.goHome();
        return true;
    }

    private void bindFighter(View info, Fighter f, String sub) {
        ((TextView) info.findViewById(R.id.fName)).setText(f.name);
        ((TextView) info.findViewById(R.id.fSub)).setText(sub);
        ProgressBar hp = info.findViewById(R.id.fHp);
        hp.setMax(f.maxHp);
        hp.setProgress(f.hp);
        float frac = f.hp / (float) f.maxHp;
        int color = frac > 0.5f ? 0xFF3E8E41 : frac > 0.2f ? 0xFFFFC107 : 0xFFC62828;
        hp.setProgressTintList(ColorStateList.valueOf(color));
        ((TextView) info.findViewById(R.id.fHpText)).setText("PV " + f.hp + "/" + f.maxHp + "  "
                + Ui.repeat("🔥", f.charge) + Ui.repeat("·", BattleEngine.CHARGE_FOR_SPECIAL - f.charge));
    }

    @Override
    public void refresh() {
        BattleState b = game.battle();
        if (b == null) return;
        enemySprite.setForm(game.dex.form(b.enemy.formId));
        playerSprite.setForm(game.dex.form(b.player.formId));
        bindFighter(enemyInfo, b.enemy, b.isFriend ? "Txupi de " + b.enemy.owner : "Txupi salvaje");
        bindFighter(playerInfo, b.player, "Tu Txupi · " + b.player.owner);

        if (b.finished) {
            big.setText(b.playerWon ? "¡VICTORIA! 🏆" : "DERROTA 💀");
            line1.setText(b.lastPlayerMove.emoji + " vs " + b.lastEnemyMove.emoji + " · " + b.lastText);
            line2.setText("Pulsa Continuar");
        } else if (b.lastPlayerMove != null) {
            big.setText(b.lastPlayerMove.emoji + "  vs  " + b.lastEnemyMove.emoji);
            line1.setText(b.lastText);
            line2.setText("Haces " + b.lastDmgToEnemy + " · Recibes " + b.lastDmgToPlayer);
        } else {
            big.setText("¡A luchar!");
            line1.setText("Elige un movimiento abajo");
            line2.setText("👊 gana a ✨\n✨ gana a 💨\n💨 gana a 👊\nGana choques para cargar 🔥");
        }
        if (btnSpecial != null && !controlsFinished) {
            boolean charged = b.player.charge >= BattleEngine.CHARGE_FOR_SPECIAL;
            btnSpecial.setEnabled(charged);
            btnSpecial.setAlert(charged);
        }
    }
}
