package com.jjs.mod;

import net.minecraft.server.level.ServerPlayer;

import java.util.function.Predicate;

/** One ability. The action returns true when it was actually used (cost + cooldown are then applied). */
public record Move(String name, int cost, int cooldown, Anim anim, int animTicks, Predicate<ServerPlayer> action) {
}
