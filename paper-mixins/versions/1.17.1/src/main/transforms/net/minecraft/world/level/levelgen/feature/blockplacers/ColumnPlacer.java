package io.papermc.paper.transforms.net.minecraft.world.level.levelgen.feature.blockplacers;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ColumnPlacer implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("head ColumnPlacer", """
            // Paper start
        """);
        source.replace("after ColumnPlacer/instance", "after ColumnPlacer/call apply", """
                return instance.group(
                    IntProvider.NON_NEGATIVE_CODEC.optionalFieldOf("size").forGetter((columnPlacer) -> {
                        return java.util.Optional.of(columnPlacer.size);
                    }),
                    Codec.INT.optionalFieldOf("min_size").forGetter((columnPlacer) -> {
                        return java.util.Optional.empty();
                    }),
                    Codec.INT.optionalFieldOf("extra_size").forGetter((columnPlacer) -> {
                        return java.util.Optional.empty();
                    })
                ).apply(instance, ColumnPlacer::new);
        """);
        source.insert("after ColumnPlacer/CODEC", """
            public ColumnPlacer(java.util.Optional<IntProvider> size, java.util.Optional<Integer> minSize, java.util.Optional<Integer> extraSize) {
                if (size.isPresent()) {
                    this.size = size.get();
                } else {
                    this.size = net.minecraft.util.valueproviders.BiasedToBottomInt.of(minSize.get().intValue(), minSize.get().intValue() + extraSize.get().intValue());
                }
            }
            // Paper end
        """);
    }
}
