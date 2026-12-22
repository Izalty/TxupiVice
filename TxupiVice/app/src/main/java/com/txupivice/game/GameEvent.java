package com.txupivice.game;

/** Cosas que pasan solas con el paso del tiempo. */
public class GameEvent {
    public enum Type { EVOLVED, GOT_SICK, CARE_MISTAKE }

    public final Type type;
    public final String fromId;
    public final String toId;

    private GameEvent(Type type, String fromId, String toId) {
        this.type = type;
        this.fromId = fromId;
        this.toId = toId;
    }

    public static GameEvent evolved(String from, String to) {
        return new GameEvent(Type.EVOLVED, from, to);
    }

    public static GameEvent of(Type type) {
        return new GameEvent(type, null, null);
    }
}
