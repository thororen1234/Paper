package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BlockTNT implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("BlockTNT/wasExploded(World, BlockPosition, Explosion)/type_cast", """
                    org.bukkit.Location loc = explosion.source instanceof EntityTNTPrimed ? ((EntityTNTPrimed) explosion.source).sourceLoc : new org.bukkit.Location(world.getWorld(), blockposition.getX(), blockposition.getY(), blockposition.getZ()); // PaperSpigot
                    // PaperSpigot start - Fix cannons
                    double y = blockposition.getY();
                    if (!world.paperSpigotConfig.fixCannons) y += 0.5;
                    EntityTNTPrimed entitytntprimed = new EntityTNTPrimed(loc, world, (double) ((float) blockposition.getX() + 0.5F), y, (double) ((float) blockposition.getZ() + 0.5F), explosion.getSource()); // PaperSpigot - add loc
                    // PaperSpigot end
        """);
        source.replace("BlockTNT/a(World, BlockPosition, IBlockData, EntityLiving)/plus", """
                        org.bukkit.Location loc = new org.bukkit.Location(world.getWorld(), blockposition.getX(), blockposition.getY(), blockposition.getZ()); // PaperSpigot
                        // PaperSpigot start - Fix cannons
                        double y = blockposition.getY();
                        if (!world.paperSpigotConfig.fixCannons) y += 0.5;
                        EntityTNTPrimed entitytntprimed = new EntityTNTPrimed(loc, world, (double) ((float) blockposition.getX() + 0.5F), y, (double) ((float) blockposition.getZ() + 0.5F), entityliving); // PaperSpigot - add loc
                        // PaperSpigot end
        """);
        source.insert("before BlockTNT/a(World, BlockPosition, IBlockData, Entity)/call a", """
                        // CraftBukkit start
                        if (org.bukkit.craftbukkit.event.CraftEventFactory.callEntityChangeBlockEvent(entityarrow, blockposition.getX(), blockposition.getY(), blockposition.getZ(), Blocks.AIR, 0).isCancelled()) {
                            return;
                        }
                        // CraftBukkit end
        """);
    }
}
