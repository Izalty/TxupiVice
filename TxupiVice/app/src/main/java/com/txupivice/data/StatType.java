package com.txupivice.data;

/** Las cuatro estadísticas que se entrenan. */
public enum StatType {
    FUERZA("fuerza", "Fuerza", "💪"),
    DEFENSA("defensa", "Defensa", "🛡️"),
    VELOCIDAD("velocidad", "Velocidad", "⚡"),
    MENTE("mente", "Mente", "🧠");

    public final String key;
    public final String label;
    public final String emoji;

    StatType(String key, String label, String emoji) {
        this.key = key;
        this.label = label;
        this.emoji = emoji;
    }

    public static StatType fromKey(String key) {
        for (StatType t : values()) {
            if (t.key.equalsIgnoreCase(key.trim())) return t;
        }
        return null;
    }
}
