package io.papermc.paper.transforms.net.minecraft.world.entity.ai.village.poi;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class PoiSection implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("after PoiSection/records", "after PoiSection/byType", """
            private final Map<Holder<PoiType>, Set<PoiRecord>> byType = Maps.newHashMap(); public final Map<Holder<PoiType>, Set<PoiRecord>> getData() { return this.byType; } // Paper - public accessor
        """);
        source.insert("after PoiSection/isValid", """
            public final Optional<PoiSection> noAllocateOptional = Optional.of(this); // Paper - rewrite chunk system
        """);
        source.insert("after PoiSection/<init>(Runnable)", """

            // Paper start - isEmpty
            public boolean isEmpty() {
                return this.isValid && this.records.isEmpty() && this.byType.isEmpty();
            }
            // Paper end
        """);
    }
}
