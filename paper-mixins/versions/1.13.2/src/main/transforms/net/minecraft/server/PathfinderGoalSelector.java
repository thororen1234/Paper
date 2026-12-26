package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class PathfinderGoalSelector implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("after PathfinderGoalSelector/b", "after PathfinderGoalSelector/c", """
            private final Set<PathfinderGoalSelector.PathfinderGoalSelectorItem> c = Sets.newLinkedHashSet();private Set<PathfinderGoalSelector.PathfinderGoalSelectorItem> getExecutingTasks() { return c; }// Paper - OBFHELPER
        """);
        source.replace("after PathfinderGoalSelector/d", "after PathfinderGoalSelector/f", """
            private int e;private int getCurRate() { return e; } private void incRate() { this.e++; }// Paper - OBFHELPER
            private int f = 3;private int getTickRate() { return f; } // Paper - OBFHELPER
        """);
        source.insert("after PathfinderGoalSelector/a(int, PathfinderGoal)", """

            // Paper start
            public boolean inactiveTick() {
                if (getCurRate() % getTickRate() != 0) {
                    incRate();
                    return false;
                } else {
                    return true;
                }
            }
            public boolean hasTasks() {
                return !getExecutingTasks().isEmpty();
            }
            // Paper end
        """);
    }
}
