package io.papermc.paper.transforms.net.minecraft.network.protocol.game;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ServerboundUseItemOnPacket implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("ServerboundUseItemOnPacket/hand", """
        // Paper start - timestamp of use item packet
        public record ServerboundUseItemOnPacket(InteractionHand hand, BlockHitResult hitResult, int sequence, long timestamp) implements Packet<ServerGamePacketListener> {
            public ServerboundUseItemOnPacket(final InteractionHand hand, final BlockHitResult hitResult, final int sequence) {
                this(hand, hitResult, sequence, System.currentTimeMillis());
            }
        // Paper end - timestamp of use item packet
        """);
    }
}
