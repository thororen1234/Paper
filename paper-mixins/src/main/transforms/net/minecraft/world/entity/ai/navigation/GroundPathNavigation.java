package io.papermc.paper.transforms.net.minecraft.world.entity.ai.navigation;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class GroundPathNavigation implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("GroundPathNavigation/createPath(BlockPos, int)/pos", """
            public Path createPath(BlockPos pos, @org.jspecify.annotations.Nullable Entity entity, final int reachRange) { // Paper - EntityPathfindEvent
        """);
        source.replace("GroundPathNavigation/createPath(BlockPos, int)/call createPath", """
                return super.createPath(pos, entity, reachRange); // Paper - EntityPathfindEvent
        """);
        source.replace("GroundPathNavigation/createPath(Entity, int)/call createPath", """
                return this.createPath(target.blockPosition(), target, reachRange); // Paper - EntityPathfindEvent
        """);
    }
}
