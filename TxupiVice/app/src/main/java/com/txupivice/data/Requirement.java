package com.txupivice.data;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

/**
 * Requisitos de una evolución. Claves posibles en min/max:
 * fuerza, defensa, velocidad, mente, total, careMistakes, wins, battles, weight, trainings.
 */
public class Requirement {
    public final Map<String, Integer> min;
    public final Map<String, Integer> max;
    public final List<StatType> dominant;

    public Requirement(Map<String, Integer> min, Map<String, Integer> max, List<StatType> dominant) {
        this.min = min;
        this.max = max;
        this.dominant = dominant;
    }

    public static Requirement none() {
        return new Requirement(Collections.emptyMap(), Collections.emptyMap(), Collections.emptyList());
    }

    public boolean isEmpty() {
        return min.isEmpty() && max.isEmpty() && dominant.isEmpty();
    }

    public boolean matches(Map<String, Integer> ctx, Stats stats) {
        for (Map.Entry<String, Integer> e : min.entrySet()) {
            if (valueOf(ctx, e.getKey()) < e.getValue()) return false;
        }
        for (Map.Entry<String, Integer> e : max.entrySet()) {
            if (valueOf(ctx, e.getKey()) > e.getValue()) return false;
        }
        return dominant.isEmpty() || dominant.contains(stats.dominant());
    }

    private static int valueOf(Map<String, Integer> ctx, String key) {
        Integer v = ctx.get(key);
        return v == null ? 0 : v;
    }

    /** Texto para las pistas de la Txupidex. */
    public String describe() {
        if (isEmpty()) return "en cualquier otro caso";
        List<String> parts = new ArrayList<>();
        for (Map.Entry<String, Integer> e : min.entrySet()) parts.add(labelOf(e.getKey()) + " ≥ " + e.getValue());
        for (Map.Entry<String, Integer> e : max.entrySet()) parts.add(labelOf(e.getKey()) + " ≤ " + e.getValue());
        if (!dominant.isEmpty()) {
            List<String> names = new ArrayList<>();
            for (StatType t : dominant) names.add(t.label);
            parts.add("stat principal: " + String.join("/", names));
        }
        return String.join(" · ", parts);
    }

    public static String labelOf(String key) {
        switch (key) {
            case "careMistakes": return "Errores de cuidado";
            case "wins": return "Victorias";
            case "battles": return "Combates";
            case "weight": return "Peso";
            case "trainings": return "Entrenos";
            case "total": return "Stats totales";
            default:
                StatType t = StatType.fromKey(key);
                return t != null ? t.label : key;
        }
    }
}
