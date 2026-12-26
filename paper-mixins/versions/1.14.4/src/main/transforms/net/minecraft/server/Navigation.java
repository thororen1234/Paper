package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Navigation implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("after Navigation/a(Entity, int)/i", "tail Navigation/a(Entity, int)", """
                return this.a(new BlockPosition(entity), entity, i); // Paper - Forward target entity
        """);
    }
}
