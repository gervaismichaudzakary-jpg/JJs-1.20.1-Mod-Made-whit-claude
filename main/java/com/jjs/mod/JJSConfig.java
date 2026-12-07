package com.jjs.mod;

import net.minecraftforge.common.ForgeConfigSpec;

public final class JJSConfig {
    public static final ForgeConfigSpec SPEC;
    public static final ForgeConfigSpec.BooleanValue BLOCK_DAMAGE;
    public static final ForgeConfigSpec.DoubleValue CE_REGEN;
    public static final ForgeConfigSpec.DoubleValue BLACK_FLASH_CHANCE;
    public static final ForgeConfigSpec.DoubleValue JACKPOT_CHANCE;

    static {
        ForgeConfigSpec.Builder b = new ForgeConfigSpec.Builder();
        BLOCK_DAMAGE = b.comment("Ultimates and big moves destroy blocks (Hollow Purple, World Cutting Slash, ...)")
                .define("blockDamage", true);
        CE_REGEN = b.comment("Cursed energy regenerated per second (before the technique's multiplier)")
                .defineInRange("ceRegenPerSecond", 5.0, 0.0, 1000.0);
        BLACK_FLASH_CHANCE = b.comment("Base chance for a melee hit to land a Black Flash")
                .defineInRange("blackFlashChance", 0.04, 0.0, 1.0);
        JACKPOT_CHANCE = b.comment("Chance Hakari's Idle Death Gamble hits the jackpot")
                .defineInRange("jackpotChance", 0.25, 0.0, 1.0);
        SPEC = b.build();
    }

    private JJSConfig() {}
}
