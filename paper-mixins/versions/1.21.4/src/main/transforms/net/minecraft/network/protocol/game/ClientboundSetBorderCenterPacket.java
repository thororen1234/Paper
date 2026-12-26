package io.papermc.paper.transforms.net.minecraft.network.protocol.game;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ClientboundSetBorderCenterPacket implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("head ClientboundSetBorderCenterPacket/<init>(WorldBorder)", "tail ClientboundSetBorderCenterPacket/<init>(WorldBorder)", """
                // CraftBukkit start - multiply out nether border
                this.newCenterX = worldBorder.getCenterX() * (worldBorder.world != null ? worldBorder.world.dimensionType().coordinateScale() : 1.0);
                this.newCenterZ = worldBorder.getCenterZ() * (worldBorder.world != null ? worldBorder.world.dimensionType().coordinateScale() : 1.0);
                // CraftBukkit end
        """);
    }
}
