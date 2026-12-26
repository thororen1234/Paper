package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class PathfinderGoalTempt implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after package", """

        // CraftBukkit start
        import org.bukkit.craftbukkit.entity.CraftLivingEntity;
        import org.bukkit.craftbukkit.event.CraftEventFactory;
        import org.bukkit.event.entity.EntityTargetEvent;
        import org.bukkit.event.entity.EntityTargetLivingEntityEvent;
        // CraftBukkit end
        """);
        source.replace("after PathfinderGoalTempt/g", "before PathfinderGoalTempt/i", """
            private EntityLiving target; // CraftBukkit
        """);
        source.replace("PathfinderGoalTempt/a()/call a", """
                    // CraftBukkit start
                    boolean tempt = this.target == null ? false : this.a(this.target.getItemInMainHand()) || this.a(this.target.getItemInOffHand());
                    if (tempt) {
                        EntityTargetLivingEntityEvent event = CraftEventFactory.callEntityTargetLivingEvent(this.a, this.target, EntityTargetEvent.TargetReason.TEMPT);
                        if (event.isCancelled()) {
                            return false;
                        }
                        this.target = (event.getTarget() == null) ? null : ((CraftLivingEntity) event.getTarget()).getHandle();
                    }
                    return tempt && this.target != null; // Paper - must have target - plugin might of cancelled
                    // CraftBukkit end
        """);
    }
}
