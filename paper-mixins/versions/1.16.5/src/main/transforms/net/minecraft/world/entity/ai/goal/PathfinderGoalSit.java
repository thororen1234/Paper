package io.papermc.paper.transforms.net.minecraft.world.entity.ai.goal;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class PathfinderGoalSit implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("after PathfinderGoalSit/a()/call isTamed", "before PathfinderGoalSit/a()/call aH", """
                    return this.entity.isWillSit() && this.entity.getGoalTarget() == null; // CraftBukkit - Allow sitting for wild animals
        """);
    }
}
