package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class IChunkLoader implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("tail IChunkLoader/saveChunk(World, Chunk)", "head IChunkLoader/saveChunk(World, Chunk)", """
            void saveChunk(World world, Chunk chunk, boolean unloaded) throws IOException, ExceptionWorldConflict; // Spigot
        """);
        source.replace("tail IChunkLoader/b(World, Chunk)", "head IChunkLoader/b(World, Chunk)", """
            // void b(World world, Chunk chunk) throws IOException; // Spigot
        """);
    }
}
