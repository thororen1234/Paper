package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BlockSnowBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("after BlockSnowBlock/<init>()/call super", "after BlockSnowBlock/<init>()/boolean_literal", """
                // this.a(true); // Paper - snow blocks don't need to tick
        """);
        source.insert("before BlockSnowBlock/b(World, BlockPosition, IBlockData, Random)", """
            // Paper start - snow blocks don't need to tick
            /*
        """);
        source.insert("before BlockSnowBlock/b(World, BlockPosition, IBlockData, Random)/call b", """
                    // CraftBukkit start
                    if (org.bukkit.craftbukkit.event.CraftEventFactory.callBlockFadeEvent(world.getWorld().getBlockAt(blockposition.getX(), blockposition.getY(), blockposition.getZ()), Blocks.AIR).isCancelled()) {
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
