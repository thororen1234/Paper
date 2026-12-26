package io.papermc.paper.transforms.net.minecraft.world.level.levelgen.feature;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class SpikeFeature implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert(
            //? if >= 1.19.4 {
            "after SpikeFeature/placeSpike(ServerLevelAccessor, RandomSource, SpikeConfiguration, SpikeFeature.EndSpike)/call moveTo",
            //?} else {
            /*"after SpikeFeature/placeSpike(ServerLevelAccessor, Random, SpikeConfiguration, SpikeFeature.EndSpike)/call moveTo",
            *///?}
            """
                endCrystal.generatedByDragonFight = true; // Paper
        """);
    }
}
