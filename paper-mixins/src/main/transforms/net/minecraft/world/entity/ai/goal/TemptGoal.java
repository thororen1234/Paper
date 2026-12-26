package io.papermc.paper.transforms.net.minecraft.world.entity.ai.goal;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class TemptGoal implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("TemptGoal/player", "    protected @Nullable LivingEntity player; // CraftBukkit\n");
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
        source.replace("TemptGoal/navigateTowards(Player)/player", "    protected void navigateTowards(final LivingEntity player) { // Paper\n");
        source.replace("TemptGoal/ForNonPathfinders/navigateTowards(Player)/player", "        protected void navigateTowards(final LivingEntity player) { // Paper\n");
    }
}
