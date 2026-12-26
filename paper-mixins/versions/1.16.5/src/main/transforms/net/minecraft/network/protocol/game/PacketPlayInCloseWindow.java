package io.papermc.paper.transforms.net.minecraft.network.protocol.game;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class PacketPlayInCloseWindow implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("head PacketPlayInCloseWindow/<init>()", """

            // CraftBukkit start
            public PacketPlayInCloseWindow(int id) {
                this.id = id;
            }
            // CraftBukkit end
        """);
    }
}
