package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class PathfinderGoalSit implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("after PathfinderGoalSit/a()/call isTamed", "before PathfinderGoalSit/a()/call isInWater", """
                    return this.willSit && this.entity.getGoalTarget() == null; // CraftBukkit - Allow sitting for wild animals
        """);
    }
}
