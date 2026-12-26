package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class PacketEncoder implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("tail PacketEncoder/a(ChannelHandlerContext, Packet<?>, ByteBuf)/block [6/8]", """
                        // Paper start
                        int packetLength = bytebuf.readableBytes();
                        if (packetLength > MAX_PACKET_SIZE) {
                            throw new PacketTooLargeException(packet, packetLength);
                        }
                        // Paper end
        """);
        source.replace("before PacketEncoder/encode(ChannelHandlerContext, Object, ByteBuf)", "head PacketEncoder/encode(ChannelHandlerContext, Object, ByteBuf)", """
            // Paper start
            private static int MAX_PACKET_SIZE = 2097152;
            public static class PacketTooLargeException extends RuntimeException {
                private final Packet<?> packet;
                PacketTooLargeException(Packet<?> packet, int packetLength) {
                    super("PacketTooLarge - " + packet.getClass().getSimpleName() + " is " + packetLength +". Max is " + MAX_PACKET_SIZE);
                    this.packet = packet;
                }

                public Packet<?> getPacket() {
                    return packet;
                }
            }
            // Paper end

            protected void encode(ChannelHandlerContext channelhandlercontext, Packet<?> object, ByteBuf bytebuf) throws Exception { // Paper - decompile fix
        """);
    }
}
