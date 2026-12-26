package io.papermc.paper.transforms.net.minecraft.network;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class CipherDecoder implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("head CipherDecoder", "after CipherDecoder/cipher", """
            private final com.velocitypowered.natives.encryption.VelocityCipher cipher; // Paper
        """);
        source.replace("before CipherDecoder/<init>(Cipher)", "tail CipherDecoder/<init>(Cipher)", """
            public CipherDecoder(com.velocitypowered.natives.encryption.VelocityCipher cipher) {  // Paper
                this.cipher = cipher;  // Paper
        """);
        source.replace(
            //? if >= 1.18.2 {
            "head CipherDecoder/decode(ChannelHandlerContext, ByteBuf, List<Object>)", "tail CipherDecoder/decode(ChannelHandlerContext, ByteBuf, List<Object>)",
            //?} else {
            /*"after CipherDecoder/decode(ChannelHandlerContext, ByteBuf, List<Object>)/list", "tail CipherDecoder/decode(ChannelHandlerContext, ByteBuf, List<Object>)",
            *///?}
            """
                // Paper start
                ByteBuf compatible = com.velocitypowered.natives.util.MoreByteBufUtils.ensureCompatible(channelHandlerContext.alloc(), cipher, byteBuf);
                try {
                    cipher.process(compatible);
                    list.add(compatible);
                } catch (Exception e) {
                    compatible.release(); // compatible will never be used if we throw an exception
                    throw e;
                }
                // Paper end
        """);
        source.insert("tail CipherDecoder", """

            // Paper start
            @Override
            public void handlerRemoved(ChannelHandlerContext ctx) throws Exception {
                cipher.close();
            }
            // Paper end
        """);
    }
}
