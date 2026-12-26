package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class PathfinderGoalPanic implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert(
            //? if >= 1.14.4 {
            "head PathfinderGoalPanic/b()/block",
            //?} else {
            /*"head PathfinderGoalPanic/b()",
            *///?}
            """
                // CraftBukkit start - introduce a temporary timeout hack until this is fixed properly
                if ((this.a.ticksLived - this.a.hurtTimestamp) > 100) {
                    this.a.setLastDamager((EntityLiving) null);
                    return false;
                }
                // CraftBukkit end
        """);
    }
}
