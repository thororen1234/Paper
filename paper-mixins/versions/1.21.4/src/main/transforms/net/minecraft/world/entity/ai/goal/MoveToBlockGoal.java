package io.papermc.paper.transforms.net.minecraft.world.entity.ai.goal;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class MoveToBlockGoal implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after MoveToBlockGoal/<init>(PathfinderMob, double, int)", """
            // Paper start - activation range improvements
            @Override
            public void stop() {
                super.stop();
                this.blockPos = BlockPos.ZERO;
                this.mob.movingTarget = null;
            }
            // Paper end
        """);
        source.insert("after MoveToBlockGoal/findNearestBlock()/access blockPos", """
                                    this.mob.movingTarget = mutableBlockPos == BlockPos.ZERO ? null : mutableBlockPos.immutable(); // Paper
        """);
    }
}
