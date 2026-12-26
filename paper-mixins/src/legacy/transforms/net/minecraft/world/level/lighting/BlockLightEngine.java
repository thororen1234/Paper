package io.papermc.paper.transforms.net.minecraft.world.level.lighting;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BlockLightEngine implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after BlockLightEngine/pos", """
            private final MutableInt mutableInt = new MutableInt(); // Paper
        """);
        source.replace("BlockLightEngine/computeLevelFromNeighbor(long, long, int)/mutableInt", """
                        //MutableInt mutableint = new MutableInt(); // Paper - share mutableint, single threaded
        """);
    }
}
