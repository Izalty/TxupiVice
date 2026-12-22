package com.txupivice.pages;

import android.app.AlertDialog;
import android.view.Gravity;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import com.txupivice.MainActivity;
import com.txupivice.R;
import com.txupivice.data.Evolution;
import com.txupivice.data.FormDef;
import com.txupivice.data.LineDef;
import com.txupivice.ui.TxupiView;
import com.txupivice.ui.Ui;

import java.util.List;
import java.util.Set;

/** Colección de todas las formas. Las que no has conseguido salen como silueta. */
public class DexPage extends LcdPage {

    public DexPage(MainActivity act) {
        super(act, R.layout.page_list);
        Set<String> discovered = game.state().discovered;
        int known = 0;
        for (String id : game.dex.forms.keySet()) if (discovered.contains(id)) known++;
        ((TextView) find(R.id.pageTitle)).setText("TXUPIDEX  " + known + "/" + game.dex.forms.size());
        LinearLayout content = find(R.id.content);

        for (LineDef line : game.dex.lines) {
            content.addView(Ui.text(act, line.name + " · " + line.friend, 13, true));
            List<FormDef> forms = game.dex.formsOf(line.id);
            for (int i = 0; i < forms.size(); i += 4) {
                LinearLayout row = Ui.row(act);
                for (int j = i; j < i + 4; j++) {
                    LinearLayout cell = new LinearLayout(act);
                    cell.setOrientation(LinearLayout.VERTICAL);
                    cell.setGravity(Gravity.CENTER_HORIZONTAL);
                    if (j < forms.size()) {
                        FormDef f = forms.get(j);
                        boolean isKnown = discovered.contains(f.id);
                        TxupiView sprite = new TxupiView(act);
                        sprite.setAnimated(false);
                        sprite.setSilhouette(!isKnown);
                        sprite.setForm(f);
                        int s = Ui.dp(act, 58);
                        cell.addView(sprite, new LinearLayout.LayoutParams(s, s));
                        TextView name = Ui.text(act, isKnown ? f.name : "???", 9, false);
                        name.setGravity(Gravity.CENTER);
                        name.setMaxLines(2);
                        cell.addView(name);
                        cell.setClickable(true);
                        cell.setOnClickListener(v -> showDetails(f, discovered));
                    }
                    row.addView(cell, Ui.weight(1));
                }
                LinearLayout.LayoutParams lp = Ui.matchWidth();
                lp.topMargin = Ui.dp(act, 4);
                content.addView(row, lp);
            }
            content.addView(Ui.space(act, 12));
        }
    }

    private void showDetails(FormDef f, Set<String> discovered) {
        boolean isKnown = discovered.contains(f.id);
        LinearLayout box = new LinearLayout(act);
        box.setOrientation(LinearLayout.VERTICAL);
        int pad = Ui.dp(act, 20);
        box.setPadding(pad, pad / 2, pad, 0);
        TxupiView sprite = new TxupiView(act);
        sprite.setSilhouette(!isKnown);
        sprite.setForm(f);
        int s = Ui.dp(act, 130);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(s, s);
        lp.gravity = Gravity.CENTER_HORIZONTAL;
        box.addView(sprite, lp);

        StringBuilder sb = new StringBuilder(f.stageName());
        if (isKnown) {
            sb.append(" · Ataque: ").append(f.attack).append("\n\n").append(f.description);
            if (!f.evolutions.isEmpty()) {
                sb.append("\n\nCómo evoluciona:");
                for (Evolution e : f.evolutions) {
                    boolean targetKnown = discovered.contains(e.to) && game.dex.hasForm(e.to);
                    sb.append("\n→ ").append(targetKnown ? game.dex.form(e.to).name : "???")
                            .append(": ").append(e.requirement.describe());
                }
            }
        } else {
            sb.append("\n\nTodavía no lo has conseguido.");
        }
        TextView info = new TextView(act);
        info.setText(sb.toString());
        info.setTextSize(14);
        box.addView(info);

        ScrollView scroll = new ScrollView(act);
        scroll.addView(box);
        new AlertDialog.Builder(act)
                .setTitle(isKnown ? f.name : "???")
                .setView(scroll)
                .setPositiveButton("OK", null)
                .show();
    }

    @Override
    public void refresh() {
    }
}
