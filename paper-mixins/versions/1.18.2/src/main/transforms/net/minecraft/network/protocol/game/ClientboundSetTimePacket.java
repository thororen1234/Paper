package io.papermc.paper.transforms.net.minecraft.network.protocol.game;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ClientboundSetTimePacket implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("head ClientboundSetTimePacket/<init>(long, long, boolean)", "before ClientboundSetTimePacket/<init>(long, long, boolean)/l", """
                this.gameTime = time % 192000; // Paper - fix guardian beam
        """);
    }
}
