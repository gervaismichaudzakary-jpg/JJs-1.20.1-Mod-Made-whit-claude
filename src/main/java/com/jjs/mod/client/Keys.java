package com.jjs.mod.client;

import net.minecraft.client.KeyMapping;
import org.lwjgl.glfw.GLFW;

public final class Keys {
    private Keys() {}

    private static final String CAT = "key.categories.jjs";

    /** Z, X, C, V = moves, R = ultimate, B = domain / special. */
    public static final KeyMapping[] MOVES = {
            new KeyMapping("key.jjs.move1", GLFW.GLFW_KEY_Z, CAT),
            new KeyMapping("key.jjs.move2", GLFW.GLFW_KEY_X, CAT),
            new KeyMapping("key.jjs.move3", GLFW.GLFW_KEY_C, CAT),
            new KeyMapping("key.jjs.move4", GLFW.GLFW_KEY_V, CAT),
            new KeyMapping("key.jjs.ultimate", GLFW.GLFW_KEY_R, CAT),
            new KeyMapping("key.jjs.domain", GLFW.GLFW_KEY_B, CAT),
    };
    public static final KeyMapping RCT = new KeyMapping("key.jjs.rct", GLFW.GLFW_KEY_G, CAT);
    public static final KeyMapping SELECT = new KeyMapping("key.jjs.select", GLFW.GLFW_KEY_H, CAT);
}
