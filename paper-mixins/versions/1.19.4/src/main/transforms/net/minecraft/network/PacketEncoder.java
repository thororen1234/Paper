package io.papermc.paper.transforms.net.minecraft.network;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class PacketEncoder implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before use java", """
        import io.papermc.paper.adventure.PaperAdventure; // Paper
        """);
        source.insert("after PacketEncoder/encode(ChannelHandlerContext, Packet<?>, ByteBuf)/call writeVarInt", """
                        friendlyByteBuf.adventure$locale = channelHandlerContext.channel().attr(PaperAdventure.LOCALE_ATTRIBUTE).get(); // Paper
        """);
        source.replace("after PacketEncoder/encode(ChannelHandlerContext, Packet<?>, ByteBuf)/k", "after PacketEncoder/encode(ChannelHandlerContext, Packet<?>, ByteBuf)/greater_than", """
                            if (false && k > 8388608) { // Paper - disable
        """);
        source.replace("after PacketEncoder/encode(ChannelHandlerContext, Packet<?>, ByteBuf)/var10", "after PacketEncoder/encode(ChannelHandlerContext, Packet<?>, ByteBuf)/call error", """
                            LOGGER.error("Packet encoding of packet ID {} threw (skippable? {})", i, packet.isSkippable(), var10); // Paper - Give proper error message
        """);
        source.insert("after PacketEncoder/encode(ChannelHandlerContext, Packet<?>, ByteBuf)/try", """

                        // Paper start
                        int packetLength = friendlyByteBuf.readableBytes();
                        if (packetLength > MAX_PACKET_SIZE) {
                            throw new PacketTooLargeException(packet, packetLength);
                        }
                        // Paper end
        """);
        source.insert("tail PacketEncoder", """

            // Paper start
            private static int MAX_PACKET_SIZE = 8388608;

            public static class PacketTooLargeException extends RuntimeException {
                private final Packet<?> packet;

                PacketTooLargeException(Packet<?> packet, int packetLength) {
                    super("PacketTooLarge - " + packet.getClass().getSimpleName() + " is " + packetLength + ". Max is " + MAX_PACKET_SIZE);
                    this.packet = packet;
                }

                public Packet<?> getPacket() {
                    return packet;
                }
            }
            // Paper end
        """);
    }
}
