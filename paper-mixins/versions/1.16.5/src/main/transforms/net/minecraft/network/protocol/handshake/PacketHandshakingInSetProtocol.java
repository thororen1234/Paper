package io.papermc.paper.transforms.net.minecraft.network.protocol.handshake;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class PacketHandshakingInSetProtocol implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before package", """
        // mc-dev import
        """);
        source.replace("PacketHandshakingInSetProtocol/a(PacketDataSerializer)/call e", """
                this.hostname = packetdataserializer.e(Short.MAX_VALUE); // Spigot
        """);
        source.insert("before PacketHandshakingInSetProtocol/c()", """
            public int getProtocolVersion() { return c(); } // Paper - OBFHELPER
        """);
    }
}
