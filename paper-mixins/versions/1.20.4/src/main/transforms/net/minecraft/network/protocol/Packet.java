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

            /**
             * @param player Null if not at PLAY stage yet
             */
            default void onPacketDispatch(@Nullable net.minecraft.server.level.ServerPlayer player) {
            }

            /**
             * @param player Null if not at PLAY stage yet
             * @param future Can be null if packet was cancelled
             */
            default void onPacketDispatchFinish(@Nullable net.minecraft.server.level.ServerPlayer player, @Nullable io.netty.channel.ChannelFuture future) {}

            default boolean hasFinishListener() {
                return false;
            }

            default boolean isReady() {
                return true;
            }

            @Nullable
            default java.util.List<Packet<?>> getExtraPackets() {
                return null;
            }
            // Paper end

        """);
    }
}
