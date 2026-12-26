package io.papermc.paper.transforms.net.minecraft.network.protocol.game;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class PacketPlayInUseItem implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before package", """
        // mc-dev import
        """);
        source.insert("after PacketPlayInUseItem/b", """
            public long timestamp;
        """);
        source.insert("head PacketPlayInUseItem/a(PacketDataSerializer)/block", """
                this.timestamp = System.currentTimeMillis(); // Spigot
        """);
    }
}
