package io.papermc.paper.transforms.net.minecraft.world.level.chunk;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class HashMapPalette implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("HashMapPalette/<init>(int)/call this", """
                this(bits, CrudeIncrementalIntIdentityHashBiMap.create((1 << bits) + 1)); // Paper - Perf: Avoid unnecessary resize operation in CrudeIncrementalIntIdentityHashBiMap
        """);
        source.replace("before HashMapPalette/idFor(T, PaletteResize<T>)/call add", "after HashMapPalette/idFor(T, PaletteResize<T>)/left_shift", """
                    // Paper start - Perf: Avoid unnecessary resize operation in CrudeIncrementalIntIdentityHashBiMap and optimize
                    // We use size() instead of the result from add(K)
                    // This avoids adding another object unnecessarily
                    // Without this change, + 2 would be required in the constructor
                    if (this.values.size() >= 1 << this.bits) {
        """);
        source.insert("after HashMapPalette/idFor(T, PaletteResize<T>)/call onResize", """
                    } else {
                        id = this.values.add(value);
        """);
        source.insert("after HashMapPalette/idFor(T, PaletteResize<T>)/if [2/2]", """
                    // Paper end - Perf: Avoid unnecessary resize operation in CrudeIncrementalIntIdentityHashBiMap and optimize
        """);
    }
}
