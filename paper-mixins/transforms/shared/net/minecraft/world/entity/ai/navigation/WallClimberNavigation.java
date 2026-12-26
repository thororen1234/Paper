package io.papermc.paper.transforms.net.minecraft.world.entity.ai.navigation;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class WallClimberNavigation implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("WallClimberNavigation/createPath(BlockPos, int)/pos", """
            public Path createPath(final BlockPos pos, @Nullable Entity entity, final int reachRange) {
        """);
        source.replace("WallClimberNavigation/createPath(BlockPos, int)/call createPath", """
                return super.createPath(pos, entity, reachRange); // Paper - EntityPathfindEvent
        """);
    }
}
