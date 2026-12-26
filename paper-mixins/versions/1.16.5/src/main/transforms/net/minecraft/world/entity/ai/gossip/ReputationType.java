package io.papermc.paper.transforms.net.minecraft.world.entity.ai.gossip;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ReputationType implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("after ReputationType/f", "after ReputationType/g", """
            public final int g; public int getWeight() { return g; } // Paper - OBFHELPER
        """);
    }
}
