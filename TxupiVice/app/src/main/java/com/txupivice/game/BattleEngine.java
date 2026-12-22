package com.txupivice.game;

import com.txupivice.data.Dex;
import com.txupivice.data.FormDef;
import com.txupivice.data.Pet;
import com.txupivice.data.StatType;
import com.txupivice.data.Stats;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/** Combates por turnos. */
public final class BattleEngine {
    private BattleEngine() {
    }

    public static final int CHARGE_FOR_SPECIAL = 3;

    public static int hpFor(int stage, Stats s) {
        return 30 + stage * 15 + s.defensa / 2 + s.total() / 20;
    }

    public static Fighter fighter(FormDef form, String owner, Stats stats) {
        return new Fighter(form.name, owner, form.id, form.stage, stats, hpFor(form.stage, stats), form.attack);
    }

    /** Un rival salvaje con un nivel parecido al de tu Txupi. */
    public static Fighter randomEnemy(Dex dex, Pet p, Random rng) {
        int myStage = dex.form(p.formId).stage;
        int[] deltas = {-1, 0, 0, 0, 1};
        int stage = Math.max(1, Math.min(4, myStage + deltas[rng.nextInt(deltas.length)]));
        List<FormDef> candidates = new ArrayList<>();
        for (FormDef f : dex.forms.values()) if (f.stage == stage) candidates.add(f);
        if (candidates.isEmpty()) for (FormDef f : dex.forms.values()) if (f.stage >= 1) candidates.add(f);
        FormDef form = candidates.get(rng.nextInt(candidates.size()));

        StatType lean;
        switch (form.variant) {
            case "power": case "titan": lean = StatType.FUERZA; break;
            case "speed": case "bolt": lean = StatType.VELOCIDAD; break;
            case "mind": case "genius": lean = StatType.MENTE; break;
            case "lazy": lean = StatType.DEFENSA; break;
            default: lean = StatType.values()[rng.nextInt(4)];
        }
        double base = Math.max(6, p.stats.total() / 4) * (0.75 + rng.nextDouble() * 0.4) * (1 + (stage - myStage) * 0.15);
        int[] v = new int[4];
        for (StatType t : StatType.values()) {
            v[t.ordinal()] = (int) Math.round(base * (0.7 + rng.nextDouble() * 0.4) * (t == lean ? 1.4 : 1.0));
        }
        return fighter(form, "Salvaje", Stats.fromArray(v));
    }

    private static Move enemyMove(Fighter e, Random rng) {
        if (e.charge >= CHARGE_FOR_SPECIAL && rng.nextFloat() < 0.8f) return Move.ESPECIAL;
        if (rng.nextFloat() < 0.3f) return Move.NORMAL[rng.nextInt(3)];
        // elige más a menudo el movimiento de su mejor stat
        int[] w = new int[3];
        int sum = 0;
        for (int i = 0; i < 3; i++) {
            w[i] = e.stats.get(Move.NORMAL[i].stat) + 15;
            sum += w[i];
        }
        int r = rng.nextInt(sum);
        for (int i = 0; i < 3; i++) {
            r -= w[i];
            if (r < 0) return Move.NORMAL[i];
        }
        return Move.TRUCO;
    }

    private static int damage(Fighter att, Fighter def, Move move, double mult, Random rng) {
        if (mult <= 0) return 0;
        double power = move == Move.ESPECIAL
                ? 14 + att.stats.total() * 0.22 + att.stage * 6
                : 6 + att.stats.get(move.stat) * 0.55 + att.stage * 3;
        double reduced = Math.max(2.0, power - def.stats.defensa * 0.25);
        return Math.max(1, (int) Math.round(reduced * mult * (0.85 + rng.nextDouble() * 0.3)));
    }

    /** Resuelve un asalto: el jugador elige, el rival elige, se comparan y se reparte daño. */
    public static void round(BattleState s, Move chosen, Random rng) {
        if (s.finished) return;
        Move pm = (chosen == Move.ESPECIAL && s.player.charge < CHARGE_FOR_SPECIAL) ? Move.GOLPE : chosen;
        Move em = enemyMove(s.enemy, rng);
        double pMult;
        double eMult;
        String text;
        if (pm == Move.ESPECIAL && em == Move.ESPECIAL) {
            pMult = 1; eMult = 1;
            s.player.charge = 0;
            s.enemy.charge = 0;
            text = "¡Choque de ataques especiales!";
        } else if (pm == Move.ESPECIAL) {
            pMult = 1; eMult = 0.5;
            s.player.charge = 0;
            text = "¡" + s.player.attackName + "!";
        } else if (em == Move.ESPECIAL) {
            pMult = 0.5; eMult = 1;
            s.enemy.charge = 0;
            text = "¡El rival usa " + s.enemy.attackName + "!";
        } else if (pm.beats(em)) {
            pMult = 1.5; eMult = 0.3;
            s.player.charge = Math.min(CHARGE_FOR_SPECIAL, s.player.charge + 1);
            text = "¡Ganas el choque!";
        } else if (em.beats(pm)) {
            pMult = 0.3; eMult = 1.5;
            s.enemy.charge = Math.min(CHARGE_FOR_SPECIAL, s.enemy.charge + 1);
            text = "El rival gana el choque...";
        } else {
            pMult = 1; eMult = 1;
            text = "¡Empate! Los dos se golpean.";
        }
        int toEnemy = damage(s.player, s.enemy, pm, pMult, rng);
        int toPlayer = damage(s.enemy, s.player, em, eMult, rng);
        s.player.hp = Math.max(0, s.player.hp - toPlayer);
        s.enemy.hp = Math.max(0, s.enemy.hp - toEnemy);
        if (s.player.hp == 0 || s.enemy.hp == 0) {
            s.finished = true;
            if (s.enemy.hp == 0 && s.player.hp > 0) s.playerWon = true;
            else if (s.player.hp == 0 && s.enemy.hp > 0) s.playerWon = false;
            else { // KO doble: gana el más rápido
                s.playerWon = s.player.stats.velocidad >= s.enemy.stats.velocidad;
                if (s.playerWon) s.player.hp = 1; else s.enemy.hp = 1;
            }
        }
        s.round++;
        s.lastPlayerMove = pm;
        s.lastEnemyMove = em;
        s.lastDmgToEnemy = toEnemy;
        s.lastDmgToPlayer = toPlayer;
        s.lastText = text;
    }
}
