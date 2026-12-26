package io.papermc.paper.transforms.net.minecraft.world.damagesource;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class CombatTracker implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before CombatTracker/g()", """
            public final void reset() { this.g(); } // Paper - OBFHELPER
        """);
    }
}
