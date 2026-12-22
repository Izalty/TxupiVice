package com.txupivice.data;

import java.util.List;

/** Una versión concreta de un Txupi (una "forma"): Bebé, Novato, Campeón... */
public class FormDef {
    public final String id;
    public final String lineId;
    public final String name;
    /** 0 Huevo, 1 Bebé, 2 Novato, 3 Campeón, 4 Definitivo. */
    public final int stage;
    /** Estilo del dibujo provisional: egg, baby, rookie, power, speed, mind, dark, titan, bolt, genius, chaos, lazy. */
    public final String variant;
    /** Color ARGB. */
    public final int color;
    public final String attack;
    public final String description;
    /** Ruta de la imagen dentro de assets/ (opcional). */
    public final String image;
    /** Stats que gana al evolucionar a esta forma. */
    public final Stats bonus;
    public final List<Evolution> evolutions;

    public FormDef(String id, String lineId, String name, int stage, String variant, int color,
                   String attack, String description, String image, Stats bonus, List<Evolution> evolutions) {
        this.id = id;
        this.lineId = lineId;
        this.name = name;
        this.stage = stage;
        this.variant = variant;
        this.color = color;
        this.attack = attack;
        this.description = description;
        this.image = image;
        this.bonus = bonus;
        this.evolutions = evolutions;
    }

    public static final String[] STAGE_NAMES = {"Huevo", "Bebé", "Novato", "Campeón", "Definitivo"};

    public static String stageName(int stage) {
        return stage >= 0 && stage < STAGE_NAMES.length ? STAGE_NAMES[stage] : "?";
    }

    public String stageName() {
        return stageName(stage);
    }
}
