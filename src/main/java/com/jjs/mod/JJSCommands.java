package com.jjs.mod;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

public final class JJSCommands {
    private JJSCommands() {}

    public static void register(CommandDispatcher<CommandSourceStack> d) {
        d.register(Commands.literal("jjs")
                .then(Commands.literal("set")
                        .then(Commands.argument("technique", StringArgumentType.word())
                                .suggests((ctx, b) -> SharedSuggestionProvider.suggest(Techniques.ids(), b))
                                .executes(c -> {
                                    ServerPlayer p = c.getSource().getPlayerOrException();
                                    String id = StringArgumentType.getString(c, "technique");
                                    int idx = Techniques.indexOf(id);
                                    if (idx < 0) {
                                        c.getSource().sendFailure(Component.literal("Unknown technique: " + id));
                                        return 0;
                                    }
                                    AbilityManager.select(p, idx);
                                    return 1;
                                })))
                .then(Commands.literal("list").executes(c -> {
                    for (Technique t : Techniques.ALL) {
                        c.getSource().sendSuccess(() -> Component.literal(t.id + " - " + t.name + " (" + t.tagline + ")"), false);
                    }
                    return Techniques.ALL.length;
                }))
                .then(Commands.literal("refill").executes(c -> {
                    ServerPlayer p = c.getSource().getPlayerOrException();
                    PlayerData data = PlayerData.get(p);
                    data.resetCombat();
                    AbilityManager.sync(p, data);
                    c.getSource().sendSuccess(() -> Component.literal("Cursed energy and cooldowns restored"), false);
                    return 1;
                })));
    }
}
