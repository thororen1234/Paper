package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class WorldGenFeatureStateProviderWeighted implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before WorldGenFeatureStateProviderWeighted/a(IBlockData, int)", "head WorldGenFeatureStateProviderWeighted/a(IBlockData, int)", """
            public synchronized WorldGenFeatureStateProviderWeighted a(IBlockData iblockdata, int i) { // Paper
        """);
        source.replace("head WorldGenFeatureStateProviderWeighted/a(Random, BlockPosition)", "head WorldGenFeatureStateProviderWeighted/a(Random, BlockPosition)/block", """
            public synchronized IBlockData a(Random random, BlockPosition blockposition) { // Paper
        """);
        source.replace("head WorldGenFeatureStateProviderWeighted/a(DynamicOps<T>)", "before WorldGenFeatureStateProviderWeighted/a(DynamicOps<T>)/builder", """
            public synchronized <T> T a(DynamicOps<T> dynamicops) { // Paper
        """);
        source.replace("before WorldGenFeatureStateProviderWeighted/a(DynamicOps<T>)/call build", "tail WorldGenFeatureStateProviderWeighted/a(DynamicOps<T>)", """
                return (new Dynamic<T>(dynamicops, dynamicops.createMap(builder.build()))).getValue(); // Paper - decompile fix
        """);
    }
}
