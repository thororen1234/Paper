package io.papermc.paper.transforms.net.minecraft.world.level.levelgen.feature;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class SpikeFeature implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert(
            //? if >= 1.21.3 {
            "before SpikeFeature/placeSpike(ServerLevelAccessor, RandomSource, SpikeConfiguration, SpikeFeature.EndSpike)/call addFreshEntity",
            //?} else {
            /*"after SpikeFeature/placeSpike(ServerLevelAccessor, RandomSource, SpikeConfiguration, SpikeFeature.EndSpike)/call moveTo",
            *///?}
            """
                    endCrystal.generatedByDragonFight = true; // Paper - Fix invulnerable end crystals
        """);
    }
}
