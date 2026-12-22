package com.txupivice.pages;

import android.widget.Button;
import android.widget.TextView;

import com.txupivice.MainActivity;
import com.txupivice.R;
import com.txupivice.data.StatType;
import com.txupivice.game.GameEngine;
import com.txupivice.ui.TimingBarView;
import com.txupivice.ui.TxupiView;
import com.txupivice.ui.Ui;

import java.util.Random;

/** Minijuego de entreno: 3 intentos de parar el cursor dentro de la zona verde. */
public class TrainingPage extends LcdPage {
    private final StatType stat;
    private final float zone;
    private final float speed;
    private final boolean moveZone;
    private final Random rng = new Random();

    private final TxupiView sprite;
    private final TextView feedback, dots;
    private final TimingBarView bar;
    private final Button btnGo;

    private int attempt = 0;
    private int hits = 0;
    private boolean waiting = false;
    private boolean done = false;

    public TrainingPage(MainActivity act, StatType stat) {
        super(act, R.layout.page_training);
        this.stat = stat;
        String title, hint;
        switch (stat) {
            case FUERZA:
                title = "¡Golpea el saco!"; hint = "Pulsa cuando la barra esté en la zona";
                zone = 0.22f; speed = 0.9f; moveZone = false; break;
            case DEFENSA:
                title = "¡Aguanta el golpe!"; hint = "Zona grande, pero va y viene despacio";
                zone = 0.26f; speed = 0.7f; moveZone = false; break;
            case VELOCIDAD:
                title = "¡Carrera relámpago!"; hint = "Muy rápido. ¡Reflejos!";
                zone = 0.14f; speed = 1.7f; moveZone = false; break;
            default:
                title = "¡Concentración!"; hint = "La zona cambia de sitio cada vez";
                zone = 0.16f; speed = 1.15f; moveZone = true; break;
        }
        ((TextView) find(R.id.trainTitle)).setText(stat.emoji + " " + title);
        ((TextView) find(R.id.trainHint)).setText(hint);
        sprite = find(R.id.sprite);
        feedback = find(R.id.feedback);
        dots = find(R.id.dots);
        bar = find(R.id.bar);
        btnGo = find(R.id.btnGo);
        btnGo.setOnClickListener(v -> onGo());
        bar.setZone(0.2f + rng.nextFloat() * (0.6f - zone), zone);
        bar.start(speed);
    }

    private void onGo() {
        if (done) {
            game.finishTraining(stat, hits);
            act.goHome();
            return;
        }
        if (waiting) return;
        waiting = true;
        Ui.setEnabled(btnGo, false);
        boolean hit = bar.stop();
        if (hit) {
            hits++;
            sprite.animate().scaleX(1.15f).scaleY(1.15f).setDuration(90)
                    .withEndAction(() -> sprite.animate().scaleX(1f).scaleY(1f).setDuration(160).start()).start();
        }
        feedback.setText(hit ? "¡BIEN! 💥" : "¡Fallo! 💨");
        view.postDelayed(() -> {
            attempt++;
            waiting = false;
            Ui.setEnabled(btnGo, true);
            if (attempt < 3) {
                if (moveZone || hit) bar.setZone(0.05f + rng.nextFloat() * (0.9f - zone), zone);
                feedback.setText(" ");
                bar.start(speed * (1f + attempt * 0.15f));
            } else {
                done = true;
                int gain = GameEngine.trainingGain(game.form().stage, hits);
                feedback.setText(hits + "/3 aciertos · +" + gain + " " + stat.label);
                btnGo.setText("Continuar");
            }
            refresh();
        }, 650);
    }

    @Override
    public void refresh() {
        sprite.setForm(game.form());
        dots.setText(Ui.repeat("●", attempt) + Ui.repeat("○", 3 - attempt));
    }

    @Override
    public boolean onBack() {
        act.showPage(new TrainSelectPage(act)); // cancelar sin gastar energía
        return true;
    }
}
