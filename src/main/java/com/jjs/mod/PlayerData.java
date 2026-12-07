package com.jjs.mod;

import net.minecraft.server.level.ServerPlayer;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public final class PlayerData {
    private static final Map<UUID, PlayerData> MAP = new HashMap<>();

    public int tech = -1;
    public float ce;
    public final long[] cd = new long[6];
    public long infinityUntil;
    public long sealedUntil;
    public long bfUntil;
    public long infiniteCeUntil;
    public boolean rct;

    public static PlayerData get(ServerPlayer p) {
        return MAP.computeIfAbsent(p.getUUID(), id -> {
            PlayerData d = new PlayerData();
            d.tech = Techniques.indexOf(p.getPersistentData().getString("jjs_tech"));
            Technique t = d.technique();
            d.ce = t == null ? 0 : t.maxCe;
            return d;
        });
    }

    public static void remove(ServerPlayer p) {
        MAP.remove(p.getUUID());
    }

    public static void clearAll() {
        MAP.clear();
    }

    public Technique technique() {
        return Techniques.get(tech);
    }

    public void resetCombat() {
        for (int i = 0; i < cd.length; i++) cd[i] = 0;
        infinityUntil = 0;
        sealedUntil = 0;
        bfUntil = 0;
        infiniteCeUntil = 0;
        rct = false;
        Technique t = technique();
        ce = t == null ? 0 : t.maxCe;
    }
}
