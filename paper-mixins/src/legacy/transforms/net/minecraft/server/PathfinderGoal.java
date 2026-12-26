package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class PathfinderGoal implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("tail PathfinderGoal/d()", "head PathfinderGoal/d()", """
            public void d() {
                onTaskReset(); // Paper
            }
            public void onTaskReset() {} // Paper
        """);
    }
}
