package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BlockPlant implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after BlockPlant/e(World, BlockPosition, IBlockData)/call f", """
                    // CraftBukkit start
                    if (org.bukkit.craftbukkit.event.CraftEventFactory.callBlockPhysicsEvent(world, blockposition).isCancelled()) {
                        return;
                    }
                    // CraftBukkit end
        """);
    }
}
