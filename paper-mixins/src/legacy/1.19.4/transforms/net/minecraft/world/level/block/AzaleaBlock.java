package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class AzaleaBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("tail AzaleaBlock", """

            // Paper start - Fix MC-224454
            @Override
            public boolean isPathfindable(BlockState state, BlockGetter world, BlockPos pos, net.minecraft.world.level.pathfinder.PathComputationType type) {
                return false;
            }
            // Paper end
        """);
    }
}
