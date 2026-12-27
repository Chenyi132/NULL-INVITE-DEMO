package com.nullmod.registry;

import com.nullmod.NullMod;
import com.nullmod.entity.NullEntity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.*;

@Mod.EventBusSubscriber(modid = NullMod.ID, bus = Mod.EventBusSubscriber.Bus.MOD)
public class ModEntities {
    public static final DeferredRegister<EntityType<?>> ENTITIES =
            DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, NullMod.ID);
    public static final RegistryObject<EntityType<NullEntity>> NULL = ENTITIES.register("null",
            () -> EntityType.Builder.of(NullEntity::new, MobCategory.MONSTER)
                    .sized(0.6f, 1.95f).clientTrackingRange(8).build("null"));

    @SubscribeEvent
    public static void attributes(EntityAttributeCreationEvent e) {
        e.put(NULL.get(), NullEntity.attributes().build());
    }
}
