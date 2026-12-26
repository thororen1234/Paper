package io.papermc.paper.transforms.net.minecraft.world.level.block.grower;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class WorldGenTreeProvider implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before WorldGenTreeProvider", """
        // CraftBukkit start
        import net.minecraft.data.worldgen.BiomeDecoratorGroups;
        import net.minecraft.world.level.block.BlockSapling;
        import org.bukkit.TreeType;
        // CraftBukkit end

        """);
        source.insert("before WorldGenTreeProvider/a(WorldServer, ChunkGenerator, BlockPosition, IBlockData, Random)/call getBlockData", """
                    setTreeType(worldgenfeatureconfigured); // CraftBukkit
        """);
        source.insert("tail WorldGenTreeProvider", """

            // CraftBukkit start
            protected void setTreeType(WorldGenFeatureConfigured<?, ?> worldgentreeabstract) {
                if (worldgentreeabstract == BiomeDecoratorGroups.OAK || worldgentreeabstract == BiomeDecoratorGroups.OAK_BEES_005) {
                    BlockSapling.treeType = TreeType.TREE;
                } else if (worldgentreeabstract == BiomeDecoratorGroups.HUGE_RED_MUSHROOM) {
                    BlockSapling.treeType = TreeType.RED_MUSHROOM;
                } else if (worldgentreeabstract == BiomeDecoratorGroups.HUGE_BROWN_MUSHROOM) {
                    BlockSapling.treeType = TreeType.BROWN_MUSHROOM;
                } else if (worldgentreeabstract == BiomeDecoratorGroups.JUNGLE_TREE) {
                    BlockSapling.treeType = TreeType.COCOA_TREE;
                } else if (worldgentreeabstract == BiomeDecoratorGroups.JUNGLE_TREE_NO_VINE) {
                    BlockSapling.treeType = TreeType.SMALL_JUNGLE;
                } else if (worldgentreeabstract == BiomeDecoratorGroups.PINE) {
                    BlockSapling.treeType = TreeType.TALL_REDWOOD;
                } else if (worldgentreeabstract == BiomeDecoratorGroups.SPRUCE) {
                    BlockSapling.treeType = TreeType.REDWOOD;
                } else if (worldgentreeabstract == BiomeDecoratorGroups.ACACIA) {
                    BlockSapling.treeType = TreeType.ACACIA;
                } else if (worldgentreeabstract == BiomeDecoratorGroups.BIRCH || worldgentreeabstract == BiomeDecoratorGroups.BIRCH_BEES_005) {
                    BlockSapling.treeType = TreeType.BIRCH;
                } else if (worldgentreeabstract == BiomeDecoratorGroups.SUPER_BIRCH_BEES_0002) {
                    BlockSapling.treeType = TreeType.TALL_BIRCH;
                } else if (worldgentreeabstract == BiomeDecoratorGroups.SWAMP_TREE) {
                    BlockSapling.treeType = TreeType.SWAMP;
                } else if (worldgentreeabstract == BiomeDecoratorGroups.FANCY_OAK || worldgentreeabstract == BiomeDecoratorGroups.FANCY_OAK_BEES_005) {
                    BlockSapling.treeType = TreeType.BIG_TREE;
                } else if (worldgentreeabstract == BiomeDecoratorGroups.JUNGLE_BUSH) {
                    BlockSapling.treeType = TreeType.JUNGLE_BUSH;
                } else if (worldgentreeabstract == BiomeDecoratorGroups.DARK_OAK) {
                    BlockSapling.treeType = TreeType.DARK_OAK;
                } else if (worldgentreeabstract == BiomeDecoratorGroups.MEGA_SPRUCE) {
                    BlockSapling.treeType = TreeType.MEGA_REDWOOD;
                } else if (worldgentreeabstract == BiomeDecoratorGroups.MEGA_PINE) {
                    BlockSapling.treeType = TreeType.MEGA_REDWOOD;
                } else if (worldgentreeabstract == BiomeDecoratorGroups.MEGA_JUNGLE_TREE) {
                    BlockSapling.treeType = TreeType.JUNGLE;
                } else {
                    throw new IllegalArgumentException("Unknown tree generator " + worldgentreeabstract);
                }
            }
            // CraftBukkit end
        """);
    }
}
