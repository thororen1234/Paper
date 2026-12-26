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
        source.insert("after Packet/codec(StreamMemberEncoder<B, T>, StreamDecoder<B, T>)", """

            // Paper start
            /**
             * @param player null if not at PLAY stage yet
             */
            default void onPacketDispatch(net.minecraft.server.level.@org.jspecify.annotations.Nullable ServerPlayer player) {
            }

            /**
             * @param player null if not at PLAY stage yet
             * @param future can be null if packet was cancelled
             */
            default void onPacketDispatchFinish(net.minecraft.server.level.@org.jspecify.annotations.Nullable ServerPlayer player, io.netty.channel.@org.jspecify.annotations.Nullable ChannelFuture future) {
            }

            default boolean hasFinishListener() {
                return false;
            }

            default boolean isReady() {
                return true;
            }

            default java.util.@org.jspecify.annotations.Nullable List<Packet<?>> getExtraPackets() {
                return null;
            }
            // Paper end
        """);
    }
}
