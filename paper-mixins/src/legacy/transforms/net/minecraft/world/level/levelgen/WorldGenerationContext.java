package io.papermc.paper.transforms.net.minecraft.world.level.levelgen;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class WorldGenerationContext implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after WorldGenerationContext/height", """
            private final @javax.annotation.Nullable net.minecraft.world.level.Level level; // Paper - Flat bedrock generator settings
        """);
        source.replace(
            //? if >= 1.21.3 {
            "before WorldGenerationContext/<init>(ChunkGenerator, LevelHeightAccessor)", "after WorldGenerationContext/<init>(ChunkGenerator, LevelHeightAccessor)/world",
            //?} else {
            /*"before WorldGenerationContext/<init>(ChunkGenerator, LevelHeightAccessor)", "head WorldGenerationContext/<init>(ChunkGenerator, LevelHeightAccessor)",
            *///?}
            """
            public WorldGenerationContext(ChunkGenerator generator, LevelHeightAccessor world) { this(generator, world, null); } // Paper - Flat bedrock generator settings
            public WorldGenerationContext(ChunkGenerator generator, LevelHeightAccessor world, @org.jetbrains.annotations.Nullable net.minecraft.world.level.Level level) { // Paper - Flat bedrock generator settings
        """);
        source.insert("tail WorldGenerationContext/<init>(ChunkGenerator, LevelHeightAccessor)", """
                this.level = level; // Paper - Flat bedrock generator settings
        """);
        source.insert("tail WorldGenerationContext", """

            // Paper start - Flat bedrock generator settings
            public net.minecraft.world.level.Level getWorld() {
                if (this.level == null) {
                    throw new NullPointerException("WorldGenerationContext was initialized without a Level, but WorldGenerationContext#getWorld was called");
                }
                return this.level;
            }
            // Paper end - Flat bedrock generator settings
        """);
    }
}
