package io.papermc.paper.transforms.net.minecraft.network.protocol.game;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ClientboundMoveEntityPacket implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("head ClientboundMoveEntityPacket/entityToPacket(double)", "tail ClientboundMoveEntityPacket/entityToPacket(double)", """
                return Mth.lfloor(coord * 4096.0D); // Paper - check ItemEntity#setPosRaw on update
        """);
        source.replace("head ClientboundMoveEntityPacket/packetToEntity(long)", "tail ClientboundMoveEntityPacket/packetToEntity(long)", """
                return (double)coord / 4096.0D; // Paper - check ItemEntity#setPosRaw on update
        """);
    }
}
