package io.papermc.paper.transforms.net.minecraft.world.level.chunk;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class SingleValuePalette implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before SingleValuePalette", "after SingleValuePalette/use Palette", """
        public class SingleValuePalette<T> implements Palette<T>, ca.spottedleaf.moonrise.patches.fast_palette.FastPalette<T> { // Paper - optimise palette reads
        """);
        source.insert("before SingleValuePalette/<init>(IdMap<T>, PaletteResize<T>, List<T>)", """
            // Paper start - optimise palette reads
            private T[] rawPalette;

            @Override
            public final T[] moonrise$getRawPalette(final ca.spottedleaf.moonrise.patches.fast_palette.FastPaletteData<T> container) {
                if (this.rawPalette != null) {
                    return this.rawPalette;
                }
                return this.rawPalette = (T[])new Object[] { this.value };
            }
            // Paper end - optimise palette reads

        """);
        source.insert("after SingleValuePalette/idFor(T)/assignment",
        //? if >= 1.21.4 {
            """
                    // Paper start - optimise palette reads
                    if (this.rawPalette != null) {
                        this.rawPalette[0] = state;
                    }
                    // Paper end - optimise palette reads
        """);
        //?} else {
        /*    """
                    // Paper start - optimise palette reads
                    if (this.rawPalette != null) {
                        this.rawPalette[0] = object;
                    }
                    // Paper end - optimise palette reads
        """);
        *///?}
        source.insert("tail SingleValuePalette/read(FriendlyByteBuf)", """
                // Paper start - optimise palette reads
                if (this.rawPalette != null) {
                    this.rawPalette[0] = this.value;
                }
                // Paper end - optimise palette reads
        """);
    }
}
