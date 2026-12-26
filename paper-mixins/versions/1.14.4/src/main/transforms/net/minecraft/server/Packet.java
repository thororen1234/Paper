package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Packet implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before Packet/a()", """
            // Paper start
            default java.util.List<Packet> getExtraPackets() { return null; }
            default boolean packetTooLarge(NetworkManager manager) {
                return false;
            }
            // Paper end

        """);
    }
}
