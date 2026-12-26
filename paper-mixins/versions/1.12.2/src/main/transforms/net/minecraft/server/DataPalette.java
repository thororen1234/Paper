package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class DataPalette implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("tail DataPalette/a(IBlockData)", """
            default int getDataBits(IBlockData blockData) { return this.a(blockData); } // Paper - Anti-Xray - OBFHELPER
        """);
        source.insert("before DataPalette/a(int)", """
            @Nullable default IBlockData getBlockData(int dataBits) { return this.a(dataBits); } // Paper - Anti-Xray - OBFHELPER
        """);
    }
}
