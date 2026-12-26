package io.papermc.paper.transforms.net.minecraft.world.entity;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class NeutralMob implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("NeutralMob/readPersistentAngerSaveData(Level, ValueInput)/call setTarget", """
                    // Paper - Prevent entity loading causing async lookups; Moved diff to separate method
                    // If this entity already survived its first tick, e.g. is loaded and ticked in sync, actively
                    // tick the initial persistent anger.
                    // If not, let the first tick on the baseTick call the method later down the line.
                    if (this instanceof Entity entity && !entity.firstTick) this.tickInitialPersistentAnger(level);
        """);
        source.replace("NeutralMob/stopBeingAngry()/call setTarget", """
                this.setTarget(null, org.bukkit.event.entity.EntityTargetEvent.TargetReason.FORGOT_TARGET); // CraftBukkit
        """);
        source.insert("before NeutralMob/canAttack(LivingEntity)", """
            boolean setTarget(@Nullable LivingEntity target, org.bukkit.event.entity.EntityTargetEvent.@Nullable TargetReason reason); // CraftBukkit

        """);
        source.insert("after NeutralMob/getTargetUnchecked()", """

            // Paper start - Prevent entity loading causing async lookups
            // Update last hurt when ticking
            default void tickInitialPersistentAnger(Level level) {
                LivingEntity target = EntityReference.getLivingEntity(this.getPersistentAngerTarget(), level);
                if (target != null) {
                    this.setTarget(target, null);
                }
            }
            // Paper end - Prevent entity loading causing async lookups
        """);
    }
}
