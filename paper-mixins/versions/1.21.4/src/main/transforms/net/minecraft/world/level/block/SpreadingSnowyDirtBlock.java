package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class SpreadingSnowyDirtBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("head SpreadingSnowyDirtBlock/canBeGrass(BlockState, LevelReader, BlockPos)", """
                // Paper start - Perf: optimize dirt and snow spreading
                return canBeGrass(levelReader.getChunk(pos), state, levelReader, pos);
            }
            private static boolean canBeGrass(net.minecraft.world.level.chunk.ChunkAccess chunk, BlockState state, LevelReader levelReader, BlockPos pos) {
                // Paper end - Perf: optimize dirt and snow spreading
        """);
        source.replace("SpreadingSnowyDirtBlock/canBeGrass(BlockState, LevelReader, BlockPos)/blockState", """
                BlockState blockState = chunk.getBlockState(blockPos); // Paper - Perf: optimize dirt and snow spreading
        """);
        source.insert("head SpreadingSnowyDirtBlock/canPropagate(BlockState, LevelReader, BlockPos)", """
                // Paper start - Perf: optimize dirt and snow spreading
                return canPropagate(level.getChunk(pos), state, level, pos);
            }

            private static boolean canPropagate(net.minecraft.world.level.chunk.ChunkAccess chunk, BlockState state, LevelReader level, BlockPos pos) {
                // Paper end - Perf: optimize dirt and snow spreading
        """);
        source.replace("before SpreadingSnowyDirtBlock/canPropagate(BlockState, LevelReader, BlockPos)/return", "tail SpreadingSnowyDirtBlock/canPropagate(BlockState, LevelReader, BlockPos)", """
                return canBeGrass(chunk, state, level, pos) && !chunk.getFluidState(blockPos).is(FluidTags.WATER); // Paper - Perf: optimize dirt and snow spreading
        """);
        source.replace("SpreadingSnowyDirtBlock/randomTick(BlockState, ServerLevel, BlockPos, RandomSource)/use state", """
                if (this instanceof GrassBlock && level.paperConfig().tickRates.grassSpread != 1 && (level.paperConfig().tickRates.grassSpread < 1 || (net.minecraft.server.MinecraftServer.currentTick + pos.hashCode()) % level.paperConfig().tickRates.grassSpread != 0)) { return; } // Paper - Configurable random tick rates for blocks
                // Paper start - Perf: optimize dirt and snow spreading
                final net.minecraft.world.level.chunk.ChunkAccess cachedBlockChunk = level.getChunkIfLoaded(pos);
                if (cachedBlockChunk == null) { // Is this needed?
                    return;
                }

                if (!canBeGrass(cachedBlockChunk, state, level, pos)) {
                    // Paper end - Perf: optimize dirt and snow spreading
                    // CraftBukkit start
                    if (org.bukkit.craftbukkit.event.CraftEventFactory.callBlockFadeEvent(level, pos, Blocks.DIRT.defaultBlockState()).isCancelled()) {
                        return;
                    }
                    // CraftBukkit end
        """);
        source.replace("before SpreadingSnowyDirtBlock/randomTick(BlockState, ServerLevel, BlockPos, RandomSource)/call is", "after SpreadingSnowyDirtBlock/randomTick(BlockState, ServerLevel, BlockPos, RandomSource)/use SNOWY", """
                            // Paper start - Perf: optimize dirt and snow spreading
                            if (pos.getX() == blockPos.getX() && pos.getY() == blockPos.getY() && pos.getZ() == blockPos.getZ()) {
                                continue;
                            }

                            final net.minecraft.world.level.chunk.ChunkAccess access;
                            if (cachedBlockChunk.locX == blockPos.getX() >> 4 && cachedBlockChunk.locZ == blockPos.getZ() >> 4) {
                                access = cachedBlockChunk;
                            } else {
                                access = level.getChunkAt(blockPos);
                            }
                            if (access.getBlockState(blockPos).is(Blocks.DIRT) && SpreadingSnowyDirtBlock.canPropagate(access, blockState, level, blockPos)) {
                                org.bukkit.craftbukkit.event.CraftEventFactory.handleBlockSpreadEvent(level, pos, blockPos, (BlockState) blockState.setValue(SpreadingSnowyDirtBlock.SNOWY, isSnowySetting(access.getBlockState(blockPos.above())))); // CraftBukkit
                                // Paper end - Perf: optimize dirt and snow spreading
        """);
    }
}
