package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ChunkSection implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("ChunkSection/blockIds", """
            final DataPaletteBlock blockIds; // Paper - package
        """);
        source.insert("before ChunkSection/<init>(int, boolean)", """
            // Paper start - Anti-Xray - Support default constructor
        """);
        source.insert("head ChunkSection/<init>(int, boolean)", """
                this(i, flag, (IBlockData[]) null);
            }
            // Paper end

            public ChunkSection(int i, boolean flag, IBlockData[] predefinedBlockData) { // Paper - Anti-Xray - Add predefined block data
        """);
        source.replace("ChunkSection/<init>(int, boolean)/new DataPaletteBlock", """
                this.blockIds = new DataPaletteBlock(predefinedBlockData); // Paper - Anti-Xray - Add predefined block data
        """);
        source.insert("after ChunkSection/<init>(int, boolean)", """

            // Paper start - Anti-Xray - Support default constructor
            public ChunkSection(int y, boolean flag, char[] blockIds) {
                this(y, flag, blockIds, null);
            }
            // Paper end

            // CraftBukkit start
            public ChunkSection(int y, boolean flag, char[] blockIds, IBlockData[] predefinedBlockData) { // Paper - Anti-Xray - Add predefined block data
                this.yPos = y;
                this.blockIds = new DataPaletteBlock(predefinedBlockData); // Paper - Anti-Xray - Add predefined block data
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
        source.replace("head ChunkSection/a()", "tail ChunkSection/a()", """
                return false; // CraftBukkit - MC-80966
        """);
    }
}
