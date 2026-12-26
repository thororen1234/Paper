package io.papermc.paper.transforms.net.minecraft.util.worldupdate;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class WorldUpgrader implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before WorldUpgrader/work()/call save", "before WorldUpgrader/work()/minus", """
                // Paper start - Write SavedData IO async
                try {
                    this.overworldDataStorage.close();
                } catch (final IOException e) {
                    LOGGER.error("Failed to close persistent world data", e);
                }
                // Paper end - Write SavedData IO async
        """);
        source.insert("before WorldUpgrader/ChunkUpgrader/tryProcessOnePosition(ChunkStorage, ChunkPos, ResourceKey<Level>)/call write", """
                            // Paper start - async chunk io
                            try {
        """);
        source.insert("after WorldUpgrader/ChunkUpgrader/tryProcessOnePosition(ChunkStorage, ChunkPos, ResourceKey<Level>)/call write", """
                            } catch (final IOException e) {
                                com.destroystokyo.paper.util.SneakyThrow.sneaky(e);
                            }
                            // Paper end - async chunk io
        """);
    }
}
