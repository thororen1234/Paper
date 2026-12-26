package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BlockCoralPlant implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after BlockCoralPlant/tickAlways(IBlockData, WorldServer, BlockPosition, Random)/call c", """
                    // CraftBukkit start
                    if (org.bukkit.craftbukkit.event.CraftEventFactory.callBlockFadeEvent(worldserver, blockposition, this.c.getBlockData().set(BlockCoralPlant.b, false)).isCancelled()) {
                        return;
                    }
                    // CraftBukkit end
        """);
    }
}
