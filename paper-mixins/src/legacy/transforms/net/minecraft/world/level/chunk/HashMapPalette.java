package io.papermc.paper.transforms.net.minecraft.world.level.chunk;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class HashMapPalette implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("head HashMapPalette/<init>(IdMap<T>, int, PaletteResize<T>)", "tail HashMapPalette/<init>(IdMap<T>, int, PaletteResize<T>)", """
                this(idList, indexBits, listener, CrudeIncrementalIntIdentityHashBiMap.create((1 << indexBits) + 1)); // Paper - Perf: Avoid unnecessary resize operation in CrudeIncrementalIntIdentityHashBiMap
        """);
        source.replace("after HashMapPalette/idFor(T)/equal_to", "before HashMapPalette/idFor(T)/plus", """
                    // Paper start - Perf: Avoid unnecessary resize operation in CrudeIncrementalIntIdentityHashBiMap and optimize
                    // We use size() instead of the result from add(K)
                    // This avoids adding another object unnecessarily
                    // Without this change, + 2 would be required in the constructor
                    if (this.values.size() >= 1 << this.bits) {
        """);
        source.insert("after HashMapPalette/idFor(T)/plus", """
                    } else {
                        i = this.values.add(object);
        """);
        source.insert("after HashMapPalette/idFor(T)/if [2/2]", """
                    // Paper end - Perf: Avoid unnecessary resize operation in CrudeIncrementalIntIdentityHashBiMap and optimize
        """);
    }
}
