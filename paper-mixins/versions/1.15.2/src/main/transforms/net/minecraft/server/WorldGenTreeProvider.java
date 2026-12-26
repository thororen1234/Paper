package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class WorldGenTreeProvider implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after use javax", """
        import org.bukkit.TreeType; // CraftBukkit
        """);
        source.insert("before WorldGenTreeProvider/a(GeneratorAccess, ChunkGenerator<?>, BlockPosition, IBlockData, Random)/call getBlockData", """
                    setTreeType(worldgenfeatureconfigured); // CraftBukkit
        """);
        source.insert("tail WorldGenTreeProvider", """

            // CraftBukkit start
            protected void setTreeType(WorldGenFeatureConfigured<?, ?> worldgentreeabstract) {
                if (worldgentreeabstract.c == BiomeDecoratorGroups.NORMAL_TREE || worldgentreeabstract.c == BiomeDecoratorGroups.NORMAL_TREE_BEES_005) {
                    BlockSapling.treeType = TreeType.TREE;
                } else if (worldgentreeabstract.c == BiomeDecoratorGroups.HUGE_RED_MUSHROOM) {
                    BlockSapling.treeType = TreeType.RED_MUSHROOM;
                } else if (worldgentreeabstract.c == BiomeDecoratorGroups.HUGE_BROWN_MUSHROOM) {
                    BlockSapling.treeType = TreeType.BROWN_MUSHROOM;
                } else if (worldgentreeabstract.c == BiomeDecoratorGroups.JUNGLE_TREE) {
                    BlockSapling.treeType = TreeType.COCOA_TREE;
                } else if (worldgentreeabstract.c == BiomeDecoratorGroups.JUNGLE_TREE_NOVINE) {
                    BlockSapling.treeType = TreeType.SMALL_JUNGLE;
                } else if (worldgentreeabstract.c == BiomeDecoratorGroups.PINE_TREE) {
                    BlockSapling.treeType = TreeType.TALL_REDWOOD;
                } else if (worldgentreeabstract.c == BiomeDecoratorGroups.SPRUCE_TREE) {
                    BlockSapling.treeType = TreeType.REDWOOD;
                } else if (worldgentreeabstract.c == BiomeDecoratorGroups.ACACIA_TREE) {
                    BlockSapling.treeType = TreeType.ACACIA;
                } else if (worldgentreeabstract.c == BiomeDecoratorGroups.BIRCH_TREE || worldgentreeabstract.c == BiomeDecoratorGroups.BIRCH_TREE_BEES_005) {
                    BlockSapling.treeType = TreeType.BIRCH;
                } else if (worldgentreeabstract.c == BiomeDecoratorGroups.TALL_BIRCH_TREE_BEES_0002) {
                    BlockSapling.treeType = TreeType.TALL_BIRCH;
                } else if (worldgentreeabstract.c == BiomeDecoratorGroups.SWAMP_TREE) {
                    BlockSapling.treeType = TreeType.SWAMP;
                } else if (worldgentreeabstract.c == BiomeDecoratorGroups.FANCY_TREE || worldgentreeabstract.c == BiomeDecoratorGroups.FANCY_TREE_BEES_005) {
                    BlockSapling.treeType = TreeType.BIG_TREE;
                } else if (worldgentreeabstract.c == BiomeDecoratorGroups.JUNGLE_BUSH) {
                    BlockSapling.treeType = TreeType.JUNGLE_BUSH;
                } else if (worldgentreeabstract.c == BiomeDecoratorGroups.DARK_OAK_TREE) {
                    BlockSapling.treeType = TreeType.DARK_OAK;
                } else if (worldgentreeabstract.c == BiomeDecoratorGroups.MEGA_SPRUCE_TREE) {
                    BlockSapling.treeType = TreeType.MEGA_REDWOOD;
                } else if (worldgentreeabstract.c == BiomeDecoratorGroups.MEGA_PINE_TREE) {
                    BlockSapling.treeType = TreeType.MEGA_REDWOOD;
                } else if (worldgentreeabstract.c == BiomeDecoratorGroups.MEGA_JUNGLE_TREE) {
                    BlockSapling.treeType = TreeType.JUNGLE;
                } else {
                    throw new IllegalArgumentException("Unknown tree generator " + worldgentreeabstract);
                }
            }
            // CraftBukkit end
        """);
    }
}
