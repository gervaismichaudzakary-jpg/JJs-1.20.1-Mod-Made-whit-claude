package com.jjs.mod;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.entity.Entity;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.server.ServerStoppedEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = JJSMod.MODID)
public final class ServerEvents {
    private ServerEvents() {}

    @SubscribeEvent
    public static void onServerTick(TickEvent.ServerTickEvent e) {
        if (e.phase == TickEvent.Phase.END) Fx.tick();
    }

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent e) {
        if (e.phase != TickEvent.Phase.END || !(e.player instanceof ServerPlayer sp)) return;
        PlayerData d = PlayerData.get(sp);
        Technique t = d.technique();
        if (t == null) return;
        long now = sp.serverLevel().getGameTime();

        if (t.maxCe > 0) {
            if (d.infiniteCeUntil > now) {
                d.ce = t.maxCe;
            } else {
                float regen = (float) (JJSConfig.CE_REGEN.get() / 20.0) * t.regenMul;
                d.ce = Math.min(t.maxCe, d.ce + regen);
            }
        }

        if (d.rct) {
            if (sp.getHealth() >= sp.getMaxHealth()) {
                d.rct = false;
                Fx.actionbar(sp, "Reverse Cursed Technique: OFF (fully healed)");
            } else if (d.ce < 1.5f && d.infiniteCeUntil <= now) {
                d.rct = false;
                Fx.actionbar(sp, "Reverse Cursed Technique: out of cursed energy");
            } else if (sp.tickCount % 5 == 0) {
                sp.heal(1.0f);
                if (d.infiniteCeUntil <= now) d.ce -= 1.5f;
                sp.serverLevel().sendParticles(ParticleTypes.HAPPY_VILLAGER, sp.getX(), sp.getY() + 1, sp.getZ(),
                        4, 0.4, 0.6, 0.4, 0.0);
                if (sp.tickCount % 20 == 0) Fx.anim(sp, Anim.HEAL, 20);
            }
        }

        if (sp.tickCount % 5 == 0) AbilityManager.sync(sp, d);
    }

    /** Infinity: nothing touches the user. */
    @SubscribeEvent
    public static void onAttack(LivingAttackEvent e) {
        if (!(e.getEntity() instanceof ServerPlayer sp)) return;
        PlayerData d = PlayerData.get(sp);
        if (d.infinityUntil > sp.serverLevel().getGameTime()
                && !e.getSource().is(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
            e.setCanceled(true);
        }
    }

    /** Black Flash on regular melee hits. */
    @SubscribeEvent
    public static void onHurt(LivingHurtEvent e) {
        if (Fx.inAbility) return;
        Entity src = e.getSource().getEntity();
        if (!(src instanceof ServerPlayer sp) || e.getSource().getDirectEntity() != sp) return;
        PlayerData d = PlayerData.get(sp);
        Technique t = d.technique();
        if (t == null) return;
        long now = sp.serverLevel().getGameTime();
        double chance = JJSConfig.BLACK_FLASH_CHANCE.get();
        if ("itadori".equals(t.id)) chance *= 3;
        if (d.bfUntil > now) chance = 0.35;
        if (sp.getRandom().nextDouble() < chance) {
            e.setAmount(e.getAmount() * 2.5f + 4f);
            Fx.blackFlashFx(sp, e.getEntity());
        }
    }

    @SubscribeEvent
    public static void onLogin(PlayerEvent.PlayerLoggedInEvent e) {
        if (e.getEntity() instanceof ServerPlayer sp) AbilityManager.sync(sp, PlayerData.get(sp));
    }

    @SubscribeEvent
    public static void onLogout(PlayerEvent.PlayerLoggedOutEvent e) {
        if (e.getEntity() instanceof ServerPlayer sp) PlayerData.remove(sp);
    }

    @SubscribeEvent
    public static void onClone(PlayerEvent.Clone e) {
        String id = e.getOriginal().getPersistentData().getString("jjs_tech");
        if (!id.isEmpty()) e.getEntity().getPersistentData().putString("jjs_tech", id);
    }

    @SubscribeEvent
    public static void onRespawn(PlayerEvent.PlayerRespawnEvent e) {
        if (e.getEntity() instanceof ServerPlayer sp) {
            PlayerData d = PlayerData.get(sp);
            d.resetCombat();
            AbilityManager.sync(sp, d);
        }
    }

    @SubscribeEvent
    public static void onCommands(RegisterCommandsEvent e) {
        JJSCommands.register(e.getDispatcher());
    }

    @SubscribeEvent
    public static void onServerStopped(ServerStoppedEvent e) {
        Fx.clear();
        PlayerData.clearAll();
    }
}
