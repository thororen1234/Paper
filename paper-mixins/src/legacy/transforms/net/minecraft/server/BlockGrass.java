package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BlockGrass implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert(
            //? if >= 1.11.2 {
            "after use java",
            //?} else {
            /*"after use javax",
            *///?}
            """

        // CraftBukkit start
        import org.bukkit.block.BlockState;
        import org.bukkit.craftbukkit.event.CraftEventFactory;
        import org.bukkit.craftbukkit.util.CraftMagicNumbers;
        import org.bukkit.event.block.BlockSpreadEvent;
        import org.bukkit.event.block.BlockFadeEvent;
        // CraftBukkit end
        """);
        source.insert("head BlockGrass/b(World, BlockPosition, IBlockData, Random)", """
                if (world.paperConfig.grassUpdateRate != 1 && (world.paperConfig.grassUpdateRate < 1 || (MinecraftServer.currentTick + blockposition.hashCode()) % world.paperConfig.grassUpdateRate != 0)) { return; } // Paper
        """);
        source.replace("before BlockGrass/b(World, BlockPosition, IBlockData, Random)/greater_than", "tail BlockGrass/b(World, BlockPosition, IBlockData, Random)/block [3/8]", """
                    int lightLevel = -1; // Paper
                    if (world.getType(blockposition.up()).c() > 2 && (lightLevel = world.getLightLevel(blockposition.up())) < 4) { // Paper - move light check to end to avoid unneeded light lookups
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
        source.replace("before BlockGrass/b(World, BlockPosition, IBlockData, Random)/if [3/5]", "before BlockGrass/b(World, BlockPosition, IBlockData, Random)/i", """
                        // Paper start
                        // If light was calculated above, reuse it, else grab it
                        if (lightLevel == -1) {
                            lightLevel = world.getLightLevel(blockposition.up());
                        }
                        if (lightLevel >= 9) {
                            // Paper end
        """);
        source.replace("before BlockGrass/b(World, BlockPosition, IBlockData, Random)/call getY", "before BlockGrass/b(World, BlockPosition, IBlockData, Random)/return", """
                                IBlockData iblockdata2 = world.getTypeIfLoaded(blockposition1); // Paper - moved up
                                if (iblockdata2 == null) { // Paper
        """);
        source.replace("after BlockGrass/b(World, BlockPosition, IBlockData, Random)/iblockdata1", "after BlockGrass/b(World, BlockPosition, IBlockData, Random)/iblockdata2", """
                                //IBlockData iblockdata2 = world.getTypeIfLoaded(blockposition1); // Paper - moved up
        """);
        source.replace("before BlockGrass/b(World, BlockPosition, IBlockData, Random)/equal_to", "after BlockGrass/b(World, BlockPosition, IBlockData, Random)/access GRASS", """
                                if (iblockdata2.getBlock() == Blocks.DIRT && iblockdata2.get(BlockDirt.VARIANT) == BlockDirt.EnumDirtVariant.DIRT && iblockdata1.c() <= 2 && world.isLightLevel(blockposition1.up(), 4)) { // Paper - move last check before isLightLevel to avoid unneeded light checks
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
