package io.papermc.paper.transforms.net.minecraft.world.entity.ai.goal;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class PathfinderGoalPanic implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after access phys", """

        // CraftBukkit start
        import net.minecraft.world.entity.EntityLiving;
        // CraftBukkit end
        """);
        source.insert("head PathfinderGoalPanic/b()/block", """
                // CraftBukkit start - introduce a temporary timeout hack until this is fixed properly
                if ((this.a.ticksLived - this.a.hurtTimestamp) > 100) {
                    this.a.setLastDamager((EntityLiving) null);
                    return false;
                }
                // CraftBukkit end
        """);
    }
}
