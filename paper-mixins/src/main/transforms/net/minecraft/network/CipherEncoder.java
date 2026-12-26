package io.papermc.paper.transforms.net.minecraft.network;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class CipherEncoder implements SourceMixin {

    @Override
    public void apply(final Source source) {
        if (source.version().equals("26.3")) {
            source.replace("before CipherEncoder", "after CipherEncoder/cipher", """
            public class CipherEncoder extends io.netty.handler.codec.MessageToMessageEncoder<ByteBuf> { // Paper - Use Velocity cipher; change superclass
                private final com.velocitypowered.natives.encryption.VelocityCipher cipher; // Paper - Use Velocity cipher
            """);
            source.replace("before CipherEncoder/<init>(Cipher)", "after CipherEncoder/<init>(Cipher)/new CipherBase", """
                public CipherEncoder(final com.velocitypowered.natives.encryption.VelocityCipher cipher) { // Paper - Use Velocity cipher
                    this.cipher = cipher; // Paper - Use Velocity cipher
            """);
            source.insert("before CipherEncoder/encode(ChannelHandlerContext, ByteBuf, ByteBuf)", "    // Paper start - Use Velocity cipher\n");
            source.replace("before CipherEncoder/encode(ChannelHandlerContext, ByteBuf, ByteBuf)/ctx", "after CipherEncoder/encode(ChannelHandlerContext, ByteBuf, ByteBuf)/call encipher", """
                protected void encode(final ChannelHandlerContext ctx, final ByteBuf msg, final java.util.List<Object> out) throws Exception {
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
            source.insert("after CipherEncoder/encode(ChannelHandlerContext, ByteBuf, ByteBuf)", """

                // Paper start - Use Velocity cipher
                @Override
                public void handlerRemoved(final ChannelHandlerContext ctx) {
                    this.cipher.close();
                }
                // Paper end - Use Velocity cipher
            """);
        } else {
            source.replace("before CipherEncoder", "after CipherEncoder/cipher", """
            public class CipherEncoder extends io.netty.handler.codec.MessageToMessageEncoder<ByteBuf> { // Paper - Use crumple cipher; change superclass
                private final io.papermc.crumple.encryption.CrumpleCipher cipher; // Paper - Use crumple cipher
            """);
            source.replace("before CipherEncoder/<init>(Cipher)", "after CipherEncoder/<init>(Cipher)/new CipherBase", """
                public CipherEncoder(final io.papermc.crumple.encryption.CrumpleCipher cipher) { // Paper - Use crumple cipher
                    this.cipher = cipher; // Paper - Use crumple cipher
            """);
            source.insert("before CipherEncoder/encode(ChannelHandlerContext, ByteBuf, ByteBuf)", "    // Paper start - Use crumple cipher\n");
            source.replace("before CipherEncoder/encode(ChannelHandlerContext, ByteBuf, ByteBuf)/ctx", "after CipherEncoder/encode(ChannelHandlerContext, ByteBuf, ByteBuf)/call encipher", """
                protected void encode(final ChannelHandlerContext ctx, final ByteBuf msg, final java.util.List<Object> out) throws Exception {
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
            source.insert("after CipherEncoder/encode(ChannelHandlerContext, ByteBuf, ByteBuf)", """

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
