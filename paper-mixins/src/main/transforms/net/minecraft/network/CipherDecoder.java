package io.papermc.paper.transforms.net.minecraft.network;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class CipherDecoder implements SourceMixin {

    @Override
    public void apply(final Source source) {
        if (source.version().equals("26.3")) {
            source.replace("CipherDecoder/cipher", "    private final com.velocitypowered.natives.encryption.VelocityCipher cipher; // Paper - Use Velocity cipher\n");
            source.replace("before CipherDecoder/<init>(Cipher)", "after CipherDecoder/<init>(Cipher)/new CipherBase", """
                public CipherDecoder(final com.velocitypowered.natives.encryption.VelocityCipher cipher) { // Paper - Use Velocity cipher
                    this.cipher = cipher; // Paper - Use Velocity cipher
            """);
            source.replace("CipherDecoder/decode(ChannelHandlerContext, ByteBuf, List<Object>)/call add", """
                    // Paper start - Use Velocity cipher
                    final ByteBuf compatible = com.velocitypowered.natives.util.MoreByteBufUtils.ensureCompatible(ctx.alloc(), this.cipher, msg);
                    try {
                        this.cipher.process(compatible);
                        out.add(compatible);
                    } catch (final Exception e) {
                        compatible.release(); // compatible will never be used if we throw an exception
                        throw e;
                    }
                    // Paper end - Use Velocity cipher
            """);
            source.insert("after CipherDecoder/decode(ChannelHandlerContext, ByteBuf, List<Object>)", """

                // Paper start - Use Velocity cipher
                @Override
                public void handlerRemoved(final ChannelHandlerContext ctx) {
                    this.cipher.close();
                }
                // Paper end - Use Velocity cipher
            """);
        } else {
            source.replace("CipherDecoder/cipher", "    private final io.papermc.crumple.encryption.CrumpleCipher cipher; // Paper - Use crumple cipher\n");
            source.replace("before CipherDecoder/<init>(Cipher)", "after CipherDecoder/<init>(Cipher)/new CipherBase", """
                public CipherDecoder(final io.papermc.crumple.encryption.CrumpleCipher cipher) { // Paper - Use crumple cipher
                    this.cipher = cipher; // Paper - Use crumple cipher
            """);
            source.replace("CipherDecoder/decode(ChannelHandlerContext, ByteBuf, List<Object>)/call add", """
                    // Paper start - Use crumple cipher
                    final ByteBuf compatible = io.papermc.crumple.CrumpleBuffers.ensureCompatible(ctx.alloc(), this.cipher, msg);
                    try {
                        this.cipher.process(compatible);
                        out.add(compatible);
                    } catch (final Exception e) {
                        compatible.release(); // compatible will never be used if we throw an exception
                        throw e;
                    }
                    // Paper end - Use crumple cipher
            """);
            source.insert("after CipherDecoder/decode(ChannelHandlerContext, ByteBuf, List<Object>)", """

                // Paper start - Use crumple cipher
                @Override
                public void handlerRemoved(final ChannelHandlerContext ctx) {
                    this.cipher.close();
                }
                // Paper end - Use crumple cipher
            """);
        }
    }
}
