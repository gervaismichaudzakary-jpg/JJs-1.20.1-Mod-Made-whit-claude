package com.jjs.mod;

/** A playable character. Slots: 0=Z, 1=X, 2=C, 3=V, 4=R (ultimate), 5=B (domain / special). */
public final class Technique {
    public final String id;
    public final String name;
    public final String tagline;
    public final int color;
    public final float maxCe;
    public final float regenMul;
    public final Move[] moves;

    public Technique(String id, String name, String tagline, int color, float maxCe, float regenMul, Move... moves) {
        if (moves.length != 6) throw new IllegalArgumentException("A technique needs exactly 6 moves");
        this.id = id;
        this.name = name;
        this.tagline = tagline;
        this.color = color;
        this.maxCe = maxCe;
        this.regenMul = regenMul;
        this.moves = moves;
    }
}
