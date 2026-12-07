package com.jjs.mod.client;

import net.minecraft.client.Minecraft;

public final class ClientHooks {
    private ClientHooks() {}

    public static void openSelect() {
        Minecraft.getInstance().setScreen(new CharacterScreen());
    }
}
