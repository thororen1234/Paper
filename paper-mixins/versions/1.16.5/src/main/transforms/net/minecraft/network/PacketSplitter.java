package io.papermc.paper.transforms.net.minecraft.network;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class PacketSplitter implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("tail PacketSplitter/<init>()", """
            private final byte[] lenBuf = new byte[3]; // Paper
        """);
        source.insert("head PacketSplitter/decode(ChannelHandlerContext, ByteBuf, List<Object>)", """
                // Paper start - if channel is not active just discard the packet
                if (!channelhandlercontext.channel().isActive()) {
                    bytebuf.skipBytes(bytebuf.readableBytes());
                    return;
                }
                // Paper end
        """);
        source.replace("PacketSplitter/decode(ChannelHandlerContext, ByteBuf, List<Object>)/abyte", """
                // Paper start - reuse temporary length buffer
                byte[] abyte = lenBuf;
                java.util.Arrays.fill(abyte, (byte) 0);
                // Paper end
        """);
    }
}
