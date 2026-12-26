package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class SpreadingSnowyBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before SpreadingSnowyBlock/canStayAlive(BlockState, LevelReader, BlockPos)/call above", """
                // Paper start - Perf: optimize dirt and snow spreading
                return canStayAlive(level.getChunk(pos), state, pos);
            }
            private static boolean canStayAlive(final net.minecraft.world.level.chunk.ChunkAccess chunk, final BlockState state, final BlockPos pos) {
                // Paper end - Perf: optimize dirt and snow spreading
        """);
        source.replace("SpreadingSnowyBlock/canStayAlive(BlockState, LevelReader, BlockPos)/call getBlockState", """
                BlockState aboveState = chunk.getBlockState(above); // Paper - Perf: optimize dirt and snow spreading
        """);
        source.insert("before SpreadingSnowyBlock/canPropagate(BlockState, LevelReader, BlockPos)/call above", """
                // Paper start - Perf: optimize dirt and snow spreading
                return canPropagate(level.getChunk(pos), state, pos);
            }

            private static boolean canPropagate(final net.minecraft.world.level.chunk.ChunkAccess chunk, final BlockState state, final BlockPos pos) {
                // Paper end - Perf: optimize dirt and snow spreading
        """);
        source.replace("SpreadingSnowyBlock/canPropagate(BlockState, LevelReader, BlockPos)/call is", """
                return canStayAlive(chunk, state, pos) && !chunk.getFluidState(above).is(FluidTags.WATER); // Paper - Perf: optimize dirt and snow spreading
        """);
        source.insert("before SpreadingSnowyBlock/randomTick(BlockState, ServerLevel, BlockPos, RandomSource)/call lookupOrThrow", """
                if (this instanceof GrassBlock && level.paperConfig().tickRates.grassSpread != 1 && (level.paperConfig().tickRates.grassSpread < 1 || (net.minecraft.server.MinecraftServer.currentTick + pos.hashCode()) % level.paperConfig().tickRates.grassSpread != 0)) { return; } // Paper - Configurable random tick rates for blocks
        """);
        source.replace("SpreadingSnowyBlock/randomTick(BlockState, ServerLevel, BlockPos, RandomSource)/call canStayAlive", """
                    // Paper start - Perf: optimize dirt and snow spreading
                    final net.minecraft.world.level.chunk.ChunkAccess cachedChunk = level.getChunkIfLoaded(pos);
                    if (cachedChunk == null) { // Is this needed?
                        return;
                    }

                    if (!canStayAlive(cachedChunk, state, pos)) {
                        // Paper end - Perf: optimize dirt and snow spreading
                        // CraftBukkit start
                        if (org.bukkit.craftbukkit.event.CraftEventFactory.callBlockFadeEvent(level, pos, baseBlock.get().defaultBlockState()).isCancelled()) {
                            return;
                        }
                        // CraftBukkit end
        """);
        source.replace("before SpreadingSnowyBlock/randomTick(BlockState, ServerLevel, BlockPos, RandomSource)/call is", "after SpreadingSnowyBlock/randomTick(BlockState, ServerLevel, BlockPos, RandomSource)/call setValue", """
                                // Paper start - Perf: optimize dirt and snow spreading
                                if (pos.getX() == testPos.getX() && pos.getY() == testPos.getY() && pos.getZ() == testPos.getZ()) {
                                    continue;
                                }

                                final net.minecraft.world.level.chunk.ChunkAccess access;
                                if (cachedChunk.locX == testPos.getX() >> 4 && cachedChunk.locZ == testPos.getZ() >> 4) {
                                    access = cachedChunk;
                                } else {
                                    access = level.getChunkAt(testPos);
                                }
                                if (access.getBlockState(testPos).is(baseBlock.get()) && SpreadingSnowyBlock.canPropagate(access, defaultBlockState, testPos)) {
                                    org.bukkit.craftbukkit.event.CraftEventFactory.handleBlockSpreadEvent(level, pos, testPos, defaultBlockState.setValue(SNOWY, isSnowySetting(access.getBlockState(testPos.above()))), Block.UPDATE_ALL); // CraftBukkit
                                    // Paper end - Perf: optimize dirt and snow spreading
        """);
    }
}
