package io.papermc.paper.transforms.net.minecraft.server.level;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class RegionLimitedWorldAccess implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before RegionLimitedWorldAccess/getType(BlockPosition)", """
            // Paper start - if loaded util
            @Nullable
            @Override
            public IChunkAccess getChunkIfLoadedImmediately(int x, int z) {
                return this.getChunkAt(x, z, ChunkStatus.FULL, false);
            }

            @Override
            public IBlockData getTypeIfLoaded(BlockPosition blockposition) {
                IChunkAccess chunk = this.getChunkIfLoadedImmediately(blockposition.getX() >> 4, blockposition.getZ() >> 4);
                return chunk == null ? null : chunk.getType(blockposition);
            }

            @Override
            public Fluid getFluidIfLoaded(BlockPosition blockposition) {
                IChunkAccess chunk = this.getChunkIfLoadedImmediately(blockposition.getX() >> 4, blockposition.getZ() >> 4);
                return chunk == null ? null : chunk.getFluid(blockposition);
            }
            // Paper end

        """);
        source.insert("before RegionLimitedWorldAccess/addEntity(Entity)/i", """
                // CraftBukkit start
                return addEntity(entity, org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason.DEFAULT);
            }

            @Override
            public boolean addEntity(Entity entity, org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason reason) {
                // CraftBukkit end
        """);
    }
}
