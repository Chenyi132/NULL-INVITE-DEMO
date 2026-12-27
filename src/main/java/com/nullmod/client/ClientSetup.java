package com.nullmod.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.nullmod.NullMod;
import com.nullmod.entity.NullEntity;
import com.nullmod.registry.ModEntities;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.*;
import net.minecraft.client.renderer.entity.layers.EyesLayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = NullMod.ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public class ClientSetup {
    private static final ResourceLocation BODY = new ResourceLocation(NullMod.ID, "textures/entity/null.png");
    private static final RenderType EYES =
            RenderType.eyes(new ResourceLocation(NullMod.ID, "textures/entity/null_eyes.png"));

    @SubscribeEvent
    public static void renderers(EntityRenderersEvent.RegisterRenderers e) {
        e.registerEntityRenderer(ModEntities.NULL.get(), Renderer::new);
    }

    static class Renderer extends HumanoidMobRenderer<NullEntity, HumanoidModel<NullEntity>> {
        Renderer(EntityRendererProvider.Context c) {
            super(c, new HumanoidModel<>(c.bakeLayer(ModelLayers.ZOMBIE)), 0.5f);
            addLayer(new EyesLayer<NullEntity, HumanoidModel<NullEntity>>(this) {
                @Override
                public RenderType renderType() {
                    return EYES;
                }
            });
        }

        @Override
        public ResourceLocation getTextureLocation(NullEntity e) {
            return BODY;
        }
    }
}
