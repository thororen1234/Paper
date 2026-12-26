package io.papermc.paper.transforms.net.minecraft.world.entity.decoration;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BlockAttachedEntity implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("BlockAttachedEntity/checkInterval", """
            private int checkInterval; { this.checkInterval = this.getId() % this.level().spigotConfig.hangingTickFrequency; } // Paper - Perf: offset item frame ticking
        """);
        source.replace("BlockAttachedEntity/tick()/equal_to", """
                    if (this.checkInterval++ == this.level().spigotConfig.hangingTickFrequency) { // Spigot
        """);
        source.replace("BlockAttachedEntity/tick()/call discard", """
                            // CraftBukkit start - fire break events
                            final org.bukkit.event.hanging.HangingBreakEvent.RemoveCause cause;
                            if (!this.level().getBlockState(this.blockPosition()).isAir()) {
                                // TODO: This feels insufficient to catch 100% of suffocation cases
                                cause = org.bukkit.event.hanging.HangingBreakEvent.RemoveCause.OBSTRUCTION;
                            } else {
                                cause = org.bukkit.event.hanging.HangingBreakEvent.RemoveCause.PHYSICS;
                            }

                            org.bukkit.event.hanging.HangingBreakEvent event = new org.bukkit.event.hanging.HangingBreakEvent((org.bukkit.entity.Hanging) this.getBukkitEntity(), cause);
                            this.level().getCraftServer().getPluginManager().callEvent(event);

                            if (this.isRemoved() || event.isCancelled()) {
                                return;
                            }
                            // CraftBukkit end
                            this.discard(org.bukkit.event.entity.EntityRemoveEvent.Cause.DROP); // CraftBukkit - add Bukkit remove cause
        """);
        source.insert("before BlockAttachedEntity/hurtServer(ServerLevel, DamageSource, float)/call kill", """
                        // CraftBukkit start - fire break events
                        Entity damager = (!damageSource.isDirect() && damageSource.getEntity() != null) ? damageSource.getEntity() : damageSource.getDirectEntity(); // Paper - fix DamageSource API
                        org.bukkit.event.hanging.HangingBreakEvent event;
                        if (damager != null) {
                            event = new org.bukkit.event.hanging.HangingBreakByEntityEvent((org.bukkit.entity.Hanging) this.getBukkitEntity(), damager.getBukkitEntity(), damageSource.is(net.minecraft.tags.DamageTypeTags.IS_EXPLOSION) ? org.bukkit.event.hanging.HangingBreakEvent.RemoveCause.EXPLOSION : org.bukkit.event.hanging.HangingBreakEvent.RemoveCause.ENTITY);
                        } else {
                            event = new org.bukkit.event.hanging.HangingBreakEvent((org.bukkit.entity.Hanging) this.getBukkitEntity(), damageSource.is(net.minecraft.tags.DamageTypeTags.IS_EXPLOSION) ? org.bukkit.event.hanging.HangingBreakEvent.RemoveCause.EXPLOSION : org.bukkit.event.hanging.HangingBreakEvent.RemoveCause.DEFAULT);
                        }

                        this.level().getCraftServer().getPluginManager().callEvent(event);

                        if (this.isRemoved() || event.isCancelled()) {
                            return true;
                        }
                        // CraftBukkit end
        """);
        source.insert("before BlockAttachedEntity/move(MoverType, Vec3)/call kill", """
                    // CraftBukkit start - fire break events
                    // TODO - Does this need its own cause? Seems to only be triggered by pistons
                    org.bukkit.event.hanging.HangingBreakEvent event = new org.bukkit.event.hanging.HangingBreakEvent((org.bukkit.entity.Hanging) this.getBukkitEntity(), org.bukkit.event.hanging.HangingBreakEvent.RemoveCause.PHYSICS);
                    this.level().getCraftServer().getPluginManager().callEvent(event);

                    if (this.isRemoved() || event.isCancelled()) {
                        return;
                    }
                    // CraftBukkit end
        """);
        source.replace("head BlockAttachedEntity/push(double, double, double)", "after BlockAttachedEntity/push(double, double, double)/plus", """
            public void push(double x, double y, double z, @Nullable Entity pushingEntity) { // Paper - override correct overload
                if (false && this.level() instanceof ServerLevel serverLevel && !this.isRemoved() && x * x + y * y + z * z > 0.0) { // CraftBukkit - not needed
        """);
        source.insert("before BlockAttachedEntity/addAdditionalSaveData(CompoundTag)", """
            // CraftBukkit start - selectively save tile position
            @Override
            public void addAdditionalSaveData(CompoundTag nbt, boolean includeAll) {
                if (includeAll) {
                    this.addAdditionalSaveData(nbt);
                }
            }
            // CraftBukkit end

        """);
    }
}
