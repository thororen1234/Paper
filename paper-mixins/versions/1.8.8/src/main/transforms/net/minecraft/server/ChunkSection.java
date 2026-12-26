package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ChunkSection implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after ChunkSection/skyLight", """
            boolean isDirty; // PaperSpigot
        """);
        source.insert("after ChunkSection/<init>(int, boolean)", """

            // CraftBukkit start
            public ChunkSection(int y, boolean flag, char[] blockIds) {
                this.yPos = y;
                this.blockIds = blockIds;
                this.emittedLight = new NibbleArray();
                if (flag) {
                    this.skyLight = new NibbleArray();
                }
                recalcBlockCounts();
            }
            // CraftBukkit end
        """);
        source.insert("tail ChunkSection/setType(int, int, int, IBlockData)", """
                isDirty = true; // PaperSpigot
        """);
        source.insert("tail ChunkSection/a(int, int, int, int)", """
                isDirty = true; // PaperSpigot
        """);
        source.insert("tail ChunkSection/b(int, int, int, int)", """
                isDirty = true; // PaperSpigot
        """);
    }
}
