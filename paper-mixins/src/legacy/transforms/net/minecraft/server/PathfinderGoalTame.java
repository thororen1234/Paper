package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class PathfinderGoalTame implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace(
            //? if >= 1.11.2 {
            "before PathfinderGoalTame/e()/less_than", "before PathfinderGoalTame/e()/call h",
            //?} else {
            /*"before PathfinderGoalTame/e()/less_than", "before PathfinderGoalTame/e()/call g",
            *///?}
            """
                        // CraftBukkit - fire EntityTameEvent
                        if (j > 0 && this.entity.getRandom().nextInt(j) < i && !org.bukkit.craftbukkit.event.CraftEventFactory.callEntityTameEvent(this.entity, ((org.bukkit.craftbukkit.entity.CraftHumanEntity) this.entity.getBukkitEntity().getPassenger()).getHandle()).isCancelled()) {
        """);
    }
}
