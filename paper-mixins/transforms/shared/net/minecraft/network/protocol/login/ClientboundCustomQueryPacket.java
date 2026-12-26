package io.papermc.paper.transforms.net.minecraft.network.protocol.login;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ClientboundCustomQueryPacket implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after ClientboundCustomQueryPacket/handle(ClientLoginPacketListener)", """

            // Paper start - MC Utils - default query payloads
            public static record PlayerInfoChannelPayload(Identifier id, FriendlyByteBuf buffer) implements CustomQueryPayload {
                @Override
                public void write(final FriendlyByteBuf buf) {
                    buf.writeBytes(this.buffer.copy());
                }
            }
            // Paper end - MC Utils - default query payloads
        """);
    }
}
