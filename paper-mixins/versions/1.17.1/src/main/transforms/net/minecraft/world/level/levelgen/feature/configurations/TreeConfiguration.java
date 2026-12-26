package io.papermc.paper.transforms.net.minecraft.world.level.levelgen.feature.configurations;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class TreeConfiguration implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("after TreeConfiguration/access trunkPlacer", "before TreeConfiguration/access foliageProvider", """
                }), net.minecraft.server.MCUtil.fieldWithFallbacks(BlockStateProvider.CODEC, "foliage_provider", "leaves_provider").forGetter((treeConfiguration) -> { // Paper - provide fallback for rename
        """);
        source.replace("after TreeConfiguration/access foliageProvider", "before TreeConfiguration/access saplingProvider", """
                }), BlockStateProvider.CODEC.optionalFieldOf("sapling_provider", new SimpleStateProvider(Blocks.OAK_SAPLING.defaultBlockState())).forGetter((treeConfiguration) -> { // Paper - provide default - it looks like for now this is OK because it's just used to check canSurvive. Same check happens in 1.16.5 for the default we provide - so it should retain behavior...
        """);
        source.replace("after TreeConfiguration/access foliagePlacer", "before TreeConfiguration/access dirtProvider", """
                }), BlockStateProvider.CODEC.optionalFieldOf("dirt_provider", new SimpleStateProvider(Blocks.DIRT.defaultBlockState())).forGetter((treeConfiguration) -> { // Paper - provide defaults, old data DOES NOT have this key (thankfully ALL OLD DATA used DIRT)
        """);
    }
}
