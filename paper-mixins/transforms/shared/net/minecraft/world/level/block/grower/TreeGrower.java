package io.papermc.paper.transforms.net.minecraft.world.level.block.grower;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class TreeGrower implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before TreeGrower/growTree(ServerLevel, ChunkGenerator, BlockPos, BlockState, RandomSource)/call findTwoByTwoSaplingPos", """
                        this.setTreeType(featureHolder); // CraftBukkit
        """);
        source.insert("before TreeGrower/growTree(ServerLevel, ChunkGenerator, BlockPos, BlockState, RandomSource)/call value [2/2]", """
                this.setTreeType(featureHolder); // CraftBukkit
        """);
        source.insert("after TreeGrower/TwoByTwoSaplingPos", """

            // CraftBukkit start
            private void setTreeType(Holder<Feature> feature) {
                net.minecraft.world.level.block.SaplingBlock.treeType = org.bukkit.craftbukkit.CraftTreeType.fromFeature(feature.unwrapKey().orElseThrow());
            }
            // CraftBukkit end
        """);
    }
}
