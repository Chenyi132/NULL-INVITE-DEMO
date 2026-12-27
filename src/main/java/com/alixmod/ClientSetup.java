package com.alixmod;

import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Mob;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = AlixMod.ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public class ClientSetup {
    @SubscribeEvent
    public static void renderers(EntityRenderersEvent.RegisterRenderers e) {
        e.registerEntityRenderer(AlixMod.ALIX.get(), c -> new Skin<>(c, true,
                new ResourceLocation("minecraft", "textures/entity/player/slim/alex.png")));
        e.registerEntityRenderer(AlixMod.NULL.get(), c -> new Skin<>(c, false,
                new ResourceLocation(AlixMod.ID, "textures/entity/null.png")));
    }

    static class Skin<T extends Mob> extends HumanoidMobRenderer<T, PlayerModel<T>> {
        private final ResourceLocation texture;

        Skin(EntityRendererProvider.Context c, boolean slim, ResourceLocation texture) {
            super(c, new PlayerModel<>(c.bakeLayer(slim ? ModelLayers.PLAYER_SLIM : ModelLayers.PLAYER), slim), 0.5f);
            this.texture = texture;
        }

        @Override
        public ResourceLocation getTextureLocation(T entity) {
            return texture;
        }
    }
}
