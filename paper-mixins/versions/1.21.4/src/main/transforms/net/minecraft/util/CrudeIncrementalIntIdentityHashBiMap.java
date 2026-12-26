package io.papermc.paper.transforms.net.minecraft.util;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class CrudeIncrementalIntIdentityHashBiMap implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before CrudeIncrementalIntIdentityHashBiMap", "after CrudeIncrementalIntIdentityHashBiMap/use IdMap", """
        public class CrudeIncrementalIntIdentityHashBiMap<K> implements IdMap<K>, ca.spottedleaf.moonrise.patches.fast_palette.FastPalette<K> { // Paper - optimise palette reads
        """);
        source.insert("before CrudeIncrementalIntIdentityHashBiMap/<init>(int)", """
            // Paper start - optimise palette reads
            private ca.spottedleaf.moonrise.patches.fast_palette.FastPaletteData<K> reference;

            @Override
            public final K[] moonrise$getRawPalette(final ca.spottedleaf.moonrise.patches.fast_palette.FastPaletteData<K> src) {
                this.reference = src;
                return this.byId;
            }
            // Paper end - optimise palette reads

        """);
        source.insert("tail CrudeIncrementalIntIdentityHashBiMap/grow(int)", """
                // Paper start - optimise palette reads
                final ca.spottedleaf.moonrise.patches.fast_palette.FastPaletteData<K> ref = this.reference;
                if (ref != null) {
                    ref.moonrise$setPalette(this.byId);
                }
                // Paper end - optimise palette reads
        """);
    }
}
