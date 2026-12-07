package com.jjs.mod;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.Wolf;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

/** Every move in the mod. Each returns true when the move was really used. */
public final class Abilities {
    private Abilities() {}

    static final int BLUE = 0x2D7BFF, RED = 0xFF2A2A, PURPLE = 0xB026FF, CRIMSON = 0xB00020, BLACK = 0x101010,
            GOLD = 0xFFD23C, SHADOW = 0x1A1030, WHITE = 0xFFFFFF;

    // =====================================================================================================
    // GOJO - Limitless
    // =====================================================================================================

    static boolean gojoBlue(ServerPlayer p) {
        ServerLevel lv = p.serverLevel();
        Vec3 pt = Fx.rayEnd(p, 16);
        Fx.sound(lv, pt, SoundEvents.WARDEN_SONIC_CHARGE, 1.5f, 1.8f);
        Fx.repeat(2, 20, i -> {
            if (!p.isAlive()) return;
            Fx.sphere(lv, Fx.dust(BLUE, 1.5f), pt, 1.3, 26);
            Fx.spawn(lv, ParticleTypes.REVERSE_PORTAL, pt, 12, 1.2, 0.15);
            for (LivingEntity e : Fx.near(lv, pt, 7, p)) {
                Fx.pull(e, pt, 0.9);
                if (i % 4 == 0) Fx.hurt(p, e, 1.5f);
            }
        });
        Fx.schedule(40, () -> {
            Fx.sphere(lv, Fx.dust(BLUE, 2.0f), pt, 3.5, 70);
            Fx.blast(p, pt, 4, 8, 0.2, false);
        });
        return true;
    }

    static boolean gojoRed(ServerPlayer p) {
        ServerLevel lv = p.serverLevel();
        Vec3 dir = p.getLookAngle();
        Fx.sound(lv, p.position(), SoundEvents.FIRECHARGE_USE, 1.5f, 0.6f);
        Fx.projectile(p, p.getEyePosition().add(dir.scale(1.2)), dir, 1.7, 28,
                pos -> {
                    Fx.spawn(lv, Fx.dust(RED, 1.8f), pos, 5, 0.2, 0);
                    Fx.spawn(lv, ParticleTypes.FLAME, pos, 2, 0.15, 0.02);
                },
                pos -> {
                    Fx.sphere(lv, Fx.dust(RED, 2.2f), pos, 4.5, 90);
                    Fx.spawn(lv, ParticleTypes.EXPLOSION_EMITTER, pos, 1, 0, 0);
                    Fx.blast(p, pos, 5.5, 18, 1.8, true);
                });
        return true;
    }

    static boolean gojoInfinity(ServerPlayer p) {
        ServerLevel lv = p.serverLevel();
        PlayerData d = PlayerData.get(p);
        d.infinityUntil = lv.getGameTime() + 120;
        Fx.sound(lv, p.position(), SoundEvents.BEACON_ACTIVATE, 1.5f, 1.8f);
        Fx.repeat(2, 60, i -> {
            if (!p.isAlive() || d.infinityUntil <= lv.getGameTime()) return;
            Vec3 c = p.position().add(0, 1, 0);
            Fx.sphere(lv, Fx.dust(0x9FD6FF, 0.9f), c, 3.2, 22);
            for (LivingEntity e : Fx.near(lv, c, 3.6, p)) {
                Fx.knock(e, e.position().subtract(p.position()), 0.6, 0.08);
            }
            for (Projectile pr : lv.getEntitiesOfClass(Projectile.class, Fx.box(c, 4.5), x -> x.getOwner() != p)) {
                pr.setDeltaMovement(pr.getDeltaMovement().reverse().scale(0.6));
                pr.hurtMarked = true;
            }
        });
        return true;
    }

    static boolean gojoBlink(ServerPlayer p) {
        ServerLevel lv = p.serverLevel();
        Vec3 from = p.position().add(0, 1, 0);
        Vec3 dest = Fx.blinkPoint(p, p.getLookAngle(), 15);
        Fx.particleLine(lv, Fx.dust(0xBFE6FF, 1f), from, dest.add(0, 1, 0), 0.4);
        Fx.spawn(lv, ParticleTypes.END_ROD, from, 25, 0.5, 0.1);
        Fx.sound(lv, from, SoundEvents.ENDERMAN_TELEPORT, 1f, 1.7f);
        Fx.tp(p, dest);
        p.fallDistance = 0;
        Fx.spawn(lv, ParticleTypes.END_ROD, dest.add(0, 1, 0), 25, 0.5, 0.1);
        return true;
    }

    static boolean gojoPurple(ServerPlayer p) {
        ServerLevel lv = p.serverLevel();
        Net.fx(p, 0, 0, 0.15f, 55, 0.35f);
        Fx.sound(lv, p.position(), SoundEvents.WARDEN_SONIC_CHARGE, 2f, 0.5f);
        Fx.repeat(1, 52, i -> {
            if (!p.isAlive()) return;
            Vec3 look = p.getLookAngle();
            Vec3 right = Fx.rightOf(look);
            Vec3 base = p.getEyePosition().add(look.scale(2.0)).add(0, -0.3, 0);
            double sp = 1.5 * (1 - i / 52.0);
            Fx.sphere(lv, Fx.dust(BLUE, 1.3f), base.add(right.scale(-sp)), 0.4, 10);
            Fx.sphere(lv, Fx.dust(RED, 1.3f), base.add(right.scale(sp)), 0.4, 10);
            if (i > 36) Fx.sphere(lv, Fx.dust(PURPLE, 1.8f), base, 0.3 + (i - 36) * 0.035, 16);
            if (i % 13 == 0) Fx.sound(lv, base, SoundEvents.AMETHYST_BLOCK_CHIME, 2f, 0.5f + i * 0.02f);
        });
        Fx.schedule(52, () -> {
            if (!p.isAlive()) return;
            Fx.anim(p, Anim.BEAM, 26);
            Net.fx(p, 0xAAD9A0FF, 14, 1.2f, 40, 0f);
            Vec3 dir = p.getLookAngle();
            Vec3 start = p.getEyePosition().add(dir.scale(2));
            Fx.sound(lv, start, SoundEvents.WARDEN_SONIC_BOOM, 3f, 0.6f);
            Fx.sound(lv, start, SoundEvents.GENERIC_EXPLODE, 3f, 0.5f);
            Set<UUID> hit = new HashSet<>();
            Fx.repeat(1, 24, i -> {
                Vec3 c = start.add(dir.scale(i * 2.2));
                Fx.sphere(lv, Fx.dust(PURPLE, 2.6f), c, 3.2, 40);
                Fx.sphere(lv, Fx.dust(WHITE, 1.5f), c, 1.8, 20);
                Fx.spawn(lv, ParticleTypes.END_ROD, c, 12, 2.5, 0.2);
                Fx.carve(lv, c, 3.4);
                for (LivingEntity e : Fx.near(lv, c, 4.2, p)) {
                    if (hit.add(e.getUUID())) Fx.hurt(p, e, 55);
                    Fx.knock(e, dir, 1.4, 0.2);
                }
            });
        });
        return true;
    }

    static boolean gojoVoid(ServerPlayer p) {
        ServerLevel lv = p.serverLevel();
        Vec3 c = p.position().add(0, 1, 0);
        Fx.effect(p, MobEffects.DAMAGE_RESISTANCE, 220, 1);
        Fx.domain(p, 16, 200, 10, WHITE, BLUE, 0xFFFFFFFF, e -> {
            Fx.effect(e, MobEffects.MOVEMENT_SLOWDOWN, 30, 7);
            Fx.effect(e, MobEffects.WEAKNESS, 30, 3);
            Fx.effect(e, MobEffects.DIG_SLOWDOWN, 30, 4);
            Fx.effect(e, MobEffects.CONFUSION, 60, 0);
            Fx.effect(e, MobEffects.DARKNESS, 60, 0);
        });
        Fx.repeat(4, 50, i -> Fx.spawn(lv, ParticleTypes.END_ROD, Fx.randomIn(c, 15), 8, 0.6, 0.05));
        return true;
    }

    // =====================================================================================================
    // SUKUNA - Dismantle / Cleave
    // =====================================================================================================

    static boolean sukunaDismantle(ServerPlayer p) {
        ServerLevel lv = p.serverLevel();
        Fx.sound(lv, p.position(), SoundEvents.PLAYER_ATTACK_SWEEP, 2f, 0.6f);
        Fx.repeat(3, 6, i -> {
            if (!p.isAlive()) return;
            Vec3 dir = p.getLookAngle();
            Vec3 right = Fx.rightOf(dir);
            Vec3 a = p.getEyePosition().add(dir.scale(1.5))
                    .add(right.scale((Fx.RNG.nextDouble() - 0.5) * 2))
                    .add(0, Fx.RNG.nextDouble() - 0.7, 0);
            Vec3 b = a.add(dir.scale(22));
            Fx.particleLine(lv, Fx.dust(CRIMSON, 1.1f), a, b, 0.8);
            Fx.particleLine(lv, ParticleTypes.SWEEP_ATTACK, a, b, 3.0);
            for (LivingEntity e : Fx.along(p, a, b, 1.0)) {
                Fx.hurt(p, e, 5f);
                Fx.spawn(lv, ParticleTypes.CRIT, e.position().add(0, 1, 0), 10, 0.4, 0.3);
            }
        });
        return true;
    }

    static boolean sukunaCleave(ServerPlayer p) {
        ServerLevel lv = p.serverLevel();
        LivingEntity t = Fx.target(p, 18);
        if (t == null) return Fx.noTarget(p);
        float dmg = Math.min(80f, 5f + t.getMaxHealth() * 0.25f);
        Vec3 c = t.position().add(0, t.getBbHeight() * 0.5, 0);
        Vec3 right = Fx.rightOf(p.getLookAngle());
        Fx.particleLine(lv, Fx.dust(CRIMSON, 1.4f), c.add(right.scale(-1.4)).add(0, 1.2, 0),
                c.add(right.scale(1.4)).add(0, -1.2, 0), 0.15);
        Fx.particleLine(lv, Fx.dust(BLACK, 1.4f), c.add(right.scale(1.4)).add(0, 1.2, 0),
                c.add(right.scale(-1.4)).add(0, -1.2, 0), 0.15);
        Fx.spawn(lv, ParticleTypes.CRIT, c, 30, 0.6, 0.4);
        Fx.sound(lv, c, SoundEvents.PLAYER_ATTACK_CRIT, 1.5f, 0.7f);
        p.swing(InteractionHand.MAIN_HAND, true);
        Fx.hurt(p, t, dmg);
        return true;
    }

    static boolean sukunaFuga(ServerPlayer p) {
        ServerLevel lv = p.serverLevel();
        Fx.sound(lv, p.position(), SoundEvents.FIRECHARGE_USE, 2f, 0.5f);
        Fx.repeat(1, 16, i -> {
            if (!p.isAlive()) return;
            Vec3 hand = p.getEyePosition().add(p.getLookAngle().scale(1.8)).add(0, -0.4, 0);
            Fx.spawn(lv, ParticleTypes.FLAME, hand, 6, 0.4 - i * 0.02, 0.05);
            Fx.sphere(lv, Fx.dust(0xFF7A00, 1.4f), hand, 0.6, 10);
        });
        Fx.schedule(16, () -> {
            if (!p.isAlive()) return;
            Vec3 dir = p.getLookAngle();
            Fx.sound(lv, p.position(), SoundEvents.GENERIC_EXPLODE, 2f, 1.4f);
            Fx.projectile(p, p.getEyePosition().add(dir.scale(1.5)), dir, 2.4, 25,
                    pos -> {
                        Fx.spawn(lv, ParticleTypes.FLAME, pos, 8, 0.25, 0.03);
                        Fx.spawn(lv, Fx.dust(0xFF7A00, 2f), pos, 4, 0.2, 0);
                        Fx.spawn(lv, ParticleTypes.LAVA, pos, 1, 0.2, 0);
                    },
                    pos -> {
                        Fx.sphere(lv, ParticleTypes.FLAME, pos, 5, 100);
                        Fx.spawn(lv, ParticleTypes.EXPLOSION_EMITTER, pos, 2, 1.5, 0);
                        Fx.blast(p, pos, 6.5, 24, 2.0, true);
                        for (LivingEntity e : Fx.near(lv, pos, 7, p)) e.setSecondsOnFire(8);
                    });
        });
        return true;
    }

    static boolean sukunaDash(ServerPlayer p) {
        ServerLevel lv = p.serverLevel();
        Vec3 look = p.getLookAngle();
        Vec3 dir = new Vec3(look.x, look.y * 0.3, look.z).normalize();
        Set<UUID> hit = new HashSet<>();
        Fx.sound(lv, p.position(), SoundEvents.PLAYER_ATTACK_SWEEP, 2f, 0.8f);
        Fx.dash(p, dir, 2.3, 5, pl -> {
            Vec3 c = pl.position().add(0, 1, 0);
            Fx.spawn(lv, ParticleTypes.SWEEP_ATTACK, c, 2, 0.6, 0);
            Fx.spawn(lv, Fx.dust(CRIMSON, 1.3f), c, 10, 0.5, 0);
            for (LivingEntity e : Fx.near(lv, c, 2.4, pl)) {
                if (hit.add(e.getUUID())) {
                    Fx.hurt(pl, e, 10);
                    Fx.spawn(lv, ParticleTypes.CRIT, e.position().add(0, 1, 0), 15, 0.4, 0.3);
                }
            }
        });
        return true;
    }

    static boolean sukunaWorld(ServerPlayer p) {
        ServerLevel lv = p.serverLevel();
        Vec3 flat = Fx.flatLook(p);
        Vec3 right = Fx.rightOf(flat);
        Vec3 origin = p.position().add(0, 0.2, 0);
        Net.fx(p, 0x66B00020, 25, 0.8f, 35, 0.1f);
        Fx.sound(lv, origin, SoundEvents.ENDER_DRAGON_GROWL, 2f, 1.5f);
        Fx.sound(lv, origin, SoundEvents.PLAYER_ATTACK_SWEEP, 3f, 0.5f);
        Set<UUID> hit = new HashSet<>();
        Fx.repeat(1, 22, i -> {
            Vec3 c = origin.add(flat.scale(2 + i * 2.2));
            for (int w = -7; w <= 7; w++) {
                Vec3 q = c.add(right.scale(w));
                Fx.spawn(lv, Fx.dust(CRIMSON, 1.8f), q.add(0, 1.2, 0), 1, 0.1, 0);
                if (w % 2 == 0) Fx.spawn(lv, ParticleTypes.SWEEP_ATTACK, q.add(0, 1.0, 0), 1, 0.3, 0);
                for (int y = 0; y <= 3; y++) Fx.breakBlock(lv, BlockPos.containing(q.add(0, y, 0)));
            }
            if (i % 4 == 0) Fx.sound(lv, c, SoundEvents.PLAYER_ATTACK_SWEEP, 2f, 0.5f);
            for (LivingEntity e : Fx.near(lv, c.add(0, 1, 0), 8.5, p)) {
                Vec3 rel = e.position().subtract(c);
                if (Math.abs(rel.dot(flat)) < 3.0 && Math.abs(rel.dot(right)) < 8.5 && hit.add(e.getUUID())) {
                    Fx.hurt(p, e, 40);
                    Fx.knock(e, right.scale(rel.dot(right) >= 0 ? 1 : -1), 1.0, 0.4);
                }
            }
        });
        return true;
    }

    static boolean sukunaShrine(ServerPlayer p) {
        ServerLevel lv = p.serverLevel();
        Vec3 c = p.position().add(0, 1, 0);
        Fx.domain(p, 15, 200, 4, CRIMSON, BLACK, 0xCCB00020, e -> {
            if (Fx.RNG.nextInt(10) < 7) {
                Vec3 ec = e.position().add(0, e.getBbHeight() * 0.5, 0);
                Fx.hurt(p, e, 3.5f);
                Fx.spawn(lv, ParticleTypes.SWEEP_ATTACK, ec, 1, 0.5, 0);
                Fx.spawn(lv, Fx.dust(CRIMSON, 1.2f), ec, 8, 0.5, 0);
            }
        });
        Fx.repeat(3, 66, i -> {
            Vec3 a = Fx.randomIn(c, 14);
            Vec3 b = Fx.randomIn(c, 14);
            Fx.particleLine(lv, Fx.dust(CRIMSON, 1.0f), a, b, 0.7);
            if (i % 6 == 0) Fx.sound(lv, a, SoundEvents.PLAYER_ATTACK_SWEEP, 1.2f, 0.6f);
        });
        return true;
    }

    // =====================================================================================================
    // ITADORI - Black Flash
    // =====================================================================================================

    static boolean itadoriDivergent(ServerPlayer p) {
        ServerLevel lv = p.serverLevel();
        LivingEntity t = Fx.targetOrNearest(p, 8);
        if (t == null) return Fx.noTarget(p);
        Fx.rushAround(p, t, 1.5, Math.atan2(p.getZ() - t.getZ(), p.getX() - t.getX()));
        p.swing(InteractionHand.MAIN_HAND, true);
        Fx.hurt(p, t, 7);
        Vec3 hitPos = t.position().add(0, t.getBbHeight() * 0.5, 0);
        Fx.spawn(lv, ParticleTypes.CRIT, hitPos, 20, 0.4, 0.3);
        Fx.sound(lv, hitPos, SoundEvents.PLAYER_ATTACK_STRONG, 1.5f, 1.0f);
        Fx.knock(t, t.position().subtract(p.position()), 0.4, 0.1);
        Fx.schedule(10, () -> {
            if (!t.isAlive()) return;
            Vec3 c = t.position().add(0, t.getBbHeight() * 0.5, 0);
            Fx.hurt(p, t, 8);
            Fx.sphere(lv, Fx.dust(0xFF8A3D, 1.6f), c, 1.2, 30);
            Fx.spawn(lv, ParticleTypes.EXPLOSION, c, 2, 0.3, 0);
            Fx.sound(lv, c, SoundEvents.PLAYER_ATTACK_STRONG, 1.5f, 0.6f);
            Fx.knock(t, t.position().subtract(p.position()), 1.2, 0.3);
        });
        return true;
    }

    static boolean itadoriBlackFlash(ServerPlayer p) {
        LivingEntity t = Fx.target(p, 5.5);
        if (t == null) return Fx.noTarget(p);
        p.swing(InteractionHand.MAIN_HAND, true);
        Fx.hurt(p, t, 20);
        Fx.blackFlashFx(p, t);
        Fx.knock(t, t.position().subtract(p.position()), 1.6, 0.3);
        return true;
    }

    static boolean itadoriKick(ServerPlayer p) {
        ServerLevel lv = p.serverLevel();
        Fx.schedule(5, () -> {
            if (!p.isAlive()) return;
            Vec3 c = p.position().add(0, 1, 0);
            Fx.ring(lv, ParticleTypes.SWEEP_ATTACK, c, 2.6, 8);
            Fx.ring(lv, Fx.dust(0xFF8A3D, 1.3f), c, 3.4, 40);
            Fx.blast(p, p.position(), 4.2, 9, 1.4, false);
        });
        return true;
    }

    static boolean itadoriLeap(ServerPlayer p) {
        ServerLevel lv = p.serverLevel();
        Vec3 look = p.getLookAngle();
        p.setDeltaMovement(look.x * 1.3, 0.95, look.z * 1.3);
        p.hurtMarked = true;
        p.fallDistance = 0;
        Fx.sound(lv, p.position(), SoundEvents.ENDER_DRAGON_FLAP, 1.5f, 1.3f);
        boolean[] landed = {false};
        Fx.repeat(1, 40, i -> {
            if (landed[0] || !p.isAlive()) return;
            p.fallDistance = 0;
            if (i > 6 && p.onGround()) {
                landed[0] = true;
                Fx.ring(lv, ParticleTypes.CLOUD, p.position().add(0, 0.2, 0), 3, 24);
                Fx.blast(p, p.position(), 4.5, 12, 1.4, false);
                Net.fx(p, 0, 0, 0.6f, 10, 0f);
            }
        });
        return true;
    }

    static boolean itadoriBarrage(ServerPlayer p) {
        LivingEntity t = Fx.targetOrNearest(p, 25);
        if (t == null) return Fx.noTarget(p);
        Net.fx(p, 0x55000000, 8, 0.3f, 40, 0f);
        Fx.barrage(p, t, 6, 7, 8f, 3f, true, 6.0, 20f);
        return true;
    }

    static boolean itadoriZone(ServerPlayer p) {
        ServerLevel lv = p.serverLevel();
        PlayerData d = PlayerData.get(p);
        d.bfUntil = lv.getGameTime() + 400;
        Fx.effect(p, MobEffects.DAMAGE_BOOST, 400, 2);
        Fx.effect(p, MobEffects.MOVEMENT_SPEED, 400, 2);
        Fx.effect(p, MobEffects.DAMAGE_RESISTANCE, 400, 0);
        Net.fx(p, 0x88000000, 12, 0.5f, 20, 0f);
        Fx.sphere(lv, Fx.dust(0xFF1030, 1.8f), p.position().add(0, 1, 0), 2.5, 60);
        Fx.sphere(lv, Fx.dust(0x0A0A0A, 1.8f), p.position().add(0, 1, 0), 2.0, 40);
        Fx.sound(lv, p.position(), SoundEvents.LIGHTNING_BOLT_THUNDER, 1.5f, 1.4f);
        Fx.actionbar(p, "In the zone: Black Flash chance up for 20s");
        return true;
    }

    // =====================================================================================================
    // MEGUMI - Ten Shadows
    // =====================================================================================================

    static void summonDogs(ServerPlayer p, int n, int life) {
        ServerLevel lv = p.serverLevel();
        Vec3 f = Fx.flatLook(p);
        Vec3 r = Fx.rightOf(f);
        for (int k = 0; k < n; k++) {
            Wolf w = EntityType.WOLF.create(lv);
            if (w == null) continue;
            double side = n == 1 ? 0 : (k - (n - 1) / 2.0) * 1.6;
            Vec3 pos = p.position().add(f.scale(2)).add(r.scale(side));
            w.moveTo(pos.x, pos.y, pos.z, p.getYRot(), 0);
            w.tame(p);
            w.setCustomName(Component.literal("Divine Dog"));
            w.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, life, 3));
            w.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, life, 2));
            w.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, life, 2));
            lv.addFreshEntity(w);
            Fx.spawn(lv, Fx.dust(SHADOW, 2f), pos.add(0, 0.6, 0), 25, 0.4, 0);
            Fx.schedule(life, () -> {
                if (w.isAlive()) {
                    Fx.spawn(lv, ParticleTypes.SQUID_INK, w.position().add(0, 0.5, 0), 15, 0.4, 0.1);
                    w.discard();
                }
            });
        }
    }

    static boolean megumiDogs(ServerPlayer p) {
        Fx.sound(p.serverLevel(), p.position(), SoundEvents.ENDER_DRAGON_GROWL, 1f, 1.6f);
        summonDogs(p, 2, 600);
        return true;
    }

    static boolean megumiNue(ServerPlayer p) {
        ServerLevel lv = p.serverLevel();
        LivingEntity t = Fx.targetOrNearest(p, 25);
        Vec3 pt = t != null ? t.position() : Fx.rayEnd(p, 20);
        Fx.repeat(5, 3, i -> {
            if (!p.isAlive()) return;
            Vec3 at = pt.add((Fx.RNG.nextDouble() - 0.5) * 2, 0, (Fx.RNG.nextDouble() - 0.5) * 2);
            LightningBolt bolt = EntityType.LIGHTNING_BOLT.create(lv);
            if (bolt != null) {
                bolt.moveTo(at);
                bolt.setVisualOnly(true);
                lv.addFreshEntity(bolt);
            }
            Fx.spawn(lv, ParticleTypes.ELECTRIC_SPARK, at.add(0, 1, 0), 30, 1, 0.4);
            for (LivingEntity e : Fx.near(lv, at, 3.5, p)) Fx.hurt(p, e, 8);
        });
        return true;
    }

    static boolean megumiToad(ServerPlayer p) {
        ServerLevel lv = p.serverLevel();
        LivingEntity t = Fx.target(p, 20);
        if (t == null) return Fx.noTarget(p);
        Fx.effect(t, MobEffects.MOVEMENT_SLOWDOWN, 40, 1);
        Fx.hurt(p, t, 3);
        Fx.repeat(1, 8, i -> {
            if (!t.isAlive() || !p.isAlive()) return;
            Vec3 from = p.position().add(0, 1.3, 0);
            Fx.particleLine(lv, Fx.dust(0xFF7AB0, 1f), from, t.position().add(0, t.getBbHeight() * 0.5, 0), 0.5);
            Fx.pull(t, p.position().add(0, 1, 0), 1.3);
        });
        return true;
    }

    static boolean megumiStep(ServerPlayer p) {
        ServerLevel lv = p.serverLevel();
        LivingEntity t = Fx.targetOrNearest(p, 25);
        Vec3 from = p.position().add(0, 1, 0);
        Fx.spawn(lv, Fx.dust(SHADOW, 2f), from, 30, 0.5, 0);
        Fx.spawn(lv, ParticleTypes.SQUID_INK, from, 20, 0.4, 0.1);
        Fx.sound(lv, from, SoundEvents.ENDERMAN_TELEPORT, 1f, 0.7f);
        if (t == null) {
            Fx.tp(p, Fx.blinkPoint(p, p.getLookAngle(), 10));
        } else {
            Vec3 tl = t.getLookAngle();
            Fx.rushAround(p, t, 1.6, Math.atan2(-tl.z, -tl.x));
            p.swing(InteractionHand.MAIN_HAND, true);
            Fx.hurt(p, t, 6);
            Fx.spawn(lv, ParticleTypes.CRIT, t.position().add(0, 1, 0), 15, 0.4, 0.3);
        }
        Fx.spawn(lv, Fx.dust(SHADOW, 2f), p.position().add(0, 1, 0), 30, 0.5, 0);
        return true;
    }

    static boolean megumiMahoraga(ServerPlayer p) {
        ServerLevel lv = p.serverLevel();
        Fx.effect(p, MobEffects.DAMAGE_RESISTANCE, 240, 2);
        Fx.effect(p, MobEffects.DAMAGE_BOOST, 240, 2);
        Fx.effect(p, MobEffects.REGENERATION, 240, 1);
        Fx.effect(p, MobEffects.MOVEMENT_SPEED, 240, 0);
        Net.fx(p, 0x66101030, 20, 0.6f, 30, 0.1f);
        Fx.sound(lv, p.position(), SoundEvents.WITHER_SPAWN, 1.5f, 0.6f);
        Fx.repeat(2, 120, i -> {
            if (!p.isAlive()) return;
            Vec3 look = Fx.flatLook(p);
            Vec3 right = Fx.rightOf(look);
            Vec3 c = p.position().add(0, 2.4, 0).add(look.scale(-0.5));
            Fx.ringPlane(lv, Fx.dust(GOLD, 1.0f), c, right, new Vec3(0, 1, 0), 1.0, 18);
            for (int k = 0; k < 8; k++) {
                double a = i * 0.35 + k * Math.PI / 4;
                Vec3 spoke = c.add(right.scale(Math.cos(a) * 1.0)).add(0, Math.sin(a) * 1.0, 0);
                Fx.spawn(lv, ParticleTypes.END_ROD, spoke, 1, 0, 0);
            }
            if (i % 10 == 0) {
                Fx.ring(lv, ParticleTypes.SWEEP_ATTACK, p.position().add(0, 1, 0), 3.5, 8);
                for (LivingEntity e : Fx.near(lv, p.position(), 5.5, p)) {
                    Fx.hurt(p, e, 7);
                    Fx.knock(e, e.position().subtract(p.position()), 0.6, 0.2);
                }
                Fx.sound(lv, p.position(), SoundEvents.PLAYER_ATTACK_SWEEP, 1.5f, 0.7f);
            }
        });
        return true;
    }

    static boolean megumiGarden(ServerPlayer p) {
        ServerLevel lv = p.serverLevel();
        Fx.effect(p, MobEffects.MOVEMENT_SPEED, 240, 2);
        Fx.effect(p, MobEffects.DAMAGE_BOOST, 240, 1);
        Fx.domain(p, 13, 220, 5, 0x0B0714, 0x3A1F6B, 0xCC10081C, e -> {
            Fx.effect(e, MobEffects.MOVEMENT_SLOWDOWN, 20, 3);
            Fx.effect(e, MobEffects.WEAKNESS, 20, 1);
            Fx.effect(e, MobEffects.DARKNESS, 40, 0);
            Fx.hurt(p, e, 1.5f);
            Fx.spawn(lv, ParticleTypes.SQUID_INK, e.position().add(0, 0.3, 0), 6, 0.4, 0.05);
        });
        summonDogs(p, 3, 400);
        return true;
    }

    // =====================================================================================================
    // NANAMI - Ratio Technique
    // =====================================================================================================

    static boolean nanamiRatio(ServerPlayer p) {
        ServerLevel lv = p.serverLevel();
        LivingEntity t = Fx.target(p, 6.5);
        if (t == null) return Fx.noTarget(p);
        Vec3 right = Fx.rightOf(p.getLookAngle());
        Vec3 weak = new Vec3(t.getX(), t.getY() + t.getBbHeight() * 0.7, t.getZ());
        Fx.particleLine(lv, Fx.dust(0xFFE070, 1.3f), weak.add(right.scale(-0.9)), weak.add(right.scale(0.9)), 0.12);
        Fx.spawn(lv, ParticleTypes.CRIT, weak, 25, 0.4, 0.3);
        Fx.sound(lv, weak, SoundEvents.PLAYER_ATTACK_CRIT, 1.5f, 0.8f);
        p.swing(InteractionHand.MAIN_HAND, true);
        Fx.hurt(p, t, 14);
        return true;
    }

    static boolean nanamiCollapse(ServerPlayer p) {
        ServerLevel lv = p.serverLevel();
        LivingEntity t = Fx.target(p, 14);
        Vec3 pt = t != null ? t.position() : Fx.rayEnd(p, 14);
        Fx.repeat(2, 6, i -> Fx.spawn(lv, new BlockParticleOption(ParticleTypes.BLOCK, Blocks.STONE.defaultBlockState()),
                pt.add(0, 0.2, 0), 25, 1.5, 0.1));
        Fx.schedule(12, () -> {
            Vec3 c = pt.add(0, 1, 0);
            Fx.sphere(lv, Fx.dust(0xE0C060, 1.8f), c, 3.5, 60);
            Fx.spawn(lv, ParticleTypes.EXPLOSION_EMITTER, c, 1, 0, 0);
            Fx.blast(p, c, 4.5, 15, 1.2, true);
        });
        return true;
    }

    static boolean nanamiCleaver(ServerPlayer p) {
        ServerLevel lv = p.serverLevel();
        Vec3 look = Fx.flatLook(p);
        Vec3 c = p.position().add(0, 1, 0);
        double base = Math.atan2(look.z, look.x);
        Fx.sound(lv, c, SoundEvents.PLAYER_ATTACK_SWEEP, 2f, 0.7f);
        for (int k = -50; k <= 50; k += 10) {
            double a = base + Math.toRadians(k);
            Vec3 q = c.add(Math.cos(a) * 3.5, 0, Math.sin(a) * 3.5);
            Fx.spawn(lv, ParticleTypes.SWEEP_ATTACK, q, 1, 0, 0);
            Fx.spawn(lv, Fx.dust(0xE0C060, 1.4f), q, 3, 0.1, 0);
        }
        for (LivingEntity e : Fx.near(lv, c, 5.5, p)) {
            Vec3 rel = e.position().subtract(p.position());
            Vec3 flat = new Vec3(rel.x, 0, rel.z);
            if (flat.lengthSqr() < 1e-6 || flat.normalize().dot(look) > 0.35) {
                Fx.hurt(p, e, 12);
                Fx.knock(e, rel, 0.9, 0.25);
            }
        }
        return true;
    }

    static boolean nanamiDash(ServerPlayer p) {
        ServerLevel lv = p.serverLevel();
        Vec3 dir = Fx.flatLook(p);
        Set<UUID> hit = new HashSet<>();
        Fx.effect(p, MobEffects.MOVEMENT_SPEED, 100, 1);
        Fx.dash(p, dir, 1.9, 4, pl -> {
            Vec3 c = pl.position().add(0, 1, 0);
            Fx.spawn(lv, Fx.dust(0xE0C060, 1.2f), c, 8, 0.4, 0);
            for (LivingEntity e : Fx.near(lv, c, 2.2, pl)) {
                if (hit.add(e.getUUID())) {
                    Fx.hurt(pl, e, 7);
                    Fx.spawn(lv, ParticleTypes.CRIT, e.position().add(0, 1, 0), 12, 0.4, 0.3);
                }
            }
        });
        return true;
    }

    static boolean nanamiUlt(ServerPlayer p) {
        LivingEntity t = Fx.targetOrNearest(p, 20);
        if (t == null) return Fx.noTarget(p);
        Fx.effect(p, MobEffects.DAMAGE_RESISTANCE, 100, 3);
        Net.fx(p, 0x44E0C060, 10, 0.3f, 30, 0f);
        Fx.barrage(p, t, 3, 10, 12f, 3f, false, 5.0, 28f);
        Fx.schedule(30, () -> Fx.actionbar(p, "10 : 0"));
        return true;
    }

    static boolean nanamiOvertime(ServerPlayer p) {
        ServerLevel lv = p.serverLevel();
        Fx.effect(p, MobEffects.DAMAGE_BOOST, 500, 1);
        Fx.effect(p, MobEffects.MOVEMENT_SPEED, 500, 1);
        Fx.effect(p, MobEffects.DAMAGE_RESISTANCE, 500, 0);
        Fx.effect(p, MobEffects.DIG_SPEED, 500, 1);
        Fx.sphere(lv, Fx.dust(0xE0C060, 1.5f), p.position().add(0, 1, 0), 2.2, 50);
        Fx.sound(lv, p.position(), SoundEvents.ANVIL_LAND, 1f, 0.6f);
        Fx.actionbar(p, "Overtime.");
        return true;
    }

    // =====================================================================================================
    // TOJI - Heavenly Restriction
    // =====================================================================================================

    static boolean tojiSpear(ServerPlayer p) {
        ServerLevel lv = p.serverLevel();
        LivingEntity t = Fx.target(p, 5.5);
        if (t == null) return Fx.noTarget(p);
        long now = lv.getGameTime();
        t.removeAllEffects();
        if (t instanceof ServerPlayer sp) {
            PlayerData d = PlayerData.get(sp);
            d.infinityUntil = 0;
            d.sealedUntil = now + 160;
            Fx.actionbar(sp, "Your technique was sealed!");
        }
        Fx.effect(t, MobEffects.WEAKNESS, 120, 1);
        Fx.effect(t, MobEffects.MOVEMENT_SLOWDOWN, 60, 1);
        Vec3 c = t.position().add(0, t.getBbHeight() * 0.5, 0);
        Fx.particleLine(lv, Fx.dust(0xDDE6EE, 1f), p.getEyePosition(), c, 0.25);
        Fx.spawn(lv, ParticleTypes.ENCHANTED_HIT, c, 25, 0.5, 0.3);
        Fx.sound(lv, c, SoundEvents.TRIDENT_THUNDER, 1f, 1.6f);
        p.swing(InteractionHand.MAIN_HAND, true);
        Fx.hurt(p, t, 11);
        return true;
    }

    static boolean tojiCloud(ServerPlayer p) {
        ServerLevel lv = p.serverLevel();
        Fx.schedule(5, () -> {
            if (!p.isAlive()) return;
            Vec3 c = p.position().add(0, 1, 0);
            Fx.ring(lv, ParticleTypes.SWEEP_ATTACK, c, 3.0, 8);
            Fx.ring(lv, Fx.dust(0x9AA8A0, 1.4f), c, 4.5, 40);
            Fx.blast(p, p.position(), 5, 13, 2.0, false);
        });
        return true;
    }

    static boolean tojiChain(ServerPlayer p) {
        ServerLevel lv = p.serverLevel();
        LivingEntity t = Fx.target(p, 22);
        if (t == null) return Fx.noTarget(p);
        Fx.effect(t, MobEffects.MOVEMENT_SLOWDOWN, 60, 2);
        Fx.hurt(p, t, 4);
        Fx.repeat(1, 8, i -> {
            if (!t.isAlive() || !p.isAlive()) return;
            Fx.particleLine(lv, Fx.dust(0x555B60, 0.9f), p.position().add(0, 1.3, 0),
                    t.position().add(0, t.getBbHeight() * 0.5, 0), 0.35);
            Fx.pull(t, p.position().add(0, 1, 0), 1.4);
        });
        Fx.sound(lv, p.position(), SoundEvents.ANVIL_LAND, 0.6f, 1.8f);
        return true;
    }

    static boolean tojiDash(ServerPlayer p) {
        ServerLevel lv = p.serverLevel();
        Vec3 look = p.getLookAngle();
        Vec3 dir = new Vec3(look.x, look.y * 0.2, look.z).normalize();
        Set<UUID> hit = new HashSet<>();
        Fx.effect(p, MobEffects.INVISIBILITY, 60, 0);
        Fx.sound(lv, p.position(), SoundEvents.ENDERMAN_TELEPORT, 0.8f, 1.8f);
        Fx.dash(p, dir, 2.0, 6, pl -> {
            Vec3 c = pl.position().add(0, 1, 0);
            Fx.spawn(lv, ParticleTypes.CLOUD, c, 3, 0.3, 0.02);
            for (LivingEntity e : Fx.near(lv, c, 2.2, pl)) {
                if (hit.add(e.getUUID())) {
                    Fx.hurt(pl, e, 9);
                    Fx.spawn(lv, ParticleTypes.CRIT, e.position().add(0, 1, 0), 12, 0.4, 0.3);
                }
            }
        });
        return true;
    }

    static boolean tojiBarrage(ServerPlayer p) {
        ServerLevel lv = p.serverLevel();
        Fx.effect(p, MobEffects.MOVEMENT_SPEED, 100, 2);
        Fx.effect(p, MobEffects.DAMAGE_RESISTANCE, 100, 1);
        Net.fx(p, 0, 0, 0.3f, 70, 0f);
        Fx.repeat(2, 36, i -> {
            if (!p.isAlive()) return;
            Vec3 c = p.position().add(0, 1, 0);
            Fx.ring(lv, ParticleTypes.SWEEP_ATTACK, c, 2.5, 6);
            Fx.spawn(lv, ParticleTypes.CRIT, c, 15, 2.0, 0.4);
            for (LivingEntity e : Fx.near(lv, c, 4.5, p)) {
                Fx.hurt(p, e, 3.5f);
                Fx.knock(e, e.position().subtract(p.position()), 0.5, 0.15);
            }
            if (i % 3 == 0) Fx.sound(lv, c, SoundEvents.PLAYER_ATTACK_STRONG, 1.2f, 0.9f);
        });
        return true;
    }

    static boolean tojiAwakening(ServerPlayer p) {
        ServerLevel lv = p.serverLevel();
        Fx.effect(p, MobEffects.DAMAGE_BOOST, 500, 3);
        Fx.effect(p, MobEffects.MOVEMENT_SPEED, 500, 2);
        Fx.effect(p, MobEffects.DAMAGE_RESISTANCE, 500, 1);
        Fx.effect(p, MobEffects.JUMP, 500, 1);
        Fx.effect(p, MobEffects.DIG_SPEED, 500, 1);
        Fx.ring(lv, Fx.dust(0x4C8C5C, 1.6f), p.position().add(0, 0.2, 0), 2.5, 40);
        Fx.sound(lv, p.position(), SoundEvents.ENDER_DRAGON_GROWL, 1f, 1.8f);
        Fx.actionbar(p, "Heavenly Restriction: awakened");
        return true;
    }

    // =====================================================================================================
    // TODO - Boogie Woogie
    // =====================================================================================================

    static boolean todoSwap(ServerPlayer p) {
        ServerLevel lv = p.serverLevel();
        LivingEntity t = Fx.target(p, 40);
        if (t == null) return Fx.noTarget(p);
        Vec3 a = p.position();
        Vec3 b = t.position();
        Fx.spawn(lv, ParticleTypes.PORTAL, a.add(0, 1, 0), 30, 0.4, 0.5);
        Fx.spawn(lv, ParticleTypes.PORTAL, b.add(0, 1, 0), 30, 0.4, 0.5);
        Fx.sound(lv, a, SoundEvents.PLAYER_ATTACK_KNOCKBACK, 1.5f, 1.8f);
        Fx.tp(t, a);
        Fx.tp(p, b);
        return true;
    }

    static boolean todoClap(ServerPlayer p) {
        ServerLevel lv = p.serverLevel();
        Vec3 c = p.position().add(0, 1, 0);
        Fx.spawn(lv, ParticleTypes.SONIC_BOOM, c, 1, 0, 0);
        Fx.ring(lv, ParticleTypes.CLOUD, c, 2.5, 30);
        Fx.sound(lv, c, SoundEvents.WARDEN_SONIC_BOOM, 1.2f, 1.6f);
        for (LivingEntity e : Fx.near(lv, p.position(), 5.5, p)) {
            Fx.effect(e, MobEffects.MOVEMENT_SLOWDOWN, 40, 4);
            Fx.effect(e, MobEffects.BLINDNESS, 30, 0);
            Fx.effect(e, MobEffects.WEAKNESS, 60, 1);
            Fx.hurt(p, e, 3);
        }
        return true;
    }

    static boolean todoDash(ServerPlayer p) {
        ServerLevel lv = p.serverLevel();
        Vec3 dir = Fx.flatLook(p);
        Set<UUID> hit = new HashSet<>();
        Fx.dash(p, dir, 2.0, 5, pl -> {
            Vec3 c = pl.position().add(0, 1, 0);
            Fx.spawn(lv, ParticleTypes.CLOUD, c, 4, 0.4, 0.02);
            for (LivingEntity e : Fx.near(lv, c, 2.3, pl)) {
                if (hit.add(e.getUUID())) {
                    Fx.hurt(pl, e, 8);
                    Fx.knock(e, dir, 1.2, 0.3);
                }
            }
        });
        return true;
    }

    static boolean todoRock(ServerPlayer p) {
        ServerLevel lv = p.serverLevel();
        Vec3 dir = p.getLookAngle();
        BlockParticleOption rock = new BlockParticleOption(ParticleTypes.BLOCK, Blocks.STONE.defaultBlockState());
        Fx.sound(lv, p.position(), SoundEvents.PLAYER_ATTACK_KNOCKBACK, 1.5f, 0.6f);
        Fx.projectile(p, p.getEyePosition().add(dir.scale(1.2)), dir, 1.5, 25,
                pos -> Fx.spawn(lv, rock, pos, 10, 0.25, 0.02),
                pos -> {
                    Fx.spawn(lv, rock, pos, 60, 1.2, 0.2);
                    Fx.blast(p, pos, 3, 12, 1.5, false);
                });
        return true;
    }

    static boolean todoRush(ServerPlayer p) {
        LivingEntity t = Fx.targetOrNearest(p, 20);
        if (t == null) return Fx.noTarget(p);
        Net.fx(p, 0x55000000, 8, 0.3f, 36, 0f);
        Fx.barrage(p, t, 8, 4, 6f, 1f, true, 6.0, 22f);
        return true;
    }

    static boolean todoSwapAll(ServerPlayer p) {
        ServerLevel lv = p.serverLevel();
        List<LivingEntity> list = new ArrayList<>(Fx.near(lv, p.position(), 15, p));
        if (list.isEmpty()) return Fx.fail(p, "Nobody to swap with");
        list.add(0, p);
        List<Vec3> spots = new ArrayList<>();
        for (LivingEntity e : list) spots.add(e.position());
        for (int i = 0; i < list.size(); i++) {
            LivingEntity e = list.get(i);
            Vec3 to = spots.get((i + 1) % list.size());
            Fx.spawn(lv, ParticleTypes.PORTAL, e.position().add(0, 1, 0), 30, 0.4, 0.5);
            Fx.tp(e, to);
            Fx.effect(e, MobEffects.GLOWING, 60, 0);
            Fx.spawn(lv, ParticleTypes.PORTAL, to.add(0, 1, 0), 30, 0.4, 0.5);
        }
        Fx.sound(lv, p.position(), SoundEvents.PLAYER_ATTACK_KNOCKBACK, 2f, 1.9f);
        return true;
    }

    // =====================================================================================================
    // HAKARI - Private Pure Love Train
    // =====================================================================================================

    static boolean hakariBlast(ServerPlayer p) {
        ServerLevel lv = p.serverLevel();
        Vec3 dir = p.getLookAngle();
        Fx.sound(lv, p.position(), SoundEvents.FIRECHARGE_USE, 1.5f, 1.2f);
        Fx.projectile(p, p.getEyePosition().add(dir.scale(1.2)), dir, 1.8, 24,
                pos -> Fx.spawn(lv, Fx.dust(GOLD, 1.6f), pos, 6, 0.2, 0),
                pos -> {
                    Fx.sphere(lv, Fx.dust(GOLD, 2.0f), pos, 3, 60);
                    Fx.blast(p, pos, 3.5, 12, 1.4, false);
                });
        return true;
    }

    static boolean hakariBarrage(ServerPlayer p) {
        ServerLevel lv = p.serverLevel();
        Fx.repeat(2, 10, i -> {
            if (!p.isAlive()) return;
            Vec3 look = Fx.flatLook(p);
            Vec3 c = p.position().add(0, 1, 0);
            p.swing(InteractionHand.MAIN_HAND, true);
            Fx.spawn(lv, ParticleTypes.CRIT, c.add(look.scale(2)), 10, 0.5, 0.3);
            for (LivingEntity e : Fx.near(lv, c, 5, p)) {
                Vec3 rel = e.position().subtract(p.position());
                Vec3 flat = new Vec3(rel.x, 0, rel.z);
                if (flat.lengthSqr() < 1e-6 || flat.normalize().dot(look) > 0.4) {
                    Fx.hurt(p, e, 2.2f);
                    Fx.knock(e, look, 0.25, 0.05);
                }
            }
            if (i % 3 == 0) Fx.sound(lv, c, SoundEvents.PLAYER_ATTACK_STRONG, 1f, 1.1f);
        });
        return true;
    }

    static boolean hakariDash(ServerPlayer p) {
        ServerLevel lv = p.serverLevel();
        Vec3 dir = Fx.flatLook(p);
        Set<UUID> hit = new HashSet<>();
        Fx.dash(p, dir, 1.8, 5, pl -> {
            Vec3 c = pl.position().add(0, 1, 0);
            Fx.spawn(lv, Fx.dust(GOLD, 1.3f), c, 8, 0.4, 0);
            for (LivingEntity e : Fx.near(lv, c, 2.3, pl)) {
                if (hit.add(e.getUUID())) {
                    Fx.hurt(pl, e, 6);
                    e.setDeltaMovement(dir.x * 0.4, 0.9, dir.z * 0.4);
                    e.hurtMarked = true;
                }
            }
        });
        return true;
    }

    static boolean hakariRoulette(ServerPlayer p) {
        ServerLevel lv = p.serverLevel();
        MobEffect[] pool = {MobEffects.DAMAGE_BOOST, MobEffects.MOVEMENT_SPEED, MobEffects.DAMAGE_RESISTANCE,
                MobEffects.REGENERATION, MobEffects.JUMP, MobEffects.ABSORPTION, MobEffects.DIG_SPEED};
        String[] names = {"Strength", "Speed", "Resistance", "Regeneration", "Jump Boost", "Absorption", "Haste"};
        int n = pool.length;
        int pick = Fx.RNG.nextInt(n);
        Fx.repeat(2, 10, i -> {
            if (!p.isAlive()) return;
            int idx = (((pick - (9 - i)) % n) + n) % n;
            Fx.actionbar(p, "ROULETTE: " + names[idx]);
            Fx.sound(lv, p.position(), SoundEvents.AMETHYST_BLOCK_CHIME, 1f, 0.8f + i * 0.08f);
        });
        Fx.schedule(22, () -> {
            if (!p.isAlive()) return;
            Fx.effect(p, pool[pick], 300, 1);
            Fx.spawn(lv, ParticleTypes.FIREWORK, p.position().add(0, 1, 0), 30, 0.6, 0.2);
        });
        return true;
    }

    static boolean hakariJackpot(ServerPlayer p) {
        ServerLevel lv = p.serverLevel();
        Fx.sound(lv, p.position(), SoundEvents.RESPAWN_ANCHOR_CHARGE, 2f, 0.7f);
        Fx.repeat(2, 8, i -> {
            if (!p.isAlive()) return;
            Fx.sphere(lv, Fx.dust(GOLD, 1.5f), p.position().add(0, 1.2, 0), 1.6 - i * 0.18, 20);
        });
        Fx.schedule(16, () -> {
            if (!p.isAlive()) return;
            Fx.anim(p, Anim.PUNCH, 10);
            p.swing(InteractionHand.MAIN_HAND, true);
            Vec3 c = p.position().add(Fx.flatLook(p).scale(3)).add(0, 1, 0);
            Net.fx(p, 0xAAFFD23C, 10, 1.0f, 25, 0f);
            Fx.spawn(lv, ParticleTypes.FIREWORK, c, 80, 3, 0.4);
            Fx.sphere(lv, Fx.dust(GOLD, 2.4f), c, 5, 90);
            Fx.blast(p, c, 6.5, 26, 2.4, true);
        });
        return true;
    }

    static boolean hakariGamble(ServerPlayer p) {
        ServerLevel lv = p.serverLevel();
        PlayerData d = PlayerData.get(p);
        Fx.domain(p, 11, 160, 10, GOLD, 0xFF3C8C, 0x88FFD23C, e -> {
            Fx.effect(e, MobEffects.GLOWING, 30, 0);
            Fx.effect(e, MobEffects.MOVEMENT_SLOWDOWN, 30, 1);
            Fx.hurt(p, e, 1.5f);
        });
        String[] sym = {"7", "$", "#", "@", "&"};
        Fx.repeat(3, 20, i -> {
            if (!p.isAlive()) return;
            Fx.actionbar(p, "[ " + sym[Fx.RNG.nextInt(sym.length)] + " | " + sym[Fx.RNG.nextInt(sym.length)]
                    + " | " + sym[Fx.RNG.nextInt(sym.length)] + " ]");
            Fx.sound(lv, p.position(), SoundEvents.AMETHYST_BLOCK_CHIME, 1f, 0.6f + i * 0.05f);
        });
        Fx.schedule(62, () -> {
            if (!p.isAlive()) return;
            Technique t = d.technique();
            if (Fx.RNG.nextDouble() < JJSConfig.JACKPOT_CHANCE.get()) {
                long now = lv.getGameTime();
                d.infiniteCeUntil = now + 500;
                if (t != null) d.ce = t.maxCe;
                Fx.effect(p, MobEffects.DAMAGE_BOOST, 500, 2);
                Fx.effect(p, MobEffects.DAMAGE_RESISTANCE, 500, 2);
                Fx.effect(p, MobEffects.REGENERATION, 500, 3);
                Fx.effect(p, MobEffects.MOVEMENT_SPEED, 500, 1);
                Net.fx(p, 0xCCFFD23C, 30, 1.0f, 40, 0f);
                Fx.spawn(lv, ParticleTypes.FIREWORK, p.position().add(0, 1, 0), 120, 2, 0.5);
                Fx.sound(lv, p.position(), SoundEvents.PLAYER_LEVELUP, 2f, 1.0f);
                Fx.actionbar(p, "[ 7 | 7 | 7 ]  JACKPOT!");
            } else {
                Fx.sound(lv, p.position(), SoundEvents.ANVIL_LAND, 1f, 0.7f);
                Fx.actionbar(p, "[ 7 | 7 | # ]  So close...");
            }
        });
        return true;
    }
}
