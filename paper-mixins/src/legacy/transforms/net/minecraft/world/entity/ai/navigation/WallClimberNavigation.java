package io.papermc.paper.transforms.net.minecraft.world.entity.ai.navigation;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class WallClimberNavigation implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace(
            //? if >= 1.21.3 {
            "head WallClimberNavigation/createPath(BlockPos, int)", "after WallClimberNavigation/createPath(BlockPos, int)/target",
            //?} else {
            /*"head WallClimberNavigation/createPath(BlockPos, int)", "head WallClimberNavigation/createPath(BlockPos, int)/block",
            *///?}
            """
            public Path createPath(BlockPos target, @Nullable Entity entity, int distance) { // Paper - EntityPathfindEvent
        """);
        source.replace("before WallClimberNavigation/createPath(BlockPos, int)/return", "tail WallClimberNavigation/createPath(BlockPos, int)", """
                return super.createPath(target, entity, distance); // Paper - EntityPathfindEvent
        """);
    }
}
