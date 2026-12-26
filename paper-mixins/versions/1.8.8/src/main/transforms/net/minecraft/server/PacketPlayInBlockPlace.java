package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class PacketPlayInBlockPlace implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after PacketPlayInBlockPlace/g", """

            public long timestamp; // CraftBukkit
        """);
        source.insert("head PacketPlayInBlockPlace/a(PacketDataSerializer)", """
                timestamp = System.currentTimeMillis(); // CraftBukkit
        """);
        source.replace("after PacketPlayInBlockPlace/f()", "tail PacketPlayInBlockPlace", "");
    }
}
