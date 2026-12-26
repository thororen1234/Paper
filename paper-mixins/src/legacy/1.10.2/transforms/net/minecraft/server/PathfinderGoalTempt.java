package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class PathfinderGoalTempt implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert(
            //? if >= 1.11.2 {
            "after use java",
            //?} else {
            /*"after use javax",
            *///?}
            """
        // CraftBukkit start
        import org.bukkit.craftbukkit.entity.CraftLivingEntity;
        import org.bukkit.craftbukkit.event.CraftEventFactory;
        import org.bukkit.event.entity.EntityTargetEvent;
        import org.bukkit.event.entity.EntityTargetLivingEntityEvent;
        // CraftBukkit end
        """);
        source.replace("after PathfinderGoalTempt/g", "after PathfinderGoalTempt/h", """
            private EntityLiving h; // CraftBukkit
        """);
        source.replace("PathfinderGoalTempt/a()/call a", """
                    // CraftBukkit start
                    // PAIL: rename
                    boolean tempt = this.h == null ? false : this.a(this.h.getItemInMainHand()) || this.a(this.h.getItemInOffHand());
                    if (tempt) {
                        EntityTargetLivingEntityEvent event = CraftEventFactory.callEntityTargetLivingEvent(this.a, this.h, EntityTargetEvent.TargetReason.TEMPT);
                        if (event.isCancelled()) {
                            return false;
                        }
                        this.h = ((CraftLivingEntity) event.getTarget()).getHandle();
                    }
                    return tempt;
                    // CraftBukkit end
        """);
    }
}
