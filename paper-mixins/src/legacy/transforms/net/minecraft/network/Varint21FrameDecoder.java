package io.papermc.paper.transforms.net.minecraft.network;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Varint21FrameDecoder implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("head Varint21FrameDecoder/decode(ChannelHandlerContext, ByteBuf, List<Object>)", """
                // Paper start - Perf: Optimize exception handling; if channel is not active just discard the packet
                if (!channelHandlerContext.channel().isActive()) {
                    byteBuf.skipBytes(byteBuf.readableBytes());
                    return;
                }
                // Paper end - Perf: Optimize exception handling
        """);
    }
}
