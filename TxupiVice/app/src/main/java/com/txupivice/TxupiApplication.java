package com.txupivice;

import android.app.Application;

/** Mantiene una única partida ({@link Game}) viva mientras la app esté en memoria. */
public class TxupiApplication extends Application {
    private Game game;

    public Game game() {
        if (game == null) game = new Game(this);
        return game;
    }
}
