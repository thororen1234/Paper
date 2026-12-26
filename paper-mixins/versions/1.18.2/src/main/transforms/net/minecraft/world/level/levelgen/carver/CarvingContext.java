package io.papermc.paper.transforms.net.minecraft.world.level.levelgen.carver;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class CarvingContext implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before CarvingContext/<init>(NoiseBasedChunkGenerator, RegistryAccess, LevelHeightAccessor, NoiseChunk)", "after CarvingContext/<init>(NoiseBasedChunkGenerator, RegistryAccess, LevelHeightAccessor, NoiseChunk)/call super", """
            public CarvingContext(NoiseBasedChunkGenerator chunkGenerator, RegistryAccess registryManager, LevelHeightAccessor heightLimitView, NoiseChunk chunkNoiseSampler, @org.jetbrains.annotations.Nullable net.minecraft.world.level.Level level) { // Paper
                super(chunkGenerator, heightLimitView, level); // Paper
        """);
    }
}
