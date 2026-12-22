package com.txupivice.game;

import com.txupivice.data.Dex;
import com.txupivice.data.Pet;
import com.txupivice.data.Stats;

import org.json.JSONArray;
import org.json.JSONObject;

import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Códigos para combatir con amigos sin servidor: cada uno comparte su código
 * (WhatsApp, Telegram...) y el otro lo pega para luchar contra su Txupi.
 */
public final class FriendCode {
    private FriendCode() {
    }

    private static final String PREFIX = "TXP1-";
    private static final Pattern PATTERN = Pattern.compile("TXP1-[A-Za-z0-9_\\-]+");

    /** Txupi de un amigo recibido por código. */
    public static class FriendTxupi {
        public final String owner;
        public final String formId;
        public final Stats stats;
        public final int wins;

        FriendTxupi(String owner, String formId, Stats stats, int wins) {
            this.owner = owner;
            this.formId = formId;
            this.stats = stats;
            this.wins = wins;
        }
    }

    public static String encode(String owner, Pet p) {
        try {
            JSONArray s = new JSONArray();
            for (int v : p.stats.toArray()) s.put(v);
            JSONObject o = new JSONObject()
                    .put("o", owner.length() > 20 ? owner.substring(0, 20) : owner)
                    .put("f", p.formId)
                    .put("s", s)
                    .put("w", p.wins);
            byte[] bytes = o.toString().getBytes(StandardCharsets.UTF_8);
            return PREFIX + Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
        } catch (Exception e) {
            throw new IllegalStateException(e);
        }
    }

    /** Busca un código dentro del texto pegado (puede venir con más texto alrededor). */
    public static FriendTxupi decode(String text, Dex dex) {
        try {
            Matcher m = PATTERN.matcher(text.replaceAll("\\s", ""));
            if (!m.find()) return null;
            String payload = m.group().substring(PREFIX.length());
            String json = new String(Base64.getUrlDecoder().decode(payload), StandardCharsets.UTF_8);
            JSONObject o = new JSONObject(json);
            String formId = o.getString("f");
            if (!dex.hasForm(formId) || dex.form(formId).stage == 0) return null;
            JSONArray s = o.getJSONArray("s");
            int[] a = new int[s.length()];
            for (int i = 0; i < a.length; i++) a[i] = s.getInt(i);
            String owner = o.optString("o", "Amigo").trim();
            return new FriendTxupi(owner.isEmpty() ? "Amigo" : owner, formId, Stats.fromArray(a), o.optInt("w"));
        } catch (Exception e) {
            return null;
        }
    }
}
