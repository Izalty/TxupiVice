package com.txupivice;

import android.content.Context;
import android.os.VibrationEffect;
import android.os.Vibrator;

import com.txupivice.data.Dex;
import com.txupivice.data.DexLoader;
import com.txupivice.data.FormDef;
import com.txupivice.data.GameState;
import com.txupivice.data.LineDef;
import com.txupivice.data.Pet;
import com.txupivice.data.SaveRepository;
import com.txupivice.data.StatType;
import com.txupivice.game.BattleEngine;
import com.txupivice.game.BattleState;
import com.txupivice.game.Food;
import com.txupivice.game.FriendCode;
import com.txupivice.game.GameEngine;
import com.txupivice.game.GameEvent;
import com.txupivice.game.Move;
import com.txupivice.game.Outcome;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Controlador de la partida: une las reglas ({@link GameEngine}) con el guardado
 * y Android (vibración). Las pantallas solo hablan con esta clase.
 */
public class Game {
    private static final long MESSAGE_MS = 2600;

    public final Dex dex;
    private final Context context;
    private final SaveRepository repo;
    private final GameState state;
    private final Random rng = new Random();

    private BattleState battle;
    private String message;
    private long messageUntil;
    /** Evolución pendiente de mostrar: {desde, hasta}. */
    private String[] pendingEvolution;

    public Game(Context context) {
        this.context = context.getApplicationContext();
        this.dex = DexLoader.load(context);
        this.repo = new SaveRepository(context);
        this.state = repo.load();
        Pet p = state.pet;
        if (p != null && (!dex.hasForm(p.formId) || dex.line(p.lineId) == null)) {
            state.pet = null; // la Txupidex ha cambiado y ese Txupi ya no existe
        }
    }

    // ----------------------------------------------------------- consultas

    public GameState state() {
        return state;
    }

    public Pet pet() {
        return state.pet;
    }

    public FormDef form() {
        return state.pet == null ? null : dex.form(state.pet.formId);
    }

    public LineDef line() {
        return state.pet == null ? null : dex.line(state.pet.lineId);
    }

    public BattleState battle() {
        return battle;
    }

    /** El mensaje de la pantalla, si todavía no ha caducado. */
    public String message() {
        return System.currentTimeMillis() < messageUntil ? message : null;
    }

    public void showMessage(String msg) {
        message = msg;
        messageUntil = System.currentTimeMillis() + MESSAGE_MS;
    }

    /** Devuelve (y borra) la evolución pendiente de animar. */
    public String[] takePendingEvolution() {
        String[] e = pendingEvolution;
        pendingEvolution = null;
        return e;
    }

    // --------------------------------------------------------------- tiempo

    /** Se llama cada segundo: hace avanzar el reloj del Txupi. */
    public void tick() {
        Pet before = state.pet;
        boolean wasCalling = before != null && before.isCalling();
        List<GameEvent> events = new ArrayList<>();
        int minutes = GameEngine.catchUp(state, dex, System.currentTimeMillis(), events);

        String firstFrom = null;
        String lastTo = null;
        for (GameEvent e : events) {
            if (e.type == GameEvent.Type.EVOLVED) {
                if (firstFrom == null) firstFrom = e.fromId;
                lastTo = e.toId;
            } else if (e.type == GameEvent.Type.GOT_SICK) {
                showMessage("¡Se ha puesto malito! 🤒 Usa Curar.");
            }
        }
        if (lastTo != null) {
            pendingEvolution = new String[]{pendingEvolution != null ? pendingEvolution[0] : firstFrom, lastTo};
            vibrate(400);
        }
        Pet p = state.pet;
        if (p != null && !wasCalling && p.isCalling()) vibrate(150);
        if (minutes > 0) save();
    }

    public void save() {
        repo.save(state);
    }

    private void vibrate(long ms) {
        try {
            Vibrator v = context.getSystemService(Vibrator.class);
            if (v != null) v.vibrate(VibrationEffect.createOneShot(ms, VibrationEffect.DEFAULT_AMPLITUDE));
        } catch (Exception ignored) {
            // sin vibración, no pasa nada
        }
    }

    private void apply(Outcome o) {
        showMessage(o.message);
        save();
    }

    // ------------------------------------------------------------- cuidados

    public void chooseEgg(LineDef line) {
        state.pet = GameEngine.newPet(line);
        state.lastUpdate = System.currentTimeMillis();
        state.carryMs = 0;
        state.discovered.add(line.eggFormId);
        state.generation++;
        save();
        showMessage("¡Cuida bien de tu huevo!");
    }

    public void feed(Food food) {
        if (pet() != null) apply(GameEngine.feed(pet(), dex, food));
    }

    public void clean() {
        if (pet() != null) apply(GameEngine.clean(pet(), dex));
    }

    public void toggleLight() {
        if (pet() != null) apply(GameEngine.toggleLight(pet(), dex));
    }

    public void heal() {
        if (pet() != null) apply(GameEngine.heal(pet(), dex));
    }

    /** null si se puede; si no, el motivo (y lo muestra en pantalla). */
    public String checkFeed() {
        String why = pet() == null ? "No tienes Txupi." : GameEngine.canFeed(pet(), dex);
        if (why != null) showMessage(why);
        return why;
    }

    public String checkTrain() {
        String why = pet() == null ? "No tienes Txupi." : GameEngine.canTrain(pet(), dex);
        if (why != null) showMessage(why);
        return why;
    }

    public void finishTraining(StatType stat, int hits) {
        if (pet() != null) apply(GameEngine.train(pet(), dex, stat, hits));
    }

    // -------------------------------------------------------------- combate

    /** Empieza un combate contra un Txupi salvaje. Devuelve el error o null. */
    public String startCpuBattle() {
        Pet p = pet();
        if (p == null) return "No tienes Txupi.";
        String why = GameEngine.canBattle(p, dex);
        if (why != null) {
            showMessage(why);
            return why;
        }
        battle = new BattleState(BattleEngine.fighter(form(), state.playerName, p.stats),
                BattleEngine.randomEnemy(dex, p, rng), false);
        return null;
    }

    /** Empieza un combate contra el Txupi de un amigo (por código). Devuelve el error o null. */
    public String startFriendBattle(String code) {
        Pet p = pet();
        if (p == null) return "No tienes Txupi.";
        String why = GameEngine.canBattle(p, dex);
        if (why != null) return why;
        FriendCode.FriendTxupi f = FriendCode.decode(code, dex);
        if (f == null) return "Código no válido. ¿Tenéis la misma versión de la Txupidex?";
        battle = new BattleState(BattleEngine.fighter(form(), state.playerName, p.stats),
                BattleEngine.fighter(dex.form(f.formId), f.owner, f.stats), true);
        return null;
    }

    public void battleMove(Move m) {
        if (battle == null) return;
        BattleEngine.round(battle, m, rng);
        if (battle.lastDmgToPlayer > 0) vibrate(60);
    }

    /** Termina el combate. Si no había acabado, cuenta como huida (derrota). */
    public void endBattle() {
        BattleState b = battle;
        battle = null;
        if (b == null || pet() == null) return;
        boolean won = b.finished && b.playerWon;
        Outcome o = GameEngine.battleResult(pet(), won, b.enemy.stage, rng);
        if (!b.finished) showMessage("Has huido del combate 🏃");
        else showMessage(o.message);
        save();
    }

    public String myFriendCode() {
        Pet p = pet();
        if (p == null || dex.form(p.formId).stage == 0) return null;
        return FriendCode.encode(state.playerName, p);
    }

    // -------------------------------------------------------------- ajustes

    public void setTimeScale(int x) {
        tick(); // consolida el tiempo pasado con la velocidad anterior
        state.timeScale = Math.max(1, x);
        save();
    }

    public void setPlayerName(String name) {
        state.playerName = name.length() > 20 ? name.substring(0, 20) : name;
        save();
    }

    public void retire() {
        Pet p = pet();
        FormDef f = form();
        if (p != null && f != null) {
            state.hallOfFame.add(0, "Gen " + state.generation + ": " + f.name + " (" + f.stageName() + ") · "
                    + p.wins + "🏆/" + p.battles + " combates");
            while (state.hallOfFame.size() > 30) state.hallOfFame.remove(state.hallOfFame.size() - 1);
        }
        state.pet = null;
        battle = null;
        save();
    }
}
