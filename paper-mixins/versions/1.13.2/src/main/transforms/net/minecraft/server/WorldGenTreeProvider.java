package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class WorldGenTreeProvider implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after use javax", """
        import org.bukkit.TreeType; // CraftBukkit
        """);
        source.insert("before WorldGenTreeProvider/a(GeneratorAccess, BlockPosition, IBlockData, Random)/call getBlockData", """
                    setTreeType(worldgentreeabstract); // CraftBukkit
        """);
        source.insert("tail WorldGenTreeProvider", """

            // CraftBukkit start
            protected void setTreeType(WorldGenTreeAbstract worldgentreeabstract) {
                if (worldgentreeabstract instanceof WorldGenAcaciaTree) {
                    BlockSapling.treeType = TreeType.ACACIA;
                } else if (worldgentreeabstract instanceof WorldGenBigTree) {
                    BlockSapling.treeType = TreeType.BIG_TREE;
                } else if (worldgentreeabstract instanceof WorldGenForest) {
                    BlockSapling.treeType = TreeType.BIRCH;
                } else if (worldgentreeabstract instanceof WorldGenForestTree) {
                    BlockSapling.treeType = TreeType.DARK_OAK;
                } else if (worldgentreeabstract instanceof WorldGenJungleTree) {
                    BlockSapling.treeType = TreeType.JUNGLE;
                } else if (worldgentreeabstract instanceof WorldGenMegaTree) {
                    BlockSapling.treeType = TreeType.MEGA_REDWOOD;
                } else if (worldgentreeabstract instanceof WorldGenTaiga1) {
                    BlockSapling.treeType = TreeType.REDWOOD;
                } else if (worldgentreeabstract instanceof WorldGenTaiga2) {
                    BlockSapling.treeType = TreeType.REDWOOD;
                } else if (worldgentreeabstract instanceof WorldGenTrees) {
                    BlockSapling.treeType = TreeType.TREE;
                } else {
                    throw new IllegalArgumentException("Unknown tree generator " + worldgentreeabstract);
                }
            }
            // CraftBukkit end
        """);
    }
}
