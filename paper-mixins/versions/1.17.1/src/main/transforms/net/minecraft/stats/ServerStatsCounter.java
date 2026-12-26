package io.papermc.paper.transforms.net.minecraft.stats;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ServerStatsCounter implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before ServerStatsCounter/toJson()/it_unimi_dsi_fastutil_objects_object2intmap_entry", "before ServerStatsCounter/toJson()/statistic", """
                    Object2IntMap.Entry<Stat<?>> it_unimi_dsi_fastutil_objects_object2intmap_entry = (Object2IntMap.Entry) objectiterator.next(); // Paper - decompile fix
        """);
    }
}
