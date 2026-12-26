package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class PacketPlayInBlockPlace implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after PacketPlayInBlockPlace/a", """
            public long timestamp; // Spigot
        """);
        source.insert(
            //? if >= 1.14.4 {
            "head PacketPlayInBlockPlace/a(PacketDataSerializer)/block",
            //?} else {
            /*"head PacketPlayInBlockPlace/a(PacketDataSerializer)",
            *///?}
            """
                this.timestamp = System.currentTimeMillis(); // Spigot
        """);
    }
}
