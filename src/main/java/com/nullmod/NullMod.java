package com.nullmod;

import com.nullmod.config.NullConfig;
import com.nullmod.registry.ModEntities;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

@Mod(NullMod.ID)
public class NullMod {
    public static final String ID = "nullmod";

    public NullMod() {
        ModEntities.ENTITIES.register(FMLJavaModLoadingContext.get().getModEventBus());
        ModLoadingContext.get().registerConfig(ModConfig.Type.COMMON, NullConfig.SPEC);
    }
}
