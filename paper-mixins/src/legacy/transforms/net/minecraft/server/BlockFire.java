package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BlockFire implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after use javax", """

        // CraftBukkit start
        import org.bukkit.craftbukkit.event.CraftEventFactory;
        import org.bukkit.event.block.BlockBurnEvent;
        import org.bukkit.event.block.BlockSpreadEvent;
        // CraftBukkit end
        """);
        source.replace("after BlockFire/b(World, BlockPosition, IBlockData, Random)/call canPlace", "tail BlockFire/b(World, BlockPosition, IBlockData, Random)/block [3/21]", """
                        fireExtinguished(world, blockposition); // CraftBukkit - invalid place location
        """);
        source.replace("after BlockFire/b(World, BlockPosition, IBlockData, Random)/float_literal", "tail BlockFire/b(World, BlockPosition, IBlockData, Random)/block [5/21]", """
                        fireExtinguished(world, blockposition); // CraftBukkit - extinguished by rain
        """);
        source.replace("after BlockFire/b(World, BlockPosition, IBlockData, Random)/call q", "tail BlockFire/b(World, BlockPosition, IBlockData, Random)/block [10/21]", """
                                    fireExtinguished(world, blockposition); // CraftBukkit
        """);
        source.replace("after BlockFire/b(World, BlockPosition, IBlockData, Random)/use IBlockAccess", "before BlockFire/b(World, BlockPosition, IBlockData, Random)/return [2/2]", """
                                fireExtinguished(world, blockposition); // CraftBukkit
        """);
        source.insert("before BlockFire/b(World, BlockPosition, IBlockData, Random)/j1", """
                                        if (!world.isLoaded(blockposition1)) continue; // Paper
        """);
        source.replace("before BlockFire/b(World, BlockPosition, IBlockData, Random)/call set [2/2]", "tail BlockFire/b(World, BlockPosition, IBlockData, Random)/block [20/21]", """
                                                // CraftBukkit start - Call to stop spread of fire
                                                if (world.getType(blockposition1) != Blocks.FIRE) {
                                                    if (CraftEventFactory.callBlockIgniteEvent(world, blockposition1.getX(), blockposition1.getY(), blockposition1.getZ(), blockposition.getX(), blockposition.getY(), blockposition.getZ()).isCancelled()) {
                                                        continue;
                                                    }

                                                    org.bukkit.Server server = world.getServer();
                                                    org.bukkit.World bworld = world.getWorld();
                                                    org.bukkit.block.BlockState blockState = bworld.getBlockAt(blockposition1.getX(), blockposition1.getY(), blockposition1.getZ()).getState();
                                                    blockState.setTypeId(Block.getId(this));
                                                    blockState.setData(new org.bukkit.material.MaterialData(Block.getId(this), (byte) l1));

                                                    BlockSpreadEvent spreadEvent = new BlockSpreadEvent(blockState.getBlock(), bworld.getBlockAt(blockposition.getX(), blockposition.getY(), blockposition.getZ()), blockState);
                                                    server.getPluginManager().callEvent(spreadEvent);

                                                    if (!spreadEvent.isCancelled()) {
                                                        blockState.update(true);
                                                    }
                                                }
                                                // CraftBukkit end
        """);
        source.replace("head BlockFire/a(World, BlockPosition, int, Random, int)", "after BlockFire/a(World, BlockPosition, int, Random, int)/k", """
                final IBlockData iblockdata = world.getTypeIfLoaded(blockposition); // Paper
                if (iblockdata == null) return; // Paper
                int k = this.c(iblockdata.getBlock()); // Paper
        """);
        source.replace("BlockFire/a(World, BlockPosition, int, Random, int)/iblockdata", """
                    //IBlockData iblockdata = world.getType(blockposition); // Paper

                    // CraftBukkit start
                    org.bukkit.block.Block theBlock = world.getWorld().getBlockAt(blockposition.getX(), blockposition.getY(), blockposition.getZ());

                    BlockBurnEvent event = new BlockBurnEvent(theBlock);
                    world.getServer().getPluginManager().callEvent(event);

                    if (event.isCancelled()) {
                        return;
                    }
                    // CraftBukkit end
        """);
        //? if < 1.10.2 {
        /*source.replace("BlockFire/a(World, BlockPosition, int, Random, int)/call setAir", """
                        fireExtinguished(world, blockposition); // CraftBukkit
        """);
        *///?}
        source.replace("BlockFire/d(World, BlockPosition)/call d", """
                        final IBlockData type = world.getTypeIfLoaded(blockposition.shift(enumdirection)); // Paper
                        if (type == null) continue; // Paper
                        i = Math.max(this.d(type.getBlock()), i); // Paper
        """);
        source.replace("after BlockFire/a(IBlockData, World, BlockPosition, Block)/call q", "after BlockFire/a(IBlockData, World, BlockPosition, Block)/call setAir", """
                    fireExtinguished(world, blockposition); // CraftBukkit - fuel block gone
        """);
        source.replace("after BlockFire/onPlace(World, BlockPosition, IBlockData)/call q", "after BlockFire/onPlace(World, BlockPosition, IBlockData)/call setAir", """
                        fireExtinguished(world, blockposition); // CraftBukkit - fuel block broke
        """);
        source.insert("tail BlockFire", """

            // CraftBukkit start
            private void fireExtinguished(World world, BlockPosition position) {
                if (!CraftEventFactory.callBlockFadeEvent(world.getWorld().getBlockAt(position.getX(), position.getY(), position.getZ()), Blocks.AIR).isCancelled()) {
                    world.setAir(position);
                }
            }
            // CraftBukkit end
        """);
    }
}
