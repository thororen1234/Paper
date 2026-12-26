package io.papermc.paper.transforms.net.minecraft.world.entity.ai.sensing;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class SecondaryPoiSensor implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before SecondaryPoiSensor/doTick(ServerLevel, Villager)/x", """
                if (!body.getVillagerData().profession().value().secondaryPoi().isEmpty()) // Paper - Perf: Only scan world if Villager profession has secondary POI
        """);
    }
}
