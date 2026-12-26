package io.papermc.paper.transforms.net.minecraft.network;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Varint21FrameDecoder implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("head Varint21FrameDecoder", """
            private final byte[] lenBuf = new byte[3]; // Paper
            @Override
        """);
        source.insert("head Varint21FrameDecoder/decode(ChannelHandlerContext, ByteBuf, List<Object>)", """
                // Paper start - if channel is not active just discard the packet
                if (!channelHandlerContext.channel().isActive()) {
                    byteBuf.skipBytes(byteBuf.readableBytes());
                    return;
                }
                // Paper end
        """);
        source.replace("Varint21FrameDecoder/decode(ChannelHandlerContext, ByteBuf, List<Object>)/bs", """
                // Paper start - reuse temporary length buffer
                byte[] bs = lenBuf;
                java.util.Arrays.fill(bs, (byte) 0);
                // Paper end
        """);
    }
}
