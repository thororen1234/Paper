package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BlockCoral implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert(
            //? if >= 1.14.4 {
            "after BlockCoral/tick(IBlockData, World, BlockPosition, Random)/call a",
            //?} else {
            /*"after BlockCoral/a(IBlockData, World, BlockPosition, Random)/call a",
            *///?}
            """
                    // CraftBukkit start
                    if (org.bukkit.craftbukkit.event.CraftEventFactory.callBlockFadeEvent(world, blockposition, this.a.getBlockData()).isCancelled()) {
                        return;
                    }
                    // CraftBukkit end
        """);
    }
}
