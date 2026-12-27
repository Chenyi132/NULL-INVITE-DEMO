package com.nullmod.client;

import com.nullmod.NullMod;
import com.nullmod.config.NullConfig;
import com.nullmod.entity.NullEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.commands.Commands;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.effect.MobEffects;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterClientCommandsEvent;
import net.minecraftforge.client.event.RenderGuiEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = NullMod.ID, value = Dist.CLIENT)
public class JumpScare {
    private static final ResourceLocation FACE = new ResourceLocation(NullMod.ID, "textures/gui/scare.png");
    private static int showing;
    private static int cooldown = 1200;

    private static void scare() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return;
        showing = 18;
        mc.player.playSound(SoundEvents.ENDERMAN_SCREAM, 1f, 0.5f);
        mc.player.playSound(SoundEvents.WARDEN_ROAR, 1f, 1.3f);
    }

    @SubscribeEvent
    public static void commands(RegisterClientCommandsEvent e) {
        e.getDispatcher().register(Commands.literal("susto").executes(c -> {
            scare();
            return 1;
        }));
    }

    @SubscribeEvent
    public static void tick(TickEvent.ClientTickEvent e) {
        if (e.phase != TickEvent.Phase.END) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || mc.player == null) { showing = 0; return; }
        if (mc.isPaused()) return;
        if (showing > 0) showing--;
        if (cooldown > 0) { cooldown--; return; }
        if (!NullConfig.JUMPSCARES.get()) return;

        boolean danger = mc.player.hasEffect(MobEffects.DARKNESS);
        for (var entity : mc.level.entitiesForRendering()) {
            boolean enemy = entity instanceof NullEntity
                    || entity instanceof com.alixmod.NullEntity n && n.isAngry();
            if (enemy && entity.distanceTo(mc.player) < 24) danger = true;
        }
        // con peligro, de media un susto cada 30 segundos
        if (danger && mc.level.random.nextInt(600) == 0) {
            scare();
            cooldown = 1800;
        }
    }

    @SubscribeEvent
    public static void render(RenderGuiEvent.Post e) {
        if (showing <= 0) return;
        int w = e.getWindow().getGuiScaledWidth();
        int h = e.getWindow().getGuiScaledHeight();
        int size = (int) (h * (1.1 + (18 - showing) * 0.03));
        int jitter = (showing % 3 - 1) * 6;
        e.getGuiGraphics().fill(0, 0, w, h, 0xFF000000);
        e.getGuiGraphics().blit(FACE, (w - size) / 2 + jitter, (h - size) / 2 - jitter,
                0, 0, size, size, size, size);
    }
}
