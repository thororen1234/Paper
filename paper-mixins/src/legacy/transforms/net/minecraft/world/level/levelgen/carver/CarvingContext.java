package io.papermc.paper.transforms.net.minecraft.world.level.levelgen.carver;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class CarvingContext implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("after CarvingContext/<init>(NoiseBasedChunkGenerator, RegistryAccess, LevelHeightAccessor, NoiseChunk, RandomState, SurfaceRules.RuleSource)/noiseConfig", "before CarvingContext/<init>(NoiseBasedChunkGenerator, RegistryAccess, LevelHeightAccessor, NoiseChunk, RandomState, SurfaceRules.RuleSource)/block", """
                SurfaceRules.RuleSource materialRule, @javax.annotation.Nullable net.minecraft.world.level.Level level  // Paper - Flat bedrock generator settings
        """);
        source.replace("head CarvingContext/<init>(NoiseBasedChunkGenerator, RegistryAccess, LevelHeightAccessor, NoiseChunk, RandomState, SurfaceRules.RuleSource)/block", "after CarvingContext/<init>(NoiseBasedChunkGenerator, RegistryAccess, LevelHeightAccessor, NoiseChunk, RandomState, SurfaceRules.RuleSource)/call super", """
                super(noiseChunkGenerator, heightLimitView, level); // Paper - Flat bedrock generator settings
        """);
    }
}
