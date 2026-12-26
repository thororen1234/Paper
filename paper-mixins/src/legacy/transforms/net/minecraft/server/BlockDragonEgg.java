package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BlockDragonEgg implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert(
            //? if >= 1.11.2 {
            "after use java",
            //?} else {
            /*"after use javax",
            *///?}
            """

        import org.bukkit.event.block.BlockFromToEvent; // CraftBukkit
        """);
        //? if >= 1.12.2 {
        source.replace("BlockDragonEgg/b(World, BlockPosition)/call setTypeAndData", """
                            world.setTypeAndData(blockposition1.up(), this.getBlockData(), 2); // Paper
        """);
        //?}
        source.insert("after BlockDragonEgg/c(World, BlockPosition)/access AIR", """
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
