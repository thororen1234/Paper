package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BlockSnow implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert(
            //? if >= 1.14.4 {
            "before BlockSnow/tick(IBlockData, World, BlockPosition, Random)/call c",
            //?} else {
            /*"before BlockSnow/a(IBlockData, World, BlockPosition, Random)/call a",
            *///?}
            """
                    // CraftBukkit start
                    if (org.bukkit.craftbukkit.event.CraftEventFactory.callBlockFadeEvent(world, blockposition, Blocks.AIR.getBlockData()).isCancelled()) {
                        return;
                    }
                    // CraftBukkit end
        """);
    }
}
