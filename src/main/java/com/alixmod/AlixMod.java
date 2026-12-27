package com.alixmod;

import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.*;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.*;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.*;

import java.util.List;

@Mod(AlixMod.ID)
public class AlixMod {
    public static final String ID = "alixmod";
    public static final int INVITE_TICKS = 8 * 60 * 20; // 8 minutos
    private static final List<String> ORDERS =
            List.of("ven", "sigue", "quieta", "madera", "piedra", "hierro", "diamante", "ataca", "inventario", "ayuda");

    public static final DeferredRegister<EntityType<?>> ENTITIES =
            DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, ID);
    public static final RegistryObject<EntityType<AlixEntity>> ALIX = ENTITIES.register("alix",
            () -> EntityType.Builder.of(AlixEntity::new, MobCategory.CREATURE).sized(0.6f, 1.8f).build("alix"));
    public static final RegistryObject<EntityType<NullEntity>> NULL = ENTITIES.register("null",
            () -> EntityType.Builder.of(NullEntity::new, MobCategory.MONSTER).sized(0.6f, 1.8f).build("null"));

    public AlixMod() {
        IEventBus bus = FMLJavaModLoadingContext.get().getModEventBus();
        ENTITIES.register(bus);
        bus.addListener(this::attributes);
        MinecraftForge.EVENT_BUS.addListener(this::commands);
        MinecraftForge.EVENT_BUS.addListener(this::chat);
        MinecraftForge.EVENT_BUS.addListener(this::login);
        MinecraftForge.EVENT_BUS.addListener(this::tick);
    }

    private void attributes(EntityAttributeCreationEvent e) {
        e.put(ALIX.get(), AlixEntity.attributes().build());
        e.put(NULL.get(), NullEntity.attributes().build());
    }

    private void commands(RegisterCommandsEvent e) {
        var alix = Commands.literal("alix");
        for (String order : ORDERS)
            alix.then(Commands.literal(order).executes(c -> {
                order(c.getSource().getPlayerOrException(), order);
                return 1;
            }));
        e.getDispatcher().register(alix);
        e.getDispatcher().register(Commands.literal("tphere").then(Commands.literal("alix").executes(c -> {
            order(c.getSource().getPlayerOrException(), "ven");
            return 1;
        })));
    }

    private void chat(ServerChatEvent e) {
        String text = e.getRawText().trim().toLowerCase();
        String order = text.equals("tphere alix") ? "ven"
                : text.startsWith("alix ") ? text.substring(5) : "";
        if (ORDERS.contains(order)) {
            ServerPlayer p = e.getPlayer();
            p.server.execute(() -> order(p, order));
        }
    }

    private void login(PlayerEvent.PlayerLoggedInEvent e) {
        if (e.getEntity() instanceof ServerPlayer p) p.server.execute(() -> order(p, "ven"));
    }

    private void tick(TickEvent.LevelTickEvent e) {
        if (e.phase != TickEvent.Phase.END || !(e.level instanceof ServerLevel level)
                || level.dimension() != Level.OVERWORLD || level.players().isEmpty()) return;
        AlixData data = AlixData.get(level.getServer());
        if (!data.invited && level.getGameTime() >= INVITE_TICKS) {
            data.invited = true;
            data.countdown = 100;
            data.setDirty();
            broadcast(level.getServer(), "<Alix> Voy a invitar a un amigo");
        }
        if (data.countdown > 0) {
            data.countdown--;
            data.setDirty();
            if (data.countdown == 0) {
                ServerPlayer p = level.players().get(0);
                NullEntity n = NULL.get().create(level);
                n.moveTo(p.getX() + 4, p.getY(), p.getZ() + 4, 0, 0);
                level.addFreshEntity(n);
                broadcast(level.getServer(), "§enull se ha unido a la partida");
            }
        }
    }

    private static AlixEntity find(ServerPlayer p) {
        AlixData data = AlixData.get(p.server);
        for (ServerLevel level : p.server.getAllLevels())
            if (data.alix != null && level.getEntity(data.alix) instanceof AlixEntity a && a.isAlive()) return a;
        return null;
    }

    private static void order(ServerPlayer p, String order) {
        AlixEntity alix = find(p);
        if (alix == null) {
            alix = ALIX.get().create(p.serverLevel());
            alix.moveTo(p.getX() + 1.5, p.getY(), p.getZ(), 0, 0);
            AlixData data = AlixData.get(p.server);
            data.alix = alix.getUUID();
            data.setDirty();
            p.serverLevel().addFreshEntity(alix);
            broadcast(p.server, "§eAlix se ha unido a la partida");
        }
        switch (order) {
            case "ven" -> {
                alix.teleportTo(p.serverLevel(), p.getX() + 1.5, p.getY(), p.getZ(), java.util.Set.of(), 0, 0);
                AlixEntity moved = find(p);
                if (moved != null) moved.setOrder("sigue");
            }
            case "inventario" -> p.openMenu(new SimpleMenuProvider((id, inv, pl) ->
                    ChestMenu.threeRows(id, inv, AlixData.get(p.server).inventory), Component.literal("Inventario de Alix")));
            case "ayuda" -> p.sendSystemMessage(Component.literal("<Alix> " + nextStep(p)));
            default -> {
                alix.setOrder(order);
                p.sendSystemMessage(Component.literal("<Alix> Vale: " + order));
            }
        }
    }

    private static String nextStep(ServerPlayer p) {
        var inv = p.getInventory();
        if (p.level().dimension() == Level.END) return "Rompe los cristales de las torres y luego ve a por el dragon.";
        if (inv.countItem(Items.ENDER_EYE) >= 12) return "Lanza un ojo de ender y sigue hacia donde vaya, al stronghold.";
        if (p.level().dimension() == Level.NETHER) return "Busca una fortaleza (blaze rods) y consigue perlas de ender.";
        if (inv.countItem(Items.DIAMOND_PICKAXE) > 0) return "Consigue obsidiana y un mechero, y vamos al Nether.";
        if (inv.countItem(Items.IRON_PICKAXE) > 0) return "Ahora diamantes, baja hasta Y=-58.";
        if (inv.countItem(Items.STONE_PICKAXE) > 0) return "Toca hierro y comida. Prueba /alix hierro.";
        return "Primero madera y un pico de piedra. Prueba /alix madera.";
    }

    public static void broadcast(MinecraftServer server, String text) {
        server.getPlayerList().broadcastSystemMessage(Component.literal(text), false);
    }
}
