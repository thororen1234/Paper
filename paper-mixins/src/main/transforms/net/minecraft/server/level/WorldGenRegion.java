package io.papermc.paper.transforms.net.minecraft.server.level;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class WorldGenRegion implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before WorldGenRegion/<init>(ServerLevel, StaticCache2D<GenerationChunkHolder>, ChunkStep, ChunkAccess)", """
            // Paper start - rewrite chunk system
            /**
             * During feature generation, light data is not initialised and will always return 15 in Starlight. Vanilla
             * can possibly return 0 if partially initialised, which allows some mushroom blocks to generate.
             * In general, the brightness value from the light engine should not be used until the chunk is ready. To emulate
             * Vanilla behavior better, we return 0 as the brightness during world gen unless the target chunk is finished
             * lighting.
             */
            @Override
            public int getBrightness(final net.minecraft.world.level.LightLayer lightLayer, final BlockPos blockPos) {
                final ChunkAccess chunk = this.getChunk(blockPos.getX() >> 4, blockPos.getZ() >> 4);
                if (!chunk.isLightCorrect()) {
                    return 0;
                }
                return this.getLightEngine().getLayerListener(lightLayer).getLightValue(blockPos);
            }

            /**
             * See above
             */
            @Override
            public int getRawBrightness(final BlockPos blockPos, final int subtract) {
                final ChunkAccess chunk = this.getChunk(blockPos.getX() >> 4, blockPos.getZ() >> 4);
                if (!chunk.isLightCorrect()) {
                    return 0;
                }
                return this.getLightEngine().getRawBrightness(blockPos, subtract);
            }
            // Paper end - rewrite chunk system

        """);
        source.insert("before WorldGenRegion/getChunk(int, int)", """
            // Paper start - optimise chunk generation
            @Override
            public ChunkAccess getChunk(final BlockPos pos) {
                return this.getChunk(pos.getX() >> 4, pos.getZ() >> 4);
            }

            @Override
            public ChunkAccess getChunk(final int chunkX, final int chunkZ, final ChunkStatus status) {
                if (status == ChunkStatus.EMPTY) {
                    return this.getChunk(chunkX, chunkZ);
                } else {
                    return this.getChunk(chunkX, chunkZ, status, true);
                }
            }
            // Paper end - optimise chunk generation

        """);
        source.replace("WorldGenRegion/getChunk(int, int)/call getChunk", """
                // Paper start - optimise chunk generation
                // We can skip the status checking logic, as it will never fail when status = EMPTY
                final ChunkAccess ret = this.cache.get(chunkX, chunkZ);
                if (ret != null) {
                    return ret;
                }
                // fall back to getChunk for error handling
                return this.getChunk(chunkX, chunkZ, ChunkStatus.EMPTY, true);
                // Paper end - optimise chunk generation
        """);
        source.insert("before WorldGenRegion/getBlockState(BlockPos)", """
            // Paper start - if loaded util
            @Nullable
            @Override
            public ChunkAccess getChunkIfLoadedImmediately(int x, int z) {
                return this.getChunk(x, z, ChunkStatus.FULL, false);
            }

            @Nullable
            @Override
            public final BlockState getBlockStateIfLoaded(BlockPos pos) {
                ChunkAccess chunk = this.getChunkIfLoadedImmediately(pos.getX() >> 4, pos.getZ() >> 4);
                return chunk == null ? null : chunk.getBlockState(pos);
            }

            @Nullable
            @Override
            public final FluidState getFluidIfLoaded(BlockPos pos) {
                ChunkAccess chunk = this.getChunkIfLoadedImmediately(pos.getX() >> 4, pos.getZ() >> 4);
                return chunk == null ? null : chunk.getFluidState(pos);
            }
            // Paper end

        """);
        source.insert("before WorldGenRegion/ensureCanWrite(BlockPos)", "    private boolean hasSetFarWarned = false; // Paper - Buffer OOB setBlock calls\n");
        source.insert("before WorldGenRegion/ensureCanWrite(BlockPos)/call logAndPauseIfInIde", """
                    // Paper start - Buffer OOB setBlock calls
                    if (!hasSetFarWarned) {
        """);
        source.insert("after WorldGenRegion/ensureCanWrite(BlockPos)/call logAndPauseIfInIde", """
                        hasSetFarWarned = true;
                        if (this.getServer() != null && this.getServer().isDebugging()) {
                            io.papermc.paper.util.TraceUtil.dumpTraceForThread("far setBlock call");
                        }
                    }
                    // Paper end - Buffer OOB setBlock calls
        """);
        source.replace("WorldGenRegion/setBlock(BlockPos, BlockState, int, int)/not_equal_to [1/4]", """
                if (oldState != null && (updateFlags & Block.UPDATE_SKIP_POI) == 0) { // Paper - temporary flag
        """);
        source.insert("before WorldGenRegion/setBlock(BlockPos, BlockState, int, int)/tag", """
                        // Paper start - Clear block entity before setting up a DUMMY block entity
                        // The concept of removing a block entity when the block itself changes is generally lifted
                        // from LevelChunk#setBlockState.
                        // It is however to note that this may only run if the block actually changes.
                        // Otherwise a chest block entity generated by a structure template that is later "updated" to
                        // be waterlogged would remove its existing block entity (see PaperMC/Paper#10750)
                        // This logic is *also* found in LevelChunk#setBlockState.
                        if (oldState != null && !java.util.Objects.equals(oldState.getBlock(), blockState.getBlock())) {
                            chunk.removeBlockEntity(pos);
                        }
                        // Paper end - Clear block entity before setting up a DUMMY block entity
        """);
        source.insert("before WorldGenRegion/addFreshEntity(Entity)/call getBlockX", """
                // CraftBukkit start
                return this.addFreshEntity(entity, org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason.DEFAULT);
            }

            @Override
            public boolean addFreshEntity(final Entity entity, final org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason reason) {
                // CraftBukkit end
        """);
    }
}
