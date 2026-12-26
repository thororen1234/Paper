package io.papermc.paper.transforms.net.minecraft.world.entity.ai.goal;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class TemptGoal implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before TemptGoal/use Player", "after TemptGoal/player", """
            protected LivingEntity player; // CraftBukkit
        """);
        source.insert("before TemptGoal/canUse()/not_equal_to", """
                    // CraftBukkit start
                    if (this.player != null) {
                        org.bukkit.event.entity.EntityTargetLivingEntityEvent event = org.bukkit.craftbukkit.event.CraftEventFactory.callEntityTargetLivingEvent(this.mob, this.player, org.bukkit.event.entity.EntityTargetEvent.TargetReason.TEMPT);
                        if (event.isCancelled()) {
                            return false;
                        }
                        this.player = (event.getTarget() == null) ? null : ((org.bukkit.craftbukkit.entity.CraftLivingEntity) event.getTarget()).getHandle();
                    }
                    // CraftBukkit end
        """);
    }
}
