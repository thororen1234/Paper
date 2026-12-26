package io.papermc.paper.transforms.net.minecraft.network.protocol.game;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class PacketPlayInArmAnimation implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before PacketPlayInArmAnimation/b()", """
            public EnumHand getHand() { return b(); } // Paper - OBFHELPER
        """);
    }
}
