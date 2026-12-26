package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ChunkEmpty implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before ChunkEmpty/b", "head ChunkEmpty/block", """
            private static final BiomeBase[] b = (BiomeBase[]) SystemUtils.a((new BiomeBase[BiomeStorage.a]), (abiomebase) -> { // Paper - decompile error
        """);
        source.insert("before ChunkEmpty/getType(BlockPosition)", """
            // Paper start
            @Override public IBlockData getType(int x, int y, int z) {
                return Blocks.VOID_AIR.getBlockData();
            }
            // Paper end
        """);
    }
}
