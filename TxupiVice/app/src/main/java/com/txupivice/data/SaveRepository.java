package com.txupivice.data;

import android.content.Context;
import android.content.SharedPreferences;

import org.json.JSONException;
import org.json.JSONObject;

/** Guarda la partida en SharedPreferences como JSON. */
public class SaveRepository {
    private final SharedPreferences prefs;

    public SaveRepository(Context context) {
        prefs = context.getSharedPreferences("txupivice", Context.MODE_PRIVATE);
    }

    public GameState load() {
        String json = prefs.getString("state", null);
        if (json == null) return new GameState();
        try {
            return GameState.fromJson(new JSONObject(json));
        } catch (JSONException e) {
            return new GameState();
        }
    }

    public void save(GameState s) {
        try {
            prefs.edit().putString("state", s.toJson().toString()).apply();
        } catch (JSONException ignored) {
            // no debería pasar
        }
    }
}
