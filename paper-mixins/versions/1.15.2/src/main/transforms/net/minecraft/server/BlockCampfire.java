package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BlockCampfire implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before BlockCampfire/a(World, IBlockData, MovingObjectPositionBlock, Entity)/call set", """
                            // CraftBukkit start
                            if (org.bukkit.craftbukkit.event.CraftEventFactory.callBlockIgniteEvent(world, blockposition, entity).isCancelled()) {
                                return;
                            }
                            // CraftBukkit end
        """);
    }
}
