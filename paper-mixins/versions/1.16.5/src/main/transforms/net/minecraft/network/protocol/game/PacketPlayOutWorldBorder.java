package io.papermc.paper.transforms.net.minecraft.network.protocol.game;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class PacketPlayOutWorldBorder implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before PacketPlayOutWorldBorder/<init>(WorldBorder, PacketPlayOutWorldBorder.EnumWorldBorderAction)/call getCenterX", "before PacketPlayOutWorldBorder/<init>(WorldBorder, PacketPlayOutWorldBorder.EnumWorldBorderAction)/call getSize", """
                // CraftBukkit start - multiply out nether border
                this.c = worldborder.getCenterX() * worldborder.world.getDimensionManager().getCoordinateScale();
                this.d = worldborder.getCenterZ() * worldborder.world.getDimensionManager().getCoordinateScale();
                // CraftBukkit end
        """);
    }
}
