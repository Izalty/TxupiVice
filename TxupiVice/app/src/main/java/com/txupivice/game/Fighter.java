package com.txupivice.game;

import com.txupivice.data.Stats;

/** Un Txupi dentro de un combate. */
public class Fighter {
    public final String name;
    public final String owner;
    public final String formId;
    public final int stage;
    public final Stats stats;
    public final int maxHp;
    public final String attackName;
    public int hp;
    public int charge;

    public Fighter(String name, String owner, String formId, int stage, Stats stats, int maxHp, String attackName) {
        this.name = name;
        this.owner = owner;
        this.formId = formId;
        this.stage = stage;
        this.stats = stats;
        this.maxHp = maxHp;
        this.hp = maxHp;
        this.attackName = attackName;
    }
}
