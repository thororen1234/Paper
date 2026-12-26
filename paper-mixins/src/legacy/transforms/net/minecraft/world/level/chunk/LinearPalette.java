package io.papermc.paper.transforms.net.minecraft.world.level.chunk;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class LinearPalette implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before LinearPalette", "after LinearPalette/use Palette", """
        public class LinearPalette<T> implements Palette<T>, ca.spottedleaf.moonrise.patches.fast_palette.FastPalette<T> { // Paper - optimise palette reads
        """);
        source.insert("before LinearPalette/<init>(IdMap<T>, int, PaletteResize<T>, List<T>)", """
            // Paper start - optimise palette reads
            @Override
            public final T[] moonrise$getRawPalette(final ca.spottedleaf.moonrise.patches.fast_palette.FastPaletteData<T> container) {
                return this.values;
            }
            // Paper end - optimise palette reads

        """);
    }
}
