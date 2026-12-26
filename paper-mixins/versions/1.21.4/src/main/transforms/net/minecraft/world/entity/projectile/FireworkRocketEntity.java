package io.papermc.paper.transforms.net.minecraft.world.entity.projectile;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class FireworkRocketEntity implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after FireworkRocketEntity/attachedToEntity", """
            @Nullable public java.util.UUID spawningEntity; // Paper
        """);
        source.insert("before FireworkRocketEntity/tick()", """
            // Paper start - EAR 2
            @Override
            public void inactiveTick() {
                this.life++;
                if (this.life > this.lifetime && this.level() instanceof ServerLevel serverLevel) {
                    // CraftBukkit start
                    if (!org.bukkit.craftbukkit.event.CraftEventFactory.callFireworkExplodeEvent(this).isCancelled()) {
                        this.explode(serverLevel);
                    }
                    // CraftBukkit end
                }
                super.inactiveTick();
            }
            // Paper end - EAR 2

        """);
        source.replace("FireworkRocketEntity/tick()/call hitTargetOrDeflectSelf", """
                    this.preHitTargetOrDeflectSelf(hitResultOnMoveVector); // CraftBukkit - projectile hit event
        """);
        source.replace("FireworkRocketEntity/tick()/call explode", """
                    // CraftBukkit start
                    if (!org.bukkit.craftbukkit.event.CraftEventFactory.callFireworkExplodeEvent(this).isCancelled()) {
                        this.explode(serverLevel);
                    }
                    // CraftBukkit end
        """);
        source.replace("before FireworkRocketEntity/explode(ServerLevel)/call discard", "tail FireworkRocketEntity/explode(ServerLevel)", """
                this.discard(org.bukkit.event.entity.EntityRemoveEvent.Cause.EXPLODE); // CraftBukkit - add Bukkit remove cause
        """);
        source.replace("FireworkRocketEntity/onHitEntity(EntityHitResult)/call explode", """
                    // CraftBukkit start
                    if (!org.bukkit.craftbukkit.event.CraftEventFactory.callFireworkExplodeEvent(this).isCancelled()) {
                        this.explode(serverLevel);
                    }
                    // CraftBukkit end
        """);
        source.replace("FireworkRocketEntity/onHitBlock(BlockHitResult)/call explode", """
                    // CraftBukkit start
                    if (!org.bukkit.craftbukkit.event.CraftEventFactory.callFireworkExplodeEvent(this).isCancelled()) {
                        this.explode(serverLevel);
                    }
                    // CraftBukkit end
        """);
        source.insert("tail FireworkRocketEntity/addAdditionalSaveData(CompoundTag)", """
                // Paper start
                if (this.spawningEntity != null) {
                    compound.putUUID("SpawningEntity", this.spawningEntity);
                }
                // Paper end
        """);
        source.insert("tail FireworkRocketEntity/readAdditionalSaveData(CompoundTag)", """
                // Paper start
                if (compound.hasUUID("SpawningEntity")) {
                    this.spawningEntity = compound.getUUID("SpawningEntity");
                }
                // Paper end
        """);
    }
}
