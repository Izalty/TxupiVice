package com.txupivice;

import android.app.Activity;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.txupivice.data.FormDef;
import com.txupivice.data.LineDef;
import com.txupivice.pages.HomePage;
import com.txupivice.pages.LcdPage;
import com.txupivice.pages.SelectEggPage;
import com.txupivice.ui.PlaceholderPainter;
import com.txupivice.ui.TxupiView;
import com.txupivice.ui.Ui;

/**
 * Única Activity: dibuja la carcasa del TxupiVice y va cambiando la "página"
 * que se ve en la pantalla LCD ({@link LcdPage}).
 */
public class MainActivity extends Activity {
    private Game game;
    private FrameLayout lcd;
    private LinearLayout controls;
    private LinearLayout shell;
    private TextView title;
    private LcdPage page;

    private View overlay;
    private View evoFlash;
    private TxupiView evoSprite;
    private TextView evoTitle, evoName, evoInfo, evoTap;
    private boolean evoDone = true;

    private final Handler handler = new Handler(Looper.getMainLooper());
    private final Runnable ticker = new Runnable() {
        @Override
        public void run() {
            game.tick();
            String[] evo = game.takePendingEvolution();
            if (evo != null) showEvolution(evo[0], evo[1]);
            if (page != null) page.refresh();
            handler.postDelayed(this, 1000);
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        game = ((TxupiApplication) getApplication()).game();

        lcd = findViewById(R.id.lcd);
        controls = findViewById(R.id.controls);
        shell = findViewById(R.id.shell);
        title = findViewById(R.id.title);
        overlay = findViewById(R.id.overlay);
        evoFlash = findViewById(R.id.evoFlash);
        evoSprite = findViewById(R.id.evoSprite);
        evoTitle = findViewById(R.id.evoTitle);
        evoName = findViewById(R.id.evoName);
        evoInfo = findViewById(R.id.evoInfo);
        evoTap = findViewById(R.id.evoTap);

        lcd.setClipToOutline(true);
        overlay.setOnClickListener(v -> {
            if (evoDone) overlay.setVisibility(View.GONE);
        });
        goHome();
    }

    @Override
    protected void onResume() {
        super.onResume();
        handler.post(ticker); // aplica el tiempo que ha pasado con la app cerrada
    }

    @Override
    protected void onPause() {
        super.onPause();
        handler.removeCallbacks(ticker);
        game.save();
    }

    @Override
    @SuppressWarnings("deprecation")
    public void onBackPressed() {
        if (overlay.getVisibility() == View.VISIBLE) {
            if (evoDone) overlay.setVisibility(View.GONE);
            return;
        }
        if (page == null || !page.onBack()) super.onBackPressed();
    }

    // ------------------------------------------------------------ páginas

    public Game game() {
        return game;
    }

    public FrameLayout lcd() {
        return lcd;
    }

    public void showPage(LcdPage p) {
        if (page != null) page.onLeave();
        page = p;
        lcd.removeAllViews();
        lcd.addView(p.view());
        rebuildControls();
        updateShell();
        p.refresh();
    }

    public void rebuildControls() {
        controls.removeAllViews();
        if (page != null) page.buildControls(controls);
    }

    public void goHome() {
        showPage(game.pet() == null ? new SelectEggPage(this) : new HomePage(this));
    }

    public void refresh() {
        if (page != null) page.refresh();
    }

    /** La carcasa toma el color del Txupi que estás criando. */
    private void updateShell() {
        LineDef line = game.line();
        int color = line != null ? line.color : 0xFF8D6E63;
        GradientDrawable g = new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM, new int[]{
                PlaceholderPainter.lighten(color, 0.25f), color, PlaceholderPainter.darken(color, 0.35f)});
        float t = Ui.dp(this, 44);
        float b = Ui.dp(this, 64);
        g.setCornerRadii(new float[]{t, t, t, t, b, b, b, b});
        shell.setBackground(g);
        title.setTextColor(PlaceholderPainter.lighten(color, 0.3f));
    }

    // ---------------------------------------------------------- evolución

    /** Animación: parpadeo entre la forma vieja y la nueva, destello y presentación. */
    private void showEvolution(String fromId, String toId) {
        if (!game.dex.hasForm(fromId) || !game.dex.hasForm(toId)) return;
        FormDef from = game.dex.form(fromId);
        FormDef to = game.dex.form(toId);
        evoDone = false;
        overlay.setVisibility(View.VISIBLE);
        evoTitle.setText(from.stage == 0 ? "¡El huevo se mueve!" : "¡" + from.name + " está evolucionando!");
        evoName.setVisibility(View.INVISIBLE);
        evoInfo.setVisibility(View.INVISIBLE);
        evoTap.setVisibility(View.INVISIBLE);
        evoSprite.setSilhouette(true);
        evoSprite.setForm(from);

        final int[] step = {0};
        final long[] delay = {420};
        handler.postDelayed(new Runnable() {
            @Override
            public void run() {
                if (step[0] < 14) {
                    evoSprite.setForm(step[0] % 2 == 0 ? to : from);
                    step[0]++;
                    delay[0] = Math.max(50, (long) (delay[0] * 0.82));
                    handler.postDelayed(this, delay[0]);
                } else {
                    evoSprite.setForm(to);
                    evoSprite.setSilhouette(false);
                    evoFlash.setAlpha(1f);
                    evoFlash.animate().alpha(0f).setDuration(1000).start();
                    evoName.setText("¡" + to.name + "!");
                    evoInfo.setText(to.stageName() + " · Ataque: " + to.attack + "\n\n" + to.description);
                    evoName.setVisibility(View.VISIBLE);
                    evoInfo.setVisibility(View.VISIBLE);
                    evoTap.setVisibility(View.VISIBLE);
                    evoDone = true;
                    refresh();
                }
            }
        }, 600);
    }
}
