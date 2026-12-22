package com.txupivice.data;

/** Una posible evolución: a qué forma y con qué requisitos. */
public class Evolution {
    public final String to;
    public final Requirement requirement;

    public Evolution(String to, Requirement requirement) {
        this.to = to;
        this.requirement = requirement;
    }
}
