package com.jjs.mod;

public enum Anim {
    NONE, PUNCH, SLASH, SPIN, BEAM, CHARGE, DASH, LEAP, DOMAIN, GUARD, HEAL, CLAP, STOMP;

    public static Anim byId(int i) {
        Anim[] v = values();
        return i >= 0 && i < v.length ? v[i] : NONE;
    }
}
