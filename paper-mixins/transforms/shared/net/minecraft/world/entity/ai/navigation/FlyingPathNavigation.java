package io.papermc.paper.transforms.net.minecraft.world.entity.ai.navigation;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class FlyingPathNavigation implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("FlyingPathNavigation/createPath(Entity, int)/call createPath", """
                return this.createPath(target.blockPosition(), target, reachRange); // Paper - EntityPathfindEvent
        """);
    }
}
