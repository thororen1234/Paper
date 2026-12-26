package io.papermc.paper.transforms.net.minecraft.server.level;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class WorldGenRegion implements SourceMixin {

    @Override
    public void apply(final Source source) {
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
        //? if >= 1.19.4 {
        source.insert("before WorldGenRegion/destroyBlock(BlockPos, boolean, Entity, int)/if [2/2]", """
                    if (drop) LOGGER.warn("Potential async entity add during worldgen", new Throwable()); // Paper - log when this happens
        """);
        //?}
        source.insert("before WorldGenRegion/ensureCanWrite(BlockPos)", """
            private boolean hasSetFarWarned = false; // Paper
        """);
        source.insert("before WorldGenRegion/ensureCanWrite(BlockPos)/plus", """
                    // Paper start
                    if (!hasSetFarWarned) {
        """);
        source.insert("after WorldGenRegion/ensureCanWrite(BlockPos)/plus", """
                    hasSetFarWarned = true;
                    if (this.getServer() != null && this.getServer().isDebugging()) {
                        io.papermc.paper.util.TraceUtil.dumpTraceForThread("far setBlock call");
                    }
                    }
                    // Paper end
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
