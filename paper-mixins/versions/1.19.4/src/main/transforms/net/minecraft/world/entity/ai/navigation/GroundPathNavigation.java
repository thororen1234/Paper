package io.papermc.paper.transforms.net.minecraft.world.entity.ai.navigation;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class GroundPathNavigation implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("head GroundPathNavigation/createPath(BlockPos, int)", "after GroundPathNavigation/createPath(BlockPos, int)/target", """
            public Path createPath(BlockPos target, @javax.annotation.Nullable Entity entity, int distance) { // Paper
        """);
        source.replace("head GroundPathNavigation/createPath(BlockPos, int)/block [4/8]", "tail GroundPathNavigation/createPath(BlockPos, int)/block [4/8]", """
                        return super.createPath(blockPos.above(), entity, distance); // Paper
        """);
        source.replace("after GroundPathNavigation/createPath(BlockPos, int)/logical_complement", "tail GroundPathNavigation/createPath(BlockPos, int)/block [6/8]", """
                    return super.createPath(target, entity, distance); // Paper
        """);
        source.replace("before GroundPathNavigation/createPath(BlockPos, int)/return [3/3]", "tail GroundPathNavigation/createPath(BlockPos, int)/block [7/8]", """
                    return super.createPath(blockPos2, entity, distance); // Paper
        """);
        source.replace("head GroundPathNavigation/createPath(Entity, int)/block", "tail GroundPathNavigation/createPath(Entity, int)", """
                return this.createPath(entity.blockPosition(), entity, distance); // Paper - Forward target entity
        """);
    }
}
