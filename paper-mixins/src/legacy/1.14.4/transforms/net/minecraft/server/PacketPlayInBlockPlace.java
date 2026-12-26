package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class PacketPlayInBlockPlace implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after PacketPlayInBlockPlace/a", """
            public long timestamp; // Spigot
        """);
        source.insert("head PacketPlayInBlockPlace/a(PacketDataSerializer)/block", """
                this.timestamp = System.currentTimeMillis(); // Spigot
        """);
    }
}
