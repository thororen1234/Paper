package io.papermc.paper.transforms.net.minecraft.server.level;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class WorldGenRegion implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before WorldGenRegion/isOldChunkAround(ChunkPos, int)", """
            // Paper start - starlight
            @Override
            public int getBrightness(final net.minecraft.world.level.LightLayer lightLayer, final BlockPos blockPos) {
                final ChunkAccess chunk = this.getChunk(blockPos.getX() >> 4, blockPos.getZ() >> 4);
                if (!chunk.isLightCorrect()) {
                    return 0;
                }
                return this.getLightEngine().getLayerListener(lightLayer).getLightValue(blockPos);
            }


            @Override
            public int getRawBrightness(final BlockPos blockPos, final int subtract) {
                final ChunkAccess chunk = this.getChunk(blockPos.getX() >> 4, blockPos.getZ() >> 4);
                if (!chunk.isLightCorrect()) {
                    return 0;
                }
                return this.getLightEngine().getRawBrightness(blockPos, subtract);
            }
            // Paper end - starlight

        """);
        source.insert("before WorldGenRegion/getBlockState(BlockPos)", """
            // Paper start - if loaded util
            @Nullable
            @Override
            public ChunkAccess getChunkIfLoadedImmediately(int x, int z) {
                return this.getChunk(x, z, ChunkStatus.FULL, false);
            }

            @Override
            public final BlockState getBlockStateIfLoaded(BlockPos blockposition) {
                ChunkAccess chunk = this.getChunkIfLoadedImmediately(blockposition.getX() >> 4, blockposition.getZ() >> 4);
                return chunk == null ? null : chunk.getBlockState(blockposition);
            }

            @Override
            public final FluidState getFluidIfLoaded(BlockPos blockposition) {
                ChunkAccess chunk = this.getChunkIfLoadedImmediately(blockposition.getX() >> 4, blockposition.getZ() >> 4);
                return chunk == null ? null : chunk.getFluidState(blockposition);
            }
            // Paper end

        """);
        source.insert("before WorldGenRegion/destroyBlock(BlockPos, boolean, Entity, int)/if [2/2]", """
                    if (drop) LOGGER.warn("Potential async entity add during worldgen", new Throwable()); // Paper - Fix async entity add due to fungus trees; log when this happens
        """);
        source.insert("before WorldGenRegion/ensureCanWrite(BlockPos)", """
            private boolean hasSetFarWarned = false; // Paper - Buffer OOB setBlock calls
        """);
        source.insert("before WorldGenRegion/ensureCanWrite(BlockPos)/plus", """
                    // Paper start - Buffer OOB setBlock calls
                    if (!hasSetFarWarned) {
        """);
        source.insert("after WorldGenRegion/ensureCanWrite(BlockPos)/plus",
        //? if >= 1.20.6 {
            """
                        hasSetFarWarned = true;
                        if (this.getServer() != null && this.getServer().isDebugging()) {
                            io.papermc.paper.util.TraceUtil.dumpTraceForThread("far setBlock call");
                        }
                    }
                    // Paper end - Buffer OOB setBlock calls
        """);
        //?} else {
        /*    """
                    hasSetFarWarned = true;
                    if (this.getServer() != null && this.getServer().isDebugging()) {
                        io.papermc.paper.util.TraceUtil.dumpTraceForThread("far setBlock call");
                    }
                    }
                    // Paper end - Buffer OOB setBlock calls
        """);
        *///?}
        source.replace("after WorldGenRegion/setBlock(BlockPos, BlockState, int, int)/ichunkaccess", "after WorldGenRegion/setBlock(BlockPos, BlockState, int, int)/iblockdata1",
        //? if >= 1.20.6 {
            """
                    BlockState iblockdata1 = ichunkaccess.setBlockState(pos, state, false); final BlockState previousBlockState = iblockdata1; // Paper - Clear block entity before setting up a DUMMY block entity - obfhelper
        """);
        //?} else {
        /*    """
                    BlockState iblockdata1 = ichunkaccess.setBlockState(pos, state, false); final BlockState previousBlockState = iblockdata1; // Paper - Clear block entity before setting up a DUMMY block entity
        """);
        *///?}
        source.insert("before WorldGenRegion/setBlock(BlockPos, BlockState, int, int)/nbttagcompound", """
                            // Paper start - Clear block entity before setting up a DUMMY block entity
                            // The concept of removing a block entity when the block itself changes is generally lifted
                            // from LevelChunk#setBlockState.
                            // It is however to note that this may only run if the block actually changes.
                            // Otherwise a chest block entity generated by a structure template that is later "updated" to
                            // be waterlogged would remove its existing block entity (see PaperMC/Paper#10750)
                            // This logic is *also* found in LevelChunk#setBlockState.
                            if (previousBlockState != null && !java.util.Objects.equals(previousBlockState.getBlock(), state.getBlock())) {
                                ichunkaccess.removeBlockEntity(pos);
                            }
                            // Paper end - Clear block entity before setting up a DUMMY block entity
        """);
        source.insert("tail WorldGenRegion", """

            // Paper start
            // No-op, this class doesn't provide entity access
            @Override
            public List<Entity> getHardCollidingEntities(Entity except, AABB box, Predicate<? super Entity> predicate) {
                return Collections.emptyList();
            }

            @Override
            public void getEntities(Entity except, AABB box, Predicate<? super Entity> predicate, List<Entity> into) {}

            @Override
            public void getHardCollidingEntities(Entity except, AABB box, Predicate<? super Entity> predicate, List<Entity> into) {}

            @Override
            public <T> void getEntitiesByClass(Class<? extends T> clazz, Entity except, AABB box, List<? super T> into, Predicate<? super T> predicate) {}
            // Paper end
        """);
    }
}
