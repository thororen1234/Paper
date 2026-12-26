package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class DataPaletteBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("DataPaletteBlock/a(byte[], NibbleArray, NibbleArray)/type_cast", """
                    // CraftBukkit start - fix blocks with random data values (caused by plugins)
                    IBlockData data = Block.REGISTRY_ID.fromId(j1);
                    if (data == null) {
                        Block block = Block.getById(j1 >> 4);
                        if (block != null) {
                            try {
                                data = block.fromLegacyData(j1 & 0xF);
                            } catch (Exception ignored) {
                                data = block.getBlockData();
                            }
                        }
                    }
                    this.setBlockIndex(i, data);
                    // this.setBlockIndex(i, (IBlockData) Block.REGISTRY_ID.fromId(j1));
                    // CraftBukkit end
        """);
    }
}
