package com.jjs.mod.client;

import com.jjs.mod.JJSMod;
import com.jjs.mod.Net;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel.ArmPose;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.client.event.RenderHandEvent;
import net.minecraftforge.client.event.RenderLivingEvent;
import net.minecraftforge.client.event.ViewportEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.joml.Quaternionf;

/**
 * Input handling + procedural animations. Minecraft has no animation system for the vanilla player model,
 * so poses are built from arm poses and PoseStack transforms (lean, spin, flip, float, squash, shake).
 */
@Mod.EventBusSubscriber(modid = JJSMod.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
public final class ClientEvents {
    private ClientEvents() {}

    // ------------------------------------------------------------------ input + state

    @SubscribeEvent
    public static void onTick(TickEvent.ClientTickEvent e) {
        if (e.phase != TickEvent.Phase.END) return;
        Minecraft mc = Minecraft.getInstance();
        ClientState.tick();
        if (mc.player == null || mc.screen != null) return;
        for (int i = 0; i < 6; i++) {
            while (Keys.MOVES[i].consumeClick()) Net.CHANNEL.sendToServer(new Net.ActionMsg(i));
        }
        while (Keys.RCT.consumeClick()) Net.CHANNEL.sendToServer(new Net.ActionMsg(6));
        while (Keys.SELECT.consumeClick()) mc.setScreen(new CharacterScreen());
    }

    @SubscribeEvent
    public static void onLogout(ClientPlayerNetworkEvent.LoggingOut e) {
        ClientState.clear();
    }

    // ------------------------------------------------------------------ helpers

    private static float ease(float t) {
        return t * t * (3f - 2f * t);
    }

    /** Tilt the body forward (+) or backward (-) around a pivot height, relative to where the body faces. */
    private static void lean(PoseStack ps, float yawDeg, float angleDeg, float pivotY) {
        float yaw = (float) Math.toRadians(yawDeg);
        float ax = Mth.cos(yaw);
        float az = Mth.sin(yaw);
        ps.translate(0, pivotY, 0);
        ps.mulPose(new Quaternionf().setAngleAxis((float) Math.toRadians(angleDeg), ax, 0f, az));
        ps.translate(0, -pivotY, 0);
    }

    private static void arms(PlayerModel<?> pm, ArmPose left, ArmPose right) {
        if (pm == null) return;
        pm.leftArmPose = left;
        pm.rightArmPose = right;
    }

    private static void shake(PoseStack ps, float now, float amount) {
        ps.translate(Mth.sin(now * 2.7f) * amount, 0, Mth.cos(now * 3.1f) * amount);
    }

    // ------------------------------------------------------------------ third person body animations

    @SubscribeEvent
    public static void onRenderLiving(RenderLivingEvent.Pre<?, ?> e) {
        if (!(e.getEntity() instanceof AbstractClientPlayer pl)) return;
        ClientState.Active a = ClientState.anims.get(pl.getUUID());
        if (a == null) return;
        float now = pl.level().getGameTime() + e.getPartialTick();
        float t = (now - a.start) / Math.max(1, a.duration);
        if (t < 0f || t > 1f) return;

        PoseStack ps = e.getPoseStack();
        float yaw = Mth.rotLerp(e.getPartialTick(), pl.yBodyRotO, pl.yBodyRot);
        PlayerModel<?> pm = e.getRenderer().getModel() instanceof PlayerModel<?> m ? m : null;
        float s = Mth.sin(t * Mth.PI);

        switch (a.anim) {
            case PUNCH -> {
                float lean = t < 0.25f ? -10f * (t / 0.25f) : 32f * Mth.sin((t - 0.25f) / 0.75f * Mth.PI);
                lean(ps, yaw, lean, 1.0f);
                if (t > 0.2f) arms(pm, ArmPose.BOW_AND_ARROW, ArmPose.BOW_AND_ARROW);
            }
            case SLASH -> {
                if (t < 0.45f) {
                    lean(ps, yaw, -8f * (t / 0.45f), 1.0f);
                    arms(pm, ArmPose.EMPTY, ArmPose.THROW_SPEAR);
                } else {
                    lean(ps, yaw, 35f * Mth.sin((t - 0.45f) / 0.55f * Mth.PI), 1.0f);
                    arms(pm, ArmPose.EMPTY, ArmPose.EMPTY);
                }
            }
            case SPIN -> {
                float spins = Math.max(1f, a.duration / 7f);
                ps.mulPose(Axis.YP.rotationDegrees(360f * spins * ease(t)));
                lean(ps, yaw, 12f, 1.0f);
            }
            case BEAM -> {
                lean(ps, yaw, -8f * Math.min(1f, t * 5f), 1.0f);
                arms(pm, ArmPose.BOW_AND_ARROW, ArmPose.BOW_AND_ARROW);
                shake(ps, now, 0.01f);
            }
            case CHARGE -> {
                lean(ps, yaw, -12f * Math.min(1f, t * 4f), 1.0f);
                arms(pm, ArmPose.CROSSBOW_HOLD, ArmPose.CROSSBOW_HOLD);
                shake(ps, now, 0.01f + 0.03f * t);
                float pulse = 1f + 0.03f * Mth.sin(now * 1.5f);
                ps.scale(pulse, pulse, pulse);
            }
            case DASH -> {
                lean(ps, yaw, 65f, 1.0f);
                arms(pm, ArmPose.BOW_AND_ARROW, ArmPose.BOW_AND_ARROW);
            }
            case LEAP -> lean(ps, yaw, -360f * ease(t), 1.0f);
            case DOMAIN -> {
                ps.translate(0, 0.45f * s, 0);
                lean(ps, yaw, -6f, 1.0f);
                arms(pm, ArmPose.CROSSBOW_HOLD, ArmPose.CROSSBOW_HOLD);
                if (t > 0.3f) shake(ps, now, 0.015f);
            }
            case GUARD -> {
                lean(ps, yaw, -5f, 1.0f);
                arms(pm, ArmPose.BLOCK, ArmPose.BLOCK);
            }
            case HEAL -> {
                ps.translate(0, 0.15f * s, 0);
                lean(ps, yaw, -6f, 1.0f);
            }
            case CLAP -> {
                arms(pm, ArmPose.CROSSBOW_HOLD, ArmPose.CROSSBOW_HOLD);
                float pulse = 1f + 0.05f * Mth.sin(t * Mth.PI * 4f);
                ps.scale(pulse, pulse, pulse);
            }
            case STOMP -> {
                ps.scale(1f, 1f - 0.18f * s, 1f);
                arms(pm, ArmPose.BLOCK, ArmPose.BLOCK);
            }
            default -> {
            }
        }
    }

    // ------------------------------------------------------------------ first person hands

    @SubscribeEvent
    public static void onRenderHand(RenderHandEvent e) {
        LocalPlayer pl = Minecraft.getInstance().player;
        if (pl == null) return;
        ClientState.Active a = ClientState.anims.get(pl.getUUID());
        if (a == null) return;
        float now = pl.level().getGameTime() + e.getPartialTick();
        float t = (now - a.start) / Math.max(1, a.duration);
        if (t < 0f || t > 1f) return;

        PoseStack ps = e.getPoseStack();
        float side = e.getHand() == InteractionHand.MAIN_HAND ? 1f : -1f;
        float s = Mth.sin(t * Mth.PI);

        switch (a.anim) {
            case PUNCH -> ps.translate(0, 0.05f * s, -0.6f * s);
            case SLASH -> {
                ps.translate(0, -0.1f * s, -0.2f * s);
                ps.mulPose(Axis.XP.rotationDegrees(-80f * s));
            }
            case SPIN -> ps.mulPose(Axis.ZP.rotationDegrees(side * 360f * ease(t)));
            case BEAM, CHARGE, DOMAIN, CLAP -> {
                float in = Math.min(1f, t * 4f);
                ps.translate(-0.4f * side * in, 0.25f * in, -0.1f * in);
                ps.translate(Mth.sin(now * 2.3f) * 0.01f, Mth.cos(now * 2.9f) * 0.01f, 0);
            }
            case DASH -> ps.translate(0, -0.15f * s, -0.4f * s);
            case LEAP -> ps.translate(0, -0.3f * s, 0);
            case GUARD -> {
                ps.translate(-0.3f * side, 0.25f, -0.2f);
                ps.mulPose(Axis.ZP.rotationDegrees(-25f * side));
            }
            case HEAL -> ps.translate(0, 0.1f * s, 0);
            case STOMP -> ps.translate(0, -0.2f * s, 0);
            default -> {
            }
        }
    }

    // ------------------------------------------------------------------ camera

    @SubscribeEvent
    public static void onCamera(ViewportEvent.ComputeCameraAngles e) {
        if (ClientState.shakeTicks <= 0 || ClientState.shakeTotal <= 0) return;
        float f = ClientState.shakeTicks / (float) ClientState.shakeTotal;
        float amp = ClientState.shake * f;
        double tt = ClientState.age + e.getPartialTick();
        e.setPitch(e.getPitch() + (float) Math.sin(tt * 2.1) * amp * 2.5f);
        e.setYaw(e.getYaw() + (float) Math.cos(tt * 1.7) * amp * 2.5f);
        e.setRoll(e.getRoll() + (float) Math.sin(tt * 2.9) * amp * 3f);
    }

    @SubscribeEvent
    public static void onFov(ViewportEvent.ComputeFov e) {
        if (ClientState.shakeTicks <= 0 || ClientState.shakeTotal <= 0 || ClientState.fov <= 0f) return;
        float progress = 1f - ClientState.shakeTicks / (float) ClientState.shakeTotal;
        e.setFOV(e.getFOV() * (1.0 - ClientState.fov * progress));
    }
}
