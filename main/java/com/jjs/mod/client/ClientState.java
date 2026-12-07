package com.jjs.mod.client;

import com.jjs.mod.Anim;
import net.minecraft.client.Minecraft;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/** Client-side mirror of the server state + active animations / screen effects. */
public final class ClientState {
    private ClientState() {}

    public static int tech = -1;
    public static float ce;
    public static float maxCe;
    public static final float[] cd = new float[6];
    public static boolean rct;

    public static int flashArgb;
    public static int flashTicks;
    public static int flashTotal;
    public static float shake;
    public static int shakeTicks;
    public static int shakeTotal;
    public static float fov;
    public static long age;

    public static final Map<UUID, Active> anims = new HashMap<>();

    public static final class Active {
        public final Anim anim;
        public final long start;
        public final int duration;

        public Active(Anim anim, long start, int duration) {
            this.anim = anim;
            this.start = start;
            this.duration = duration;
        }
    }

    public static void onState(int t, float newCe, float newMax, int[] cds, boolean newRct) {
        tech = t;
        ce = newCe;
        maxCe = newMax;
        for (int i = 0; i < 6; i++) cd[i] = cds[i];
        rct = newRct;
    }

    public static void onAnim(UUID id, int anim, int duration) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) return;
        anims.put(id, new Active(Anim.byId(anim), mc.level.getGameTime(), Math.max(1, duration)));
    }

    public static void onFx(int argb, int fTicks, float newShake, int sTicks, float newFov) {
        if (fTicks > 0) {
            flashArgb = argb;
            flashTicks = fTicks;
            flashTotal = fTicks;
        }
        if (sTicks > 0) {
            shake = newShake;
            shakeTicks = sTicks;
            shakeTotal = sTicks;
            fov = newFov;
        }
    }

    public static void tick() {
        age++;
        for (int i = 0; i < 6; i++) if (cd[i] > 0) cd[i] = Math.max(0f, cd[i] - 1f);
        if (flashTicks > 0) flashTicks--;
        if (shakeTicks > 0) shakeTicks--;
        Minecraft mc = Minecraft.getInstance();
        if (mc.level != null) {
            long now = mc.level.getGameTime();
            anims.values().removeIf(a -> now > a.start + a.duration + 1);
        }
    }

    public static void clear() {
        tech = -1;
        ce = 0;
        maxCe = 0;
        rct = false;
        flashTicks = 0;
        shakeTicks = 0;
        anims.clear();
        for (int i = 0; i < 6; i++) cd[i] = 0;
    }
}
