package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class PacketPlayInUseItem implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after PacketPlayInUseItem/f", """
            public long timestamp;
        """);
        source.insert("head PacketPlayInUseItem/a(PacketDataSerializer)", """
                this.timestamp = System.currentTimeMillis(); // Spigot
        """);
    }
}
