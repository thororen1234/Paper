package io.papermc.paper.transforms.net.minecraft.network;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class PacketEncoder implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after PacketEncoder/encode(ChannelHandlerContext, Packet<?>, ByteBuf)/call writeVarInt", """
                        friendlyByteBuf.adventure$locale = channelHandlerContext.channel().attr(io.papermc.paper.adventure.PaperAdventure.LOCALE_ATTRIBUTE).get(); // Paper - adventure; set player's locale
        """);
        source.replace("after PacketEncoder/encode(ChannelHandlerContext, Packet<?>, ByteBuf)/k", "after PacketEncoder/encode(ChannelHandlerContext, Packet<?>, ByteBuf)/greater_than", """
                            if (false && k > 8388608) { // Paper - Handle large packets disconnecting client; disable
        """);
        source.replace("after PacketEncoder/encode(ChannelHandlerContext, Packet<?>, ByteBuf)/var13", "after PacketEncoder/encode(ChannelHandlerContext, Packet<?>, ByteBuf)/call error", """
                            // Paper start - Give proper error message
                            String packetName = io.papermc.paper.util.ObfHelper.INSTANCE.deobfClassName(packet.getClass().getName());
                            if (packetName.contains(".")) {
                                packetName = packetName.substring(packetName.lastIndexOf(".") + 1);
                            }

                            LOGGER.error("Packet encoding of packet {} (ID: {}) threw (skippable? {})", packetName, i, packet.isSkippable(), var13);
                            // Paper end
        """);
        source.insert("after PacketEncoder/encode(ChannelHandlerContext, Packet<?>, ByteBuf)/catch", """
                            // Paper start - Handle large packets disconnecting client
                            int packetLength = friendlyByteBuf.readableBytes();
                            if (packetLength > MAX_PACKET_SIZE || (packetLength > MAX_FINAL_PACKET_SIZE && packet.hasLargePacketFallback())) {
                                throw new PacketTooLargeException(packet, this.codecKey, packetLength);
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
                public final AttributeKey<ConnectionProtocol.CodecData<?>> codecKey;

                PacketTooLargeException(Packet<?> packet, AttributeKey<ConnectionProtocol.CodecData<?>> codecKey, int packetLength) {
                    super("PacketTooLarge - " + packet.getClass().getSimpleName() + " is " + packetLength + ". Max is " + MAX_PACKET_SIZE);
                    this.packet = packet;
                    this.codecKey = codecKey;
                }

                public Packet<?> getPacket() {
                    return this.packet;
                }
            }
            // Paper end
        """);
    }
}
