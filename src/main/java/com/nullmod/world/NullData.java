package com.nullmod.world;

import com.nullmod.config.NullConfig;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.saveddata.SavedData;
import java.util.HashMap;
import java.util.Map;

/** Progreso de la historia y memoria de zonas, guardados con el mundo. */
public class NullData extends SavedData {
    public long ticks;
    private final Map<String, Integer> visits = new HashMap<>();

    public static NullData get(MinecraftServer server) {
        return server.overworld().getDataStorage().computeIfAbsent(NullData::load, NullData::new, "nullmod");
    }

    public int phase() {
        return (int) Math.min(4, ticks / (NullConfig.MINUTES_PER_PHASE.get() * 1200L));
    }

    public void setPhase(int phase) {
        ticks = phase * NullConfig.MINUTES_PER_PHASE.get() * 1200L;
        setDirty();
    }

    /** Segundos pasados por los jugadores en este chunk. */
    public int remember(long chunk) {
        String key = Long.toString(chunk);
        if (visits.size() > 2000 && !visits.containsKey(key)) visits.values().removeIf(v -> v < 30);
        setDirty();
        return visits.merge(key, 1, Integer::sum);
    }

    private static NullData load(CompoundTag tag) {
        NullData d = new NullData();
        d.ticks = tag.getLong("ticks");
        CompoundTag v = tag.getCompound("visits");
        for (String k : v.getAllKeys()) d.visits.put(k, v.getInt(k));
        return d;
    }

    @Override
    public CompoundTag save(CompoundTag tag) {
        tag.putLong("ticks", ticks);
        CompoundTag v = new CompoundTag();
        visits.forEach(v::putInt);
        tag.put("visits", v);
        return tag;
    }
}
