package com.txupivice.game;

import com.txupivice.data.Dex;
import com.txupivice.data.Evolution;
import com.txupivice.data.FormDef;
import com.txupivice.data.GameState;
import com.txupivice.data.LineDef;
import com.txupivice.data.Pet;
import com.txupivice.data.StatType;
import com.txupivice.data.Stats;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

/**
 * Reglas del juego (sin nada de Android, para poder testearlas):
 * paso del tiempo, cuidados, entreno y evolución.
 * El tiempo se simula minuto a minuto, en "minutos de juego".
 */
public final class GameEngine {
    private GameEngine() {
    }

    // Índice = etapa (0 huevo .. 4 definitivo): cada cuántos minutos baja/sube cada cosa.
    private static final int[] HUNGER_EVERY = {0, 6, 45, 60, 80};
    private static final int[] HAPPY_EVERY = {0, 8, 50, 65, 85};
    private static final int[] POOP_EVERY = {0, 10, 70, 100, 130};
    private static final int[] MAX_ENERGY = {0, 3, 4, 5, 6};
    private static final int ENERGY_REGEN = 20;
    private static final int ENERGY_REGEN_ASLEEP = 6;
    /** Minutos que puede estar llamando antes de contar un error de cuidado. */
    public static final int CALL_TIMEOUT = 15;
    /** Si sigue sin atenderse, otro error cada X minutos. */
    public static final int REPEAT_PENALTY = 60;
    private static final int DIRTY_SICK_MIN = 180;
    private static final int MAX_CATCHUP_MIN = 60 * 24 * 7;

    public static int maxEnergy(int stage) {
        return MAX_ENERGY[Math.max(0, Math.min(4, stage))];
    }

    public static Pet newPet(LineDef line) {
        return new Pet(line.id, line.eggFormId);
    }

    // ------------------------------------------------------------------ tiempo

    /** Aplica el tiempo real transcurrido desde la última vez. Devuelve los minutos simulados. */
    public static int catchUp(GameState gs, Dex dex, long nowMs, List<GameEvent> events) {
        if (gs.pet == null) {
            gs.lastUpdate = nowMs;
            gs.carryMs = 0;
            return 0;
        }
        long realElapsed = Math.max(0, nowMs - gs.lastUpdate);
        long gameMs = realElapsed * gs.timeScale + gs.carryMs;
        int minutes = (int) Math.min(gameMs / 60_000, MAX_CATCHUP_MIN);
        gs.carryMs = gameMs % 60_000;
        gs.lastUpdate = nowMs;
        int before = events.size();
        for (int i = 0; i < minutes; i++) advanceMinute(gs.pet, dex, events);
        for (int i = before; i < events.size(); i++) {
            GameEvent e = events.get(i);
            if (e.type == GameEvent.Type.EVOLVED) gs.discovered.add(e.toId);
        }
        return minutes;
    }

    public static void advanceMinute(Pet p, Dex dex, List<GameEvent> events) {
        p.ageMin++;
        p.stageMin++;
        FormDef form = dex.form(p.formId);
        int st = form.stage;

        if (st > 0) {
            int slow = p.asleep ? 2 : 1;
            long age = p.ageMin;
            if (age % (HUNGER_EVERY[st] * slow) == 0) p.hunger = Math.max(0, p.hunger - 1);
            if (age % (HAPPY_EVERY[st] * slow) == 0) p.happy = Math.max(0, p.happy - 1);
            if (!p.asleep && age % POOP_EVERY[st] == 0 && p.poop < 4) p.poop++;
            int regen = p.asleep ? ENERGY_REGEN_ASLEEP : ENERGY_REGEN;
            if (age % regen == 0) p.energy = Math.min(maxEnergy(st), p.energy + 1);

            p.dirtyMin = p.poop > 0 ? p.dirtyMin + 1 : 0;
            if (!p.sick && (p.poop >= 4 || p.dirtyMin >= DIRTY_SICK_MIN)) {
                p.sick = true;
                events.add(GameEvent.of(GameEvent.Type.GOT_SICK));
            }
            updateCall(p, events);
        }

        if (st < 4 && st < dex.stageMinutes.length && p.stageMin >= dex.stageMinutes[st]) {
            FormDef next = chooseEvolution(p, form, dex);
            if (next != null) {
                evolveTo(p, next);
                events.add(GameEvent.evolved(form.id, next.id));
            }
        }
    }

    private static boolean needsAttention(Pet p) {
        return p.hunger == 0 || p.happy == 0 || p.sick;
    }

    /** Si necesita algo, "llama". Si nadie le hace caso a tiempo, suma un error de cuidado. */
    private static void updateCall(Pet p, List<GameEvent> events) {
        if (!needsAttention(p)) {
            p.callSince = -1;
            return;
        }
        if (p.callSince < 0) p.callSince = p.ageMin;
        long due = p.lastPenaltyMin < p.callSince ? p.callSince + CALL_TIMEOUT : p.lastPenaltyMin + REPEAT_PENALTY;
        if (p.ageMin >= due) {
            p.careMistakes++;
            p.lastPenaltyMin = p.ageMin;
            events.add(GameEvent.of(GameEvent.Type.CARE_MISTAKE));
        }
    }

    /** Tras una acción del jugador: si ya no necesita nada, deja de llamar. */
    private static void refreshCall(Pet p) {
        if (!needsAttention(p)) p.callSince = -1;
    }

    public static Map<String, Integer> context(Pet p) {
        Map<String, Integer> m = new HashMap<>();
        m.put("fuerza", p.stats.fuerza);
        m.put("defensa", p.stats.defensa);
        m.put("velocidad", p.stats.velocidad);
        m.put("mente", p.stats.mente);
        m.put("total", p.stats.total());
        m.put("careMistakes", p.careMistakes);
        m.put("wins", p.wins);
        m.put("battles", p.battles);
        m.put("weight", p.weight);
        m.put("trainings", p.trainings);
        return m;
    }

    /** La primera evolución (en el orden del JSON) cuyos requisitos se cumplen. */
    public static FormDef chooseEvolution(Pet p, FormDef form, Dex dex) {
        Map<String, Integer> ctx = context(p);
        for (Evolution e : form.evolutions) {
            if (e.requirement.matches(ctx, p.stats) && dex.hasForm(e.to)) return dex.form(e.to);
        }
        return null;
    }

    public static void evolveTo(Pet p, FormDef next) {
        boolean hatching = next.stage == 1;
        p.formId = next.id;
        p.stageMin = 0;
        p.stats = p.stats.plus(next.bonus);
        p.energy = maxEnergy(next.stage);
        if (hatching) {
            p.hunger = 4;
            p.happy = 4;
        }
        p.sick = false;
        refreshCall(p);
    }

    /** Minutos de juego que faltan para evolucionar, o -1 si ya es forma final. */
    public static long minutesToEvolve(Pet p, Dex dex) {
        FormDef form = dex.form(p.formId);
        if (form.stage >= 4 || form.evolutions.isEmpty() || form.stage >= dex.stageMinutes.length) return -1;
        return Math.max(0, dex.stageMinutes[form.stage] - p.stageMin);
    }

    // ---------------------------------------------------------------- acciones

    private static String blocked(Pet p, Dex dex) {
        if (dex.form(p.formId).stage == 0) return "Todavía es un huevo... ¡paciencia!";
        if (p.asleep) return "Está durmiendo 💤 Enciende la luz primero.";
        return null;
    }

    public static String canFeed(Pet p, Dex dex) {
        return blocked(p, dex);
    }

    public static Outcome feed(Pet p, Dex dex, Food food) {
        String b = blocked(p, dex);
        if (b != null) return Outcome.fail(b);
        if (food == Food.COMIDA) {
            if (p.hunger >= 4) return Outcome.fail("¡Está lleno! No quiere más.");
            p.hunger++;
            p.weight += 1;
            refreshCall(p);
            return Outcome.ok("¡Ñam ñam! 🍙");
        } else {
            p.happy = Math.min(4, p.happy + 1);
            p.weight += 2;
            refreshCall(p);
            return Outcome.ok("¡Le encanta! 🍬");
        }
    }

    public static Outcome clean(Pet p, Dex dex) {
        if (dex.form(p.formId).stage == 0) return Outcome.fail("No hay nada que limpiar.");
        if (p.poop == 0) return Outcome.fail("Ya está todo limpio ✨");
        p.poop = 0;
        p.dirtyMin = 0;
        return Outcome.ok("¡Todo limpio! 🧹");
    }

    public static Outcome toggleLight(Pet p, Dex dex) {
        if (dex.form(p.formId).stage == 0) return Outcome.fail("El huevo no necesita dormir.");
        p.asleep = !p.asleep;
        return Outcome.ok(p.asleep ? "Buenas noches... 💤" : "¡Buenos días! ☀️");
    }

    public static Outcome heal(Pet p, Dex dex) {
        String b = blocked(p, dex);
        if (b != null) return Outcome.fail(b);
        if (!p.sick) return Outcome.fail("No está enfermo. ¡Está como un roble!");
        p.sick = false;
        p.happy = Math.max(0, p.happy - 1); // la medicina sabe fatal
        refreshCall(p);
        return Outcome.ok("Medicina tomada 💊 ¡Ya está mejor!");
    }

    public static String canTrain(Pet p, Dex dex) {
        String b = blocked(p, dex);
        if (b != null) return b;
        if (p.sick) return "Está enfermo 🤒 Cúralo antes de entrenar.";
        if (p.energy <= 0) return "Sin energía ⚡ Déjale descansar (o que duerma).";
        return null;
    }

    public static int trainingGain(int stage, int hits) {
        return hits * (stage + 1) + (hits >= 3 ? stage + 2 : 0);
    }

    public static Outcome train(Pet p, Dex dex, StatType stat, int hits) {
        String b = canTrain(p, dex);
        if (b != null) return Outcome.fail(b);
        hits = Math.max(0, Math.min(3, hits));
        int gain = trainingGain(dex.form(p.formId).stage, hits);
        p.stats = p.stats.add(stat, gain);
        p.energy--;
        p.weight = Math.max(1, p.weight - 1);
        p.trainings++;
        if (hits >= 2) p.happy = Math.min(4, p.happy + 1);
        if (hits == 0) p.happy = Math.max(0, p.happy - 1);
        refreshCall(p);
        return Outcome.ok(gain > 0 ? "¡+" + gain + " " + stat.label + "! " + stat.emoji : "No ha acertado ninguna... 😓");
    }

    public static String canBattle(Pet p, Dex dex) {
        String b = blocked(p, dex);
        if (b != null) return b;
        if (p.sick) return "Está enfermo 🤒 No puede combatir.";
        if (p.energy <= 0) return "Sin energía ⚡ Necesita descansar.";
        if (p.hunger == 0) return "Tiene demasiada hambre para combatir.";
        return null;
    }

    public static Outcome battleResult(Pet p, boolean won, int enemyStage, Random rng) {
        p.battles++;
        p.energy = Math.max(0, p.energy - 1);
        if (won) {
            int g = 1 + enemyStage;
            p.wins++;
            p.stats = p.stats.plus(new Stats(g, g, g, g));
            p.happy = Math.min(4, p.happy + 1);
            refreshCall(p);
            return Outcome.ok("¡Victoria! 🏆 +" + g + " a todo");
        }
        p.happy = Math.max(0, p.happy - 1);
        boolean hurt = rng.nextFloat() < 0.2f;
        if (hurt) p.sick = true;
        return Outcome.ok(hurt ? "Derrota... y se ha hecho daño 🤕" : "Derrota... ¡a entrenar más! 💢");
    }
}
