package io.papermc.paper.transforms.net.minecraft.network;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class CipherEncoder implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after use javax", """
        import java.util.List;
        """);
        source.replace("before CipherEncoder", "after CipherEncoder/cipher", """
        public class CipherEncoder extends io.netty.handler.codec.MessageToMessageEncoder<ByteBuf> { // Paper - change superclass
            private final com.velocitypowered.natives.encryption.VelocityCipher cipher; // Paper
        """);
        source.replace("before CipherEncoder/<init>(Cipher)", "tail CipherEncoder/<init>(Cipher)", """
            public CipherEncoder(com.velocitypowered.natives.encryption.VelocityCipher cipher) {  // Paper
                this.cipher = cipher;  // Paper
        """);
        source.replace(
            //? if >= 1.18.2 {
            "before CipherEncoder/encode(ChannelHandlerContext, ByteBuf, ByteBuf)", "tail CipherEncoder/encode(ChannelHandlerContext, ByteBuf, ByteBuf)",
            //?} else {
            /*"head CipherEncoder/encode(ChannelHandlerContext, ByteBuf, ByteBuf)", "tail CipherEncoder/encode(ChannelHandlerContext, ByteBuf, ByteBuf)",
            *///?}
            """
            protected void encode(ChannelHandlerContext channelHandlerContext, ByteBuf byteBuf, List<Object> list) throws Exception {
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
        source.insert("tail CipherEncoder", """

            // Paper start
            @Override
            public void handlerRemoved(ChannelHandlerContext ctx) throws Exception {
                cipher.close();
            }
            // Paper end
        """);
    }
}
