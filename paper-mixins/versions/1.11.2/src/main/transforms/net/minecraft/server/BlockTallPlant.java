package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BlockTallPlant implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before BlockTallPlant/e(World, BlockPosition, IBlockData)/flag", """
                    // CraftBukkit start
                    if (org.bukkit.craftbukkit.event.CraftEventFactory.callBlockPhysicsEvent(world, blockposition).isCancelled()) {
                        return;
                    }
                    // CraftBukkit end
        """);
    }
}
