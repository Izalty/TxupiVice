package com.txupivice.game;

import com.txupivice.data.StatType;

/** Piedra-papel-tijera: 👊 gana a ✨, ✨ gana a 💨, 💨 gana a 👊. */
public enum Move {
    GOLPE("Golpe", "👊", StatType.FUERZA),
    RAPIDO("Rápido", "💨", StatType.VELOCIDAD),
    TRUCO("Truco", "✨", StatType.MENTE),
    ESPECIAL("Especial", "🔥", null);

    public final String label;
    public final String emoji;
    public final StatType stat;

    Move(String label, String emoji, StatType stat) {
        this.label = label;
        this.emoji = emoji;
        this.stat = stat;
    }

    public boolean beats(Move o) {
        return (this == GOLPE && o == TRUCO) || (this == TRUCO && o == RAPIDO) || (this == RAPIDO && o == GOLPE);
    }

    public static final Move[] NORMAL = {GOLPE, RAPIDO, TRUCO};
}
