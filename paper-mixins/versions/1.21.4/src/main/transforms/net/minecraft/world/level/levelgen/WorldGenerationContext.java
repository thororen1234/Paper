package io.papermc.paper.transforms.net.minecraft.world.level.levelgen;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class WorldGenerationContext implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after WorldGenerationContext/height", """
            // Paper start - Flat bedrock generator settings
            private final @javax.annotation.Nullable net.minecraft.world.level.Level serverLevel;
        """);
        source.insert("head WorldGenerationContext/<init>(ChunkGenerator, LevelHeightAccessor)", """
                this(generator, level, null);
            }
            public WorldGenerationContext(ChunkGenerator generator, LevelHeightAccessor level, net.minecraft.world.level.Level serverLevel) {
                this.serverLevel = serverLevel;
                // Paper end - Flat bedrock generator settings
        """);
        source.insert("tail WorldGenerationContext", """

            // Paper start - Flat bedrock generator settings
            public net.minecraft.world.level.Level level() {
                if (this.serverLevel == null) {
                    throw new NullPointerException("WorldGenerationContext was initialized without a Level, but WorldGenerationContext#level was called");
                }
                return this.serverLevel;
            }
            // Paper end - Flat bedrock generator settings
        """);
    }
}
