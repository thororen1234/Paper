package io.papermc.paper.transforms.net.minecraft.world.entity;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class NeutralMob implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before NeutralMob/readPersistentAngerSaveData(Level, CompoundTag)/entity", "after NeutralMob/readPersistentAngerSaveData(Level, CompoundTag)/if [3/5]", """
                        // Paper - Prevent entity loading causing async lookups; Moved diff to separate method
                        // If this entity already survived its first tick, e.g. is loaded and ticked in sync, actively
                        // tick the initial persistent anger.
                        // If not, let the first tick on the baseTick call the method later down the line.
                        if (this instanceof Entity entity && !entity.firstTick) this.tickInitialPersistentAnger(world);
        """);
        source.insert("tail NeutralMob", """

            // Paper start - Prevent entity loading causing async lookups
            // Update last hurt when ticking
            default void tickInitialPersistentAnger(Level level) {
                UUID target = getPersistentAngerTarget();
                if (target == null) {
                    return;
                }

                Entity entity = ((ServerLevel) level).getEntity(target);

                if (entity != null) {
                    if (entity instanceof Mob mob) {
                        this.setTarget(mob, EntityTargetEvent.TargetReason.UNKNOWN, false); // CraftBukkit
                        this.setLastHurtByMob(mob);
                    }

                    if (entity instanceof Player player) {
                        this.setTarget(player, EntityTargetEvent.TargetReason.UNKNOWN, false); // CraftBukkit
                        this.setLastHurtByPlayer(player);
                    }
                }
            }
            // Paper end - Prevent entity loading causing async lookups
        """);
    }
}
