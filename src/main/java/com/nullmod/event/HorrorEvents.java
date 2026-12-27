package com.nullmod.event;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.nullmod.NullMod;
import com.nullmod.config.NullConfig;
import com.nullmod.entity.NullEntity;
import com.nullmod.registry.ModEntities;
import com.nullmod.world.Corruption;
import com.nullmod.world.NullData;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.*;
import net.minecraft.sounds.*;
import net.minecraft.world.effect.*;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import java.util.*;

@Mod.EventBusSubscriber(modid = NullMod.ID)
public class HorrorEvents {
    private static final Map<UUID, Integer> NEXT = new HashMap<>();
    private static final String[] MESSAGES = {"te veo", "este mundo ya no es tuyo", "no mires atras",
            "¿quien ha cerrado la puerta?", "ya estoy dentro"};

    @SubscribeEvent
    public static void commands(RegisterCommandsEvent e) {
        e.getDispatcher().register(Commands.literal("null").requires(s -> s.hasPermission(2))
                .then(Commands.literal("fase").then(Commands.argument("n", IntegerArgumentType.integer(0, 4))
                        .executes(c -> {
                            NullData.get(c.getSource().getServer()).setPhase(IntegerArgumentType.getInteger(c, "n"));
                            return 1;
                        })))
                .then(Commands.literal("brote").executes(c -> {
                    ServerPlayer p = c.getSource().getPlayerOrException();
                    burst(p.serverLevel(), p, 4);
                    return 1;
                }))
                .then(Commands.literal("aparece").executes(c -> {
                    appear(c.getSource().getPlayerOrException());
                    return 1;
                })));
    }

    @SubscribeEvent
    public static void tick(TickEvent.ServerTickEvent e) {
        if (e.phase != TickEvent.Phase.END || e.getServer().getPlayerList().getPlayers().isEmpty()) return;
        NullData data = NullData.get(e.getServer());
        // la corrupcion empieza cuando Alix ya ha invitado a su amigo
        if (com.alixmod.AlixData.get(e.getServer()).invited) data.ticks++;
        data.setDirty();
        if (e.getServer().getTickCount() % 20 != 0) return;
        int phase = data.phase();

        for (ServerPlayer p : e.getServer().getPlayerList().getPlayers()) {
            ServerLevel level = p.serverLevel();
            if (level.dimension() != Level.OVERWORLD || p.isSpectator()) continue;
            int stay = data.remember(new ChunkPos(p.blockPosition()).toLong());
            if (phase >= 2) {
                if (NullConfig.CORRUPTION.get())
                    Corruption.spread(level, p.blockPosition(), stay > 600 ? phase * 4 : phase);
                level.sendParticles(p, ParticleTypes.REVERSE_PORTAL, false,
                        p.getX(), p.getY() + 1, p.getZ(), phase * 4, 6, 2, 6, 0.01);
            }
            if (phase == 0) continue;
            // brote de corrupcion: de media cada 5 minutos a partir de la fase 2
            if (phase >= 2 && level.random.nextInt(300) == 0) burst(level, p, phase);
            int wait = NEXT.merge(p.getUUID(), -1, Integer::sum);
            if (wait <= 0) {
                if (NEXT.get(p.getUUID()) == 0) randomEvent(level, p, phase);
                NEXT.put(p.getUUID(), 120 - phase * 20 + level.random.nextInt(90));
            }
        }
    }

    private static void randomEvent(ServerLevel level, ServerPlayer p, int phase) {
        switch (level.random.nextInt(phase >= 2 ? 6 : 3)) {
            case 0 -> appear(p);
            case 1 -> sound(p, SoundEvents.GRASS_STEP, 0.7f); // pasos detras de ti
            case 2 -> sound(p, phase > 1 ? SoundEvents.VILLAGER_AMBIENT : SoundEvents.ENDERMAN_STARE, 0.5f);
            case 3 -> p.sendSystemMessage(Component.literal(
                    "§8<NULL> " + MESSAGES[level.random.nextInt(MESSAGES.length)]));
            case 4 -> {
                p.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 60 * phase));
                sound(p, SoundEvents.WARDEN_HEARTBEAT, 0.8f);
            }
            default -> appear(p);
        }
    }

    private static void burst(ServerLevel level, ServerPlayer p, int phase) {
        if (!NullConfig.CORRUPTION.get()) return;
        Corruption.spread(level, p.blockPosition(), phase * 150);
        level.sendParticles(p, ParticleTypes.SQUID_INK, false,
                p.getX(), p.getY() + 1, p.getZ(), 200, 8, 2, 8, 0.05);
        p.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 160));
        sound(p, SoundEvents.WARDEN_ROAR, 0.5f);
        p.sendSystemMessage(Component.literal("§4<NULL> tu mundo ahora es mio"));
    }

    private static void sound(ServerPlayer p, SoundEvent sound, float pitch) {
        BlockPos behind = BlockPos.containing(p.position().subtract(p.getLookAngle().scale(6)));
        p.serverLevel().playSound(null, behind, sound, SoundSource.HOSTILE, 1f, pitch);
    }

    private static void appear(ServerPlayer p) {
        ServerLevel level = p.serverLevel();
        if (!level.getEntities(ModEntities.NULL.get(), n -> n.distanceTo(p) < 96).isEmpty()) return;
        for (int i = 0; i < 20; i++) {
            double angle = level.random.nextDouble() * Math.PI * 2;
            int dist = 18 + level.random.nextInt(20);
            int x = (int) (p.getX() + Math.cos(angle) * dist);
            int z = (int) (p.getZ() + Math.sin(angle) * dist);
            if (!level.hasChunkAt(new BlockPos(x, p.getBlockY(), z))) continue;
            int y = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);
            NullEntity n = ModEntities.NULL.get().create(level);
            n.moveTo(x + 0.5, p.getY() < y - 8 ? p.getY() : y, z + 0.5, 0, 0);
            if (level.noCollision(n)) {
                level.addFreshEntity(n);
                return;
            }
        }
    }
}
