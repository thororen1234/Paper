package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntityEvoker implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before EntityEvoker/c/j()/entityvex", "before EntityEvoker/c/j()/float_literal", """
                        EntityVex entityvex = EntityTypes.VEX.create(EntityEvoker.this.world); // Paper
        """);
    }
}
