package io.papermc.paper.transforms.net.minecraft.world.level.levelgen.feature;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ConfiguredStructureFeature implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after ConfiguredStructureFeature/adaptNoise", """
            static { io.papermc.paper.world.structure.PaperConfiguredStructure.init(); } // Paper
        """);
    }
}
