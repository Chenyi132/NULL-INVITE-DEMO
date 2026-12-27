package com.alixmod;

import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.io.IOException;
import java.net.InetAddress;
import java.nio.file.*;
import java.util.*;
import java.util.regex.*;

/** Todo ocurre en el PC del jugador: solo se muestra en su pantalla, no se guarda ni se envía. */
@Mod.EventBusSubscriber(modid = AlixMod.ID, value = Dist.CLIENT)
public class CreepyMessages {
    private static int ticks = 0;
    private static int step = 0;

    @SubscribeEvent
    public static void tick(TickEvent.ClientTickEvent e) {
        if (e.phase != TickEvent.Phase.END) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || mc.player == null || mc.isPaused()) return;

        boolean nullNear = false;
        for (var entity : mc.level.entitiesForRendering())
            if (entity instanceof NullEntity n && n.isAngry() && entity.distanceTo(mc.player) < 48) nullNear = true;
        if (!nullNear) { ticks = 0; step = 0; return; }

        if (++ticks % 160 != 0) return;
        String msg = switch (step++ % 5) {
            case 0 -> "I can see you, " + mc.player.getName().getString();
            case 1 -> "Tu IP: " + localIp();
            case 2 -> "Tu PC usa " + System.getProperty("os.name") + "...";
            case 3 -> steam();
            default -> "Don't look behind you.";
        };
        mc.player.displayClientMessage(Component.literal("§4<null> " + msg), false);
    }

    private static String localIp() {
        try {
            return InetAddress.getLocalHost().getHostAddress();
        } catch (IOException e) {
            return "???";
        }
    }

    private static String steam() {
        List<String> games = new ArrayList<>();
        String home = System.getProperty("user.home");
        for (String root : new String[]{"C:/Program Files (x86)/Steam", home + "/.steam/steam",
                home + "/Library/Application Support/Steam"}) {
            Set<Path> libs = new LinkedHashSet<>();
            libs.add(Paths.get(root));
            try {
                Matcher m = Pattern.compile("\"path\"\\s+\"([^\"]+)\"").matcher(
                        Files.readString(Paths.get(root, "steamapps", "libraryfolders.vdf")));
                while (m.find()) libs.add(Paths.get(m.group(1).replace("\\\\", "/")));
            } catch (Exception ignored) { }
            for (Path lib : libs) {
                try (var files = Files.newDirectoryStream(lib.resolve("steamapps"), "appmanifest_*.acf")) {
                    for (Path f : files) {
                        Matcher m = Pattern.compile("\"name\"\\s+\"([^\"]+)\"").matcher(Files.readString(f));
                        if (m.find() && !m.group(1).startsWith("Steamworks") && !games.contains(m.group(1)))
                            games.add(m.group(1));
                    }
                } catch (Exception ignored) { }
            }
        }
        if (games.isEmpty()) return "You can't hide your games from me.";
        Collections.shuffle(games);
        return "He visto tus juegos: " + String.join(", ", games.subList(0, Math.min(3, games.size())));
    }
}
