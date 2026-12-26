package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BlockDragonEgg implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after use java", """

        import org.bukkit.event.block.BlockFromToEvent; // CraftBukkit
        """);
        source.replace("BlockDragonEgg/e(World, BlockPosition)/plus", """
                        // PaperSpigot start - Add FallingBlock source location API
                        org.bukkit.Location loc = new org.bukkit.Location(world.getWorld(), (double) ((float) blockposition.getX() + 0.5F), (double) blockposition.getY(), (double) ((float) blockposition.getZ() + 0.5F));
                        world.addEntity(new EntityFallingBlock(loc, world, (double) ((float) blockposition.getX() + 0.5F), (double) blockposition.getY(), (double) ((float) blockposition.getZ() + 0.5F), this.getBlockData()));
                        // PaperSpigot end
        """);
        source.insert("after BlockDragonEgg/f(World, BlockPosition)/access AIR", """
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
