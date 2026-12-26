package io.papermc.paper.transforms.net.minecraft.world.entity.ai.navigation;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class GroundPathNavigation implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("head GroundPathNavigation/createPath(Entity, int)/block", "tail GroundPathNavigation/createPath(Entity, int)", """
                return this.createPath(entity.blockPosition(), entity, distance); // Paper - Forward target entity
        """);
    }
}
