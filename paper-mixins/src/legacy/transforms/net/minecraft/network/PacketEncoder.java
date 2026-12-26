package io.papermc.paper.transforms.net.minecraft.network;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class PacketEncoder implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before PacketEncoder/encode(ChannelHandlerContext, Packet<T>, ByteBuf)", """
            static final ThreadLocal<java.util.Locale> ADVENTURE_LOCALE = ThreadLocal.withInitial(() -> null); // Paper - adventure; set player's locale
        """);
        source.insert("before PacketEncoder/encode(ChannelHandlerContext, Packet<T>, ByteBuf)/call codec", """
                    ADVENTURE_LOCALE.set(channelHandlerContext.channel().attr(io.papermc.paper.adventure.PaperAdventure.LOCALE_ATTRIBUTE).get()); // Paper - adventure; set player's locale
        """);
        //? if >= 1.21.4 {
        source.insert("before PacketEncoder/encode(ChannelHandlerContext, Packet<T>, ByteBuf)/use ProtocolSwapHandler",
        //?} else if >= 1.21.3 {
        /*source.replace("PacketEncoder/encode(ChannelHandlerContext, Packet<T>, ByteBuf)/call error", """
                    LOGGER.error("Error sending packet {} (skippable? {})", packetType, packet.isSkippable(), var9);
        """);
        source.insert("before PacketEncoder/encode(ChannelHandlerContext, Packet<T>, ByteBuf)/use ProtocolSwapHandler",
        *///?} else {
        /*source.replace("after PacketEncoder/encode(ChannelHandlerContext, Packet<T>, ByteBuf)/var9", "after PacketEncoder/encode(ChannelHandlerContext, Packet<T>, ByteBuf)/call error", """
                    LOGGER.error("Error sending packet {} (skippable? {})", packetType, packet.isSkippable(), var9);
        """);
        source.insert("after PacketEncoder/encode(ChannelHandlerContext, Packet<T>, ByteBuf)/catch",
        *///?}
            """
                    // Paper start - Handle large packets disconnecting client
                    int packetLength = byteBuf.readableBytes();
                    if (packetLength > MAX_PACKET_SIZE || (packetLength > MAX_FINAL_PACKET_SIZE && packet.hasLargePacketFallback())) {
                        throw new PacketTooLargeException(packet, packetLength);
                    }
                    // Paper end - Handle large packets disconnecting client
        """);
        source.insert("tail PacketEncoder", """

            // Paper start
            // packet size is encoded into 3-byte varint
            private static final int MAX_FINAL_PACKET_SIZE = (1 << 21) - 1;
            // Vanilla Max size for the encoder (before compression)
            private static final int MAX_PACKET_SIZE = 8388608;

            public static class PacketTooLargeException extends RuntimeException {
                private final Packet<?> packet;

                PacketTooLargeException(Packet<?> packet, int packetLength) {
                    super("PacketTooLarge - " + packet.getClass().getSimpleName() + " is " + packetLength + ". Max is " + MAX_PACKET_SIZE);
                    this.packet = packet;
                }

                public Packet<?> getPacket() {
                    return this.packet;
                }
            }
            // Paper end
        """);
    }
}
