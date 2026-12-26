package io.papermc.paper.transforms.net.minecraft.network.protocol.game;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class PacketPlayInBEdit implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("PacketPlayInBEdit/a", """
            private ItemStack a; public ItemStack getBook() { return a; } // Paper - OBFHELPER
        """);
    }
}
