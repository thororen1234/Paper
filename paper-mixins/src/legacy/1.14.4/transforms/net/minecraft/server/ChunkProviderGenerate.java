package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ChunkProviderGenerate implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before ChunkProviderGenerate/h", "after ChunkProviderGenerate/afloat", """
            private static final float[] h = (float[]) SystemUtils.a((new float[25]), (afloat) -> { // CraftBukkit - decompile error
        """);
        source.insert("after ChunkProviderGenerate/a(int, int)/if [1/2]", """
                        // CraftBukkit start - fix MC-54738
                        if (f4 < -1.8F) {
                            f4 = -1.8F;
                        }
                        // CraftBukkit end
        """);
    }
}
