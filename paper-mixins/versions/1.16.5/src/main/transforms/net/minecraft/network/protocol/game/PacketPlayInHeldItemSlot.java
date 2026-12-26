package io.papermc.paper.transforms.net.minecraft.network.protocol.game;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class PacketPlayInHeldItemSlot implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before PacketPlayInHeldItemSlot/b()", """
            public int getItemInHandIndex() { return b(); } // Paper - OBFHELPER
        """);
    }
}
