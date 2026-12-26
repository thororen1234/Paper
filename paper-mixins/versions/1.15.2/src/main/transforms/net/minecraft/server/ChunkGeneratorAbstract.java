package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ChunkGeneratorAbstract implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before ChunkGeneratorAbstract/h", "after ChunkGeneratorAbstract/afloat", """
            private static final float[] h = (float[]) SystemUtils.a((new float[13824]), (afloat) -> {
        """);
        source.replace("after ChunkGeneratorAbstract/a(IChunkAccess, Random)/t0", "after ChunkGeneratorAbstract/a(IChunkAccess, Random)/l", """
                int k = t0.u(); final int floorHeight = k; // Paper
                int l = t0.t(); final int roofHeight = l; // Paper
        """);
        source.replace("before ChunkGeneratorAbstract/a(IChunkAccess, Random)/if [2/4]", "head ChunkGeneratorAbstract/a(IChunkAccess, Random)/block [5/8]", """
                            if (i1 >= (getWorld().paperConfig.generateFlatBedrock ? roofHeight : l - random.nextInt(5))) { // Paper - Configurable flat bedrock roof
        """);
        source.replace("ChunkGeneratorAbstract/a(IChunkAccess, Random)/less_than_equal", """
                            if (i1 <= (getWorld().paperConfig.generateFlatBedrock ? floorHeight : k + random.nextInt(5))) { // Paper - Configurable flat bedrock floor
        """);
    }
}
