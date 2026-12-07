package com.jjs.mod;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Random;
import java.util.function.Consumer;
import java.util.function.IntConsumer;

/** Shared helpers: scheduler, particles, targeting, damage, movement, domains. Server side only. */
public final class Fx {
    private Fx() {}

    public static final Random RNG = new Random();
    /** True while an ability is dealing damage (so it cannot also roll a Black Flash). */
    public static boolean inAbility = false;

    // ------------------------------------------------------------------ scheduler

    private static final class Task {
        int delay;
        final Runnable run;

        Task(int delay, Runnable run) {
            this.delay = delay;
            this.run = run;
        }
    }

    private static final List<Task> TASKS = new ArrayList<>();

    /** Runs immediately when delay <= 0, otherwise after that many server ticks. */
    public static void schedule(int delay, Runnable r) {
        if (delay <= 0) {
            r.run();
            return;
        }
        TASKS.add(new Task(delay, r));
    }

    public static void tick() {
        if (TASKS.isEmpty()) return;
        List<Runnable> due = new ArrayList<>();
        Iterator<Task> it = TASKS.iterator();
        while (it.hasNext()) {
            Task t = it.next();
            if (--t.delay <= 0) {
                due.add(t.run);
                it.remove();
            }
        }
        for (Runnable r : due) {
            try {
                r.run();
            } catch (Exception ex) {
                JJSMod.LOGGER.error("JJS scheduled task failed", ex);
            }
        }
    }

    public static void clear() {
        TASKS.clear();
    }

    /** Calls body(0..times-1), one call every `period` ticks (the first call happens immediately). */
    public static void repeat(int period, int times, IntConsumer body) {
        for (int i = 0; i < times; i++) {
            final int idx = i;
            schedule(i * period, () -> body.accept(idx));
        }
    }

    // ------------------------------------------------------------------ messages / small utils

    public static void actionbar(ServerPlayer p, String s) {
        p.displayClientMessage(Component.literal(s), true);
    }

    public static void actionbar(ServerPlayer p, Component c) {
        p.displayClientMessage(c, true);
    }

    public static boolean fail(ServerPlayer p, String msg) {
        actionbar(p, msg);
        return false;
    }

    public static boolean noTarget(ServerPlayer p) {
        return fail(p, "No target in sight");
    }

    public static void anim(ServerPlayer p, Anim a, int ticks) {
        Net.sendAnim(p, a, ticks);
    }

    public static void effect(LivingEntity e, MobEffect m, int dur, int amp) {
        e.addEffect(new MobEffectInstance(m, dur, amp));
    }

    public static void sound(ServerLevel lv, Vec3 c, SoundEvent ev, float vol, float pitch) {
        lv.playSound(null, c.x, c.y, c.z, ev, SoundSource.PLAYERS, vol, pitch);
    }

    public static Vec3 randomIn(Vec3 c, double r) {
        for (int i = 0; i < 8; i++) {
            double x = (RNG.nextDouble() * 2 - 1) * r;
            double y = (RNG.nextDouble() * 2 - 1) * r;
            double z = (RNG.nextDouble() * 2 - 1) * r;
            if (x * x + y * y + z * z <= r * r) return c.add(x, y, z);
        }
        return c;
    }

    public static Vec3 flatLook(ServerPlayer p) {
        Vec3 l = p.getLookAngle();
        Vec3 f = new Vec3(l.x, 0, l.z);
        return f.lengthSqr() < 1e-6 ? new Vec3(0, 0, 1) : f.normalize();
    }

    public static Vec3 rightOf(Vec3 dir) {
        Vec3 r = dir.cross(new Vec3(0, 1, 0));
        return r.lengthSqr() < 1e-6 ? new Vec3(1, 0, 0) : r.normalize();
    }

    // ------------------------------------------------------------------ particles

    public static DustParticleOptions dust(int rgb, float size) {
        return new DustParticleOptions(
                new Vector3f(((rgb >> 16) & 255) / 255f, ((rgb >> 8) & 255) / 255f, (rgb & 255) / 255f), size);
    }

    public static void spawn(ServerLevel lv, ParticleOptions o, Vec3 p, int count, double spread, double speed) {
        lv.sendParticles(o, p.x, p.y, p.z, count, spread, spread, spread, speed);
    }

    public static void ringPlane(ServerLevel lv, ParticleOptions o, Vec3 c, Vec3 u, Vec3 v, double r, int pts) {
        for (int i = 0; i < pts; i++) {
            double a = Math.PI * 2 * i / pts;
            spawn(lv, o, c.add(u.scale(Math.cos(a) * r)).add(v.scale(Math.sin(a) * r)), 1, 0, 0);
        }
    }

    public static void ring(ServerLevel lv, ParticleOptions o, Vec3 c, double r, int pts) {
        ringPlane(lv, o, c, new Vec3(1, 0, 0), new Vec3(0, 0, 1), r, pts);
    }

    public static void sphere(ServerLevel lv, ParticleOptions o, Vec3 c, double r, int pts) {
        for (int i = 0; i < pts; i++) {
            double y = 1 - 2.0 * (i + 0.5) / pts;
            double rad = Math.sqrt(Math.max(0, 1 - y * y));
            double th = i * 2.399963;
            spawn(lv, o, c.add(Math.cos(th) * rad * r, y * r, Math.sin(th) * rad * r), 1, 0, 0);
        }
    }

    public static void particleLine(ServerLevel lv, ParticleOptions o, Vec3 a, Vec3 b, double step) {
        Vec3 d = b.subtract(a);
        double len = d.length();
        if (len < 1e-4) return;
        Vec3 n = d.scale(1.0 / len);
        for (double t = 0; t <= len; t += step) spawn(lv, o, a.add(n.scale(t)), 1, 0, 0);
    }

    // ------------------------------------------------------------------ targeting

    public static boolean isAlly(Entity owner, Entity e) {
        return e instanceof TamableAnimal t && owner instanceof LivingEntity o && t.isOwnedBy(o);
    }

    public static AABB box(Vec3 c, double r) {
        return new AABB(c.x - r, c.y - r, c.z - r, c.x + r, c.y + r, c.z + r);
    }

    public static List<LivingEntity> near(ServerLevel lv, Vec3 c, double r, Entity except) {
        return lv.getEntitiesOfClass(LivingEntity.class, box(c, r),
                e -> e != except && e.isAlive() && !e.isSpectator() && !isAlly(except, e)
                        && e.position().add(0, e.getBbHeight() * 0.5, 0).distanceToSqr(c) <= r * r);
    }

    public static LivingEntity hitAt(ServerLevel lv, Vec3 pos, double r, Entity except) {
        List<LivingEntity> l = lv.getEntitiesOfClass(LivingEntity.class, box(pos, r),
                e -> e != except && e.isAlive() && !e.isSpectator() && !isAlly(except, e));
        return l.isEmpty() ? null : l.get(0);
    }

    public static List<LivingEntity> along(ServerPlayer p, Vec3 a, Vec3 b, double w) {
        AABB area = new AABB(a, b).inflate(w + 1);
        return p.serverLevel().getEntitiesOfClass(LivingEntity.class, area,
                e -> e != p && e.isAlive() && !e.isSpectator() && !isAlly(p, e)
                        && e.getBoundingBox().inflate(w).clip(a, b).isPresent());
    }

    public static Vec3 rayEnd(ServerPlayer p, double range) {
        Vec3 eye = p.getEyePosition();
        Vec3 dir = p.getLookAngle();
        Vec3 end = eye.add(dir.scale(range));
        BlockHitResult r = p.serverLevel().clip(
                new ClipContext(eye, end, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, p));
        return r.getType() == HitResult.Type.MISS ? end : r.getLocation().subtract(dir.scale(0.3));
    }

    public static LivingEntity target(ServerPlayer p, double range) {
        Vec3 eye = p.getEyePosition();
        Vec3 end = rayEnd(p, range);
        LivingEntity best = null;
        double bd = Double.MAX_VALUE;
        for (LivingEntity e : along(p, eye, end, 0.45)) {
            double d = e.distanceToSqr(p);
            if (d < bd) {
                bd = d;
                best = e;
            }
        }
        return best;
    }

    public static LivingEntity nearest(ServerPlayer p, double r) {
        LivingEntity best = null;
        double bd = Double.MAX_VALUE;
        for (LivingEntity e : near(p.serverLevel(), p.position(), r, p)) {
            double d = e.distanceToSqr(p);
            if (d < bd) {
                bd = d;
                best = e;
            }
        }
        return best;
    }

    public static LivingEntity targetOrNearest(ServerPlayer p, double r) {
        LivingEntity t = target(p, r);
        return t != null ? t : nearest(p, r);
    }

    // ------------------------------------------------------------------ damage / movement

    public static void hurt(ServerPlayer src, LivingEntity t, float dmg) {
        t.invulnerableTime = 0;
        boolean prev = inAbility;
        inAbility = true;
        try {
            t.hurt(src.damageSources().playerAttack(src), dmg);
        } finally {
            inAbility = prev;
        }
    }

    public static void knock(LivingEntity e, Vec3 dir, double s, double up) {
        Vec3 d = new Vec3(dir.x, 0, dir.z);
        if (d.lengthSqr() > 1e-6) d = d.normalize().scale(s);
        e.setDeltaMovement(d.x, up, d.z);
        e.hurtMarked = true;
    }

    public static void pull(LivingEntity e, Vec3 to, double max) {
        Vec3 d = to.subtract(e.position().add(0, e.getBbHeight() * 0.5, 0));
        double len = d.length();
        if (len < 0.2) return;
        e.setDeltaMovement(d.scale(Math.min(max, len * 0.5) / len));
        e.hurtMarked = true;
    }

    public static void tp(Entity e, Vec3 pos) {
        if (e instanceof ServerPlayer sp) {
            sp.connection.teleport(pos.x, pos.y, pos.z, sp.getYRot(), sp.getXRot());
        } else {
            e.moveTo(pos.x, pos.y, pos.z, e.getYRot(), e.getXRot());
            e.setDeltaMovement(Vec3.ZERO);
        }
    }

    /** Furthest collision-free feet position along dir (never through walls). */
    public static Vec3 blinkPoint(ServerPlayer p, Vec3 dir, double dist) {
        ServerLevel lv = p.serverLevel();
        Vec3 eye = p.getEyePosition();
        BlockHitResult r = lv.clip(new ClipContext(eye, eye.add(dir.scale(dist)),
                ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, p));
        double d = r.getType() == HitResult.Type.MISS ? dist : Math.max(0, eye.distanceTo(r.getLocation()) - 0.7);
        for (; d > 0; d -= 0.5) {
            if (lv.noCollision(p, p.getBoundingBox().move(dir.scale(d)))) return p.position().add(dir.scale(d));
        }
        return p.position();
    }

    /** Teleport next to the target (at the given angle) and face it. */
    public static void rushAround(ServerPlayer p, LivingEntity t, double gap, double ang) {
        ServerLevel lv = p.serverLevel();
        Vec3 dest = t.position().add(Math.cos(ang) * gap, 0, Math.sin(ang) * gap);
        if (!lv.noCollision(p, p.getBoundingBox().move(dest.subtract(p.position())))) dest = p.position();
        Vec3 face = t.position().subtract(dest);
        float yaw = (float) (Mth.atan2(-face.x, face.z) * 57.2957763671875);
        p.connection.teleport(dest.x, dest.y, dest.z, yaw, 0f);
    }

    /** Velocity dash for `ticks` ticks; `each` runs every tick (hit detection, particles...). */
    public static void dash(ServerPlayer p, Vec3 dir, double speed, int ticks, Consumer<ServerPlayer> each) {
        repeat(1, ticks, i -> {
            if (!p.isAlive()) return;
            p.setDeltaMovement(dir.x * speed, dir.y * speed + 0.03, dir.z * speed);
            p.hurtMarked = true;
            p.fallDistance = 0;
            if (each != null) each.accept(p);
        });
    }

    /** Flying projectile simulated server side. onHit also fires when it runs out of range. */
    public static void projectile(ServerPlayer p, Vec3 start, Vec3 dir, double speed, int maxTicks,
                                  Consumer<Vec3> trail, Consumer<Vec3> onHit) {
        Vec3[] pos = {start};
        int[] t = {0};
        Runnable[] step = new Runnable[1];
        step[0] = () -> {
            ServerLevel lv = p.serverLevel();
            Vec3 next = pos[0].add(dir.scale(speed));
            BlockHitResult br = lv.clip(new ClipContext(pos[0], next,
                    ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, p));
            boolean hit = br.getType() != HitResult.Type.MISS;
            Vec3 end = hit ? br.getLocation() : next;
            if (!hit && hitAt(lv, end, 0.9, p) != null) hit = true;
            trail.accept(end);
            pos[0] = end;
            if (hit) {
                onHit.accept(end);
                return;
            }
            if (++t[0] < maxTicks) schedule(1, step[0]);
            else onHit.accept(end);
        };
        step[0].run();
    }

    /** Sequence of teleporting hits on one target (Black Flash combos, Overtime...). */
    public static void barrage(ServerPlayer p, LivingEntity t, int hits, int interval, float base, float inc,
                               boolean blackFlash, double finalRadius, float finalDmg) {
        repeat(interval, hits, i -> {
            if (!p.isAlive() || !t.isAlive()) return;
            anim(p, i % 2 == 0 ? Anim.PUNCH : Anim.SPIN, interval);
            rushAround(p, t, 1.6, RNG.nextDouble() * Math.PI * 2);
            p.swing(InteractionHand.MAIN_HAND, true);
            hurt(p, t, base + inc * i);
            if (blackFlash) {
                blackFlashFx(p, t);
            } else {
                Vec3 c = t.position().add(0, t.getBbHeight() * 0.5, 0);
                spawn(p.serverLevel(), ParticleTypes.CRIT, c, 20, 0.5, 0.4);
                sound(p.serverLevel(), c, SoundEvents.PLAYER_ATTACK_STRONG, 1.3f, 0.8f);
            }
            knock(t, t.position().subtract(p.position()), 0.5, 0.15);
            if (i == hits - 1 && finalDmg > 0) {
                blast(p, t.position().add(0, 1, 0), finalRadius, finalDmg, 2.0, false);
            }
        });
    }

    public static void blast(ServerPlayer p, Vec3 c, double r, float dmg, double knock, boolean carveBlocks) {
        ServerLevel lv = p.serverLevel();
        spawn(lv, ParticleTypes.EXPLOSION, c, Math.max(1, (int) r), r * 0.4, 0);
        sound(lv, c, SoundEvents.GENERIC_EXPLODE, 1.6f, 0.9f);
        for (LivingEntity e : near(lv, c, r, p)) {
            hurt(p, e, dmg);
            knock(e, e.position().subtract(c), knock, 0.45);
        }
        if (carveBlocks) carve(lv, c, r * 0.6);
    }

    public static void blackFlashFx(ServerPlayer p, LivingEntity t) {
        ServerLevel lv = p.serverLevel();
        Vec3 c = t.position().add(0, t.getBbHeight() * 0.5, 0);
        spawn(lv, ParticleTypes.ELECTRIC_SPARK, c, 40, 0.7, 0.6);
        spawn(lv, dust(0x0A0A0A, 2.2f), c, 30, 0.7, 0);
        spawn(lv, dust(0xFF1030, 1.6f), c, 25, 0.8, 0);
        spawn(lv, ParticleTypes.CRIT, c, 20, 0.5, 0.5);
        sound(lv, c, SoundEvents.LIGHTNING_BOLT_IMPACT, 1.2f, 1.9f);
        sound(lv, c, SoundEvents.PLAYER_ATTACK_CRIT, 1.5f, 0.6f);
        Net.fx(p, 0xBB000000, 5, 0.9f, 10, 0f);
        actionbar(p, Component.literal("BLACK FLASH!").withStyle(ChatFormatting.DARK_RED, ChatFormatting.BOLD));
    }

    // ------------------------------------------------------------------ blocks

    public static void breakBlock(ServerLevel lv, BlockPos pos) {
        if (!JJSConfig.BLOCK_DAMAGE.get()) return;
        BlockState s = lv.getBlockState(pos);
        if (s.isAir()) return;
        float h = s.getDestroySpeed(lv, pos);
        if (h < 0 || h > 60) return;
        lv.setBlock(pos, Blocks.AIR.defaultBlockState(), 2);
    }

    public static void carve(ServerLevel lv, Vec3 c, double r) {
        if (!JJSConfig.BLOCK_DAMAGE.get()) return;
        int ir = (int) Math.ceil(r);
        BlockPos o = BlockPos.containing(c);
        for (int x = -ir; x <= ir; x++) {
            for (int y = -ir; y <= ir; y++) {
                for (int z = -ir; z <= ir; z++) {
                    if (x * x + y * y + z * z > r * r) continue;
                    breakBlock(lv, o.offset(x, y, z));
                }
            }
        }
    }

    // ------------------------------------------------------------------ domains

    /**
     * Domain expansion: a growing particle sphere around the caster. `victim` is called every `period`
     * ticks for each living entity inside (the caster excluded).
     */
    public static void domain(ServerPlayer p, double r, int ticks, int period, int c1, int c2, int flashArgb,
                              Consumer<LivingEntity> victim) {
        ServerLevel lv = p.serverLevel();
        Vec3 c = p.position().add(0, 1, 0);
        sound(lv, c, SoundEvents.END_PORTAL_SPAWN, 2f, 0.7f);
        sound(lv, c, SoundEvents.ENDER_DRAGON_GROWL, 1.5f, 0.6f);
        double reach = r * 1.6;
        for (ServerPlayer sp : lv.players()) {
            if (sp.distanceToSqr(c) < reach * reach) Net.fx(sp, flashArgb, 30, 0.4f, 40, 0f);
        }
        repeat(period, Math.max(1, ticks / period), i -> {
            if (!p.isAlive()) return;
            double grow = Math.min(1.0, (i + 1) * period / 20.0);
            double rr = r * grow;
            sphere(lv, dust(c1, 2.2f), c, rr, 90);
            sphere(lv, dust(c2, 1.6f), c, rr * 0.96, 50);
            ring(lv, dust(c2, 1.4f), c.add(0, -0.9, 0), rr, 48);
            for (LivingEntity e : near(lv, c, rr, p)) victim.accept(e);
        });
        schedule(ticks, () -> sound(lv, c, SoundEvents.BEACON_DEACTIVATE, 2f, 0.8f));
    }
}
