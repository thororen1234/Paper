package io.papermc.paper.transforms.net.minecraft.network.protocol.game;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ServerboundUseItemPacket implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("ServerboundUseItemPacket/hand", """
        // Paper start - timestamp of use item packet
        public record ServerboundUseItemPacket(InteractionHand hand, int sequence, float yRot, float xRot, long timestamp) implements Packet<ServerGamePacketListener> {
            public ServerboundUseItemPacket(final InteractionHand hand, final int sequence, final float yRot, final float xRot) {
                this(hand, sequence, yRot, xRot, System.currentTimeMillis());
            }
        // Paper end - timestamp of use item packet
        """);
    }
}
