package io.papermc.paper.transforms.net.minecraft.world.level.levelgen.feature;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EndSpikeFeature implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before EndSpikeFeature/placeSpike(ServerLevelAccessor, RandomSource, EndSpikeFeature.EndSpike)/call addFreshEntity", """
                    endCrystal.generatedByDragonFight = true; // Paper - Fix invulnerable end crystals
        """);
    }
}
