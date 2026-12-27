package com.nullmod.config;

import net.minecraftforge.common.ForgeConfigSpec;

public class NullConfig {
    public static final ForgeConfigSpec SPEC;
    public static final ForgeConfigSpec.IntValue MINUTES_PER_PHASE;
    public static final ForgeConfigSpec.BooleanValue CORRUPTION;
    public static final ForgeConfigSpec.BooleanValue JUMPSCARES;

    static {
        ForgeConfigSpec.Builder b = new ForgeConfigSpec.Builder();
        MINUTES_PER_PHASE = b.defineInRange("minutesPerPhase", 15, 1, 600);
        CORRUPTION = b.define("worldCorruption", true);
        JUMPSCARES = b.define("jumpscares", true);
        SPEC = b.build();
    }
}
