package io.papermc.paper.transforms.net.minecraft.world.level.levelgen.feature;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class SpikeFeature implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before SpikeFeature/placeSpike(ServerLevelAccessor, RandomSource, SpikeConfiguration, SpikeFeature.EndSpike)/call addFreshEntity", """
                    endCrystal.generatedByDragonFight = true; // Paper - Fix invulnerable end crystals
        """);
    }
}
