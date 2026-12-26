package io.papermc.paper.transforms.net.minecraft.network.protocol.game;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class PacketPlayInUseEntity implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("PacketPlayInUseEntity/a", """
            private int a; public int getEntityId() { return this.a; } // Paper - add accessor
        """);
    }
}
