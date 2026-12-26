package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class PathfinderGoalGotoTarget implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("PathfinderGoalGotoTarget/c", """
            private final EntityCreature c; public EntityCreature getEntity() { return c; } // Paper - OBFHELPER
        """);
        source.replace("after PathfinderGoalGotoTarget/f", "after PathfinderGoalGotoTarget/b", """
            protected BlockPosition b; public BlockPosition getTarget() { return b; } public void setTarget(BlockPosition pos) { this.b = pos; getEntity().movingTarget = pos != BlockPosition.ZERO ? pos : null; } // Paper - OBFHELPER

            // Paper start
            @Override
            public void onTaskReset() {
                super.onTaskReset();
                setTarget(BlockPosition.ZERO);
            }
            // Paper end

        """);
        source.replace("after PathfinderGoalGotoTarget/i()/call f", "after PathfinderGoalGotoTarget/i()/access b", """
                                    setTarget(blockposition1); // Paper
        """);
    }
}
