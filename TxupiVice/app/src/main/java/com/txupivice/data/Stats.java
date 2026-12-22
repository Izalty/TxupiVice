package com.txupivice.data;

import java.util.Arrays;

/** Estadísticas de combate. Es inmutable: cada cambio devuelve un objeto nuevo. */
public final class Stats {
    public static final int MAX = 999;

    public final int fuerza;
    public final int defensa;
    public final int velocidad;
    public final int mente;

    public Stats() {
        this(0, 0, 0, 0);
    }

    public Stats(int fuerza, int defensa, int velocidad, int mente) {
        this.fuerza = clamp(fuerza);
        this.defensa = clamp(defensa);
        this.velocidad = clamp(velocidad);
        this.mente = clamp(mente);
    }

    private static int clamp(int v) {
        return Math.max(0, Math.min(MAX, v));
    }

    public int get(StatType t) {
        switch (t) {
            case FUERZA: return fuerza;
            case DEFENSA: return defensa;
            case VELOCIDAD: return velocidad;
            default: return mente;
        }
    }

    public Stats add(StatType t, int amount) {
        switch (t) {
            case FUERZA: return new Stats(fuerza + amount, defensa, velocidad, mente);
            case DEFENSA: return new Stats(fuerza, defensa + amount, velocidad, mente);
            case VELOCIDAD: return new Stats(fuerza, defensa, velocidad + amount, mente);
            default: return new Stats(fuerza, defensa, velocidad, mente + amount);
        }
    }

    public Stats plus(Stats o) {
        return new Stats(fuerza + o.fuerza, defensa + o.defensa, velocidad + o.velocidad, mente + o.mente);
    }

    public int total() {
        return fuerza + defensa + velocidad + mente;
    }

    /** El stat más alto (en caso de empate, el primero en el orden de StatType). */
    public StatType dominant() {
        StatType best = StatType.FUERZA;
        for (StatType t : StatType.values()) {
            if (get(t) > get(best)) best = t;
        }
        return best;
    }

    public int[] toArray() {
        return new int[]{fuerza, defensa, velocidad, mente};
    }

    public static Stats fromArray(int[] a) {
        return new Stats(
                a.length > 0 ? a[0] : 0,
                a.length > 1 ? a[1] : 0,
                a.length > 2 ? a[2] : 0,
                a.length > 3 ? a[3] : 0);
    }

    @Override
    public boolean equals(Object o) {
        return o instanceof Stats && Arrays.equals(toArray(), ((Stats) o).toArray());
    }

    @Override
    public int hashCode() {
        return Arrays.hashCode(toArray());
    }

    @Override
    public String toString() {
        return "Stats" + Arrays.toString(toArray());
    }
}
