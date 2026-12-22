package com.txupivice.data;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/** Todo lo que se guarda en el móvil. */
public class GameState {
    public Pet pet;                       // null = toca elegir huevo
    public long lastUpdate = System.currentTimeMillis();
    public long carryMs = 0;              // milisegundos de juego que sobran del último minuto
    public int timeScale = 1;             // x1 = tiempo real
    public Set<String> discovered = new LinkedHashSet<>();
    public String playerName = "Domador";
    public int generation = 0;
    public List<String> hallOfFame = new ArrayList<>();

    public JSONObject toJson() throws JSONException {
        return new JSONObject()
                .put("pet", pet != null ? pet.toJson() : JSONObject.NULL)
                .put("lastUpdate", lastUpdate)
                .put("carryMs", carryMs)
                .put("timeScale", timeScale)
                .put("discovered", new JSONArray(discovered))
                .put("playerName", playerName)
                .put("generation", generation)
                .put("hallOfFame", new JSONArray(hallOfFame));
    }

    public static GameState fromJson(JSONObject o) throws JSONException {
        GameState s = new GameState();
        JSONObject p = o.optJSONObject("pet");
        s.pet = p != null ? Pet.fromJson(p) : null;
        s.lastUpdate = o.optLong("lastUpdate", System.currentTimeMillis());
        s.carryMs = o.optLong("carryMs");
        s.timeScale = Math.max(1, o.optInt("timeScale", 1));
        JSONArray d = o.optJSONArray("discovered");
        if (d != null) for (int i = 0; i < d.length(); i++) s.discovered.add(d.getString(i));
        s.playerName = o.optString("playerName", "Domador");
        s.generation = o.optInt("generation");
        JSONArray h = o.optJSONArray("hallOfFame");
        if (h != null) for (int i = 0; i < h.length(); i++) s.hallOfFame.add(h.getString(i));
        return s;
    }
}
