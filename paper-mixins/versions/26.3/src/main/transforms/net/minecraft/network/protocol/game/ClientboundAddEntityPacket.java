package io.papermc.paper.transforms.net.minecraft.network.protocol.game;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ClientboundAddEntityPacket implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before ClientboundAddEntityPacket/<init>(Entity, ServerEntity, int)/call x", "after ClientboundAddEntityPacket/<init>(Entity, ServerEntity, int)/call z", """
                    // Paper start - fix entity tracker desync
                    entity.trackingPosition().x(),
                    entity.trackingPosition().y(),
                    entity.trackingPosition().z(),
                    // Paper end - fix entity tracker desync
        """);
    }
}
