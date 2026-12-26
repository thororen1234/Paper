package io.papermc.paper.transforms.net.minecraft.world.entity.ai.navigation;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class FlyingPathNavigation implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("head FlyingPathNavigation/createPath(Entity, int)/block", "tail FlyingPathNavigation/createPath(Entity, int)", """
                return this.createPath(entity.blockPosition(), entity, distance); // Paper - Forward target entity
        """);
    }
}
