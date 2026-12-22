package com.txupivice.data;

/** Una línea evolutiva = el Txupi de un amigo. */
public class LineDef {
    public final String id;
    public final String name;
    public final String friend;
    public final int color;
    public final String description;
    public final String eggFormId;

    public LineDef(String id, String name, String friend, int color, String description, String eggFormId) {
        this.id = id;
        this.name = name;
        this.friend = friend;
        this.color = color;
        this.description = description;
        this.eggFormId = eggFormId;
    }
}
