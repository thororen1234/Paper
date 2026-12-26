package io.papermc.paper.transforms.net.minecraft.world.entity.boss.wither;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class WitherBoss implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before WitherBoss/call make", "    private boolean canPortal = false; // Paper\n");
        source.replace("WitherBoss/customServerAiStep(ServerLevel)/call explode", """
                        // CraftBukkit start
                        org.bukkit.event.entity.ExplosionPrimeEvent event = new org.bukkit.event.entity.ExplosionPrimeEvent(this.getBukkitEntity(), 7.0F, false);
                        level.getCraftServer().getPluginManager().callEvent(event);

                        if (!event.isCancelled()) {
                            level.explode(this, this.getX(), this.getEyeY(), this.getZ(), event.getRadius(), event.getFire(), Level.ExplosionInteraction.MOB);
                        }
                        // CraftBukkit end
        """);
        if (source.version().equals("26.3")) {
            source.replace("WitherBoss/customServerAiStep(ServerLevel)/call globalLevelEvent", """
                                // CraftBukkit start - Use relative location for far away sounds
                                // level.globalLevelEvent(LevelEvent.SOUND_WITHER_BOSS_SPAWN, this.blockPosition(), 0);
                                int viewDistance = level.getCraftServer().getViewDistance() * 16;
                                for (ServerPlayer player : level.getPlayersForGlobalSoundGamerule()) { // Paper - respect global sound events gamerule
                                    double deltaX = this.getX() - player.getX();
                                    double deltaZ = this.getZ() - player.getZ();
                                    double distanceSquared = Mth.square(deltaX) + Mth.square(deltaZ);
                                    final double soundRadiusSquared = level.getGlobalSoundRangeSquared(config -> config.witherSpawnSoundRadius); // Paper - respect global sound events gamerule
                                    if (!level.getGameRules().get(GameRules.GLOBAL_SOUND_EVENTS) && distanceSquared > soundRadiusSquared) continue; // Spigot // Paper - respect global sound events gamerule
                                    if (distanceSquared > Mth.square(viewDistance)) {
                                        double deltaLength = Math.sqrt(distanceSquared);
                                        double relativeX = player.getX() + (deltaX / deltaLength) * viewDistance;
                                        double relativeZ = player.getZ() + (deltaZ / deltaLength) * viewDistance;
                                        player.connection.send(new net.minecraft.network.protocol.game.ClientboundLevelEventPacket(LevelEvent.SOUND_WITHER_BOSS_SPAWN, new BlockPos((int) relativeX, (int) this.getY(), (int) relativeZ), 0, true));
                                    } else {
                                        player.connection.send(new net.minecraft.network.protocol.game.ClientboundLevelEventPacket(LevelEvent.SOUND_WITHER_BOSS_SPAWN, this.blockPosition(), 0, true));
                                    }
                                }
                                // CraftBukkit end
            """);
            source.replace("WitherBoss/customServerAiStep(ServerLevel)/call heal [1/2]", """
                            this.heal(10.0F, org.bukkit.event.entity.EntityRegainHealthEvent.RegainReason.WITHER_SPAWN); // CraftBukkit
            """);
        } else {
            source.replace("WitherBoss/customServerAiStep(ServerLevel)/call globalLevelEvent", """
                                // CraftBukkit start - Use relative location for far away sounds
                                // level.globalLevelEvent(LevelEvent.SOUND_WITHER_BOSS_SPAWN, this.blockPosition(), 0);
                                int viewDistance = level.getCraftServer().getViewDistance() * 16;
                                for (ServerPlayer player : level.getPlayersForGlobalSoundGamerule()) { // Paper - respect global sound events gamerule
                                    double deltaX = this.getX() - player.getX();
                                    double deltaZ = this.getZ() - player.getZ();
                                    double distanceSquared = Mth.square(deltaX) + Mth.square(deltaZ);
                                    final double soundRadiusSquared = level.getGlobalSoundRangeSquared(config -> config.misc.soundRadius.witherSpawn); // Paper - respect global sound events gamerule
                                    if (!level.getGameRules().get(GameRules.GLOBAL_SOUND_EVENTS) && distanceSquared > soundRadiusSquared) continue; // Spigot // Paper - respect global sound events gamerule
                                    if (distanceSquared > Mth.square(viewDistance)) {
                                        double deltaLength = Math.sqrt(distanceSquared);
                                        double relativeX = player.getX() + (deltaX / deltaLength) * viewDistance;
                                        double relativeZ = player.getZ() + (deltaZ / deltaLength) * viewDistance;
                                        player.connection.send(new net.minecraft.network.protocol.game.ClientboundLevelEventPacket(LevelEvent.SOUND_WITHER_BOSS_SPAWN, new BlockPos((int) relativeX, (int) this.getY(), (int) relativeZ), 0, true));
                                    } else {
                                        player.connection.send(new net.minecraft.network.protocol.game.ClientboundLevelEventPacket(LevelEvent.SOUND_WITHER_BOSS_SPAWN, this.blockPosition(), 0, true));
                                    }
                                }
                                // CraftBukkit end
            """);
            source.replace("WitherBoss/customServerAiStep(ServerLevel)/call healNaturally [1/2]", """
                            this.healNaturally(10.0F, org.bukkit.event.entity.EntityRegainHealthEvent.RegainReason.WITHER_SPAWN); // CraftBukkit
            """);
        }
        source.insert("before WitherBoss/customServerAiStep(ServerLevel)/use selected", """
                                    if (org.bukkit.craftbukkit.event.CraftEventFactory.callEntityTargetLivingEvent(this, selected, org.bukkit.event.entity.EntityTargetEvent.TargetReason.CLOSEST_ENTITY).isCancelled()) continue; // CraftBukkit
        """);
        source.insert("before WitherBoss/customServerAiStep(ServerLevel)/call destroyBlock", """
                                    // CraftBukkit start
                                    if (!org.bukkit.craftbukkit.event.CraftEventFactory.callEntityChangeBlockEvent(this, blockPos, state.getFluidState().createLegacyBlock())) { // Paper - fix wrong block state
                                        continue;
                                    }
                                    // CraftBukkit end
        """);
        if (source.version().equals("26.3")) {
            source.replace("WitherBoss/customServerAiStep(ServerLevel)/call heal [2/2]", """
                            this.heal(1.0F, org.bukkit.event.entity.EntityRegainHealthEvent.RegainReason.REGEN); // CraftBukkit
            """);
        } else {
            source.replace("WitherBoss/customServerAiStep(ServerLevel)/call healNaturally [2/2]", """
                            this.healNaturally(1.0F, org.bukkit.event.entity.EntityRegainHealthEvent.RegainReason.REGEN); // CraftBukkit
            """);
        }
        source.replace("WitherBoss/dropCustomDeathLoot(ServerLevel, DamageSource, boolean)/call spawnAtLocation", """
                ItemEntity netherStar = this.spawnAtLocation(level, new net.minecraft.world.item.ItemStack(Items.NETHER_STAR), Vec3.ZERO, ItemEntity::setExtendedLifetime); // Paper - Restore vanilla drops behavior; spawnAtLocation returns null so modify the item entity with a consumer
        """);
        source.replace("WitherBoss/dropCustomDeathLoot(ServerLevel, DamageSource, boolean)/call setExtendedLifetime", """
                    netherStar.setExtendedLifetime(); // Paper - diff on change
        """);
        source.replace("WitherBoss/checkDespawn()/call discard", """
                    this.discard(org.bukkit.event.entity.EntityRemoveEvent.Cause.DESPAWN); // CraftBukkit - add Bukkit remove cause
        """);
        source.replace("WitherBoss/addEffect(MobEffectInstance, Entity)/source", """
            // Paper start - Only allow plugins to bypass this requirement
            public boolean addEffect(final MobEffectInstance newEffect, final @Nullable Entity source, final org.bukkit.event.entity.EntityPotionEffectEvent.Cause cause, final boolean fireEvent) {
                if (cause == org.bukkit.event.entity.EntityPotionEffectEvent.Cause.PLUGIN) {
                    return super.addEffect(newEffect, source, cause, fireEvent);
                }
                // Paper end - Only allow plugins to bypass this requirement
        """);
        source.replace("WitherBoss/canUsePortal(boolean)/return", """
                return this.canPortal; // Paper
            }

            // Paper start
            public void setCanTravelThroughPortals(boolean canPortal) {
                this.canPortal = canPortal;
        """);
        source.insert("after WitherBoss/canUsePortal(boolean)", "    // Paper end\n");
        if (source.version().equals("26.3")) {
            source.replace("WitherBoss/canBeAffected(MobEffectInstance)/call is", """
                    return (!newEffect.is(MobEffects.WITHER) || !this.level().paperConfig().entities.mobEffects.immuneToWitherEffect.wither) && super.canBeAffected(newEffect);
            """);
        }
    }
}
