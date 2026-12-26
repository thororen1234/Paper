package io.papermc.paper.transforms.net.minecraft.world.level.gameevent;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class DynamicGameEventListener implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after DynamicGameEventListener/remove(ServerLevel)/call unregister", """
                // Paper start - rewrite chunk system
                // We need to unset the last section when removed, otherwise if the same instance is re-added at the same position it
                // will assume there was no change and fail to re-register.
                // In vanilla, chunks rarely unload and re-load quickly enough to trigger this issue. However, our chunk system has a
                // quirk where fast chunk reload cycles will often occur on player login (see PR #22).
                // So we fix this vanilla oversight as our changes cause it to manifest in bugs much more often (see issue #87).
                this.lastSection = null;
                // Paper end - rewrite chunk system
        """);
        source.replace("DynamicGameEventListener/ifChunkExists(LevelReader, SectionPos, Consumer<GameEventListenerRegistry>)/call x", """
                    ChunkAccess chunk = level.getChunkIfLoadedImmediately(sectionPos.getX(), sectionPos.getZ()); // Paper - Perf: can cause sync loads while completing a chunk, resulting in deadlock
        """);
    }
}
