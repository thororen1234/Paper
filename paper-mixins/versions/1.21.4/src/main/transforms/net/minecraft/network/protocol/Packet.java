package io.papermc.paper.transforms.net.minecraft.network.protocol;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Packet implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before Packet/isSkippable()", """
            // Paper start
            default boolean hasLargePacketFallback() {
                return false;
            }

            /**
             * override {@link #hasLargePacketFallback()} to return true when overriding in subclasses
             */
            default boolean packetTooLarge(net.minecraft.network.Connection manager) {
                return false;
            }
            // Paper end

        """);
        source.insert("tail Packet", """

            // Paper start
            /**
             * @param player Null if not at PLAY stage yet
             */
            default void onPacketDispatch(@org.jetbrains.annotations.Nullable net.minecraft.server.level.ServerPlayer player) {
            }

            /**
             * @param player Null if not at PLAY stage yet
             * @param future Can be null if packet was cancelled
             */
            default void onPacketDispatchFinish(@org.jetbrains.annotations.Nullable net.minecraft.server.level.ServerPlayer player, @org.jetbrains.annotations.Nullable io.netty.channel.ChannelFuture future) {
            }

            default boolean hasFinishListener() {
                return false;
            }

            default boolean isReady() {
                return true;
            }

            @org.jetbrains.annotations.Nullable
            default java.util.List<Packet<?>> getExtraPackets() {
                return null;
            }
            // Paper end
        """);
    }
}
