package com.alixmod;

import net.minecraft.nbt.*;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.level.saveddata.SavedData;
import java.util.UUID;

/** Inventario de Alix y estado de la historia, guardados con el mundo. */
public class AlixData extends SavedData {
    public final SimpleContainer inventory = new SimpleContainer(27);
    public boolean invited;
    public int countdown = -1;
    public UUID alix;

    public AlixData() {
        inventory.addListener(c -> setDirty());
    }

    public static AlixData get(MinecraftServer server) {
        return server.overworld().getDataStorage().computeIfAbsent(AlixData::load, AlixData::new, "alixmod");
    }

    private static AlixData load(CompoundTag tag) {
        AlixData d = new AlixData();
        d.inventory.fromTag(tag.getList("inv", Tag.TAG_COMPOUND));
        d.invited = tag.getBoolean("invited");
        d.countdown = tag.getInt("countdown");
        if (tag.hasUUID("alix")) d.alix = tag.getUUID("alix");
        return d;
    }

    @Override
    public CompoundTag save(CompoundTag tag) {
        tag.put("inv", inventory.createTag());
        tag.putBoolean("invited", invited);
        tag.putInt("countdown", countdown);
        if (alix != null) tag.putUUID("alix", alix);
        return tag;
    }
}
