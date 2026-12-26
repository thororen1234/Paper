package io.papermc.paper.transforms.net.minecraft.network.protocol.common.custom;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class DiscardedPayload implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("DiscardedPayload/id", "public record DiscardedPayload(Identifier id, byte[] data) implements CustomPacketPayload { // Paper - store data\n");
        source.replace("DiscardedPayload/codec(Identifier, int)/buf", """
                return CustomPacketPayload.codec((payload, buf) -> {
                    // Paper start
                    // Always write data
                    buf.writeBytes(payload.data);
                }, buf -> {
        """);
        source.replace("before DiscardedPayload/codec(Identifier, int)/call skipBytes", "after DiscardedPayload/codec(Identifier, int)/new DiscardedPayload", """
                        final byte[] data = new byte[length];
                        buf.readBytes(data);
                        return new DiscardedPayload(id, data);
                        // Paper end
        """);
    }
}
