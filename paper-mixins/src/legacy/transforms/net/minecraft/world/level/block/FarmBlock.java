package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class FarmBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after FarmBlock/randomTick(BlockState, ServerLevel, BlockPos, RandomSource)/i", """
                if (i > 0 && world.paperConfig().tickRates.wetFarmland != 1 && (world.paperConfig().tickRates.wetFarmland < 1 || (net.minecraft.server.MinecraftServer.currentTick + pos.hashCode()) % world.paperConfig().tickRates.wetFarmland != 0)) { return; } // Paper - Configurable random tick rates for blocks
                if (i == 0 && world.paperConfig().tickRates.dryFarmland != 1 && (world.paperConfig().tickRates.dryFarmland < 1 || (net.minecraft.server.MinecraftServer.currentTick + pos.hashCode()) % world.paperConfig().tickRates.dryFarmland != 0)) { return; } // Paper - Configurable random tick rates for blocks
        """);
        source.replace("head FarmBlock/isNearWater(LevelReader, BlockPos)", "after FarmBlock/isNearWater(LevelReader, BlockPos)/iterator", """
                // Paper start - Perf: remove abstract block iteration
                int xOff = pos.getX();
                int yOff = pos.getY();
                int zOff = pos.getZ();
        """);
        source.replace("FarmBlock/isNearWater(LevelReader, BlockPos)/blockposition1", """
                for (int dz = -4; dz <= 4; ++dz) {
                    int z = dz + zOff;
                    for (int dx = -4; dx <= 4; ++dx) {
                        int x = xOff + dx;
                        for (int dy = 0; dy <= 1; ++dy) {
                            int y = dy + yOff;
                            net.minecraft.world.level.chunk.LevelChunk chunk = (net.minecraft.world.level.chunk.LevelChunk)world.getChunk(x >> 4, z >> 4);
                            net.minecraft.world.level.material.FluidState fluid = chunk.getBlockStateFinal(x, y, z).getFluidState();
                            if (fluid.is(FluidTags.WATER)) {
                                return true;
                            }
                        }
                    }
                }
        """);
        source.replace("before FarmBlock/isNearWater(LevelReader, BlockPos)/do_while_loop", "tail FarmBlock/isNearWater(LevelReader, BlockPos)", """
                return false;
                // Paper end - Perf: remove abstract block iteration
        """);
    }
}
