package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class VillagePlaceSection implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("after VillagePlaceSection/b", "after VillagePlaceSection/c", """
            private final Map<VillagePlaceType, Set<VillagePlaceRecord>> c = Maps.newHashMap(); public final Map<VillagePlaceType, Set<VillagePlaceRecord>> getRecords() { return c; } // Paper - OBFHELPER
        """);
    }
}
