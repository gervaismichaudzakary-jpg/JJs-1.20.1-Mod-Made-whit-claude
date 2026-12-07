package com.jjs.mod;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

public final class AbilityManager {
    private AbilityManager() {}

    public static void use(ServerPlayer p, int slot) {
        if (!p.isAlive() || p.isSpectator() || slot < 0 || slot > 5) return;
        PlayerData d = PlayerData.get(p);
        Technique t = d.technique();
        if (t == null) {
            Fx.actionbar(p, "Pick a technique first: press H, use the Cursed Tome, or /jjs set <name>");
            return;
        }
        long now = p.serverLevel().getGameTime();
        if (d.sealedUntil > now) {
            Fx.actionbar(p, "Your technique is sealed!");
            return;
        }
        if (d.cd[slot] > now) return;
        Move m = t.moves[slot];
        boolean free = m.cost() <= 0 || t.maxCe <= 0 || d.infiniteCeUntil > now;
        if (!free && d.ce < m.cost()) {
            Fx.actionbar(p, "Not enough cursed energy");
            return;
        }
        boolean ok;
        try {
            ok = m.action().test(p);
        } catch (Exception ex) {
            JJSMod.LOGGER.error("JJS ability failed: " + m.name(), ex);
            ok = false;
        }
        if (!ok) return;
        if (!free) d.ce -= m.cost();
        d.cd[slot] = now + m.cooldown();
        Fx.anim(p, m.anim(), m.animTicks());
        sync(p, d);
    }

    public static void toggleRct(ServerPlayer p) {
        PlayerData d = PlayerData.get(p);
        Technique t = d.technique();
        if (t == null) return;
        if (t.maxCe <= 0) {
            Fx.actionbar(p, "Heavenly Restriction: no cursed energy, no reversal");
            return;
        }
        d.rct = !d.rct;
        if (d.rct) Fx.anim(p, Anim.HEAL, 20);
        Fx.actionbar(p, d.rct ? "Reverse Cursed Technique: ON" : "Reverse Cursed Technique: OFF");
        sync(p, d);
    }

    public static void select(ServerPlayer p, int index) {
        Technique t = Techniques.get(index);
        if (t == null) return;
        PlayerData d = PlayerData.get(p);
        d.tech = index;
        d.resetCombat();
        p.getPersistentData().putString("jjs_tech", t.id);
        p.sendSystemMessage(Component.literal("Technique: " + t.name + " (" + t.tagline + ")"));
        sync(p, d);
    }

    public static void sync(ServerPlayer p, PlayerData d) {
        long now = p.serverLevel().getGameTime();
        int[] cd = new int[6];
        for (int i = 0; i < 6; i++) cd[i] = (int) Math.max(0, d.cd[i] - now);
        Technique t = d.technique();
        Net.sendState(p, d.tech, d.ce, t == null ? 0 : t.maxCe, cd, d.rct);
    }
}
