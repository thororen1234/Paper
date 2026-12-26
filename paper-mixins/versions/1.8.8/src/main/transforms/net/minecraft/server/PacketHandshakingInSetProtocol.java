package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class PacketHandshakingInSetProtocol implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("PacketHandshakingInSetProtocol/a(PacketDataSerializer)/call c", """
                this.hostname = packetdataserializer.c(Short.MAX_VALUE); // Spigot
        """);
        source.replace("after PacketHandshakingInSetProtocol/b()", "tail PacketHandshakingInSetProtocol", "");
    }
}
