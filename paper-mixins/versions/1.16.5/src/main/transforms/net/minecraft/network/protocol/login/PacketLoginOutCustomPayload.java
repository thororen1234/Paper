package io.papermc.paper.transforms.net.minecraft.network.protocol.login;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class PacketLoginOutCustomPayload implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("head PacketLoginOutCustomPayload/<init>()", """

            // Paper start
            public PacketLoginOutCustomPayload(int id, MinecraftKey channel, PacketDataSerializer buf) {
                this.a = id;
                this.b = channel;
                this.c = buf;
            }
            // Paper end
        """);
    }
}
