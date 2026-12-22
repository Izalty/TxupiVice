package com.txupivice.data;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/** La Txupidex: todas las líneas y formas definidas en assets/txupis.json. */
public class Dex {
    public final List<LineDef> lines;
    public final Map<String, FormDef> forms;
    /** Minutos de juego en cada etapa antes de evolucionar: [huevo, bebé, novato, campeón]. */
    public final int[] stageMinutes;

    public Dex(List<LineDef> lines, Map<String, FormDef> forms, int[] stageMinutes) {
        this.lines = lines;
        this.forms = forms;
        this.stageMinutes = stageMinutes;
    }

    public FormDef form(String id) {
        FormDef f = forms.get(id);
        if (f == null) throw new IllegalArgumentException("Forma desconocida: " + id);
        return f;
    }

    public boolean hasForm(String id) {
        return forms.containsKey(id);
    }

    public LineDef line(String id) {
        for (LineDef l : lines) if (l.id.equals(id)) return l;
        return null;
    }

    public List<FormDef> formsOf(String lineId) {
        List<FormDef> out = new ArrayList<>();
        for (FormDef f : forms.values()) if (f.lineId.equals(lineId)) out.add(f);
        out.sort((a, b) -> Integer.compare(a.stage, b.stage));
        return out;
    }
}
