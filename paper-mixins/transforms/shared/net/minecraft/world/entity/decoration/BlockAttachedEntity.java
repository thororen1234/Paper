package io.papermc.paper.transforms.net.minecraft.world.entity.decoration;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BlockAttachedEntity implements SourceMixin {

    @Override
    public void apply(final Source source) {
        if (source.version().equals("26.3")) {
            source.replace("BlockAttachedEntity/ticksSinceLastCheck", """
                private int ticksSinceLastCheck; { this.ticksSinceLastCheck = this.getId() % this.level().spigotConfig.hangingTickFrequency; } // Paper - Perf: offset item frame ticking
            """);
            source.insert("after BlockAttachedEntity/pos", "    protected @Nullable DamageSource lastDamageSource; // Paper - Backport MC-311924 fix\n");
            source.replace("BlockAttachedEntity/tick()/postfix_increment", """
                        if (this.ticksSinceLastCheck++ >= this.level().spigotConfig.hangingTickFrequency) { // Spigot
            """);
        } else {
            source.replace("BlockAttachedEntity/ticksSinceLastCheck", """
                private int ticksSinceLastCheck; { this.ticksSinceLastCheck = this.getId() % this.level().paperConfig().tickRates.hangingEntityCheck; } // Paper - Perf: offset item frame ticking
            """);
            source.replace("BlockAttachedEntity/tick()/postfix_increment", """
                        if (this.ticksSinceLastCheck++ >= this.level().paperConfig().tickRates.hangingEntityCheck) { // Spigot
            """);
        }
        source.replace("BlockAttachedEntity/tick()/call discard", """
                            // CraftBukkit start - fire break events
                            final io.papermc.paper.event.entity.EntityBreakEvent.RemoveCause cause;
                            if (!this.level().getBlockState(this.blockPosition()).isAir()) {
                                // TODO: This feels insufficient to catch 100% of suffocation cases
                                cause = io.papermc.paper.event.entity.EntityBreakEvent.RemoveCause.OBSTRUCTION;
                            } else {
                                cause = io.papermc.paper.event.entity.EntityBreakEvent.RemoveCause.PHYSICS;
                            }

                            boolean cancelled = false;
                            if (this.getBukkitEntity() instanceof org.bukkit.entity.Hanging hanging) {
                                final org.bukkit.event.hanging.HangingBreakEvent bukkitEvent = new org.bukkit.event.hanging.HangingBreakEvent(hanging, org.bukkit.event.hanging.HangingBreakEvent.RemoveCause.valueOf(cause.name()));
                                cancelled = !bukkitEvent.callEvent();
                            }

                            final io.papermc.paper.event.entity.EntityBreakEvent event = new io.papermc.paper.event.entity.EntityBreakEvent(this.getBukkitEntity(), cause);
                            event.setCancelled(cancelled);
                            cancelled = !event.callEvent();

                            if (this.isRemoved() || cancelled) {
                                return;
                            }
                            // CraftBukkit end
                            this.discard(org.bukkit.event.entity.EntityRemoveEvent.Cause.DROP); // CraftBukkit - add Bukkit remove cause
        """);
        if (source.version().equals("26.3")) {
            source.insert("before BlockAttachedEntity/kill(ServerLevel)", """
                // Paper start - Backport MC-311924 fix
                /*
            """);
            source.insert("after BlockAttachedEntity/onKilled()", """
                */

                public @Nullable DamageSource getLastDamageSource() {
                    return this.lastDamageSource;
                }

                protected void kill(final ServerLevel level, final DamageSource source) {
                    this.lastDamageSource = source;
                    this.kill(level);
                }
                // Paper end - Backport MC-311924 fix
            """);
            source.replace("BlockAttachedEntity/hurtServer(ServerLevel, DamageSource, float)/call kill", """
                        // CraftBukkit start - fire break events
                        boolean cancelled = false;
                        Entity damager = source.getDirectEntity();
                        org.bukkit.damage.DamageSource craftDamageSource = new org.bukkit.craftbukkit.damage.CraftDamageSource(source);
                        if (this.getBukkitEntity() instanceof org.bukkit.entity.Hanging hanging) {
                            final org.bukkit.event.hanging.HangingBreakEvent bukkitEvent;
                            if (damager != null) {
                                bukkitEvent = new org.bukkit.event.hanging.HangingBreakByEntityEvent(hanging, damager.getBukkitEntity(), craftDamageSource, source.is(net.minecraft.tags.DamageTypeTags.IS_EXPLOSION) ? org.bukkit.event.hanging.HangingBreakEvent.RemoveCause.EXPLOSION : org.bukkit.event.hanging.HangingBreakEvent.RemoveCause.ENTITY);
                            } else {
                                bukkitEvent = new org.bukkit.event.hanging.HangingBreakEvent(hanging, source.is(net.minecraft.tags.DamageTypeTags.IS_EXPLOSION) ? org.bukkit.event.hanging.HangingBreakEvent.RemoveCause.EXPLOSION : org.bukkit.event.hanging.HangingBreakEvent.RemoveCause.DEFAULT);
                            }
                            cancelled = !bukkitEvent.callEvent();
                        }

                        final io.papermc.paper.event.entity.EntityBreakEvent event;
                        if (damager != null) {
                            event = new io.papermc.paper.event.entity.EntityBreakByEntityEvent(this.getBukkitEntity(), damager.getBukkitEntity(), craftDamageSource, source.is(net.minecraft.tags.DamageTypeTags.IS_EXPLOSION) ? io.papermc.paper.event.entity.EntityBreakEvent.RemoveCause.EXPLOSION : io.papermc.paper.event.entity.EntityBreakEvent.RemoveCause.ENTITY);
                        } else {
                            event = new io.papermc.paper.event.entity.EntityBreakEvent(this.getBukkitEntity(), source.is(net.minecraft.tags.DamageTypeTags.IS_EXPLOSION) ? io.papermc.paper.event.entity.EntityBreakEvent.RemoveCause.EXPLOSION : io.papermc.paper.event.entity.EntityBreakEvent.RemoveCause.DEFAULT);
                        }
                        event.setCancelled(cancelled);
                        cancelled = !event.callEvent();

                        if (this.isRemoved() || cancelled) {
                            return true;
                        }
                        // CraftBukkit end
                        this.kill(level, source); // Paper - Backport MC-311924 fix
            """);
        } else {
            source.insert("before BlockAttachedEntity/hurtServer(ServerLevel, DamageSource, float)/call kill", """
                        // CraftBukkit start - fire break events
                        boolean cancelled = false;
                        Entity damager = source.getDirectEntity();
                        org.bukkit.damage.DamageSource craftDamageSource = new org.bukkit.craftbukkit.damage.CraftDamageSource(source);
                        if (this.getBukkitEntity() instanceof org.bukkit.entity.Hanging hanging) {
                            final org.bukkit.event.hanging.HangingBreakEvent bukkitEvent;
                            if (damager != null) {
                                bukkitEvent = new org.bukkit.event.hanging.HangingBreakByEntityEvent(hanging, damager.getBukkitEntity(), craftDamageSource, source.is(net.minecraft.tags.DamageTypeTags.IS_EXPLOSION) ? org.bukkit.event.hanging.HangingBreakEvent.RemoveCause.EXPLOSION : org.bukkit.event.hanging.HangingBreakEvent.RemoveCause.ENTITY);
                            } else {
                                bukkitEvent = new org.bukkit.event.hanging.HangingBreakEvent(hanging, source.is(net.minecraft.tags.DamageTypeTags.IS_EXPLOSION) ? org.bukkit.event.hanging.HangingBreakEvent.RemoveCause.EXPLOSION : org.bukkit.event.hanging.HangingBreakEvent.RemoveCause.DEFAULT);
                            }
                            cancelled = !bukkitEvent.callEvent();
                        }

                        final io.papermc.paper.event.entity.EntityBreakEvent event;
                        if (damager != null) {
                            event = new io.papermc.paper.event.entity.EntityBreakByEntityEvent(this.getBukkitEntity(), damager.getBukkitEntity(), craftDamageSource, source.is(net.minecraft.tags.DamageTypeTags.IS_EXPLOSION) ? io.papermc.paper.event.entity.EntityBreakEvent.RemoveCause.EXPLOSION : io.papermc.paper.event.entity.EntityBreakEvent.RemoveCause.ENTITY);
                        } else {
                            event = new io.papermc.paper.event.entity.EntityBreakEvent(this.getBukkitEntity(), source.is(net.minecraft.tags.DamageTypeTags.IS_EXPLOSION) ? io.papermc.paper.event.entity.EntityBreakEvent.RemoveCause.EXPLOSION : io.papermc.paper.event.entity.EntityBreakEvent.RemoveCause.DEFAULT);
                        }
                        event.setCancelled(cancelled);
                        cancelled = !event.callEvent();

                        if (this.isRemoved() || cancelled) {
                            return true;
                        }
                        // CraftBukkit end
            """);
        }
        source.insert("before BlockAttachedEntity/move(MoverType, Vec3)/call kill", """
                    // CraftBukkit start - fire break events
                    // TODO - Does this need its own cause? Seems to only be triggered by pistons
                    if (this.getBukkitEntity() instanceof org.bukkit.entity.Hanging hanging) {
                        org.bukkit.event.hanging.HangingBreakEvent event = new org.bukkit.event.hanging.HangingBreakEvent(hanging, org.bukkit.event.hanging.HangingBreakEvent.RemoveCause.PHYSICS);
                        this.level().getCraftServer().getPluginManager().callEvent(event);

                        if (this.isRemoved() || event.isCancelled()) {
                            return;
                        }
                    }
                    // CraftBukkit end
        """);
        source.replace("before BlockAttachedEntity/push(double, double, double)/xa", "after BlockAttachedEntity/push(double, double, double)/call level", """
            public void push(final double xa, final double ya, final double za, @Nullable final Entity pushingEntity) { // Paper - override correct overload
                if (false && this.level() instanceof ServerLevel level && !this.isRemoved() && xa * xa + ya * ya + za * za > 0.0) { // CraftBukkit - not needed
        """);
        source.insert("before BlockAttachedEntity/addAdditionalSaveData(ValueOutput)", """
            // CraftBukkit start - selectively save tile position
            @Override
            protected void addAdditionalSaveData(final net.minecraft.world.level.storage.ValueOutput output, final boolean includeAll) {
                if (includeAll) {
                    this.addAdditionalSaveData(output);
                }
            }
            // CraftBukkit end

        """);
    }
}
