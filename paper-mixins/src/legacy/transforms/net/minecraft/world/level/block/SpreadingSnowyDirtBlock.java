package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class SpreadingSnowyDirtBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        //? if < 1.20.6 {
        /*source.insert("before access server", """
        import net.minecraft.server.MinecraftServer;
        """);
        *///?}
        source.insert("head SpreadingSnowyDirtBlock/canBeGrass(BlockState, LevelReader, BlockPos)", """
            // Paper start - Perf: optimize dirt and snow spreading
                return canBeGrass(world.getChunk(pos), state, world, pos);
            }
            private static boolean canBeGrass(net.minecraft.world.level.chunk.ChunkAccess chunk, BlockState state, LevelReader world, BlockPos pos) {
            // Paper end - Perf: optimize dirt and snow spreading
        """);
        source.replace("after SpreadingSnowyDirtBlock/canBeGrass(BlockState, LevelReader, BlockPos)/call above", "after SpreadingSnowyDirtBlock/canBeGrass(BlockState, LevelReader, BlockPos)/iblockdata1", """
                BlockState iblockdata1 = chunk.getBlockState(blockposition1); // Paper - Perf: optimize dirt and snow spreading
        """);
        source.insert("head SpreadingSnowyDirtBlock/canPropagate(BlockState, LevelReader, BlockPos)", """
            // Paper start - Perf: optimize dirt and snow spreading
                return canPropagate(world.getChunk(pos), state, world, pos);
            }

            private static boolean canPropagate(net.minecraft.world.level.chunk.ChunkAccess chunk, BlockState state, LevelReader world, BlockPos pos) {
            // Paper end - Perf: optimize dirt and snow spreading
        """);
        source.replace("before SpreadingSnowyDirtBlock/canPropagate(BlockState, LevelReader, BlockPos)/return", "tail SpreadingSnowyDirtBlock/canPropagate(BlockState, LevelReader, BlockPos)", """
                return SpreadingSnowyDirtBlock.canBeGrass(chunk, state, world, pos) && !chunk.getFluidState(blockposition1).is(FluidTags.WATER); // Paper - Perf: optimize dirt and snow spreading
        """);
        source.replace("after SpreadingSnowyDirtBlock/randomTick(BlockState, ServerLevel, BlockPos, RandomSource)/pos", "after SpreadingSnowyDirtBlock/randomTick(BlockState, ServerLevel, BlockPos, RandomSource)/call canBeGrass",
        //? if >= 1.20.6 {
            """
                if (this instanceof GrassBlock && world.paperConfig().tickRates.grassSpread != 1 && (world.paperConfig().tickRates.grassSpread < 1 || (net.minecraft.server.MinecraftServer.currentTick + pos.hashCode()) % world.paperConfig().tickRates.grassSpread != 0)) { return; } // Paper - Configurable random tick rates for blocks
                // Paper start - Perf: optimize dirt and snow spreading
                final net.minecraft.world.level.chunk.ChunkAccess cachedBlockChunk = world.getChunkIfLoaded(pos);
                if (cachedBlockChunk == null) { // Is this needed?
                    return;
                }
                if (!SpreadingSnowyDirtBlock.canBeGrass(cachedBlockChunk, state, world, pos)) {
                    // Paper end - Perf: optimize dirt and snow spreading
        """);
        //?} else {
        /*    """
                if (this instanceof GrassBlock && world.paperConfig().tickRates.grassSpread != 1 && (world.paperConfig().tickRates.grassSpread < 1 || (MinecraftServer.currentTick + pos.hashCode()) % world.paperConfig().tickRates.grassSpread != 0)) { return; } // Paper - Configurable random tick rates for blocks
                // Paper start - Perf: optimize dirt and snow spreading
                net.minecraft.world.level.chunk.ChunkAccess cachedBlockChunk = world.getChunkIfLoaded(pos);
                if (cachedBlockChunk == null) { // Is this needed?
                    return;
                }
                if (!SpreadingSnowyDirtBlock.canBeGrass(cachedBlockChunk, state, world, pos)) {
                // Paper end - Perf: optimize dirt and snow spreading
        """);
        *///?}
        source.replace("after SpreadingSnowyDirtBlock/randomTick(BlockState, ServerLevel, BlockPos, RandomSource)/minus", "after SpreadingSnowyDirtBlock/randomTick(BlockState, ServerLevel, BlockPos, RandomSource)/type_cast", """
                            // Paper start - Perf: optimize dirt and snow spreading
                            if (pos.getX() == blockposition1.getX() && pos.getY() == blockposition1.getY() && pos.getZ() == blockposition1.getZ()) {
                                continue;
                            }
                            net.minecraft.world.level.chunk.ChunkAccess access;
                            if (cachedBlockChunk.locX == blockposition1.getX() >> 4 && cachedBlockChunk.locZ == blockposition1.getZ() >> 4) {
                                access = cachedBlockChunk;
                            } else {
                                access = world.getChunkAt(blockposition1);
                            }
                            if (access.getBlockState(blockposition1).is(Blocks.DIRT) && SpreadingSnowyDirtBlock.canPropagate(access, iblockdata1, world, blockposition1)) {
                                org.bukkit.craftbukkit.event.CraftEventFactory.handleBlockSpreadEvent(world, pos, blockposition1, (BlockState) iblockdata1.setValue(SpreadingSnowyDirtBlock.SNOWY, access.getBlockState(blockposition1.above()).is(Blocks.SNOW))); // CraftBukkit
                            // Paper end - Perf: optimize dirt and snow spreading
        """);
    }
}
