package io.papermc.paper.transforms.net.minecraft.world.entity.ai.navigation;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class GroundPathNavigation implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("head GroundPathNavigation/createPath(BlockPos, int)", "after GroundPathNavigation/createPath(BlockPos, int)/target", """
            public Path createPath(BlockPos target, @javax.annotation.Nullable Entity entity, int distance) { // Paper - EntityPathfindEvent
        """);
        source.replace("GroundPathNavigation/createPath(BlockPos, int)/call above", """
                            return super.createPath(mutableBlockPos.above(), entity, distance); // Paper - EntityPathfindEvent
        """);
        source.replace("after GroundPathNavigation/createPath(BlockPos, int)/logical_complement", "tail GroundPathNavigation/createPath(BlockPos, int)/block [8/10]", """
                        return super.createPath(target, entity, distance); // Paper - EntityPathfindEvent
        """);
        source.replace("GroundPathNavigation/createPath(BlockPos, int)/call immutable", """
                        return super.createPath(mutableBlockPos2.immutable(), entity, distance);  // Paper - EntityPathfindEvent
        """);
        source.replace("head GroundPathNavigation/createPath(Entity, int)/block", "tail GroundPathNavigation/createPath(Entity, int)", """
                return this.createPath(entity.blockPosition(), entity, distance); // Paper - EntityPathfindEvent
        """);
    }
}
