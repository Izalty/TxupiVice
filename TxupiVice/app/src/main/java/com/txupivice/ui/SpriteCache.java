package com.txupivice.ui;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;

import com.txupivice.data.FormDef;

import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;

/**
 * Carga los sprites desde assets/. Busca, por orden:
 * 1) la ruta "image" del JSON, 2) txupis/&lt;id&gt;.png, 3) .webp, 4) .jpg.
 * Si no encuentra ninguna, devuelve null y se dibuja un Txupi provisional.
 */
public final class SpriteCache {
    private SpriteCache() {
    }

    private static final Map<String, Bitmap> CACHE = new HashMap<>();

    public static Bitmap get(Context context, FormDef form) {
        if (CACHE.containsKey(form.id)) return CACHE.get(form.id);
        Bitmap bmp = load(context, form);
        CACHE.put(form.id, bmp);
        return bmp;
    }

    private static Bitmap load(Context context, FormDef form) {
        String[] candidates = {
                form.image,
                "txupis/" + form.id + ".png",
                "txupis/" + form.id + ".webp",
                "txupis/" + form.id + ".jpg",
        };
        for (String path : candidates) {
            if (path == null) continue;
            try (InputStream in = context.getAssets().open(path)) {
                Bitmap b = BitmapFactory.decodeStream(in);
                if (b != null) return b;
            } catch (Exception ignored) {
                // no existe: probamos la siguiente
            }
        }
        return null;
    }
}
