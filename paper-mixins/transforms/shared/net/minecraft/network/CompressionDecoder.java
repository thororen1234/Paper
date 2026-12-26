package io.papermc.paper.transforms.net.minecraft.network;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class CompressionDecoder implements SourceMixin {

    @Override
    public void apply(final Source source) {
        if (source.version().equals("26.3")) {
            source.insert("before CompressionDecoder/inflater", """
                private com.velocitypowered.natives.compression.VelocityCompressor compressor; // Paper - Use Velocity cipher
            """);
            source.insert("before CompressionDecoder/<init>(int, boolean)", """
                // Paper start - Use Velocity cipher
                @io.papermc.paper.annotation.DoNotUse
            """);
            source.insert("before CompressionDecoder/<init>(int, boolean)/use threshold", """
                    this(null, threshold, validateDecompressed);
                }
                public CompressionDecoder(final com.velocitypowered.natives.compression.VelocityCompressor compressor, final int threshold, final boolean validateDecompressed) {
            """);
            source.replace("CompressionDecoder/<init>(int, boolean)/new Inflater", """
                    this.inflater = compressor == null ? new Inflater() : null;
                    this.compressor = compressor;
                    // Paper end - Use Velocity cipher
            """);
            source.insert("before CompressionDecoder/decode(ChannelHandlerContext, ByteBuf, List<Object>)/call setupInflaterInput", """
                        if (inflater != null) { // Paper - Use Velocity cipher; fallback to vanilla inflater
            """);
            source.insert("after CompressionDecoder/decode(ChannelHandlerContext, ByteBuf, List<Object>)/use output", """
                        return; // Paper - Use Velocity cipher
                        } // Paper - use velocity compression

                        // Paper start - Use Velocity cipher
                        final ByteBuf compatibleIn = com.velocitypowered.natives.util.MoreByteBufUtils.ensureCompatible(ctx.alloc(), this.compressor, in);
                        final ByteBuf uncompressed = com.velocitypowered.natives.util.MoreByteBufUtils.preferredBuffer(ctx.alloc(), this.compressor, uncompressedLength);
                        try {
                            this.compressor.inflate(compatibleIn, uncompressed, uncompressedLength);
                            out.add(uncompressed);
                            in.clear();
                        } catch (final Exception e) {
                            uncompressed.release();
                            throw e;
                        } finally {
                            compatibleIn.release();
                        }
                        // Paper end - Use Velocity cipher
                    }
                }

                // Paper start - Use Velocity cipher
                @Override
                public void handlerRemoved0(final ChannelHandlerContext ctx) {
                    if (this.compressor != null) {
                        this.compressor.close();
            """);
            source.insert("after CompressionDecoder/decode(ChannelHandlerContext, ByteBuf, List<Object>)", "    // Paper end - Use Velocity cipher\n");
            source.replace("CompressionDecoder/setThreshold(int, boolean)/threshold", """
                // Paper start - Use Velocity cipher
                public void setThreshold(final com.velocitypowered.natives.compression.VelocityCompressor compressor, final int threshold, final boolean validateDecompressed) {
                    if (this.compressor == null && compressor != null) { // Only re-configure once. Re-reconfiguring would require closing the native compressor.
                        this.compressor = compressor;
                        this.inflater = null;
                    }
                    // Paper end - Use Velocity cipher
            """);
        } else {
            source.insert("before CompressionDecoder/inflater", """
                private io.papermc.crumple.compression.CrumpleCompressor compressor; // Paper - Use crumple cipher
            """);
            source.insert("before CompressionDecoder/<init>(int, boolean)", """
                // Paper start - Use crumple cipher
                @io.papermc.paper.annotation.DoNotUse
            """);
            source.insert("before CompressionDecoder/<init>(int, boolean)/use threshold", """
                    this(null, threshold, validateDecompressed);
                }
                public CompressionDecoder(final io.papermc.crumple.compression.CrumpleCompressor compressor, final int threshold, final boolean validateDecompressed) {
            """);
            source.replace("CompressionDecoder/<init>(int, boolean)/new Inflater", """
                    this.inflater = compressor == null ? new Inflater() : null;
                    this.compressor = compressor;
                    // Paper end - Use crumple cipher
            """);
            source.insert("before CompressionDecoder/decode(ChannelHandlerContext, ByteBuf, List<Object>)/call setupInflaterInput", """
                        if (inflater != null) { // Paper - Use crumple cipher; fallback to vanilla inflater
            """);
            source.insert("after CompressionDecoder/decode(ChannelHandlerContext, ByteBuf, List<Object>)/use output", """
                        return; // Paper - Use crumple cipher
                        } // Paper - Use crumple compression

                        // Paper start - Use crumple cipher
                        final ByteBuf compatibleIn = io.papermc.crumple.CrumpleBuffers.ensureCompatible(ctx.alloc(), this.compressor, in);
                        final ByteBuf uncompressed = io.papermc.crumple.CrumpleBuffers.preferredBuffer(ctx.alloc(), this.compressor, uncompressedLength);
                        try {
                            this.compressor.inflate(compatibleIn, uncompressed, uncompressedLength);
                            out.add(uncompressed);
                            in.clear();
                        } catch (final Exception e) {
                            uncompressed.release();
                            throw e;
                        } finally {
                            compatibleIn.release();
                        }
                        // Paper end - Use crumple cipher
                    }
                }

                // Paper start - Use crumple cipher
                @Override
                public void handlerRemoved0(final ChannelHandlerContext ctx) {
                    if (this.compressor != null) {
                        this.compressor.close();
            """);
            source.insert("after CompressionDecoder/decode(ChannelHandlerContext, ByteBuf, List<Object>)", "    // Paper end - Use crumple cipher\n");
            source.replace("CompressionDecoder/setThreshold(int, boolean)/threshold", """
                // Paper start - Use crumple cipher
                public void setThreshold(final io.papermc.crumple.compression.CrumpleCompressor compressor, final int threshold, final boolean validateDecompressed) {
                    if (this.compressor == null && compressor != null) { // Only re-configure once. Re-reconfiguring would require closing the native compressor.
                        this.compressor = compressor;
                        this.inflater = null;
                    }
                    // Paper end - Use crumple cipher
            """);
        }
    }
}
