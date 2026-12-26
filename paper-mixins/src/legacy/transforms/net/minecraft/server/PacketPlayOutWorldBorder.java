package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class PacketPlayOutWorldBorder implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before PacketPlayOutWorldBorder/<init>(WorldBorder, PacketPlayOutWorldBorder.EnumWorldBorderAction)/call getCenterX", "before PacketPlayOutWorldBorder/<init>(WorldBorder, PacketPlayOutWorldBorder.EnumWorldBorderAction)/call getSize", """
                // CraftBukkit start - multiply out nether border
                this.c = worldborder.getCenterX() * (worldborder.world.worldProvider instanceof WorldProviderHell ? 8 : 1);
                this.d = worldborder.getCenterZ() * (worldborder.world.worldProvider instanceof WorldProviderHell ? 8 : 1);
                // CraftBukkit end
        """);
    }
}
