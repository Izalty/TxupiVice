package com.txupivice.game;

/** Resultado de una acción del jugador: si se hizo y qué mensaje mostrar. */
public class Outcome {
    public final boolean ok;
    public final String message;

    private Outcome(boolean ok, String message) {
        this.ok = ok;
        this.message = message;
    }

    public static Outcome ok(String msg) {
        return new Outcome(true, msg);
    }

    public static Outcome fail(String msg) {
        return new Outcome(false, msg);
    }
}
