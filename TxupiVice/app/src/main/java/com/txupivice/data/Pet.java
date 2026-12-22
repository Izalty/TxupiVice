package com.txupivice.data;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

/** El Txupi que estás criando. Los tiempos van en minutos de juego. */
public class Pet {
    public String lineId;
    public String formId;
    public Stats stats = new Stats();
    public int hunger = 4;        // 0..4 corazones
    public int happy = 4;         // 0..4 corazones
    public int energy = 0;
    public int weight = 5;        // gramos
    public int poop = 0;          // 0..4
    public int dirtyMin = 0;      // minutos con caca sin limpiar
    public boolean sick = false;
    public boolean asleep = false; // luz apagada
    public int careMistakes = 0;
    public int wins = 0;
    public int battles = 0;
    public int trainings = 0;
    public long ageMin = 0;
    public long stageMin = 0;
    public long callSince = -1;     // edad a la que empezó a "llamar" (necesita algo); -1 = no llama
    public long lastPenaltyMin = -1;

    public Pet(String lineId, String formId) {
        this.lineId = lineId;
        this.formId = formId;
    }

    public boolean isCalling() {
        return callSince >= 0;
    }

    public JSONObject toJson() throws JSONException {
        JSONArray s = new JSONArray();
        for (int v : stats.toArray()) s.put(v);
        return new JSONObject()
                .put("lineId", lineId).put("formId", formId).put("stats", s)
                .put("hunger", hunger).put("happy", happy).put("energy", energy).put("weight", weight)
                .put("poop", poop).put("dirtyMin", dirtyMin).put("sick", sick).put("asleep", asleep)
                .put("careMistakes", careMistakes).put("wins", wins).put("battles", battles)
                .put("trainings", trainings).put("ageMin", ageMin).put("stageMin", stageMin)
                .put("callSince", callSince).put("lastPenaltyMin", lastPenaltyMin);
    }

    public static Pet fromJson(JSONObject o) throws JSONException {
        Pet p = new Pet(o.getString("lineId"), o.getString("formId"));
        JSONArray s = o.optJSONArray("stats");
        if (s != null) {
            int[] a = new int[s.length()];
            for (int i = 0; i < a.length; i++) a[i] = s.getInt(i);
            p.stats = Stats.fromArray(a);
        }
        p.hunger = o.optInt("hunger", 4);
        p.happy = o.optInt("happy", 4);
        p.energy = o.optInt("energy");
        p.weight = o.optInt("weight", 5);
        p.poop = o.optInt("poop");
        p.dirtyMin = o.optInt("dirtyMin");
        p.sick = o.optBoolean("sick");
        p.asleep = o.optBoolean("asleep");
        p.careMistakes = o.optInt("careMistakes");
        p.wins = o.optInt("wins");
        p.battles = o.optInt("battles");
        p.trainings = o.optInt("trainings");
        p.ageMin = o.optLong("ageMin");
        p.stageMin = o.optLong("stageMin");
        p.callSince = o.optLong("callSince", -1);
        p.lastPenaltyMin = o.optLong("lastPenaltyMin", -1);
        return p;
    }
}
