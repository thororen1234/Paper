package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ChunkSection implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after ChunkSection/<init>(int, boolean)", """

            // CraftBukkit start
            public ChunkSection(int y, boolean flag, char[] blockIds) {
                this.yPos = y;
                this.blockIds = new DataPaletteBlock();
                for (int i = 0; i < blockIds.length; i++) {
                    int xx = i & 15;
                    int yy = (i >> 8) & 15;
                    int zz = (i >> 4) & 15;
                    this.blockIds.setBlock(xx, yy, zz, Block.REGISTRY_ID.fromId(blockIds[i]));
                }
                this.emittedLight = new NibbleArray();
                if (flag) {
                    this.skyLight = new NibbleArray();
                }
                recalcBlockCounts();
            }
            // CraftBukkit end
        """);
    }
}
