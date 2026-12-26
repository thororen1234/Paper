package io.papermc.paper.transforms.net.minecraft.network;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class CompressionEncoder implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("head CompressionEncoder", "after CompressionEncoder/encodeBuf", """
            @javax.annotation.Nullable private final byte[] encodeBuf; // Paper - Use Velocity cipher
            @javax.annotation.Nullable // Paper - Use Velocity cipher
        """);
        source.insert("after CompressionEncoder/deflater", """
            @javax.annotation.Nullable // Paper - Use Velocity cipher
            private final com.velocitypowered.natives.compression.VelocityCompressor compressor; // Paper - Use Velocity cipher
        """);
        source.insert("before CompressionEncoder/<init>(int)", """
            // Paper start - Use Velocity cipher
        """);
        source.insert("head CompressionEncoder/<init>(int)", """
                this(null, compressionThreshold);
            }
            public CompressionEncoder(@javax.annotation.Nullable com.velocitypowered.natives.compression.VelocityCompressor compressor, int compressionThreshold) {
        """);
        source.replace("before CompressionEncoder/<init>(int)/new Deflater", "tail CompressionEncoder/<init>(int)", """
                if (compressor == null) {
                    this.encodeBuf = new byte[8192];
                    this.deflater = new Deflater();
                } else {
                    this.encodeBuf = null;
                    this.deflater = null;
                }
                this.compressor = compressor;
                // Paper end - Use Velocity cipher
        """);
        source.replace("before CompressionEncoder/encode(ChannelHandlerContext, ByteBuf, ByteBuf)", "head CompressionEncoder/encode(ChannelHandlerContext, ByteBuf, ByteBuf)", """
            protected void encode(ChannelHandlerContext channelHandlerContext, ByteBuf byteBuf, ByteBuf byteBuf2) throws Exception { // Paper - Use Velocity cipher
        """);
        source.insert("before CompressionEncoder/encode(ChannelHandlerContext, ByteBuf, ByteBuf)/bs", """
                        if (this.deflater != null) { // Paper - Use Velocity cipher
        """);
        source.insert("after CompressionEncoder/encode(ChannelHandlerContext, ByteBuf, ByteBuf)/call reset", """
                        // Paper start - Use Velocity cipher
                            return;
                        }

                        VarInt.write(byteBuf2, i);
                        final ByteBuf compatibleIn = com.velocitypowered.natives.util.MoreByteBufUtils.ensureCompatible(channelHandlerContext.alloc(), this.compressor, byteBuf);
                        try {
                            this.compressor.deflate(compatibleIn, byteBuf2);
                        } finally {
                            compatibleIn.release();
                        }
        """);
        source.insert("after CompressionEncoder/encode(ChannelHandlerContext, ByteBuf, ByteBuf)/if [2/2]", """
                }
            }

            @Override
            protected ByteBuf allocateBuffer(ChannelHandlerContext ctx, ByteBuf msg, boolean preferDirect) throws Exception{
                if (this.compressor != null) {
                    // We allocate bytes to be compressed plus 1 byte. This covers two cases:
                    //
                    // - Compression
                    //    According to https://github.com/ebiggers/libdeflate/blob/master/libdeflate.h#L103,
                    //    if the data compresses well (and we do not have some pathological case) then the maximum
                    //    size the compressed size will ever be is the input size minus one.
                    // - Uncompressed
                    //    This is fairly obvious - we will then have one more than the uncompressed size.
                    final int initialBufferSize = msg.readableBytes() + 1;
                    return com.velocitypowered.natives.util.MoreByteBufUtils.preferredBuffer(ctx.alloc(), this.compressor, initialBufferSize);
                }

                return super.allocateBuffer(ctx, msg, preferDirect);
            }

            @Override
            public void handlerRemoved(ChannelHandlerContext ctx) throws Exception {
                if (this.compressor != null) {
                    this.compressor.close();
                    // Paper end - Use Velocity cipher
        """);
    }
}
