package io.papermc.paper.transforms.net.minecraft.network.protocol.login;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ServerboundCustomQueryAnswerPacket implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("head ServerboundCustomQueryAnswerPacket/readPayload(int, FriendlyByteBuf)", "tail ServerboundCustomQueryAnswerPacket/readPayload(int, FriendlyByteBuf)", """
                // Paper start - MC Utils - default query payloads
                FriendlyByteBuf buffer = buf.readNullable((buf2) -> {
                    int i = buf2.readableBytes();
                    if (i >= 0 && i <= MAX_PAYLOAD_SIZE) {
                        return new FriendlyByteBuf(buf2.readBytes(i));
                    } else {
                        throw new IllegalArgumentException("Payload may not be larger than " + MAX_PAYLOAD_SIZE + " bytes");
                    }
                });
                return buffer == null ? null : new net.minecraft.network.protocol.login.ServerboundCustomQueryAnswerPacket.QueryAnswerPayload(buffer);
                // Paper end - MC Utils - default query payloads
        """);
        source.insert("tail ServerboundCustomQueryAnswerPacket", """

            // Paper start - MC Utils - default query payloads
            public static final class QueryAnswerPayload implements CustomQueryAnswerPayload {

                public final FriendlyByteBuf buffer;

                public QueryAnswerPayload(final net.minecraft.network.FriendlyByteBuf buffer) {
                    this.buffer = buffer;
                }

                @Override
                public void write(final net.minecraft.network.FriendlyByteBuf buf) {
                    buf.writeBytes(this.buffer.copy());
                }
            }
            // Paper end - MC Utils - default query payloads

        """);
    }
}
