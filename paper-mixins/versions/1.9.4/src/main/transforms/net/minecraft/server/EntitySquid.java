package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntitySquid implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("head EntitySquid/cG()", "tail EntitySquid/cG()", """
                // Paper - Configurable squid spawn height range
                return this.locY > world.paperConfig.squidMinSpawnHeight && this.locY < world.paperConfig.squidMaxSpawnHeight && super.cG();
        """);
    }
}
