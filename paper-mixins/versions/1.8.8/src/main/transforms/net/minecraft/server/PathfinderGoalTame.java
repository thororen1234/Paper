package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class PathfinderGoalTame implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before PathfinderGoalTame/e()/less_than", "before PathfinderGoalTame/e()/call h", """
                        // CraftBukkit - fire EntityTameEvent
                        if (j > 0 && this.entity.bc().nextInt(j) < i && !org.bukkit.craftbukkit.event.CraftEventFactory.callEntityTameEvent(this.entity, (EntityHuman) this.entity.passenger).isCancelled() && this.entity.passenger instanceof EntityHuman) {
        """);
        source.replace("before PathfinderGoalTame/e()/call mount", "before PathfinderGoalTame/e()/call cW", """
                    // CraftBukkit start - Handle dismounting to account for VehicleExitEvent being fired.
                    if (this.entity.passenger != null) {
                        this.entity.passenger.mount((Entity) null);
                        // If the entity still has a passenger, then a plugin cancelled the event.
                        if (this.entity.passenger != null) {
                            return;
                        }
                    }
                    // this.entity.passenger = null;
                    // CraftBukkit end
        """);
    }
}
