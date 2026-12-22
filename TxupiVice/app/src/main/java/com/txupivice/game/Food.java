package com.txupivice.game;

public enum Food {
    COMIDA("Comida", "🍙"),
    GOLOSINA("Golosina", "🍬");

    public final String label;
    public final String emoji;

    Food(String label, String emoji) {
        this.label = label;
        this.emoji = emoji;
    }
}
