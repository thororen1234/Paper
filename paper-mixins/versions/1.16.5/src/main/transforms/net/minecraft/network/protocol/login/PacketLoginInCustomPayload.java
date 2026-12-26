package io.papermc.paper.transforms.net.minecraft.network.protocol.login;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class PacketLoginInCustomPayload implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before PacketLoginInCustomPayload/a", "after PacketLoginInCustomPayload/b", """
            private int a; public int getId() { return a; } // Paper - OBFHELPER
            private PacketDataSerializer b; public PacketDataSerializer getBuf() { return b; } // Paper - OBFHELPER
        """);
    }
}
