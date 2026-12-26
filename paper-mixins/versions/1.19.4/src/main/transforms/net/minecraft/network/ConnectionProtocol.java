package io.papermc.paper.transforms.net.minecraft.network;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ConnectionProtocol implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after ConnectionProtocol/PacketSet/createPacket(int, FriendlyByteBuf)/id", """
                    if (id < 0 || id >= this.idToDeserializer.size()) return null; // Paper
        """);
        source.replace("after ConnectionProtocol/PacketSet/listAllPackets(Consumer<Class<? extends Packet<?>>>)/type", "after ConnectionProtocol/PacketSet/listAllPackets(Consumer<Class<? extends Packet<?>>>)/return", """
                        return !type.equals(BundleDelimiterPacket.class); // Paper - fix of some kind
        """);
    }
}
