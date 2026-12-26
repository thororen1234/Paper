package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BlockFire implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after access Random", """

        // CraftBukkit start
        import org.bukkit.craftbukkit.event.CraftEventFactory;
        import org.bukkit.event.block.BlockBurnEvent;
        import org.bukkit.event.block.BlockSpreadEvent;
        // CraftBukkit end
        """);
        source.replace("after BlockFire/b(World, BlockPosition, IBlockData, Random)/call canPlace", "tail BlockFire/b(World, BlockPosition, IBlockData, Random)/block [3/21]", """
                        fireExtinguished(world, blockposition); // CraftBukkit - invalid place location
        """);
        source.replace("head BlockFire/b(World, BlockPosition, IBlockData, Random)/block [5/21]", "tail BlockFire/b(World, BlockPosition, IBlockData, Random)/block [5/21]", """
                        fireExtinguished(world, blockposition); // CraftBukkit - extinguished by rain
        """);
        source.replace("head BlockFire/b(World, BlockPosition, IBlockData, Random)/block [10/21]", "tail BlockFire/b(World, BlockPosition, IBlockData, Random)/block [10/21]", """
                                    fireExtinguished(world, blockposition); // CraftBukkit
        """);
        source.replace("head BlockFire/b(World, BlockPosition, IBlockData, Random)/block [11/21]", "before BlockFire/b(World, BlockPosition, IBlockData, Random)/return [2/2]", """
                                fireExtinguished(world, blockposition); // CraftBukkit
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
        source.insert("before BlockFire/a(World, BlockPosition, int, Random, int)/conditional_and", """
                    // CraftBukkit start
                    org.bukkit.block.Block theBlock = world.getWorld().getBlockAt(blockposition.getX(), blockposition.getY(), blockposition.getZ());

                    BlockBurnEvent event = new BlockBurnEvent(theBlock);
                    world.getServer().getPluginManager().callEvent(event);

                    if (event.isCancelled()) {
                        return;
                    }
                    // CraftBukkit end

        """);
        source.replace("BlockFire/a(World, BlockPosition, int, Random, int)/call setAir", """
                        fireExtinguished(world, blockposition); // CraftBukkit
        """);
        source.replace("after BlockFire/doPhysics(World, BlockPosition, IBlockData, Block)/call a", "after BlockFire/doPhysics(World, BlockPosition, IBlockData, Block)/call setAir", """
                    fireExtinguished(world, blockposition); // CraftBukkit - fuel block gone
        """);
        source.replace("after BlockFire/onPlace(World, BlockPosition, IBlockData)/call f", "after BlockFire/onPlace(World, BlockPosition, IBlockData)/call setAir", """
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
