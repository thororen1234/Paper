package io.papermc.paper.transforms.net.minecraft.world.entity.ai.goal;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class PathfinderGoalWrapped implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before PathfinderGoalWrapped/a", "after PathfinderGoalWrapped/b", """
            private final PathfinderGoal a; public PathfinderGoal getGoal() {return a;} // Paper - OBFHELPER
            private final int b; public int getPriority() {return b;} // Paper - OBFHELPER
        """);
        source.replace("before PathfinderGoalWrapped/i()", "tail PathfinderGoalWrapped/i()", """
            // Paper start - remove streams from pathfindergoalselector
            public com.destroystokyo.paper.util.set.OptimizedSmallEnumSet<PathfinderGoal.Type> getGoalTypes() {
                return this.a.getGoalTypes();
                // Paper end - remove streams from pathfindergoalselector
        """);
        source.insert("before PathfinderGoalWrapped/g()", """
            public boolean isRunning() { return this.g(); } // Paper - OBFHELPER
        """);
    }
}
