package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BlockSoil implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after access Random", """

        // CraftBukkit start
        import org.bukkit.event.entity.EntityInteractEvent;
        import org.bukkit.craftbukkit.event.CraftEventFactory;
        // CraftBukkit end
        """);
        source.insert("after BlockSoil/b(World, BlockPosition, IBlockData, Random)/call e", """
                        // CraftBukkit start
                        org.bukkit.block.Block block = world.getWorld().getBlockAt(blockposition.getX(), blockposition.getY(), blockposition.getZ());
                        if (CraftEventFactory.callBlockFadeEvent(block, Blocks.DIRT).isCancelled()) {
                            return;
                        }
                        // CraftBukkit end
        """);
        source.insert("head BlockSoil/fallOn(World, BlockPosition, Entity, float)", """
                super.fallOn(world, blockposition, entity, f); // CraftBukkit - moved here as game rules / events shouldn't affect fall damage.
        """);
        source.insert("before BlockSoil/fallOn(World, BlockPosition, Entity, float)/call getBlockData", """
                        // CraftBukkit start - Interact soil
                        org.bukkit.event.Cancellable cancellable;
                        if (entity instanceof EntityHuman) {
                            cancellable = CraftEventFactory.callPlayerInteractEvent((EntityHuman) entity, org.bukkit.event.block.Action.PHYSICAL, blockposition, null, null);
                        } else {
                            cancellable = new EntityInteractEvent(entity.getBukkitEntity(), world.getWorld().getBlockAt(blockposition.getX(), blockposition.getY(), blockposition.getZ()));
                            world.getServer().getPluginManager().callEvent((EntityInteractEvent) cancellable);
                        }

                        if (cancellable.isCancelled()) {
                            return;
                        }

                        if (CraftEventFactory.callEntityChangeBlockEvent(entity, blockposition.getX(), blockposition.getY(), blockposition.getZ(), Blocks.DIRT, 0).isCancelled()) {
                            return;
                        }
                        // CraftBukkit end

        """);
        source.replace("BlockSoil/fallOn(World, BlockPosition, Entity, float)/call fallOn", """
                    // super.fallOn(world, blockposition, entity, f); // CraftBukkit - moved up
        """);
    }
}
