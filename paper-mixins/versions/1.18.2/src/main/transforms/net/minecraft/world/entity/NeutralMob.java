package io.papermc.paper.transforms.net.minecraft.world.entity;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class NeutralMob implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before NeutralMob/readPersistentAngerSaveData(Level, CompoundTag)/entity", "after NeutralMob/readPersistentAngerSaveData(Level, CompoundTag)/if [3/5]", """
                        // Paper - Moved diff to separate method
        """);
        source.insert("tail NeutralMob", """

            // Paper start - Update last hurt when ticking
            default void tickInitialPersistentAnger(Level level) {
                UUID target = getPersistentAngerTarget();
                if (target == null) {
                    return;
                }

                Entity entity = ((ServerLevel) level).getEntity(target);

                if (entity != null) {
                    if (entity instanceof Mob) {
                        this.setLastHurtByMob((Mob) entity);
                    }

                    if (entity.getType() == EntityType.PLAYER) {
                        this.setLastHurtByPlayer((Player) entity);
                    }

                }
            }
            // Paper end
        """);
    }
}
