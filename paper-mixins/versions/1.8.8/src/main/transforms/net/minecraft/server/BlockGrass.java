package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BlockGrass implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after use java", """

        // CraftBukkit start
        import org.bukkit.block.BlockState;
        import org.bukkit.craftbukkit.event.CraftEventFactory;
        import org.bukkit.craftbukkit.util.CraftMagicNumbers;
        import org.bukkit.event.block.BlockSpreadEvent;
        import org.bukkit.event.block.BlockFadeEvent;
        // CraftBukkit end
        """);
        source.replace("after BlockGrass/b(World, BlockPosition, IBlockData, Random)/greater_than", "tail BlockGrass/b(World, BlockPosition, IBlockData, Random)/block [3/7]", """
                        // CraftBukkit start
                        // world.setTypeUpdate(blockposition, Blocks.DIRT.getBlockData());
                        org.bukkit.World bworld = world.getWorld();
                        BlockState blockState = bworld.getBlockAt(blockposition.getX(), blockposition.getY(), blockposition.getZ()).getState();
                        blockState.setType(CraftMagicNumbers.getMaterial(Blocks.DIRT));

                        BlockFadeEvent event = new BlockFadeEvent(blockState.getBlock(), blockState);
                        world.getServer().getPluginManager().callEvent(event);

                        if (!event.isCancelled()) {
                            blockState.update(true);
                        }
                        // CraftBukkit end
        """);
        source.replace("BlockGrass/b(World, BlockPosition, IBlockData, Random)/i", """
                            for (int i = 0; i < Math.min(4, Math.max(20, (int) (4 * 100F / world.growthOdds))); ++i) { // Spigot
        """);
        source.replace("after BlockGrass/b(World, BlockPosition, IBlockData, Random)/equal_to", "after BlockGrass/b(World, BlockPosition, IBlockData, Random)/access GRASS", """
                                    // CraftBukkit start
                                    // world.setTypeUpdate(blockposition1, Blocks.GRASS.getBlockData());
                                    org.bukkit.World bworld = world.getWorld();
                                    BlockState blockState = bworld.getBlockAt(blockposition1.getX(), blockposition1.getY(), blockposition1.getZ()).getState();
                                    blockState.setType(CraftMagicNumbers.getMaterial(Blocks.GRASS));

                                    BlockSpreadEvent event = new BlockSpreadEvent(blockState.getBlock(), bworld.getBlockAt(blockposition.getX(), blockposition.getY(), blockposition.getZ()), blockState);
                                    world.getServer().getPluginManager().callEvent(event);

                                    if (!event.isCancelled()) {
                                        blockState.update(true);
                                    }
                                    // CraftBukkit end
        """);
        source.replace("head BlockGrass/b(World, Random, BlockPosition, IBlockData)/block [8/10]", "tail BlockGrass/b(World, Random, BlockPosition, IBlockData)/block [8/10]", """
                                    // world.setTypeAndData(blockposition2, iblockdata1, 3); // CraftBukkit
                                    CraftEventFactory.handleBlockGrowEvent(world, blockposition2.getX(), blockposition2.getY(), blockposition2.getZ(), iblockdata1.getBlock(), iblockdata1.getBlock().toLegacyData(iblockdata1)); // CraftBukkit
        """);
        source.replace("head BlockGrass/b(World, Random, BlockPosition, IBlockData)/block [10/10]", "tail BlockGrass/b(World, Random, BlockPosition, IBlockData)/block [10/10]", """
                                    // world.setTypeAndData(blockposition2, iblockdata2, 3); // CraftBukkit
                                    CraftEventFactory.handleBlockGrowEvent(world, blockposition2.getX(), blockposition2.getY(), blockposition2.getZ(), iblockdata2.getBlock(), iblockdata2.getBlock().toLegacyData(iblockdata2)); // CraftBukkit
        """);
    }
}
