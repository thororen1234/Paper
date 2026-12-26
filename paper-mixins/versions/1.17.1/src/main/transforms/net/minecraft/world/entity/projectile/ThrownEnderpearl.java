package io.papermc.paper.transforms.net.minecraft.world.entity.projectile;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ThrownEnderpearl implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("tail ThrownEnderpearl/tick()", """
                // Paper start
                if (this.level.paperConfig.disableEnderpearlExploit) {
                    final net.minecraft.server.level.ChunkHolder chunkHolder = ((net.minecraft.server.level.ServerChunkCache) this.level.getChunkSource()).chunkMap.getVisibleChunkIfPresent(net.minecraft.world.level.ChunkPos.asLong(this.blockPosition()));
                    if (chunkHolder == null || !net.minecraft.server.level.ChunkHolder.getFullChunkStatus(chunkHolder.getTicketLevel()).isOrAfter(net.minecraft.server.level.ChunkHolder.FullChunkStatus.ENTITY_TICKING)) {
                        this.cachedOwner = null;
                        this.ownerUUID = null;
                    }
                }
                // Paper end

        """);
    }
}
