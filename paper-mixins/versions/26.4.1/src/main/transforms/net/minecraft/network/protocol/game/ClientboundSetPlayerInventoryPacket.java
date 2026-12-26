package io.papermc.paper.transforms.net.minecraft.network.protocol.game;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ClientboundSetPlayerInventoryPacket implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before ClientboundSetPlayerInventoryPacket/type()", """
            // Paper start - Handle large packets disconnecting client
            @Override
            public boolean hasLargePacketFallback() {
                return true;
            }

            @Override
            public boolean packetTooLarge(final net.minecraft.network.Connection manager) {
                return io.papermc.paper.util.sanitizer.OversizedItemComponentSanitizer.resendWithoutContents(manager, this.contents, item -> new ClientboundSetPlayerInventoryPacket(this.slot, item));
            }
            // Paper end - Handle large packets disconnecting client

        """);
    }
}
