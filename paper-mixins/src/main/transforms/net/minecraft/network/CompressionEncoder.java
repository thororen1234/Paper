package io.papermc.paper.transforms.net.minecraft.network;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class CompressionEncoder implements SourceMixin {

    @Override
    public void apply(final Source source) {
        if (source.version().equals("26.3")) {
            source.replace("before CompressionEncoder/encodeBuf", "after CompressionEncoder/deflater", """
                private final byte @org.jspecify.annotations.Nullable [] encodeBuf; // Paper - Use Velocity cipher
                private final @org.jspecify.annotations.Nullable Deflater deflater; // Paper - Use Velocity cipher
                private final com.velocitypowered.natives.compression.@org.jspecify.annotations.Nullable VelocityCompressor compressor; // Paper - Use Velocity cipher
            """);
            source.insert("before CompressionEncoder/<init>(int)", "    // Paper start - Use Velocity cipher\n");
            source.insert("before CompressionEncoder/<init>(int)/use threshold", """
                    this(null, threshold);
                }
                public CompressionEncoder(final com.velocitypowered.natives.compression.@org.jspecify.annotations.Nullable VelocityCompressor compressor, final int threshold) {
            """);
            source.replace("CompressionEncoder/<init>(int)/new Deflater", """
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
            source.replace("CompressionEncoder/encode(ChannelHandlerContext, ByteBuf, ByteBuf)/ctx", """
                protected void encode(final ChannelHandlerContext ctx, final ByteBuf uncompressed, final ByteBuf out) throws Exception { // Paper - Use Velocity cipher
            """);
            source.insert("before CompressionEncoder/encode(ChannelHandlerContext, ByteBuf, ByteBuf)/input", """
                        if (this.deflater != null) { // Paper - Use Velocity cipher
            """);
            source.insert("after CompressionEncoder/encode(ChannelHandlerContext, ByteBuf, ByteBuf)/call reset", """
                        // Paper start - Use Velocity cipher
                            return;
                        }

                        VarInt.write(out, uncompressedLength);
                        final ByteBuf compatibleIn = com.velocitypowered.natives.util.MoreByteBufUtils.ensureCompatible(ctx.alloc(), this.compressor, uncompressed);
                        try {
                            this.compressor.deflate(compatibleIn, out);
                        } finally {
                            compatibleIn.release();
                        }
                        // Paper end - Use Velocity cipher
            """);
            source.insert("after CompressionEncoder/setThreshold(int)", """

                // Paper start - Use Velocity cipher
                @Override
                protected ByteBuf allocateBuffer(final ChannelHandlerContext ctx, final ByteBuf msg, final boolean preferDirect) throws Exception {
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
                public void handlerRemoved(final ChannelHandlerContext ctx) {
                    if (this.compressor != null) {
                        this.compressor.close();
                    }
                }
                // Paper end - Use Velocity cipher
            """);
        } else {
            source.replace("before CompressionEncoder/encodeBuf", "after CompressionEncoder/deflater", """
                private final byte @org.jspecify.annotations.Nullable [] encodeBuf; // Paper - Use crumple cipher
                private final @org.jspecify.annotations.Nullable Deflater deflater; // Paper - Use crumple cipher
                private final io.papermc.crumple.compression.@org.jspecify.annotations.Nullable CrumpleCompressor compressor; // Paper - Use crumple cipher
            """);
            source.insert("before CompressionEncoder/<init>(int)", "    // Paper start - Use crumple cipher\n");
            source.insert("before CompressionEncoder/<init>(int)/use threshold", """
                    this(null, threshold);
                }
                public CompressionEncoder(final io.papermc.crumple.compression.@org.jspecify.annotations.Nullable CrumpleCompressor compressor, final int threshold) {
            """);
            source.replace("CompressionEncoder/<init>(int)/new Deflater", """
                    if (compressor == null) {
                        this.encodeBuf = new byte[8192];
                        this.deflater = new Deflater();
                    } else {
                        this.encodeBuf = null;
                        this.deflater = null;
                    }
                    this.compressor = compressor;
                    // Paper end - Use crumple cipher
            """);
            source.replace("CompressionEncoder/encode(ChannelHandlerContext, ByteBuf, ByteBuf)/ctx", """
                protected void encode(final ChannelHandlerContext ctx, final ByteBuf uncompressed, final ByteBuf out) throws Exception { // Paper - Use crumple cipher
            """);
            source.insert("before CompressionEncoder/encode(ChannelHandlerContext, ByteBuf, ByteBuf)/input", """
                        if (this.deflater != null) { // Paper - Use crumple cipher
            """);
            source.insert("after CompressionEncoder/encode(ChannelHandlerContext, ByteBuf, ByteBuf)/call reset", """
                        // Paper start - Use crumple cipher
                            return;
                        }

                        VarInt.write(out, uncompressedLength);
                        final ByteBuf compatibleIn = io.papermc.crumple.CrumpleBuffers.ensureCompatible(ctx.alloc(), this.compressor, uncompressed);
                        try {
                            this.compressor.deflate(compatibleIn, out);
                        } finally {
                            compatibleIn.release();
                        }
                        // Paper end - Use crumple cipher
            """);
            source.insert("after CompressionEncoder/setThreshold(int)", """

                // Paper start - Use crumple cipher
                @Override
                protected ByteBuf allocateBuffer(final ChannelHandlerContext ctx, final ByteBuf msg, final boolean preferDirect) throws Exception {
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
                        return io.papermc.crumple.CrumpleBuffers.preferredBuffer(ctx.alloc(), this.compressor, initialBufferSize);
                    }

                    return super.allocateBuffer(ctx, msg, preferDirect);
                }

                @Override
                public void handlerRemoved(final ChannelHandlerContext ctx) {
                    if (this.compressor != null) {
                        this.compressor.close();
                    }
                }
                // Paper end - Use crumple cipher
            """);
        }
    }
}
