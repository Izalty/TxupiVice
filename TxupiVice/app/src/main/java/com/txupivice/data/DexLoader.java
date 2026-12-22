package com.txupivice.data;

import android.content.Context;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Lee assets/txupis.json y construye la Txupidex. */
public final class DexLoader {
    private DexLoader() {
    }

    public static Dex load(Context context) {
        try (InputStream in = context.getAssets().open("txupis.json")) {
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            byte[] buf = new byte[8192];
            int n;
            while ((n = in.read(buf)) > 0) out.write(buf, 0, n);
            return parse(out.toString(StandardCharsets.UTF_8.name()));
        } catch (IOException | JSONException e) {
            throw new IllegalStateException("No se pudo leer txupis.json: " + e.getMessage(), e);
        }
    }

    public static Dex parse(String text) throws JSONException {
        JSONObject root = new JSONObject(text);
        int[] stageMinutes = {1, 20, 360, 1440};
        JSONArray sm = root.optJSONArray("stageMinutes");
        if (sm != null) {
            stageMinutes = new int[sm.length()];
            for (int i = 0; i < sm.length(); i++) stageMinutes[i] = sm.getInt(i);
        }

        List<LineDef> lines = new ArrayList<>();
        Map<String, FormDef> forms = new LinkedHashMap<>();
        JSONArray arr = root.getJSONArray("lines");
        for (int i = 0; i < arr.length(); i++) {
            JSONObject l = arr.getJSONObject(i);
            String lineId = l.getString("id");
            int lineColor = parseColor(l.optString("color", "#FF9800"));
            JSONArray fa = l.getJSONArray("forms");
            String eggId = null;
            for (int j = 0; j < fa.length(); j++) {
                JSONObject f = fa.getJSONObject(j);
                int stage = Math.max(0, Math.min(4, f.getInt("stage")));
                String image = f.optString("image", "");
                FormDef form = new FormDef(
                        f.getString("id"),
                        lineId,
                        f.getString("name"),
                        stage,
                        f.optString("variant", defaultVariant(stage)),
                        f.has("color") ? parseColor(f.getString("color")) : lineColor,
                        f.optString("attack", "Placaje"),
                        f.optString("description", ""),
                        image.trim().isEmpty() ? null : image,
                        parseStats(f.optJSONObject("bonus")),
                        parseEvolutions(f.optJSONArray("evolutions")));
                if (forms.containsKey(form.id)) throw new JSONException("Id de forma repetido: " + form.id);
                forms.put(form.id, form);
                if (stage == 0 && eggId == null) eggId = form.id;
            }
            if (eggId == null) throw new JSONException("La línea " + lineId + " no tiene huevo (stage 0)");
            lines.add(new LineDef(lineId, l.getString("name"), l.optString("friend", ""), lineColor,
                    l.optString("description", ""), eggId));
        }
        return new Dex(lines, forms, stageMinutes);
    }

    private static String defaultVariant(int stage) {
        switch (stage) {
            case 0: return "egg";
            case 1: return "baby";
            case 2: return "rookie";
            case 3: return "power";
            default: return "titan";
        }
    }

    /** "#RRGGBB" o "#AARRGGBB" a entero ARGB (sin usar android.graphics, para poder testear). */
    public static int parseColor(String s) {
        String hex = s.trim().replace("#", "");
        long v = Long.parseLong(hex, 16);
        if (hex.length() <= 6) v |= 0xFF000000L;
        return (int) v;
    }

    private static Stats parseStats(JSONObject o) {
        if (o == null) return new Stats();
        return new Stats(o.optInt("fuerza"), o.optInt("defensa"), o.optInt("velocidad"), o.optInt("mente"));
    }

    private static Map<String, Integer> parseIntMap(JSONObject o) throws JSONException {
        if (o == null) return Collections.emptyMap();
        Map<String, Integer> m = new LinkedHashMap<>();
        Iterator<String> keys = o.keys();
        while (keys.hasNext()) {
            String k = keys.next();
            m.put(k, o.getInt(k));
        }
        return m;
    }

    private static List<Evolution> parseEvolutions(JSONArray a) throws JSONException {
        List<Evolution> out = new ArrayList<>();
        if (a == null) return out;
        for (int i = 0; i < a.length(); i++) {
            JSONObject e = a.getJSONObject(i);
            List<StatType> dom = new ArrayList<>();
            JSONArray d = e.optJSONArray("dominant");
            if (d != null) {
                for (int k = 0; k < d.length(); k++) {
                    StatType t = StatType.fromKey(d.getString(k));
                    if (t != null) dom.add(t);
                }
            }
            out.add(new Evolution(e.getString("to"),
                    new Requirement(parseIntMap(e.optJSONObject("min")), parseIntMap(e.optJSONObject("max")), dom)));
        }
        return out;
    }
}
