package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ChunkSection implements SourceMixin {

    @Override
    public void apply(final Source source) {
        //? if >= 1.10.2 {
        source.replace("ChunkSection/blockIds", """
            final DataPaletteBlock blockIds; // Paper - package
        """);
        //?}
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
        //? if >= 1.10.2 {
        source.replace("head ChunkSection/a()", "tail ChunkSection/a()", """
                return false; // CraftBukkit - MC-80966
        """);
        //?}
    }
}
