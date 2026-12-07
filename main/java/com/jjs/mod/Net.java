package com.jjs.mod;

import com.jjs.mod.client.ClientState;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;

import java.util.UUID;
import java.util.function.Supplier;

public final class Net {
    private static final String PROTOCOL = "1";
    public static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
            new ResourceLocation(JJSMod.MODID, "main"), () -> PROTOCOL, PROTOCOL::equals, PROTOCOL::equals);

    private Net() {}

    public static void register() {
        int id = 0;
        CHANNEL.registerMessage(id++, ActionMsg.class, ActionMsg::encode, ActionMsg::decode, ActionMsg::handle);
        CHANNEL.registerMessage(id++, SelectMsg.class, SelectMsg::encode, SelectMsg::decode, SelectMsg::handle);
        CHANNEL.registerMessage(id++, StateMsg.class, StateMsg::encode, StateMsg::decode, StateMsg::handle);
        CHANNEL.registerMessage(id++, AnimMsg.class, AnimMsg::encode, AnimMsg::decode, AnimMsg::handle);
        CHANNEL.registerMessage(id++, FxMsg.class, FxMsg::encode, FxMsg::decode, FxMsg::handle);
    }

    // ------------------------------------------------------------------ server -> client helpers

    public static void sendAnim(ServerPlayer p, Anim a, int ticks) {
        if (a == Anim.NONE) return;
        CHANNEL.send(PacketDistributor.TRACKING_ENTITY_AND_SELF.with(() -> p),
                new AnimMsg(p.getUUID(), a.ordinal(), ticks));
    }

    /** Screen flash (ARGB) + camera shake + FOV punch for one player. */
    public static void fx(ServerPlayer p, int argb, int flashTicks, float shake, int shakeTicks, float fov) {
        CHANNEL.send(PacketDistributor.PLAYER.with(() -> p), new FxMsg(argb, flashTicks, shake, shakeTicks, fov));
    }

    public static void sendState(ServerPlayer p, int tech, float ce, float maxCe, int[] cd, boolean rct) {
        CHANNEL.send(PacketDistributor.PLAYER.with(() -> p), new StateMsg(tech, ce, maxCe, cd, rct));
    }

    // ------------------------------------------------------------------ messages

    /** Client -> server: use ability slot 0-5, or 6 = toggle Reverse Cursed Technique. */
    public static final class ActionMsg {
        final int slot;

        public ActionMsg(int slot) {
            this.slot = slot;
        }

        static void encode(ActionMsg m, FriendlyByteBuf b) {
            b.writeVarInt(m.slot);
        }

        static ActionMsg decode(FriendlyByteBuf b) {
            return new ActionMsg(b.readVarInt());
        }

        static void handle(ActionMsg m, Supplier<NetworkEvent.Context> s) {
            NetworkEvent.Context c = s.get();
            c.enqueueWork(() -> {
                ServerPlayer p = c.getSender();
                if (p == null) return;
                if (m.slot == 6) AbilityManager.toggleRct(p);
                else AbilityManager.use(p, m.slot);
            });
            c.setPacketHandled(true);
        }
    }

    /** Client -> server: choose a technique. */
    public static final class SelectMsg {
        final int index;

        public SelectMsg(int index) {
            this.index = index;
        }

        static void encode(SelectMsg m, FriendlyByteBuf b) {
            b.writeVarInt(m.index);
        }

        static SelectMsg decode(FriendlyByteBuf b) {
            return new SelectMsg(b.readVarInt());
        }

        static void handle(SelectMsg m, Supplier<NetworkEvent.Context> s) {
            NetworkEvent.Context c = s.get();
            c.enqueueWork(() -> {
                ServerPlayer p = c.getSender();
                if (p != null) AbilityManager.select(p, m.index);
            });
            c.setPacketHandled(true);
        }
    }

    /** Server -> client: HUD state. */
    public static final class StateMsg {
        final int tech;
        final float ce;
        final float maxCe;
        final int[] cd;
        final boolean rct;

        public StateMsg(int tech, float ce, float maxCe, int[] cd, boolean rct) {
            this.tech = tech;
            this.ce = ce;
            this.maxCe = maxCe;
            this.cd = cd;
            this.rct = rct;
        }

        static void encode(StateMsg m, FriendlyByteBuf b) {
            b.writeInt(m.tech);
            b.writeFloat(m.ce);
            b.writeFloat(m.maxCe);
            for (int i = 0; i < 6; i++) b.writeVarInt(m.cd[i]);
            b.writeBoolean(m.rct);
        }

        static StateMsg decode(FriendlyByteBuf b) {
            int tech = b.readInt();
            float ce = b.readFloat();
            float max = b.readFloat();
            int[] cd = new int[6];
            for (int i = 0; i < 6; i++) cd[i] = b.readVarInt();
            return new StateMsg(tech, ce, max, cd, b.readBoolean());
        }

        static void handle(StateMsg m, Supplier<NetworkEvent.Context> s) {
            NetworkEvent.Context c = s.get();
            c.enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
                    () -> () -> ClientState.onState(m.tech, m.ce, m.maxCe, m.cd, m.rct)));
            c.setPacketHandled(true);
        }
    }

    /** Server -> client: play a body animation on a player. */
    public static final class AnimMsg {
        final UUID id;
        final int anim;
        final int ticks;

        public AnimMsg(UUID id, int anim, int ticks) {
            this.id = id;
            this.anim = anim;
            this.ticks = ticks;
        }

        static void encode(AnimMsg m, FriendlyByteBuf b) {
            b.writeUUID(m.id);
            b.writeVarInt(m.anim);
            b.writeVarInt(m.ticks);
        }

        static AnimMsg decode(FriendlyByteBuf b) {
            return new AnimMsg(b.readUUID(), b.readVarInt(), b.readVarInt());
        }

        static void handle(AnimMsg m, Supplier<NetworkEvent.Context> s) {
            NetworkEvent.Context c = s.get();
            c.enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
                    () -> () -> ClientState.onAnim(m.id, m.anim, m.ticks)));
            c.setPacketHandled(true);
        }
    }

    /** Server -> client: screen flash / camera shake / FOV punch. */
    public static final class FxMsg {
        final int argb;
        final int flashTicks;
        final float shake;
        final int shakeTicks;
        final float fov;

        public FxMsg(int argb, int flashTicks, float shake, int shakeTicks, float fov) {
            this.argb = argb;
            this.flashTicks = flashTicks;
            this.shake = shake;
            this.shakeTicks = shakeTicks;
            this.fov = fov;
        }

        static void encode(FxMsg m, FriendlyByteBuf b) {
            b.writeInt(m.argb);
            b.writeVarInt(m.flashTicks);
            b.writeFloat(m.shake);
            b.writeVarInt(m.shakeTicks);
            b.writeFloat(m.fov);
        }

        static FxMsg decode(FriendlyByteBuf b) {
            return new FxMsg(b.readInt(), b.readVarInt(), b.readFloat(), b.readVarInt(), b.readFloat());
        }

        static void handle(FxMsg m, Supplier<NetworkEvent.Context> s) {
            NetworkEvent.Context c = s.get();
            c.enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
                    () -> () -> ClientState.onFx(m.argb, m.flashTicks, m.shake, m.shakeTicks, m.fov)));
            c.setPacketHandled(true);
        }
    }
}
