package io.papermc.paper.transforms.net.minecraft.world.level.chunk;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Palette implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before Palette", "tail Palette/idFor(T)", """
        public interface Palette<T> extends ca.spottedleaf.moonrise.patches.fast_palette.FastPalette<T> { // Paper - optimise palette reads
        """);
    }
}
