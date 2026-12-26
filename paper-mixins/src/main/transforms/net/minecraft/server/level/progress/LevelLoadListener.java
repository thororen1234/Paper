package io.papermc.paper.transforms.net.minecraft.server.level.progress;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class LevelLoadListener implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after LevelLoadListener/Stage", """

            // Paper start
            static LevelLoadListener noop() {
                return new LevelLoadListener() {
                    @Override
                    public void start(final net.minecraft.server.level.progress.LevelLoadListener.Stage stage, final int totalChunks) {}
                    @Override
                    public void update(final net.minecraft.server.level.progress.LevelLoadListener.Stage stage, final int readyChunks, final int totalChunks) {}
                    @Override
                    public void finish(final net.minecraft.server.level.progress.LevelLoadListener.Stage stage) {}
                    @Override
                    public void updateFocus(final net.minecraft.resources.ResourceKey<net.minecraft.world.level.Level> dimension, final net.minecraft.world.level.ChunkPos chunkPos) {}
                };
            }
            // Paper end
        """);
    }
}
