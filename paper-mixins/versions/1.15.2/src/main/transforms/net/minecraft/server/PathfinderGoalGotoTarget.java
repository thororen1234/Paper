package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class PathfinderGoalGotoTarget implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("PathfinderGoalGotoTarget/a", """
            protected final EntityCreature a;public EntityCreature getEntity() { return a; } // Paper - OBFHELPER
        """);
        source.replace("after PathfinderGoalGotoTarget/g", "after PathfinderGoalGotoTarget/e", """
            protected BlockPosition e; public BlockPosition getTarget() { return e; } public void setTarget(BlockPosition pos) { this.e = pos; getEntity().movingTarget = pos != BlockPosition.ZERO ? pos : null; } // Paper - OBFHELPER
        """);
        source.insert("after PathfinderGoalGotoTarget/<init>(EntityCreature, double, int)", """
            // Paper start - activation range improvements
            @Override
            public void onTaskReset() {
                super.onTaskReset();
                setTarget(BlockPosition.ZERO);
            }
            // Paper end
        """);
        source.insert("before PathfinderGoalGotoTarget/l()/return [1/2]", """
                                    setTarget(blockposition_mutableblockposition.immutableCopy()); // Paper
        """);
    }
}
