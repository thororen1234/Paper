package io.papermc.paper.transforms.net.minecraft.world.level.levelgen;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class NoiseBasedChunkGenerator implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("after NoiseBasedChunkGenerator/setBedrock(ChunkAccess, Random)/prefix_increment", "head NoiseBasedChunkGenerator/setBedrock(ChunkAccess, Random)/block [6/9]", """
                                if (l1 <= (chunk.generateFlatBedrock() ? 0 : random.nextInt(5))) { // Paper - Configurable flat bedrock roof
        """);
        source.replace("after NoiseBasedChunkGenerator/setBedrock(ChunkAccess, Random)/prefix_decrement", "head NoiseBasedChunkGenerator/setBedrock(ChunkAccess, Random)/block [9/9]", """
                                if (l1 <= (chunk.generateFlatBedrock() ? 0 : random.nextInt(5))) { // Paper - Configurable flat bedrock floor{
        """);
    }
}
