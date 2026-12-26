package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BlockSnowBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before BlockSnowBlock/a(IBlockData, World, BlockPosition, Random)", """
            // Paper start - snow blocks don't need to tick
            /*
        """);
        source.insert("before BlockSnowBlock/a(IBlockData, World, BlockPosition, Random)/call a", """
                    // CraftBukkit start
                    if (org.bukkit.craftbukkit.event.CraftEventFactory.callBlockFadeEvent(world, blockposition, Blocks.AIR.getBlockData()).isCancelled()) {
                        return;
                    }
                    // CraftBukkit end
        """);
        source.insert("tail BlockSnowBlock", """
            */
            //Paper end
        """);
    }
}
