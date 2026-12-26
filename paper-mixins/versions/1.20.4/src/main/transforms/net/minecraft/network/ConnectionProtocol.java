package io.papermc.paper.transforms.net.minecraft.network;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ConnectionProtocol implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("ConnectionProtocol/new ConnectionProtocol.PacketSet<ClientCommonPacketListener>", """
                        new ConnectionProtocol.PacketSet<net.minecraft.network.protocol.configuration.ClientConfigurationPacketListener>() // Paper - decompile fix
        """);
        source.replace("ConnectionProtocol/new ConnectionProtocol.PacketSet<ServerCommonPacketListener>", """
                        new ConnectionProtocol.PacketSet<net.minecraft.network.protocol.configuration.ServerConfigurationPacketListener>() // Paper - decompile fix
        """);
        source.insert("after ConnectionProtocol/PacketSet/createPacket(int, FriendlyByteBuf)/id", """
                    if (id < 0 || id >= this.idToDeserializer.size()) return null; // Paper - Perf: Optimize exception handling
        """);
    }
}
