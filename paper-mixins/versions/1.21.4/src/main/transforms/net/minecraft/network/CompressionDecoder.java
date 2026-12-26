package io.papermc.paper.transforms.net.minecraft.network;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class CompressionDecoder implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before CompressionDecoder/inflater", """
            private com.velocitypowered.natives.compression.VelocityCompressor compressor; // Paper - Use Velocity cipher
        """);
        source.insert("before CompressionDecoder/<init>(int, boolean)", """
            // Paper start - Use Velocity cipher
            @io.papermc.paper.annotation.DoNotUse
        """);
        source.insert("head CompressionDecoder/<init>(int, boolean)", """
                this(null, threshold, validateDecompressed);
            }
            public CompressionDecoder(com.velocitypowered.natives.compression.VelocityCompressor compressor, int threshold, boolean validateDecompressed) {
        """);
        source.replace("before CompressionDecoder/<init>(int, boolean)/new Inflater", "tail CompressionDecoder/<init>(int, boolean)", """
                this.inflater = compressor == null ? new Inflater() : null;
                this.compressor = compressor;
                // Paper end - Use Velocity cipher
        """);
        source.insert("before CompressionDecoder/decode(ChannelHandlerContext, ByteBuf, List<Object>)/call setupInflaterInput", """
                        if (inflater != null) { // Paper - Use Velocity cipher; fallback to vanilla inflater
        """);
        source.insert("after CompressionDecoder/decode(ChannelHandlerContext, ByteBuf, List<Object>)/use byteBuf", """
                        return; // Paper - Use Velocity cipher
                        } // Paper - use velocity compression

                        // Paper start - Use Velocity cipher
                        int claimedUncompressedSize = i; // OBFHELPER
                        ByteBuf compatibleIn = com.velocitypowered.natives.util.MoreByteBufUtils.ensureCompatible(context.alloc(), this.compressor, in);
                        ByteBuf uncompressed = com.velocitypowered.natives.util.MoreByteBufUtils.preferredBuffer(context.alloc(), this.compressor, claimedUncompressedSize);
                        try {
                            this.compressor.inflate(compatibleIn, uncompressed, claimedUncompressedSize);
                            out.add(uncompressed);
                            in.clear();
                        } catch (Exception e) {
                            uncompressed.release();
                            throw e;
                        } finally {
                            compatibleIn.release();
                        }
                        // Paper end - Use Velocity cipher
        """);
        source.insert("before CompressionDecoder/setupInflaterInput(ByteBuf)", """
            // Paper start - Use Velocity cipher
            @Override
            public void handlerRemoved0(ChannelHandlerContext ctx) {
                if (this.compressor != null) {
                    this.compressor.close();
                }
            }
            // Paper end - Use Velocity cipher

        """);
        source.replace("before CompressionDecoder/setThreshold(int, boolean)", "after CompressionDecoder/setThreshold(int, boolean)/modifiers", """
            // Paper start - Use Velocity cipher
            public void setThreshold(com.velocitypowered.natives.compression.VelocityCompressor compressor, int threshold, boolean validateDecompressed) {
                if (this.compressor == null && compressor != null) { // Only re-configure once. Re-reconfiguring would require closing the native compressor.
                    this.compressor = compressor;
                    this.inflater = null;
                }
                // Paper end - Use Velocity cipher
        """);
    }
}
