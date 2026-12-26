package io.papermc.paper.transforms.net.minecraft.network.protocol;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Packet implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before use java", """
        import io.netty.channel.ChannelFuture; // Paper
        """);
        source.insert("after use java", """
        import net.minecraft.network.NetworkManager;
        """);
        source.insert("after access PacketListener", """
        import net.minecraft.server.level.EntityPlayer;
        """);
        source.insert("before Packet/a()", """
            // Paper start

            /**
             * @param player Null if not at PLAY stage yet
             */
            default void onPacketDispatch(@javax.annotation.Nullable EntityPlayer player) {}

            /**
             * @param player Null if not at PLAY stage yet
             * @param future Can be null if packet was cancelled
             */
            default void onPacketDispatchFinish(@javax.annotation.Nullable EntityPlayer player, @javax.annotation.Nullable ChannelFuture future) {}
            default boolean hasFinishListener() { return false; }
            default boolean isReady() { return true; }
            default java.util.List<Packet> getExtraPackets() { return null; }
            default boolean packetTooLarge(NetworkManager manager) {
                return false;
            }
            // Paper end

        """);
    }
}
