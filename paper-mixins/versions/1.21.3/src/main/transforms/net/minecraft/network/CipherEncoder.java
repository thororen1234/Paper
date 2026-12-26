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
        public class CipherEncoder extends io.netty.handler.codec.MessageToMessageEncoder<ByteBuf> { // Paper - Use Velocity cipher; change superclass
            private final com.velocitypowered.natives.encryption.VelocityCipher cipher; // Paper - Use Velocity cipher
        """);
        source.replace("before CipherEncoder/<init>(Cipher)", "tail CipherEncoder/<init>(Cipher)", """
            public CipherEncoder(com.velocitypowered.natives.encryption.VelocityCipher cipher) {  // Paper - Use Velocity cipher
                this.cipher = cipher;  // Paper - Use Velocity cipher
        """);
        source.replace("before CipherEncoder/encode(ChannelHandlerContext, ByteBuf, ByteBuf)", "tail CipherEncoder/encode(ChannelHandlerContext, ByteBuf, ByteBuf)", """
            protected void encode(ChannelHandlerContext channelHandlerContext, ByteBuf byteBuf, List<Object> list) throws Exception {
                // Paper start - Use Velocity cipher
                ByteBuf compatible = com.velocitypowered.natives.util.MoreByteBufUtils.ensureCompatible(channelHandlerContext.alloc(), cipher, byteBuf);
                try {
                    cipher.process(compatible);
                    list.add(compatible);
                } catch (Exception e) {
                    compatible.release(); // compatible will never be used if we throw an exception
                    throw e;
                }
                // Paper end - Use Velocity cipher
        """);
        source.insert("tail CipherEncoder", """

            // Paper start - Use Velocity cipher
            @Override
            public void handlerRemoved(ChannelHandlerContext ctx) throws Exception {
                cipher.close();
            }
            // Paper end - Use Velocity cipher
        """);
    }
}
