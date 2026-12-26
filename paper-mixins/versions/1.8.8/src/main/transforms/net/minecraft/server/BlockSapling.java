package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BlockSapling implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after use java", """

        // CraftBukkit start
        import java.util.List;

        import org.bukkit.Location;
        import org.bukkit.TreeType;
        import org.bukkit.block.BlockState;
        import org.bukkit.event.world.StructureGrowEvent;
        // CraftBukkit end
        """);
        source.insert("after BlockSapling/STAGE", """
            public static TreeType treeType; // CraftBukkit
        """);
        source.replace("after BlockSapling/b(World, BlockPosition, IBlockData, Random)/call b", "after BlockSapling/b(World, BlockPosition, IBlockData, Random)/call up", """
                    if (world.getLightLevel(blockposition.up()) >= 9 && (random.nextInt(Math.max(2, (int) ((world.growthOdds / world.spigotConfig.saplingModifier * 7) + 0.5F))) == 0)) { // Spigot) {
                        // CraftBukkit start
                        world.captureTreeGeneration = true;
                        // CraftBukkit end
        """);
        source.insert("after BlockSapling/b(World, BlockPosition, IBlockData, Random)/call grow", """
                        // CraftBukkit start
                        world.captureTreeGeneration = false;
                        if (world.capturedBlockStates.size() > 0) {
                            TreeType treeType = BlockSapling.treeType;
                            BlockSapling.treeType = null;
                            Location location = new Location(world.getWorld(), blockposition.getX(), blockposition.getY(), blockposition.getZ());
                            List<BlockState> blocks = (List<BlockState>) world.capturedBlockStates.clone();
                            world.capturedBlockStates.clear();
                            StructureGrowEvent event = null;
                            if (treeType != null) {
                                event = new StructureGrowEvent(location, treeType, false, null, blocks);
                                org.bukkit.Bukkit.getPluginManager().callEvent(event);
                            }
                            if (event == null || !event.isCancelled()) {
                                for (BlockState blockstate : blocks) {
                                    blockstate.update(true);
                                }
                            }
                        }
                        // CraftBukkit end
        """);
        source.replace("head BlockSapling/e(World, BlockPosition, IBlockData, Random)", "before BlockSapling/e(World, BlockPosition, IBlockData, Random)/i", """
                // CraftBukkit start - Turn ternary operator into if statement to set treeType
                // Object object = random.nextInt(10) == 0 ? new WorldGenBigTree(true) : new WorldGenTrees(true);
                Object object;
                if (random.nextInt(10) == 0) {
                    treeType = TreeType.BIG_TREE;
                    object = new WorldGenBigTree(true);
                } else {
                    treeType = TreeType.TREE;
                    object = new WorldGenTrees(true);
                }
                // CraftBukkit end
        """);
        source.insert("before BlockSapling/e(World, BlockPosition, IBlockData, Random)/call nextBoolean", """
                                treeType = TreeType.MEGA_REDWOOD; // CraftBukkit
        """);
        source.insert("before BlockSapling/e(World, BlockPosition, IBlockData, Random)/new WorldGenTaiga2", """
                        treeType = TreeType.REDWOOD; // CraftBukkit
        """);
        source.insert("before BlockSapling/e(World, BlockPosition, IBlockData, Random)/new WorldGenForest", """
                    treeType = TreeType.BIRCH; // CraftBukkit
        """);
        source.insert("before BlockSapling/e(World, BlockPosition, IBlockData, Random)/new WorldGenJungleTree", """
                                treeType = TreeType.JUNGLE; // CraftBukkit
        """);
        source.insert("before BlockSapling/e(World, BlockPosition, IBlockData, Random)/plus [1/7]", """
                        treeType = TreeType.SMALL_JUNGLE; // CraftBukkit
        """);
        source.insert("before BlockSapling/e(World, BlockPosition, IBlockData, Random)/new WorldGenAcaciaTree", """
                    treeType = TreeType.ACACIA; // CraftBukkit
        """);
        source.insert("before BlockSapling/e(World, BlockPosition, IBlockData, Random)/new WorldGenForestTree", """
                                treeType = TreeType.DARK_OAK; // CraftBukkit
        """);
    }
}
