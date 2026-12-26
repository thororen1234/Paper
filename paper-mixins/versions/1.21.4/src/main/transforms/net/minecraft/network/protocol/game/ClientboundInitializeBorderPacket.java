package io.papermc.paper.transforms.net.minecraft.network.protocol.game;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ClientboundInitializeBorderPacket implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("head ClientboundInitializeBorderPacket/<init>(WorldBorder)", "after ClientboundInitializeBorderPacket/<init>(WorldBorder)/call getCenterZ", """
                // CraftBukkit start - multiply out nether border
                this.newCenterX = worldBorder.getCenterX() * worldBorder.world.dimensionType().coordinateScale();
                this.newCenterZ = worldBorder.getCenterZ() * worldBorder.world.dimensionType().coordinateScale();
                // CraftBukkit end
        """);
    }
}
