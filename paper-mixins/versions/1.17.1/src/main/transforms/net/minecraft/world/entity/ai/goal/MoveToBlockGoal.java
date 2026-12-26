package io.papermc.paper.transforms.net.minecraft.world.entity.ai.goal;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class MoveToBlockGoal implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("MoveToBlockGoal/blockPos", """
            protected BlockPos blockPos = BlockPos.ZERO; @Deprecated public final BlockPos getTargetPosition() { return this.blockPos; } @Deprecated public void setTargetPosition(BlockPos pos) { this.blockPos = pos; mob.movingTarget = pos != BlockPos.ZERO ? pos : null; } // Paper - OBFHELPER
        """);
        source.insert("after MoveToBlockGoal/<init>(PathfinderMob, double, int)", """
            // Paper start - activation range improvements
            @Override
            public void stop() {
                super.stop();
                setTargetPosition(BlockPos.ZERO);
            }
            // Paper end
        """);
        source.insert("after MoveToBlockGoal/findNearestBlock()/access blockPos", """
                                    setTargetPosition(mutableBlockPos.immutable()); // Paper
        """);
    }
}
