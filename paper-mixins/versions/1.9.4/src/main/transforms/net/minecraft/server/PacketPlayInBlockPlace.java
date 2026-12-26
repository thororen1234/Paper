package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class PacketPlayInBlockPlace implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("tail PacketPlayInBlockPlace/<init>()", """
            public long timestamp; // CraftBukkit

        """);
        source.insert("head PacketPlayInBlockPlace/a(PacketDataSerializer)", """
                this.timestamp = System.currentTimeMillis(); // CraftBukkit
        """);
    }
}
