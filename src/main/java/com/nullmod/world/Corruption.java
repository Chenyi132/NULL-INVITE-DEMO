package com.nullmod.world;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;

/** Solo cambia bloques naturales, nunca construcciones. */
public class Corruption {
    public static void spread(ServerLevel level, BlockPos center, int attempts) {
        RandomSource r = level.random;
        for (int i = 0; i < attempts; i++) {
            int x = center.getX() + r.nextInt(33) - 16;
            int z = center.getZ() + r.nextInt(33) - 16;
            if (!level.hasChunkAt(new BlockPos(x, center.getY(), z))) continue;
            BlockPos pos = new BlockPos(x, level.getHeight(Heightmap.Types.MOTION_BLOCKING, x, z) - 1, z);
            if (center.getY() < pos.getY() - 8) // en cuevas
                pos = new BlockPos(x, center.getY() + r.nextInt(5) - 2, z);
            BlockState s = level.getBlockState(pos);
            if (s.is(Blocks.GRASS_BLOCK)) level.setBlockAndUpdate(pos, Blocks.MYCELIUM.defaultBlockState());
            else if (s.is(Blocks.DIRT)) level.setBlockAndUpdate(pos, Blocks.SOUL_SOIL.defaultBlockState());
            else if (s.is(Blocks.STONE)) level.setBlockAndUpdate(pos, Blocks.BLACKSTONE.defaultBlockState());
            else if (s.getBlock() instanceof LeavesBlock && !s.getValue(LeavesBlock.PERSISTENT))
                level.removeBlock(pos, false);
        }
    }
}
