package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BlockDragonEgg implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after package", """

        import org.bukkit.event.block.BlockFromToEvent; // CraftBukkit
        """);
        source.insert(
            //? if >= 1.14.4 {
            "after BlockDragonEgg/d(IBlockData, World, BlockPosition)/call isAir",
            //?} else {
            /*"after BlockDragonEgg/b(IBlockData, World, BlockPosition)/call isAir",
            *///?}
            """
                        // CraftBukkit start
                        org.bukkit.block.Block from = world.getWorld().getBlockAt(blockposition.getX(), blockposition.getY(), blockposition.getZ());
                        org.bukkit.block.Block to = world.getWorld().getBlockAt(blockposition1.getX(), blockposition1.getY(), blockposition1.getZ());
                        BlockFromToEvent event = new BlockFromToEvent(from, to);
                        org.bukkit.Bukkit.getPluginManager().callEvent(event);

                        if (event.isCancelled()) {
                            return;
                        }

                        blockposition1 = new BlockPosition(event.getToBlock().getX(), event.getToBlock().getY(), event.getToBlock().getZ());
                        // CraftBukkit end
        """);
    }
}
