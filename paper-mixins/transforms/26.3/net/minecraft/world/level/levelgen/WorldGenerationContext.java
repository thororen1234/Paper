package io.papermc.paper.transforms.net.minecraft.world.level.levelgen;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class WorldGenerationContext implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after WorldGenerationContext/seaLevel", """
            private final net.minecraft.world.level.@org.jspecify.annotations.Nullable Level level; // Paper - Flat bedrock generator settings
        """);
        source.insert("before WorldGenerationContext/<init>(ChunkGenerator, LevelHeightAccessor)/call max", """
                // Paper start - Flat bedrock generator settings
                this(generator, heightAccessor, null);
            }

            public WorldGenerationContext(final ChunkGenerator generator, final LevelHeightAccessor heightAccessor, final net.minecraft.world.level.@org.jspecify.annotations.Nullable Level level) {
                this.level = level;
                // Paper end - Flat bedrock generator settings
        """);
        source.insert("after WorldGenerationContext/<init>(LevelAccessor)/call getSeaLevel", "        this.level = null; // Paper - Flat bedrock generator settings\n");
        source.insert("after WorldGenerationContext/seaLevel()", """

            // Paper start - Flat bedrock generator settings
            public net.minecraft.world.level.Level level() {
                if (this.level == null) {
                    throw new NullPointerException("WorldGenerationContext was initialized without a Level, but WorldGenerationContext#level was called");
                }
                return this.level;
            }
            // Paper end - Flat bedrock generator settings
        """);
    }
}
