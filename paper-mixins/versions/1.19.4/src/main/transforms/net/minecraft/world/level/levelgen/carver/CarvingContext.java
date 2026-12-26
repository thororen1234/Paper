package io.papermc.paper.transforms.net.minecraft.world.level.levelgen.carver;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class CarvingContext implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before CarvingContext/<init>(NoiseBasedChunkGenerator, RegistryAccess, LevelHeightAccessor, NoiseChunk, RandomState, SurfaceRules.RuleSource)", "after CarvingContext/<init>(NoiseBasedChunkGenerator, RegistryAccess, LevelHeightAccessor, NoiseChunk, RandomState, SurfaceRules.RuleSource)/call super", """
            public CarvingContext(NoiseBasedChunkGenerator noiseChunkGenerator, RegistryAccess registryManager, LevelHeightAccessor heightLimitView, NoiseChunk chunkNoiseSampler, RandomState noiseConfig, SurfaceRules.RuleSource materialRule, @javax.annotation.Nullable net.minecraft.world.level.Level level) { // Paper
                super(noiseChunkGenerator, heightLimitView, level); // Paper
        """);
    }
}
