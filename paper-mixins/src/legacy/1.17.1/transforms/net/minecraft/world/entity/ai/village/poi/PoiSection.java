package io.papermc.paper.transforms.net.minecraft.world.entity.ai.village.poi;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class PoiSection implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("after PoiSection/records", "after PoiSection/byType", """
            private final Map<PoiType, Set<PoiRecord>> byType = Maps.newHashMap(); public final Map<PoiType, Set<PoiRecord>> getData() { return this.byType; } // Paper - public accessor
        """);
        source.replace("head PoiSection/codec(Runnable)", "after PoiSection/codec(Runnable)/instance", """
                return RecordCodecBuilder.<PoiSection>create((instance) -> { // Paper - decompile fix
        """);
    }
}
