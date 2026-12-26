package io.papermc.paper.transforms.net.minecraft.world.level.chunk;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class HashMapPalette implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before HashMapPalette", "after HashMapPalette/use Palette", """
        public class HashMapPalette<T> implements Palette<T>, ca.spottedleaf.moonrise.patches.fast_palette.FastPalette<T> { // Paper - optimise palette reads
        """);
        source.insert("before HashMapPalette/<init>(IdMap<T>, int, PaletteResize<T>, List<T>)", """
            // Paper start - optimise palette reads
            @Override
            public final T[] moonrise$getRawPalette(final ca.spottedleaf.moonrise.patches.fast_palette.FastPaletteData<T> container) {
                return ((ca.spottedleaf.moonrise.patches.fast_palette.FastPalette<T>)this.values).moonrise$getRawPalette(container);
            }
            // Paper end - optimise palette reads

        """);
        source.replace("head HashMapPalette/<init>(IdMap<T>, int, PaletteResize<T>)", "tail HashMapPalette/<init>(IdMap<T>, int, PaletteResize<T>)",
        //? if >= 1.21.4 {
            """
                this(registry, bits, resizeHandler, CrudeIncrementalIntIdentityHashBiMap.create((1 << bits) + 1)); // Paper - Perf: Avoid unnecessary resize operation in CrudeIncrementalIntIdentityHashBiMap
        """);
        //?} else {
        /*    """
                this(idList, indexBits, listener, CrudeIncrementalIntIdentityHashBiMap.create((1 << indexBits) + 1)); // Paper - Perf: Avoid unnecessary resize operation in CrudeIncrementalIntIdentityHashBiMap
        """);
        *///?}
        source.replace("before HashMapPalette/idFor(T)/call add", "after HashMapPalette/idFor(T)/left_shift", """
                    // Paper start - Perf: Avoid unnecessary resize operation in CrudeIncrementalIntIdentityHashBiMap and optimize
                    // We use size() instead of the result from add(K)
                    // This avoids adding another object unnecessarily
                    // Without this change, + 2 would be required in the constructor
                    if (this.values.size() >= 1 << this.bits) {
        """);
        source.insert("after HashMapPalette/idFor(T)/plus",
        //? if >= 1.21.4 {
            """
                    } else {
                        id = this.values.add(state);
        """);
        //?} else {
        /*    """
                    } else {
                        i = this.values.add(object);
        """);
        *///?}
        source.insert("tail HashMapPalette/idFor(T)/block [2/3]", """
                    // Paper end - Perf: Avoid unnecessary resize operation in CrudeIncrementalIntIdentityHashBiMap and optimize
        """);
    }
}
