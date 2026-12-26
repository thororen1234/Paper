package io.papermc.paper.transforms.net.minecraft.server.level;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class WorldGenRegion implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before WorldGenRegion/<init>(ServerLevel, List<ChunkAccess>, ChunkStatus, int)", """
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
        source.insert("after WorldGenRegion/hasChunk(int, int)", """

            // Paper start - if loaded util
            @Nullable
            @Override
            public ChunkAccess getChunkIfLoadedImmediately(int x, int z) {
                return this.getChunk(x, z, ChunkStatus.FULL, false);
            }

            @Override
            public BlockState getTypeIfLoaded(BlockPos blockposition) {
                ChunkAccess chunk = this.getChunkIfLoadedImmediately(blockposition.getX() >> 4, blockposition.getZ() >> 4);
                return chunk == null ? null : chunk.getBlockState(blockposition);
            }

            @Override
            public FluidState getFluidIfLoaded(BlockPos blockposition) {
                ChunkAccess chunk = this.getChunkIfLoadedImmediately(blockposition.getX() >> 4, blockposition.getZ() >> 4);
                return chunk == null ? null : chunk.getFluidState(blockposition);
            }
            // Paper end
        """);
    }
}
