package io.papermc.paper.transforms.net.minecraft.world.level.levelgen.feature;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class AbstractOreFeature implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("AbstractOreFeature/<init>(List<BlockReplacement>, int, float)/use targetStates", """
                this.targetStates = java.util.Arrays.asList(targetStates.toArray(new BlockReplacement[0])); // Paper - optimise chunk generation - avoid type indirection for iteration on targetStates
        """);
    }
}
