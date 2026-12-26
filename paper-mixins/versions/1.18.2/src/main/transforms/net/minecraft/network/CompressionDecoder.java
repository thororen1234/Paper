package io.papermc.paper.transforms.net.minecraft.network;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class CompressionDecoder implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after CompressionDecoder/inflater", """
            private final com.velocitypowered.natives.compression.VelocityCompressor compressor; // Paper
        """);
        source.insert("before CompressionDecoder/<init>(int, boolean)", """
            // Paper start
        """);
        source.insert("head CompressionDecoder/<init>(int, boolean)", """
                this(null, compressionThreshold, rejectsBadPackets);
            }
            public CompressionDecoder(com.velocitypowered.natives.compression.VelocityCompressor compressor, int compressionThreshold, boolean rejectsBadPackets) {
        """);
        source.replace("before CompressionDecoder/<init>(int, boolean)/new Inflater", "tail CompressionDecoder/<init>(int, boolean)", """
                this.inflater = compressor == null ? new Inflater() : null;
                this.compressor = compressor;
                // Paper end
        """);
        source.insert("before CompressionDecoder/decode(ChannelHandlerContext, ByteBuf, List<Object>)/bs", """
                        // Paper start
                        if (this.inflater != null) {
        """);
        source.insert("after CompressionDecoder/decode(ChannelHandlerContext, ByteBuf, List<Object>)/call reset", """
                            return;
                        }

                        int claimedUncompressedSize = i; // OBFHELPER
                        ByteBuf compatibleIn = com.velocitypowered.natives.util.MoreByteBufUtils.ensureCompatible(channelHandlerContext.alloc(), this.compressor, byteBuf);
                        ByteBuf uncompressed = com.velocitypowered.natives.util.MoreByteBufUtils.preferredBuffer(channelHandlerContext.alloc(), this.compressor, claimedUncompressedSize);
                        try {
                            this.compressor.inflate(compatibleIn, uncompressed, claimedUncompressedSize);
                            list.add(uncompressed);
                            byteBuf.clear();
                        } catch (Exception e) {
                            uncompressed.release();
                            throw e;
                        } finally {
                            compatibleIn.release();
                        }
                        // Paper end
        """);
        source.insert("after CompressionDecoder/decode(ChannelHandlerContext, ByteBuf, List<Object>)", """

            // Paper start
            @Override
            public void handlerRemoved0(ChannelHandlerContext ctx) throws Exception {
                if (this.compressor != null) {
                    this.compressor.close();
                }
            }
            // Paper end
        """);
    }
}
