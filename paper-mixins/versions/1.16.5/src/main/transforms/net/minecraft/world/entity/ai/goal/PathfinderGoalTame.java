package io.papermc.paper.transforms.net.minecraft.world.entity.ai.goal;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class PathfinderGoalTame implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("PathfinderGoalTame/e()/entity", """
                    Entity entity = this.entity.passengers.isEmpty() ? null : this.entity.passengers.get(0); // Paper - do not copy list, fixed array out of bounds exception as well
        """);
        source.replace("before PathfinderGoalTame/e()/less_than", "before PathfinderGoalTame/e()/call i", """
                        // CraftBukkit - fire EntityTameEvent
                        if (j > 0 && this.entity.getRandom().nextInt(j) < i && !org.bukkit.craftbukkit.event.CraftEventFactory.callEntityTameEvent(this.entity, ((org.bukkit.craftbukkit.entity.CraftHumanEntity) this.entity.getBukkitEntity().getPassenger()).getHandle()).isCancelled()) {
        """);
    }
}
