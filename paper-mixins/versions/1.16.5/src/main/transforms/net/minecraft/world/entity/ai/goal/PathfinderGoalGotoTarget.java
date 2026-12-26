package io.papermc.paper.transforms.net.minecraft.world.entity.ai.goal;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class PathfinderGoalGotoTarget implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("PathfinderGoalGotoTarget/a", """
            protected final EntityCreature a;public EntityCreature getEntity() { return a; } // Paper - OBFHELPER
        """);
        source.replace("after PathfinderGoalGotoTarget/g", "after PathfinderGoalGotoTarget/e", """
            protected BlockPosition e; public final BlockPosition getTargetPosition() { return this.e; } public void setTargetPosition(BlockPosition pos) { this.e = pos; getEntity().movingTarget = pos != BlockPosition.ZERO ? pos : null; } // Paper - OBFHELPER
        """);
        source.insert("after PathfinderGoalGotoTarget/<init>(EntityCreature, double, int)", """
            // Paper start - activation range improvements
            @Override
            public void onTaskReset() {
                super.onTaskReset();
                setTargetPosition(BlockPosition.ZERO);
            }
            // Paper end
        """);
        source.insert("after PathfinderGoalGotoTarget/m()/access e", """
                                    setTargetPosition(blockposition_mutableblockposition.immutableCopy()); // Paper
        """);
    }
}
