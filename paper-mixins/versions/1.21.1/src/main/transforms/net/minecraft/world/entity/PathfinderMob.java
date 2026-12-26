package io.papermc.paper.transforms.net.minecraft.world.entity;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class PathfinderMob implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after PathfinderMob/<init>(EntityType<? extends PathfinderMob>, Level)", """

            public BlockPos movingTarget; public BlockPos getMovingTarget() { return movingTarget; } // Paper
        """);
    }
}
