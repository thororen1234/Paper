package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class PacketHandshakingInSetProtocol implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("PacketHandshakingInSetProtocol/a(PacketDataSerializer)/call e", """
                this.hostname = packetdataserializer.e(Short.MAX_VALUE); // Spigot
        """);
        //? if >= 1.12.2 {
        source.insert("before PacketHandshakingInSetProtocol/b()", """
            public int getProtocolVersion() { return b(); } // Paper - OBFHELPER
        """);
        //?}
    }
}
