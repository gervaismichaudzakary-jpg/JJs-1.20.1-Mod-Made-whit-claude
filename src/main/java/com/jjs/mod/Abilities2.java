package com.jjs.mod;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

/** Version 2 additions: Choso, Yuta, Jogo and Higuruma. */
public final class Abilities2 {
    private Abilities2() {}

    static final int BLOOD = 0xA01830, FIRE = 0xFF5A1E, PINK = 0xFF9ACB, ICE_WHITE = 0xF2F6FF, SILVER = 0xB0B0C8;

    // ------------------------------------------------------------------ shared helpers

    /** A fan of small projectiles that explode on impact. */
    static void fan(ServerPlayer p, int n, double spreadDeg, double speed, int ticks, int rgb, float dmg,
                    double radius, boolean fire) {
        ServerLevel lv = p.serverLevel();
        Vec3 look = p.getLookAngle();
        for (int k = 0; k < n; k++) {
            double off = n == 1 ? 0 : (k - (n - 1) / 2.0) * (spreadDeg / (n - 1));
            Vec3 dir = look.yRot((float) Math.toRadians(off));
            Fx.projectile(p, p.getEyePosition().add(dir.scale(1.2)), dir, speed, ticks,
                    pos -> Fx.spawn(lv, Fx.dust(rgb, 1.3f), pos, 4, 0.12, 0),
                    pos -> {
                        Fx.spawn(lv, Fx.dust(rgb, 1.8f), pos, 20, 0.6, 0.05);
                        Fx.blast(p, pos, radius, dmg, 0.9, false);
                        if (fire) {
                            for (LivingEntity e : Fx.near(lv, pos, radius, p)) e.setSecondsOnFire(5);
                        }
                    });
        }
    }

    /** A sword arc in front of the player. */
    static void coneSlash(ServerPlayer p, double range, float dmg, int rgb) {
        ServerLevel lv = p.serverLevel();
        Vec3 look = Fx.flatLook(p);
        Vec3 c = p.position().add(0, 1, 0);
        double base = Math.atan2(look.z, look.x);
        Fx.sound(lv, c, SoundEvents.PLAYER_ATTACK_SWEEP, 2f, 0.8f);
        for (int k = -55; k <= 55; k += 10) {
            double a = base + Math.toRadians(k);
            Vec3 q = c.add(Math.cos(a) * range * 0.65, 0, Math.sin(a) * range * 0.65);
            Fx.spawn(lv, ParticleTypes.SWEEP_ATTACK, q, 1, 0, 0);
            Fx.spawn(lv, Fx.dust(rgb, 1.4f), q, 3, 0.1, 0);
        }
        p.swing(InteractionHand.MAIN_HAND, true);
        for (LivingEntity e : Fx.near(lv, c, range, p)) {
            Vec3 rel = e.position().subtract(p.position());
            Vec3 flat = new Vec3(rel.x, 0, rel.z);
            if (flat.lengthSqr() < 1e-6 || flat.normalize().dot(look) > 0.35) {
                Fx.hurt(p, e, dmg);
                Fx.knock(e, rel, 0.8, 0.25);
            }
        }
    }

    static boolean blink(ServerPlayer p, double dist, int rgb) {
        ServerLevel lv = p.serverLevel();
        Vec3 from = p.position().add(0, 1, 0);
        Vec3 dest = Fx.blinkPoint(p, p.getLookAngle(), dist);
        Fx.particleLine(lv, Fx.dust(rgb, 1f), from, dest.add(0, 1, 0), 0.4);
        Fx.spawn(lv, ParticleTypes.END_ROD, from, 20, 0.5, 0.1);
        Fx.sound(lv, from, SoundEvents.ENDERMAN_TELEPORT, 1f, 1.7f);
        Fx.tp(p, dest);
        p.fallDistance = 0;
        Fx.spawn(lv, ParticleTypes.END_ROD, dest.add(0, 1, 0), 20, 0.5, 0.1);
        return true;
    }

    // =====================================================================================================
    // CHOSO - Blood Manipulation
    // =====================================================================================================

    static boolean chosoPiercing(ServerPlayer p) {
        ServerLevel lv = p.serverLevel();
        Vec3 a = p.getEyePosition().add(0, -0.2, 0);
        Vec3 b = Fx.rayEnd(p, 32);
        Fx.particleLine(lv, Fx.dust(BLOOD, 1.0f), a, b, 0.3);
        Fx.particleLine(lv, ParticleTypes.CRIT, a, b, 1.5);
        Fx.sound(lv, a, SoundEvents.WARDEN_SONIC_BOOM, 1.2f, 1.8f);
        for (LivingEntity e : Fx.along(p, a, b, 0.6)) {
            Fx.hurt(p, e, 14);
            Fx.spawn(lv, Fx.dust(BLOOD, 1.8f), e.position().add(0, 1, 0), 15, 0.4, 0.05);
        }
        return true;
    }

    static boolean chosoScale(ServerPlayer p) {
        ServerLevel lv = p.serverLevel();
        Fx.effect(p, MobEffects.DAMAGE_BOOST, 300, 1);
        Fx.effect(p, MobEffects.MOVEMENT_SPEED, 300, 1);
        Fx.sphere(lv, Fx.dust(BLOOD, 1.6f), p.position().add(0, 1, 0), 1.8, 50);
        Fx.sound(lv, p.position(), SoundEvents.RESPAWN_ANCHOR_CHARGE, 1f, 1.4f);
        Fx.actionbar(p, "Flowing Red Scale");
        return true;
    }

    static boolean chosoSupernova(ServerPlayer p) {
        Fx.sound(p.serverLevel(), p.position(), SoundEvents.FIRECHARGE_USE, 1.5f, 0.7f);
        fan(p, 5, 50, 1.6, 20, BLOOD, 7f, 2.5, false);
        return true;
    }

    static boolean chosoDash(ServerPlayer p) {
        ServerLevel lv = p.serverLevel();
        Vec3 dir = Fx.flatLook(p);
        Set<UUID> hit = new HashSet<>();
        Fx.dash(p, dir, 2.0, 5, pl -> {
            Vec3 c = pl.position().add(0, 1, 0);
            Fx.spawn(lv, Fx.dust(BLOOD, 1.4f), c, 10, 0.4, 0);
            for (LivingEntity e : Fx.near(lv, c, 2.3, pl)) {
                if (hit.add(e.getUUID())) {
                    Fx.hurt(pl, e, 9);
                    Fx.spawn(lv, ParticleTypes.CRIT, e.position().add(0, 1, 0), 12, 0.4, 0.3);
                }
            }
        });
        return true;
    }

    static boolean chosoConvergence(ServerPlayer p) {
        ServerLevel lv = p.serverLevel();
        Net.fx(p, 0, 0, 0.12f, 24, 0.2f);
        Fx.sound(lv, p.position(), SoundEvents.WARDEN_SONIC_CHARGE, 2f, 0.8f);
        Fx.repeat(1, 22, i -> {
            if (!p.isAlive()) return;
            Vec3 hand = p.getEyePosition().add(p.getLookAngle().scale(1.8)).add(0, -0.3, 0);
            Fx.sphere(lv, Fx.dust(BLOOD, 1.4f), hand, 0.5 + i * 0.03, 12);
        });
        Fx.schedule(22, () -> {
            if (!p.isAlive()) return;
            Fx.anim(p, Anim.BEAM, 20);
            Net.fx(p, 0x88A01830, 10, 1.0f, 25, 0f);
            Vec3 a = p.getEyePosition().add(0, -0.2, 0);
            Vec3 dir = p.getLookAngle();
            Vec3 end = a.add(dir.scale(45));
            Fx.sound(lv, a, SoundEvents.WARDEN_SONIC_BOOM, 3f, 0.7f);
            Fx.particleLine(lv, Fx.dust(BLOOD, 2.4f), a, end, 0.35);
            Fx.particleLine(lv, ParticleTypes.CRIT, a, end, 1.0);
            for (double d = 0; d <= 45; d += 2) Fx.carve(lv, a.add(dir.scale(d)), 1.6);
            for (LivingEntity e : Fx.along(p, a, end, 1.6)) {
                Fx.hurt(p, e, 45);
                Fx.knock(e, dir, 1.2, 0.3);
            }
        });
        return true;
    }

    static boolean chosoStorm(ServerPlayer p) {
        ServerLevel lv = p.serverLevel();
        Vec3 c = p.position();
        Fx.effect(p, MobEffects.DAMAGE_RESISTANCE, 140, 1);
        Fx.sound(lv, c, SoundEvents.WITHER_SPAWN, 1.2f, 1.5f);
        Fx.repeat(4, 35, i -> {
            if (!p.isAlive()) return;
            Vec3 at = c.add((Fx.RNG.nextDouble() - 0.5) * 16, 0, (Fx.RNG.nextDouble() - 0.5) * 16);
            Fx.particleLine(lv, Fx.dust(BLOOD, 1.2f), at.add(0, 10, 0), at, 0.5);
            Fx.spawn(lv, Fx.dust(BLOOD, 2f), at.add(0, 0.3, 0), 20, 0.7, 0.05);
            for (LivingEntity e : Fx.near(lv, at, 2.2, p)) Fx.hurt(p, e, 6);
            if (i % 3 == 0) Fx.sound(lv, at, SoundEvents.TRIDENT_THUNDER, 0.8f, 1.6f);
        });
        return true;
    }

    // =====================================================================================================
    // YUTA - Rika / Copy
    // =====================================================================================================

    static boolean yutaSlash(ServerPlayer p) {
        coneSlash(p, 6, 8, ICE_WHITE);
        Fx.schedule(6, () -> {
            if (p.isAlive()) coneSlash(p, 6, 8, PINK);
        });
        return true;
    }

    static boolean yutaSpeech(ServerPlayer p) {
        ServerLevel lv = p.serverLevel();
        Vec3 c = p.position().add(0, 1, 0);
        List<LivingEntity> near = Fx.near(lv, p.position(), 12, p);
        if (near.isEmpty()) return Fx.fail(p, "Nobody in range");
        Fx.sound(lv, c, SoundEvents.ELDER_GUARDIAN_CURSE, 1.5f, 1.4f);
        for (int k = 1; k <= 4; k++) {
            final double r = k * 3.0;
            Fx.schedule(k * 2, () -> Fx.ring(lv, Fx.dust(PINK, 1.5f), c, r, 60));
        }
        for (LivingEntity e : near) {
            Fx.effect(e, MobEffects.MOVEMENT_SLOWDOWN, 50, 7);
            Fx.effect(e, MobEffects.WEAKNESS, 50, 2);
        }
        Fx.actionbar(p, "Don't move.");
        return true;
    }

    static boolean yutaRikaBeam(ServerPlayer p) {
        ServerLevel lv = p.serverLevel();
        Vec3 dir = p.getLookAngle();
        Fx.sound(lv, p.position(), SoundEvents.WARDEN_SONIC_CHARGE, 1.5f, 1.2f);
        Fx.projectile(p, p.getEyePosition().add(dir.scale(1.5)), dir, 2.0, 25,
                pos -> {
                    Fx.spawn(lv, Fx.dust(ICE_WHITE, 2f), pos, 6, 0.25, 0);
                    Fx.spawn(lv, Fx.dust(PINK, 1.5f), pos, 4, 0.3, 0);
                },
                pos -> {
                    Fx.sphere(lv, Fx.dust(ICE_WHITE, 2.2f), pos, 4, 80);
                    Fx.blast(p, pos, 4.5, 16, 1.6, true);
                });
        return true;
    }

    static boolean yutaBlink(ServerPlayer p) {
        return blink(p, 12, ICE_WHITE);
    }

    static boolean yutaRika(ServerPlayer p) {
        ServerLevel lv = p.serverLevel();
        Fx.effect(p, MobEffects.DAMAGE_RESISTANCE, 300, 2);
        Fx.effect(p, MobEffects.DAMAGE_BOOST, 300, 2);
        Fx.effect(p, MobEffects.MOVEMENT_SPEED, 300, 1);
        Net.fx(p, 0x88FFFFFF, 20, 0.7f, 30, 0.1f);
        Fx.sound(lv, p.position(), SoundEvents.WITHER_SPAWN, 1.5f, 1.2f);
        Fx.repeat(2, 140, i -> {
            if (!p.isAlive()) return;
            Vec3 look = Fx.flatLook(p);
            Vec3 right = Fx.rightOf(look);
            Vec3 c = p.position().add(0, 2.2, 0).add(look.scale(-1.2));
            Fx.sphere(lv, Fx.dust(0x202030, 2f), c, 1.3, 14);
            Fx.particleLine(lv, Fx.dust(ICE_WHITE, 1.2f), c, c.add(right.scale(2.4)).add(0, -0.9, 0), 0.4);
            Fx.particleLine(lv, Fx.dust(ICE_WHITE, 1.2f), c, c.add(right.scale(-2.4)).add(0, -0.9, 0), 0.4);
            if (i % 5 == 0) {
                Fx.ring(lv, ParticleTypes.SWEEP_ATTACK, p.position().add(0, 1, 0), 4.0, 8);
                for (LivingEntity e : Fx.near(lv, p.position(), 6.5, p)) {
                    Fx.hurt(p, e, 8);
                    Fx.knock(e, e.position().subtract(p.position()), 0.7, 0.2);
                }
                Fx.sound(lv, p.position(), SoundEvents.PLAYER_ATTACK_SWEEP, 1.5f, 0.7f);
            }
        });
        return true;
    }

    static boolean yutaLove(ServerPlayer p) {
        ServerLevel lv = p.serverLevel();
        Fx.domain(p, 14, 200, 5, ICE_WHITE, PINK, 0xCCFFFFFF, e -> {
            Fx.effect(e, MobEffects.MOVEMENT_SLOWDOWN, 20, 3);
            if (Fx.RNG.nextInt(10) < 8) {
                Vec3 ec = e.position().add(0, 0.5, 0);
                Fx.particleLine(lv, Fx.dust(ICE_WHITE, 1.2f), ec.add(0, 8, 0), ec, 0.6);
                Fx.hurt(p, e, 2.5f);
                Fx.spawn(lv, ParticleTypes.SWEEP_ATTACK, ec.add(0, 0.5, 0), 1, 0.4, 0);
            }
        });
        return true;
    }

    // =====================================================================================================
    // JOGO - Disaster Flames
    // =====================================================================================================

    static boolean jogoEmbers(ServerPlayer p) {
        Fx.sound(p.serverLevel(), p.position(), SoundEvents.FIRECHARGE_USE, 1.5f, 1.0f);
        fan(p, 5, 40, 1.4, 22, FIRE, 6f, 2.5, true);
        return true;
    }

    static boolean jogoPillar(ServerPlayer p) {
        ServerLevel lv = p.serverLevel();
        LivingEntity t = Fx.targetOrNearest(p, 25);
        Vec3 pt = t != null ? t.position() : Fx.rayEnd(p, 20);
        Fx.repeat(2, 5, i -> Fx.ring(lv, Fx.dust(FIRE, 1.4f), pt.add(0, 0.1, 0), 3.0 - i * 0.4, 30));
        Fx.schedule(10, () -> {
            for (int y = 0; y < 14; y++) {
                Vec3 q = pt.add(0, y, 0);
                Fx.spawn(lv, ParticleTypes.FLAME, q, 12, 1.2, 0.08);
                Fx.spawn(lv, ParticleTypes.LAVA, q, 2, 1.0, 0);
            }
            Fx.sound(lv, pt, SoundEvents.GENERIC_EXPLODE, 1.5f, 0.7f);
            for (LivingEntity e : Fx.near(lv, pt.add(0, 2, 0), 4, p)) {
                Fx.hurt(p, e, 14);
                e.setSecondsOnFire(8);
                e.setDeltaMovement(e.getDeltaMovement().add(0, 1.1, 0));
                e.hurtMarked = true;
            }
        });
        return true;
    }

    static boolean jogoBurst(ServerPlayer p) {
        ServerLevel lv = p.serverLevel();
        Fx.repeat(1, 6, i -> Fx.ring(lv, ParticleTypes.FLAME, p.position().add(0, 0.2, 0), 1.0 + i, 20 + i * 6));
        Fx.sound(lv, p.position(), SoundEvents.GENERIC_EXPLODE, 1.5f, 0.8f);
        for (LivingEntity e : Fx.near(lv, p.position(), 6, p)) {
            Fx.hurt(p, e, 10);
            e.setSecondsOnFire(6);
            Fx.knock(e, e.position().subtract(p.position()), 0.9, 0.7);
        }
        return true;
    }

    static boolean jogoDash(ServerPlayer p) {
        ServerLevel lv = p.serverLevel();
        Vec3 dir = Fx.flatLook(p);
        Set<UUID> hit = new HashSet<>();
        Fx.dash(p, dir, 2.0, 5, pl -> {
            Vec3 c = pl.position().add(0, 1, 0);
            Fx.spawn(lv, ParticleTypes.FLAME, c, 10, 0.4, 0.05);
            for (LivingEntity e : Fx.near(lv, c, 2.3, pl)) {
                if (hit.add(e.getUUID())) {
                    Fx.hurt(pl, e, 8);
                    e.setSecondsOnFire(5);
                }
            }
        });
        return true;
    }

    static boolean jogoMeteor(ServerPlayer p) {
        ServerLevel lv = p.serverLevel();
        Vec3 pt = Fx.rayEnd(p, 45);
        Net.fx(p, 0, 0, 0.15f, 60, 0.25f);
        Fx.sound(lv, p.position(), SoundEvents.RESPAWN_ANCHOR_CHARGE, 2f, 0.5f);
        Fx.repeat(2, 20, i -> {
            if (!p.isAlive()) return;
            Vec3 c = p.position().add(0, 3.5, 0);
            Fx.sphere(lv, Fx.dust(FIRE, 1.8f), c, 0.6 + i * 0.07, 18);
            Fx.spawn(lv, ParticleTypes.FLAME, c, 8, 0.6, 0.05);
        });
        Fx.schedule(40, () -> {
            if (!p.isAlive()) return;
            Fx.anim(p, Anim.BEAM, 20);
            Fx.sound(lv, pt, SoundEvents.ENDER_DRAGON_GROWL, 3f, 0.6f);
            Fx.projectile(p, pt.add(0, 30, 0), new Vec3(0, -1, 0), 2.6, 25,
                    pos -> {
                        Fx.sphere(lv, Fx.dust(FIRE, 2.6f), pos, 1.8, 24);
                        Fx.spawn(lv, ParticleTypes.FLAME, pos, 20, 1.0, 0.1);
                        Fx.spawn(lv, ParticleTypes.LAVA, pos, 4, 1.0, 0);
                    },
                    pos -> {
                        Fx.sphere(lv, ParticleTypes.FLAME, pos, 9, 160);
                        Fx.spawn(lv, ParticleTypes.EXPLOSION_EMITTER, pos, 4, 3, 0);
                        Net.fx(p, 0xAAFF7A1E, 14, 1.2f, 30, 0f);
                        Fx.blast(p, pos, 9, 40, 2.4, true);
                        for (LivingEntity e : Fx.near(lv, pos, 10, p)) e.setSecondsOnFire(10);
                    });
        });
        return true;
    }

    static boolean jogoCoffin(ServerPlayer p) {
        ServerLevel lv = p.serverLevel();
        Fx.effect(p, MobEffects.FIRE_RESISTANCE, 260, 0);
        Fx.domain(p, 13, 200, 5, FIRE, 0x301008, 0xCCFF5A1E, e -> {
            e.setSecondsOnFire(3);
            if (Fx.RNG.nextInt(10) < 6) Fx.hurt(p, e, 3.5f);
            Fx.spawn(lv, ParticleTypes.LAVA, e.position().add(0, 0.5, 0), 3, 0.5, 0);
            Fx.spawn(lv, ParticleTypes.FLAME, e.position().add(0, 1, 0), 8, 0.5, 0.05);
        });
        return true;
    }

    // =====================================================================================================
    // HIGURUMA - Judgeman
    // =====================================================================================================

    static boolean higurumaGavel(ServerPlayer p) {
        ServerLevel lv = p.serverLevel();
        LivingEntity t = Fx.target(p, 9);
        if (t == null) return Fx.noTarget(p);
        Vec3 c = t.position().add(0, t.getBbHeight() * 0.5, 0);
        Fx.particleLine(lv, Fx.dust(SILVER, 1.4f), c.add(0, 5, 0), c.add(0, t.getBbHeight() + 0.2, 0), 0.3);
        Fx.ring(lv, Fx.dust(SILVER, 1.4f), t.position().add(0, 0.1, 0), 1.6, 30);
        Fx.sound(lv, c, SoundEvents.ANVIL_LAND, 1.5f, 0.8f);
        Fx.effect(t, MobEffects.MOVEMENT_SLOWDOWN, 60, 2);
        Fx.hurt(p, t, 10);
        return true;
    }

    static boolean higurumaConfiscate(ServerPlayer p) {
        ServerLevel lv = p.serverLevel();
        LivingEntity t = Fx.target(p, 14);
        if (t == null) return Fx.noTarget(p);
        if (t instanceof ServerPlayer sp) {
            PlayerData d = PlayerData.get(sp);
            d.infinityUntil = 0;
            d.sealedUntil = lv.getGameTime() + 160;
            Fx.actionbar(sp, "Your technique was confiscated!");
        }
        Fx.effect(t, MobEffects.WEAKNESS, 160, 1);
        Fx.effect(t, MobEffects.GLOWING, 160, 0);
        Fx.ring(lv, Fx.dust(SILVER, 1.5f), t.position().add(0, 1, 0), 1.2, 30);
        Fx.sound(lv, t.position(), SoundEvents.ANVIL_LAND, 1f, 1.3f);
        Fx.hurt(p, t, 4);
        return true;
    }

    static boolean higurumaSword(ServerPlayer p) {
        ServerLevel lv = p.serverLevel();
        LivingEntity t = Fx.targetOrNearest(p, 12);
        if (t == null) return Fx.noTarget(p);
        Fx.rushAround(p, t, 1.6, Math.atan2(p.getZ() - t.getZ(), p.getX() - t.getX()));
        p.swing(InteractionHand.MAIN_HAND, true);
        Vec3 c = t.position().add(0, t.getBbHeight() * 0.5, 0);
        Fx.particleLine(lv, Fx.dust(SILVER, 1.6f), c.add(0, 3, 0), c.add(0, -0.5, 0), 0.2);
        Fx.spawn(lv, ParticleTypes.CRIT, c, 25, 0.5, 0.4);
        Fx.sound(lv, c, SoundEvents.PLAYER_ATTACK_CRIT, 1.5f, 0.7f);
        Fx.hurt(p, t, 20);
        return true;
    }

    static boolean higurumaStep(ServerPlayer p) {
        Fx.effect(p, MobEffects.MOVEMENT_SPEED, 80, 1);
        return blink(p, 9, SILVER);
    }

    static boolean higurumaPenalty(ServerPlayer p) {
        ServerLevel lv = p.serverLevel();
        LivingEntity t = Fx.targetOrNearest(p, 22);
        if (t == null) return Fx.noTarget(p);
        Net.fx(p, 0x66202030, 20, 0.3f, 30, 0f);
        Fx.sound(lv, p.position(), SoundEvents.WARDEN_SONIC_CHARGE, 2f, 0.6f);
        Fx.repeat(1, 24, i -> {
            if (!t.isAlive()) return;
            double h = 14 * (1 - i / 24.0);
            Vec3 base = t.position();
            Fx.particleLine(lv, Fx.dust(SILVER, 1.8f), base.add(0, h + 4, 0), base.add(0, h, 0), 0.25);
            Fx.ring(lv, Fx.dust(0x202030, 1.6f), base.add(0, 0.1, 0), 2.5 - i * 0.05, 30);
        });
        Fx.schedule(24, () -> {
            Vec3 c = t.position().add(0, 1, 0);
            Fx.sphere(lv, Fx.dust(SILVER, 2.2f), c, 3.5, 60);
            Fx.sound(lv, c, SoundEvents.ANVIL_LAND, 2f, 0.5f);
            Fx.blast(p, c, 4, 50, 1.2, false);
        });
        return true;
    }

    static boolean higurumaSentence(ServerPlayer p) {
        ServerLevel lv = p.serverLevel();
        Vec3 c = p.position().add(0, 1, 0);
        Fx.domain(p, 12, 160, 10, SILVER, 0x202030, 0xCCC8C8E0, e -> {
            Fx.effect(e, MobEffects.MOVEMENT_SLOWDOWN, 30, 4);
            Fx.effect(e, MobEffects.WEAKNESS, 30, 1);
            Fx.effect(e, MobEffects.GLOWING, 30, 0);
        });
        Fx.repeat(5, 30, i -> {
            Vec3 at = Fx.randomIn(c, 11);
            Fx.particleLine(lv, Fx.dust(SILVER, 1.2f), at.add(0, 3, 0), at, 0.4);
            if (i % 4 == 0) Fx.sound(lv, at, SoundEvents.ANVIL_LAND, 0.6f, 1.2f);
        });
        Fx.schedule(160, () -> {
            if (!p.isAlive()) return;
            if (Fx.RNG.nextDouble() < 0.6) {
                Fx.actionbar(p, "Verdict: GUILTY");
                Fx.sound(lv, c, SoundEvents.ANVIL_LAND, 2f, 0.5f);
                Net.fx(p, 0xAAC8C8E0, 12, 1.0f, 20, 0f);
                for (LivingEntity e : Fx.near(lv, c, 12, p)) {
                    Fx.hurt(p, e, 25);
                    Fx.ring(lv, Fx.dust(SILVER, 1.6f), e.position().add(0, 0.1, 0), 1.5, 24);
                }
            } else {
                Fx.actionbar(p, "Verdict: not guilty");
            }
        });
        return true;
    }
}
