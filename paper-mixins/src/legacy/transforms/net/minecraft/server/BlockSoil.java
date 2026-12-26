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
        //? if >= 1.15.2 {
        source.replace("BlockSoil/tick(IBlockData, WorldServer, BlockPosition, Random)/minus", """
                            org.bukkit.craftbukkit.event.CraftEventFactory.handleMoistureChangeEvent(worldserver, blockposition, (IBlockData) iblockdata.set(BlockSoil.MOISTURE, i - 1), 2); // CraftBukkit
        """);
        source.replace("after BlockSoil/tick(IBlockData, WorldServer, BlockPosition, Random)/less_than", "tail BlockSoil/tick(IBlockData, WorldServer, BlockPosition, Random)/block [7/7]", """
                        org.bukkit.craftbukkit.event.CraftEventFactory.handleMoistureChangeEvent(worldserver, blockposition, (IBlockData) iblockdata.set(BlockSoil.MOISTURE, 7), 2); // CraftBukkit
        """);
        source.insert("after BlockSoil/fallOn(World, BlockPosition, Entity, float)/f",
        //?} else if >= 1.14.4 {
        /*source.replace("BlockSoil/tick(IBlockData, World, BlockPosition, Random)/minus", """
                            org.bukkit.craftbukkit.event.CraftEventFactory.handleMoistureChangeEvent(world, blockposition, (IBlockData) iblockdata.set(BlockSoil.MOISTURE, i - 1), 2); // CraftBukkit
        """);
        source.replace("after BlockSoil/tick(IBlockData, World, BlockPosition, Random)/less_than", "tail BlockSoil/tick(IBlockData, World, BlockPosition, Random)/block [7/7]", """
                        org.bukkit.craftbukkit.event.CraftEventFactory.handleMoistureChangeEvent(world, blockposition, (IBlockData) iblockdata.set(BlockSoil.MOISTURE, 7), 2); // CraftBukkit
        """);
        source.insert("after BlockSoil/fallOn(World, BlockPosition, Entity, float)/f",
        *///?} else {
        /*source.replace("BlockSoil/a(IBlockData, World, BlockPosition, Random)/minus", """
                            org.bukkit.craftbukkit.event.CraftEventFactory.handleMoistureChangeEvent(world, blockposition, (IBlockData) iblockdata.set(BlockSoil.MOISTURE, i - 1), 2); // CraftBukkit
        """);
        source.replace("after BlockSoil/a(IBlockData, World, BlockPosition, Random)/less_than", "tail BlockSoil/a(IBlockData, World, BlockPosition, Random)/block [7/7]", """
                        org.bukkit.craftbukkit.event.CraftEventFactory.handleMoistureChangeEvent(world, blockposition, (IBlockData) iblockdata.set(BlockSoil.MOISTURE, 7), 2); // CraftBukkit
        """);
        source.insert("head BlockSoil/fallOn(World, BlockPosition, Entity, float)",
        *///?}
            """
                super.fallOn(world, blockposition, entity, f); // CraftBukkit - moved here as game rules / events shouldn't affect fall damage.
        """);
        source.insert("after BlockSoil/fallOn(World, BlockPosition, Entity, float)/minus", """
                    // CraftBukkit start - Interact soil
                    org.bukkit.event.Cancellable cancellable;
                    if (entity instanceof EntityHuman) {
                        cancellable = CraftEventFactory.callPlayerInteractEvent((EntityHuman) entity, org.bukkit.event.block.Action.PHYSICAL, blockposition, null, null, null);
                    } else {
                        cancellable = new EntityInteractEvent(entity.getBukkitEntity(), world.getWorld().getBlockAt(blockposition.getX(), blockposition.getY(), blockposition.getZ()));
                        world.getServer().getPluginManager().callEvent((EntityInteractEvent) cancellable);
                    }

                    if (cancellable.isCancelled()) {
                        return;
                    }

                    if (CraftEventFactory.callEntityChangeBlockEvent(entity, blockposition, Blocks.DIRT.getBlockData()).isCancelled()) {
                        return;
                    }
                    // CraftBukkit end
        """);
        source.replace("before BlockSoil/fallOn(World, BlockPosition, Entity, float)/call fallOn", "tail BlockSoil/fallOn(World, BlockPosition, Entity, float)", """
                // super.fallOn(world, blockposition, entity, f); // CraftBukkit - moved up
        """);
        source.insert(
            //? if >= 1.14.4 {
            "head BlockSoil/fade(IBlockData, World, BlockPosition)",
            //?} else {
            /*"head BlockSoil/b(IBlockData, World, BlockPosition)",
            *///?}
            """
                // CraftBukkit start
                if (CraftEventFactory.callBlockFadeEvent(world, blockposition, Blocks.DIRT.getBlockData()).isCancelled()) {
                    return;
                }
                // CraftBukkit end
        """);
    }
}
