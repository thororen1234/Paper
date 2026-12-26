package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class PathfinderGoalGotoTarget implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("PathfinderGoalGotoTarget/f", """
            private final EntityCreature f;public EntityCreature getEntity() { return f; } // Paper - OBFHELPER
        """);
        source.replace("after PathfinderGoalGotoTarget/g", "after PathfinderGoalGotoTarget/d", """
            protected BlockPosition d; public BlockPosition getTarget() { return d; } public void setTarget(BlockPosition pos) { this.d = pos; getEntity().movingTarget = pos != BlockPosition.ZERO ? pos : null; } // Paper - OBFHELPER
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
                                    setTarget(blockposition_mutableblockposition.toBlockPosition()); // Paper
        """);
    }
}
