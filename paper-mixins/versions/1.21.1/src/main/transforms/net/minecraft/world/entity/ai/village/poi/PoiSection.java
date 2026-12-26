package io.papermc.paper.transforms.net.minecraft.world.entity.ai.village.poi;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class PoiSection implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before PoiSection", "head PoiSection", """
        public class PoiSection implements ca.spottedleaf.moonrise.patches.chunk_system.level.poi.ChunkSystemPoiSection { // Paper - rewrite chunk system
        """);
        source.replace("after PoiSection/records", "after PoiSection/byType", """
            private final Map<Holder<PoiType>, Set<PoiRecord>> byType = Maps.newHashMap(); public final Map<Holder<PoiType>, Set<PoiRecord>> getData() { return this.byType; } // Paper - public accessor
        """);
        source.insert("after PoiSection/codec(Runnable)", """

            // Paper start - rewrite chunk system
            private final Optional<PoiSection> noAllocOptional = Optional.of((PoiSection)(Object)this);;

            @Override
            public final boolean moonrise$isEmpty() {
                return this.isValid && this.records.isEmpty() && this.byType.isEmpty();
            }

            @Override
            public final Optional<PoiSection> moonrise$asOptional() {
                return this.noAllocOptional;
            }
            // Paper end - rewrite chunk system
        """);
    }
}
