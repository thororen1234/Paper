package io.papermc.paper.transforms.net.minecraft.world.entity;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class LivingEntity implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before access SpigotTimings", "before LivingEntity", "");
        source.replace("LivingEntity/drops", """
            public ArrayList<DefaultDrop> drops = new ArrayList<>(); // Paper - Restore vanilla drops behavior
        """);
        source.insert("after LivingEntity/bukkitPickUpLoot", """
            public org.bukkit.craftbukkit.entity.CraftLivingEntity getBukkitLivingEntity() { return (org.bukkit.craftbukkit.entity.CraftLivingEntity) super.getBukkitEntity(); } // Paper
            public boolean silentDeath = false; // Paper - mark entity as dying silently for cancellable death event
            public net.kyori.adventure.util.TriState frictionState = net.kyori.adventure.util.TriState.NOT_SET; // Paper - Friction API
        """);
        source.replace("head LivingEntity/shouldDiscardFriction()", "tail LivingEntity/shouldDiscardFriction()", """
                return !this.frictionState.toBooleanOrElse(!this.discardFriction); // Paper - Friction API
        """);
        source.insert("before LivingEntity/addAdditionalSaveData(CompoundTag)/call getHealth", """
                // Paper start - Friction API
                if (this.frictionState != net.kyori.adventure.util.TriState.NOT_SET) {
                    nbt.putString("Paper.FrictionState", this.frictionState.toString());
                }
                // Paper end - Friction API
        """);
        source.replace("LivingEntity/readAdditionalSaveData(CompoundTag)/call internalSetAbsorptionAmount", """
                // Paper start - Check for NaN
                float absorptionAmount = nbt.getFloat("AbsorptionAmount");
                if (Float.isNaN(absorptionAmount)) {
                    absorptionAmount = 0;
                }
                this.internalSetAbsorptionAmount(absorptionAmount);
                // Paper end - Check for NaN
                // Paper start - Friction API
                if (nbt.contains("Paper.FrictionState")) {
                    String fs = nbt.getString("Paper.FrictionState");
                    try {
                        frictionState = net.kyori.adventure.util.TriState.valueOf(fs);
                    } catch (Exception ignored) {
                        LOGGER.error("Unknown friction state " + fs + " for " + this);
                    }
                }
                // Paper end - Friction API
        """);
        source.insert("before LivingEntity/readAdditionalSaveData(CompoundTag)/flag", """
                    if (!this.level().paperConfig().scoreboards.allowNonPlayerEntitiesOnScoreboards && !(this instanceof net.minecraft.world.entity.player.Player)) { scoreboardteam = null; } // Paper - Perf: Disable Scoreboards for non players by default
        """);
        source.insert("before LivingEntity/readAdditionalSaveData(CompoundTag)/call setSleepingPos", """
                    if (this.position().distanceToSqr(blockposition.getX(), blockposition.getY(), blockposition.getZ()) < 16 * 16) { // Paper - The sleeping pos will always also set the actual pos, so a desync suggests something is wrong
        """);
        source.insert("tail LivingEntity/readAdditionalSaveData(CompoundTag)/block [13/15]", """
                    } // Paper - The sleeping pos will always also set the actual pos, so a desync suggests something is wrong
        """);
        source.replace("head LivingEntity/addEffect(MobEffectInstance, Entity, EntityPotionEffectEvent.Cause)", "after LivingEntity/addEffect(MobEffectInstance, Entity, EntityPotionEffectEvent.Cause)/use org", """
                // Paper start - Don't fire sync event during generation
                return this.addEffect(mobeffect, entity, cause, true);
            }
            public boolean addEffect(MobEffectInstance mobeffect, @Nullable Entity entity, EntityPotionEffectEvent.Cause cause, boolean fireEvent) {
                // Paper end - Don't fire sync event during generation
                // org.spigotmc.AsyncCatcher.catchOp("effect add"); // Spigot // Paper - move to API
        """);
        source.insert("before LivingEntity/addEffect(MobEffectInstance, Entity, EntityPotionEffectEvent.Cause)/event", """
                    if (fireEvent) { // Paper - Don't fire sync event during generation
        """);
        source.insert("before LivingEntity/addEffect(MobEffectInstance, Entity, EntityPotionEffectEvent.Cause)/call isCancelled", """
                    override = event.isOverride(); // Paper - Don't fire sync event during generation
        """);
        source.insert("after LivingEntity/addEffect(MobEffectInstance, Entity, EntityPotionEffectEvent.Cause)/if [4/5]", """
                    } // Paper - Don't fire sync event during generation
        """);
        source.replace("LivingEntity/addEffect(MobEffectInstance, Entity, EntityPotionEffectEvent.Cause)/call isOverride", """
                    } else if (override) { // Paper - Don't fire sync event during generation
        """);
        source.insert("head LivingEntity/heal(float, EntityRegainHealthEvent.RegainReason)", """
                // Paper start - Forward
                heal(f, regainReason, false);
            }

            public void heal(float f, EntityRegainHealthEvent.RegainReason regainReason, boolean isFastRegen) {
                // Paper end
        """);
        source.replace("LivingEntity/heal(float, EntityRegainHealthEvent.RegainReason)/event", """
                    EntityRegainHealthEvent event = new EntityRegainHealthEvent(this.getBukkitEntity(), f, regainReason, isFastRegen); // Paper
        """);
        source.insert("head LivingEntity/setHealth(float)", """
                // Paper start - Check for NaN
                if (Float.isNaN(health)) { health = getMaxHealth(); if (this.valid) {
                    System.err.println("[NAN-HEALTH] " + getScoreboardName() + " had NaN health set");
                } } // Paper end - Check for NaN
        """);
        source.replace("LivingEntity/hurtServer(ServerLevel, DamageSource, float)/f1", """
                    float f1 = amount; final float originalAmount = f1; // Paper - revert to vanilla #hurt - OBFHELPER
        """);
        source.replace("before LivingEntity/hurtServer(ServerLevel, DamageSource, float)/if [8/37]", "before LivingEntity/hurtServer(ServerLevel, DamageSource, float)/entityliving", """
                            if (entity instanceof LivingEntity && entity.distanceToSqr(this) <= (200.0D * 200.0D)) { // Paper - Check distance in entity interactions
        """);
        source.replace("before LivingEntity/hurtServer(ServerLevel, DamageSource, float)/event", "after LivingEntity/hurtServer(ServerLevel, DamageSource, float)/access HARD_HAT", """
                    EntityDamageEvent event; // Paper - move this into the actual invuln check....
        """);
        source.replace("after LivingEntity/hurtServer(ServerLevel, DamageSource, float)/if [11/33]", "after LivingEntity/hurtServer(ServerLevel, DamageSource, float)/minus [1/3]", """

                        // Paper start - only call damage event when actuallyHurt will be called - move call logic down
                        event = this.handleEntityDamage(source, amount, this.lastHurt); // Paper - fix invulnerability reduction in EntityDamageEvent - pass lastDamage reduction
                        amount = computeAmountFromEntityDamageEvent(event);
                        // Paper end - only call damage event when actuallyHurt will be called - move call logic down

                        // CraftBukkit start
                        if (!this.actuallyHurt(world, source, (float) event.getFinalDamage(), event)) { // Paper - fix invulnerability reduction in EntityDamageEvent - no longer subtract lastHurt, that is part of the damage event calc now
        """);
        source.insert("after LivingEntity/hurtServer(ServerLevel, DamageSource, float)/if [12/33]", """
                        if (this instanceof ServerPlayer && event.getDamage() == 0 && originalAmount == 0) return false; // Paper - revert to vanilla damage - players are not affected by damage that is 0 - skip damage if the vanilla damage is 0 and was not modified by plugins in the event.
        """);
        source.insert("head LivingEntity/hurtServer(ServerLevel, DamageSource, float)/block [17/43]", """
                        // Paper start - only call damage event when actuallyHurt will be called - move call logic down
                        event = this.handleEntityDamage(source, amount, 0); // Paper - fix invulnerability reduction in EntityDamageEvent - pass lastDamage reduction (none in this branch)
                        amount = computeAmountFromEntityDamageEvent(event);
                        // Paper end - only call damage event when actuallyHurt will be called - move call logic down
        """);
        source.insert("before LivingEntity/hurtServer(ServerLevel, DamageSource, float)/use this [21/51]", """
                        if (this instanceof ServerPlayer && event.getDamage() == 0 && originalAmount == 0) return false; // Paper - revert to vanilla damage - players are not affected by damage that is 0 - skip damage if the vanilla damage is 0 and was not modified by plugins in the event.
        """);
        source.insert("after LivingEntity/hurtServer(ServerLevel, DamageSource, float)/if [24/33]", """
                            // Paper start - Check distance in entity interactions; see for loop in knockback method
                            if (Math.abs(d0) > 200) {
                                d0 = Math.random() - Math.random();
                            }
                            if (Math.abs(d1) > 200) {
                                d1 = Math.random() - Math.random();
                            }
                            // Paper end - Check distance in entity interactions
        """);
        source.replace("LivingEntity/hurtServer(ServerLevel, DamageSource, float)/equal_to", """
                            this.knockback(0.4000000059604645D, d0, d1, entity1, entity1 == null ? io.papermc.paper.event.entity.EntityKnockbackEvent.Cause.DAMAGE : io.papermc.paper.event.entity.EntityKnockbackEvent.Cause.ENTITY_ATTACK); // CraftBukkit // Paper - knockback events
        """);
        source.replace("after LivingEntity/hurtServer(ServerLevel, DamageSource, float)/call checkTotemDeathProtection", "after LivingEntity/hurtServer(ServerLevel, DamageSource, float)/if [28/33]", """
                            // Paper start - moved into CraftEventFactory event caller for cancellable death event
                            this.silentDeath = !flag1; // mark entity as dying silently
                            // Paper end
        """);
        source.insert("after LivingEntity/hurtServer(ServerLevel, DamageSource, float)/call die", """
                            this.silentDeath = false; // Paper - cancellable death event - reset to default
        """);
        source.insert("before LivingEntity/blockUsingShield(LivingEntity)", """
            // Paper start - only call damage event when actuallyHurt will be called - move out amount computation logic
            private float computeAmountFromEntityDamageEvent(final EntityDamageEvent event) {
                // Taken from hurt()'s craftbukkit diff.
                float amount = 0;
                amount += (float) event.getDamage(DamageModifier.BASE);
                amount += (float) event.getDamage(DamageModifier.BLOCKING);
                amount += (float) event.getDamage(DamageModifier.FREEZING);
                amount += (float) event.getDamage(DamageModifier.HARD_HAT);
                return amount;
            }
            // Paper end - only call damage event when actuallyHurt will be called - move out amount computation logic

        """);
        source.replace("head LivingEntity/blockedByShield(LivingEntity)", "tail LivingEntity/blockedByShield(LivingEntity)", """
                target.knockback(0.5D, target.getX() - this.getX(), target.getZ() - this.getZ(), this, io.papermc.paper.event.entity.EntityKnockbackEvent.Cause.SHIELD_BLOCK); // CraftBukkit // Paper - fix attacker & knockback events
        """);
        source.replace("LivingEntity/checkTotemDeathProtection(DamageSource)/call isEmpty", """
                        if (!itemstack1.isEmpty() && itemstack != null) { // Paper - only reduce item if actual totem was found
        """);
        source.insert("before LivingEntity/checkTotemDeathProtection(DamageSource)/instance_of", """
                        // Paper start - fix NPE when pre-cancelled EntityResurrectEvent is uncancelled
                        // restore the previous behavior in that case by defaulting to vanillas totem of undying efect
                        if (deathprotection == null) {
                            deathprotection = DeathProtection.TOTEM_OF_UNDYING;
                        }
                        // Paper end - fix NPE when pre-cancelled EntityResurrectEvent is uncancelled
        """);
        source.insert("before LivingEntity/die(DamageSource)/not_equal_to", """
                    /* // Paper - move down to make death event cancellable - this is the awardKillScore below
        """);
        source.insert("after LivingEntity/die(DamageSource)/if [4/7]", """
                     */ // Paper - move down to make death event cancellable - this is the awardKillScore below
        """);
        source.replace("LivingEntity/die(DamageSource)/call recheckStatus", """
                    // Paper - moved into if below
        """);
        source.insert("after LivingEntity/die(DamageSource)/worldserver", """
                        // Paper - move below into if for onKill

                        // Paper start
                        org.bukkit.event.entity.EntityDeathEvent deathEvent = this.dropAllDeathLoot(worldserver, damageSource);
                        if (deathEvent == null || !deathEvent.isCancelled()) {
                            // if (this.deathScore >= 0 && entityliving != null) { // Paper - Fix item duplication and teleport issues; moved to be run earlier in #dropAllDeathLoot before destroying the drop items in CraftEventFactory#callEntityDeathEvent
                            //     entityliving.awardKillScore(this, this.deathScore, damageSource);
                            // }
                            // Paper start - clear equipment if event is not cancelled
                            if (this instanceof Mob) {
                                for (EquipmentSlot slot : this.clearedEquipmentSlots) {
                                    this.setItemSlot(slot, ItemStack.EMPTY);
                                }
                                this.clearedEquipmentSlots.clear();
                            }
                            // Paper end

                            if (this.isSleeping()) {
                                this.stopSleeping();
                            }

                            if (!this.level().isClientSide && this.hasCustomName()) {
                                if (org.spigotmc.SpigotConfig.logNamedDeaths) LivingEntity.LOGGER.info("Named entity {} died: {}", this, this.getCombatTracker().getDeathMessage().getString()); // Spigot
                            }
        """);
        source.replace("LivingEntity/die(DamageSource)/equal_to", """
                            this.getCombatTracker().recheckStatus();
                            if (entity != null) {
                                entity.killedEntity((ServerLevel) this.level(), this);
                            }
        """);
        source.replace("LivingEntity/die(DamageSource)/call dropAllDeathLoot", """
                        } else {
                            this.dead = false;
                            this.setHealth((float) deathEvent.getReviveHealth());
                        }
                        // Paper end
        """);
        source.insert("before LivingEntity/die(DamageSource)/call broadcastEntityEvent", """
                    // Paper start
                    if (this.dead) { // Paper
        """);
        source.replace("after LivingEntity/die(DamageSource)/call broadcastEntityEvent", "after LivingEntity/die(DamageSource)/if [6/7]", "");
        source.insert("after LivingEntity/die(DamageSource)/use Pose", """
                    }
                    // Paper end
        """);
        source.replace("LivingEntity/createWitherRose(LivingEntity)/use adversary", """
                    if (this.dead && adversary instanceof WitherBoss) { // Paper
        """);
        source.replace("before LivingEntity/dropAllDeathLoot(ServerLevel, DamageSource)", "after LivingEntity/dropAllDeathLoot(ServerLevel, DamageSource)/world", """
            // Paper start
            protected boolean clearEquipmentSlots = true;
            protected Set<EquipmentSlot> clearedEquipmentSlots = new java.util.HashSet<>();
            protected org.bukkit.event.entity.EntityDeathEvent dropAllDeathLoot(ServerLevel world, DamageSource damageSource) {
                // Paper end
        """);
        source.insert("before LivingEntity/dropAllDeathLoot(ServerLevel, DamageSource)/call dropCustomDeathLoot", """
                    // Paper start
                    final boolean prev = this.clearEquipmentSlots;
                    this.clearEquipmentSlots = false;
                    this.clearedEquipmentSlots.clear();
                    // Paper end
        """);
        source.insert("after LivingEntity/dropAllDeathLoot(ServerLevel, DamageSource)/call dropCustomDeathLoot", """
                    this.clearEquipmentSlots = prev; // Paper
        """);
        source.replace("after LivingEntity/dropAllDeathLoot(ServerLevel, DamageSource)/if", "after LivingEntity/dropAllDeathLoot(ServerLevel, DamageSource)/use CraftEventFactory", """
                // CraftBukkit start - Call death event // Paper start - call advancement triggers with correct entity equipment
                org.bukkit.event.entity.EntityDeathEvent deathEvent = CraftEventFactory.callEntityDeathEvent(this, damageSource, this.drops, () -> {
                    final LivingEntity entityliving = this.getKillCredit();
                    if (this.deathScore >= 0 && entityliving != null) {
                        entityliving.awardKillScore(this, this.deathScore, damageSource);
                    }
                }); // Paper end
                this.postDeathDropItems(deathEvent); // Paper
        """);
        source.insert("tail LivingEntity/dropAllDeathLoot(ServerLevel, DamageSource)", """
                return deathEvent; // Paper
        """);
        source.insert("head LivingEntity/dropEquipment(ServerLevel)", """
            protected void postDeathDropItems(org.bukkit.event.entity.EntityDeathEvent event) {} // Paper - method for post death logic that cannot be ran before the event is potentially cancelled
        """);
        source.replace("LivingEntity/dropExperience(ServerLevel, Entity)/use world", """
                    ExperienceOrb.award(world, this.position(), this.expToDrop, this instanceof ServerPlayer ? org.bukkit.entity.ExperienceOrb.SpawnReason.PLAYER_DEATH : org.bukkit.entity.ExperienceOrb.SpawnReason.ENTITY_DEATH, attacker, this); // Paper
        """);
        source.replace("before LivingEntity/knockback(double, double, double)/use x", "tail LivingEntity/knockback(double, double, double)", """
                this.knockback(strength, x, z, null, io.papermc.paper.event.entity.EntityKnockbackEvent.Cause.UNKNOWN); // Paper - knockback events
        """);
        source.replace("before LivingEntity/knockback(double, double, double, Entity, EntityKnockbackEvent.KnockbackCause)", "after LivingEntity/knockback(double, double, double, Entity, EntityKnockbackEvent.KnockbackCause)/d0", """
            public void knockback(double d0, double d1, double d2, @Nullable Entity attacker, io.papermc.paper.event.entity.EntityKnockbackEvent.Cause cause) { // Paper - knockback events
        """);
        source.replace("LivingEntity/knockback(double, double, double, Entity, EntityKnockbackEvent.KnockbackCause)/event", """
                    // Paper start - knockback events
                    Vec3 finalVelocity = new Vec3(vec3d.x / 2.0D - vec3d1.x, this.onGround() ? Math.min(0.4D, vec3d.y / 2.0D + d0) : vec3d.y, vec3d.z / 2.0D - vec3d1.z);
                    Vec3 diff = finalVelocity.subtract(vec3d);
                    io.papermc.paper.event.entity.EntityKnockbackEvent event = CraftEventFactory.callEntityKnockbackEvent((org.bukkit.craftbukkit.entity.CraftLivingEntity) this.getBukkitEntity(), attacker, attacker, cause, d0, diff);
                    // Paper end - knockback events
        """);
        source.replace("LivingEntity/knockback(double, double, double, Entity, EntityKnockbackEvent.KnockbackCause)/call getX", """
                    this.setDeltaMovement(vec3d.add(event.getKnockback().getX(), event.getKnockback().getY(), event.getKnockback().getZ())); // Paper - knockback events
        """);
        source.replace("head LivingEntity/isAlive()/block", "tail LivingEntity/isAlive()", """
                return !this.isRemoved() && this.getHealth() > 0.0F && !this.dead; // Paper - Check this.dead
        """);
        source.replace("before LivingEntity/handleEntityDamage(DamageSource, float)", "after LivingEntity/handleEntityDamage(DamageSource, float)/f", """
            private EntityDamageEvent handleEntityDamage(final DamageSource damagesource, float f, final float invulnerabilityRelatedLastDamage) { // Paper - fix invulnerability reduction in EntityDamageEvent
        """);
        source.insert("after LivingEntity/handleEntityDamage(DamageSource, float)/originalDamage", """
                // Paper start - fix invulnerability reduction in EntityDamageEvent
                final com.google.common.base.Function<Double, Double> invulnerabilityReductionEquation = d -> {
                    if (invulnerabilityRelatedLastDamage == 0) return 0D; // no last damage, no reduction
                    // last damage existed, this means the reduction *technically* is (new damage - last damage).
                    // If the event damage was changed to something less than invul damage, hard lock it at 0.
                    if (d < invulnerabilityRelatedLastDamage) return 0D;
                    return (double) -invulnerabilityRelatedLastDamage;
                };
                final float originalInvulnerabilityReduction = invulnerabilityReductionEquation.apply((double) f).floatValue();
                f += originalInvulnerabilityReduction;
                // Paper end - fix invulnerability reduction in EntityDamageEvent
        """);
        source.replace("before LivingEntity/handleEntityDamage(DamageSource, float)/return", "tail LivingEntity/handleEntityDamage(DamageSource, float)", """
                // Paper start - fix invulnerability reduction in EntityDamageEvent
                return CraftEventFactory.handleLivingEntityDamageEvent(this, damagesource, originalDamage, freezingModifier, hardHatModifier, blockingModifier, armorModifier, resistanceModifier, magicModifier, absorptionModifier, freezing, hardHat, blocking, armor, resistance, magic, absorption, (damageModifierDoubleMap, damageModifierFunctionMap) -> {
                    damageModifierFunctionMap.put(DamageModifier.INVULNERABILITY_REDUCTION, invulnerabilityReductionEquation);
                    damageModifierDoubleMap.put(DamageModifier.INVULNERABILITY_REDUCTION, (double) originalInvulnerabilityReduction);
                });
                // Paper end - fix invulnerability reduction in EntityDamageEvent
        """);
        source.replace("LivingEntity/actuallyHurt(ServerLevel, DamageSource, float, EntityDamageEvent)/call resetAttackStrengthTicker", """
                        // Paper start - PlayerAttackEntityCooldownResetEvent
                        //((net.minecraft.world.entity.player.Player) damagesource.getEntity()).resetAttackStrengthTicker(); // Moved from EntityHuman in order to make the cooldown reset get called after the damage event is fired
                        if (damagesource.getEntity() instanceof ServerPlayer) {
                            ServerPlayer player = (ServerPlayer) damagesource.getEntity();
                            if (new com.destroystokyo.paper.event.player.PlayerAttackEntityCooldownResetEvent(player.getBukkitEntity(), this.getBukkitEntity(), player.getAttackStrengthScale(0F)).callEvent()) {
                                player.resetAttackStrengthTicker();
                            }
                        } else {
                            ((net.minecraft.world.entity.player.Player) damagesource.getEntity()).resetAttackStrengthTicker();
                        }
                        // Paper end - PlayerAttackEntityCooldownResetEvent
        """);
        source.replace("before LivingEntity/actuallyHurt(ServerLevel, DamageSource, float, EntityDamageEvent)/if [11/22]", "before LivingEntity/actuallyHurt(ServerLevel, DamageSource, float, EntityDamageEvent)/call blockUsingShield", """
                        if (!damagesource.is(DamageTypeTags.IS_PROJECTILE) && entity instanceof LivingEntity && entity.distanceToSqr(this) <= (200.0D * 200.0D)) { // Paper - Fix shield disable inconsistency & Check distance in entity interactions
        """);
        source.replace("LivingEntity/actuallyHurt(ServerLevel, DamageSource, float, EntityDamageEvent)/access ENTITY_HURT_PLAYER", """
                                CriteriaTriggers.ENTITY_HURT_PLAYER.trigger((ServerPlayer) this, damagesource, originalDamage, f, true); // Paper - fix taken/dealt param order
        """);
        source.replace("LivingEntity/actuallyHurt(ServerLevel, DamageSource, float, EntityDamageEvent)/access PLAYER_HURT_ENTITY", """
                                CriteriaTriggers.PLAYER_HURT_ENTITY.trigger((ServerPlayer) damagesource.getEntity(), this, damagesource, originalDamage, f, true); // Paper - fix taken/dealt param order
        """);
        source.replace("LivingEntity/actuallyHurt(ServerLevel, DamageSource, float, EntityDamageEvent)/return [3/5]", """
                            return !io.papermc.paper.configuration.GlobalConfiguration.get().unsupportedSettings.skipVanillaDamageTickWhenShieldBlocked; // Paper - this should always return true, however expose an unsupported setting to flip this to false to enable "shield stunning".
        """);
        source.replace("head LivingEntity/actuallyHurt(ServerLevel, DamageSource, float, EntityDamageEvent)/block [25/25]", "after LivingEntity/actuallyHurt(ServerLevel, DamageSource, float, EntityDamageEvent)/return [4/5]", """
                            return true; // Paper - return false ONLY if event was cancelled
        """);
        source.replace("before LivingEntity/actuallyHurt(ServerLevel, DamageSource, float, EntityDamageEvent)/return [5/5]", "tail LivingEntity/actuallyHurt(ServerLevel, DamageSource, float, EntityDamageEvent)", """
                return true; // CraftBukkit // Paper - return false ONLY if event was cancelled
        """);
        source.replace("head LivingEntity/onBelowWorld()/block", "tail LivingEntity/onBelowWorld()", """
                this.hurt(this.damageSources().fellOutOfWorld(), this.level().getWorld().getVoidDamageAmount()); // Paper - use configured void damage amount
        """);
        source.insert("before LivingEntity/jumpFromGround()", """
            protected long lastJumpTime = 0L; // Paper - Prevent excessive velocity through repeated crits
        """);
        source.insert("after LivingEntity/jumpFromGround()/vec3d", """
                    // Paper start - Prevent excessive velocity through repeated crits
                    long time = System.nanoTime();
                    boolean canCrit = true;
                    if (this instanceof net.minecraft.world.entity.player.Player) {
                        canCrit = false;
                        if (time - this.lastJumpTime > (long)(0.250e9)) {
                            this.lastJumpTime = time;
                            canCrit = true;
                        }
                    }
                    // Paper end - Prevent excessive velocity through repeated crits
        """);
        source.replace("after LivingEntity/jumpFromGround()/f1", "before LivingEntity/jumpFromGround()/use f1", """
                        if (canCrit) // Paper - Prevent excessive velocity through repeated crits
        """);
        source.replace("after LivingEntity/tick()/modifiers", "before LivingEntity/tick()/use super", "");
        source.replace("after LivingEntity/tick()/call isRemoved", "before LivingEntity/tick()/call aiStep", "");
        source.replace("after LivingEntity/tick()/call aiStep", "tail LivingEntity/tick()/block [11/28]", "");
        source.replace("before LivingEntity/tick()/block [17/28]", "after LivingEntity/tick()/block [20/28]", """
                // Paper start - stop large pitch and yaw changes from crashing the server
                this.yRotO += Math.round((this.getYRot() - this.yRotO) / 360.0F) * 360.0F;
        """);
        source.replace("LivingEntity/tick()/block [21/28]", """
                this.yBodyRotO += Math.round((this.yBodyRot - this.yBodyRotO) / 360.0F) * 360.0F;
        """);
        source.replace("LivingEntity/tick()/block [22/28]", """
                this.xRotO += Math.round((this.getXRot() - this.xRotO) / 360.0F) * 360.0F;
        """);
        source.replace("before LivingEntity/tick()/block [23/28]", "after LivingEntity/tick()/block [24/28]", """
                this.yHeadRotO += Math.round((this.yHeadRot - this.yHeadRotO) / 360.0F) * 360.0F;
                // Paper end
        """);
        source.replace("after LivingEntity/tick()/access elytraAnimationState", "tail LivingEntity/tick()", "");
        source.replace("LivingEntity/collectEquipmentChanges()/itemstack2", """
                    ItemStack itemstack2 = itemstack1; final ItemStack oldEquipment = itemstack2; // Paper - PlayerArmorChangeEvent - obfhelper\s
        """);
        source.replace("LivingEntity/collectEquipmentChanges()/call getItemBySlot", """
                    itemstack = this.getItemBySlot(enumitemslot); final ItemStack newEquipment = itemstack;// Paper - PlayerArmorChangeEvent - obfhelper
        """);
        source.insert("before LivingEntity/collectEquipmentChanges()/equal_to", """
                        // Paper start - PlayerArmorChangeEvent
                        if (this instanceof ServerPlayer && enumitemslot.getType() == EquipmentSlot.Type.HUMANOID_ARMOR) {
                            final org.bukkit.inventory.ItemStack oldItem = CraftItemStack.asBukkitCopy(oldEquipment);
                            final org.bukkit.inventory.ItemStack newItem = CraftItemStack.asBukkitCopy(newEquipment);
                            new com.destroystokyo.paper.event.player.PlayerArmorChangeEvent((Player) this.getBukkitEntity(), com.destroystokyo.paper.event.player.PlayerArmorChangeEvent.SlotType.valueOf(enumitemslot.name()), oldItem, newItem).callEvent();
                        }
                        // Paper end - PlayerArmorChangeEvent
        """);
        source.replace("before LivingEntity/handleEquipmentChanges(Map<EquipmentSlot, ItemStack>)/type_cast", "tail LivingEntity/handleEquipmentChanges(Map<EquipmentSlot, ItemStack>)", """
                ((ServerLevel) this.level()).getChunkSource().broadcast(this, new ClientboundSetEquipmentPacket(this.getId(), list, true)); // Paper - data sanitization
        """);
        source.replace("before LivingEntity/aiStep()/call startTiming [1/3]", "before LivingEntity/aiStep()/call isImmobile", "");
        source.replace("LivingEntity/aiStep()/call stopTiming [1/3]", "");
        source.insert("before LivingEntity/aiStep()/call jumpFromGround", """
                        if (new com.destroystokyo.paper.event.entity.EntityJumpEvent(getBukkitLivingEntity()).callEvent()) { // Paper - Entity Jump API
        """);
        source.insert("tail LivingEntity/aiStep()/block [16/31]", """
                        } else { this.setJumping(false); } // Paper - Entity Jump API; setJumping(false) stops a potential loop
        """);
        source.replace("before LivingEntity/aiStep()/call startTiming [2/3]", "before LivingEntity/aiStep()/labeled_statement", "");
        source.replace("after LivingEntity/aiStep()/labeled_statement", "after LivingEntity/aiStep()/call stopTiming [2/3]", "");
        source.replace("LivingEntity/aiStep()/call isDeadOrDying", """
                if (!this.level().isClientSide && !this.isDeadOrDying() && !this.freezeLocked) { // Paper - Freeze Tick Lock API
        """);
        source.replace("before LivingEntity/aiStep()/call startTiming [3/3]", "before LivingEntity/aiStep()/call pushEntities", "");
        source.replace("after LivingEntity/aiStep()/call pushEntities", "after LivingEntity/aiStep()/call stopTiming [3/3]", "");
        source.insert("before LivingEntity/aiStep()/use world [2/3]", """
                // Paper start - Add EntityMoveEvent
                if (((ServerLevel) this.level()).hasEntityMoveEvent && !(this instanceof net.minecraft.world.entity.player.Player)) {
                    if (this.xo != this.getX() || this.yo != this.getY() || this.zo != this.getZ() || this.yRotO != this.getYRot() || this.xRotO != this.getXRot()) {
                        Location from = new Location(this.level().getWorld(), this.xo, this.yo, this.zo, this.yRotO, this.xRotO);
                        Location to = new Location(this.level().getWorld(), this.getX(), this.getY(), this.getZ(), this.getYRot(), this.getXRot());
                        io.papermc.paper.event.entity.EntityMoveEvent event = new io.papermc.paper.event.entity.EntityMoveEvent(this.getBukkitLivingEntity(), from, to.clone());
                        if (!event.callEvent()) {
                            this.absMoveTo(from.getX(), from.getY(), from.getZ(), from.getYaw(), from.getPitch());
                        } else if (!to.equals(event.getTo())) {
                            this.absMoveTo(event.getTo().getX(), event.getTo().getY(), event.getTo().getZ(), event.getTo().getYaw(), event.getTo().getPitch());
                        }
                    }
                }
                // Paper end - Add EntityMoveEvent
        """);
        source.replace("LivingEntity/pushEntities()/list", """
                    // Paper start - don't run getEntities if we're not going to use its result
                    if (!this.isPushable()) {
                        return;
                    }
                    net.minecraft.world.scores.Team team = this.getTeam();
                    if (team != null && team.getCollisionRule() == net.minecraft.world.scores.Team.CollisionRule.NEVER) {
                        return;
                    }

                    int i = worldserver.getGameRules().getInt(GameRules.RULE_MAX_ENTITY_CRAMMING);
                    if (i <= 0 && this.level().paperConfig().collisions.maxEntityCollisions <= 0) {
                        return;
                    }
                    // Paper end - don't run getEntities if we're not going to use its result
                    List list = this.level().getEntities((Entity) this, this.getBoundingBox(), EntitySelector.pushable(this, this.level().paperConfig().collisions.fixClimbingBypassingCrammingRule)); // Paper - Climbing should not bypass cramming gamerule
        """);
        source.replace("LivingEntity/pushEntities()/i", """
                        // Paper - don't run getEntities if we're not going to use its result; moved up
        """);
        source.insert("after LivingEntity/pushEntities()/iterator1", """
                        this.numCollisions = Math.max(0, this.numCollisions - this.level().paperConfig().collisions.maxEntityCollisions); // Paper - Cap entity collisions
        """);
        source.replace("before LivingEntity/pushEntities()/block [9/9]", "before LivingEntity/pushEntities()/entity1", """
                        while (iterator1.hasNext() && this.numCollisions < this.level().paperConfig().collisions.maxEntityCollisions) { // Paper - Cap entity collisions
        """);
        source.replace("after LivingEntity/pushEntities()/entity1", "before LivingEntity/pushEntities()/call doPush", """
                            entity1.numCollisions++; // Paper - Cap entity collisions
                            this.numCollisions++; // Paper - Cap entity collisions
        """);
        source.insert("before LivingEntity/stopRiding()/entity", """
                // Paper start - Force entity dismount during teleportation
                this.stopRiding(false);
            }
            @Override
            public void stopRiding(boolean suppressCancellation) {
                // Paper end - Force entity dismount during teleportation
        """);
        source.replace("before LivingEntity/stopRiding()/use super", "after LivingEntity/stopRiding()/call level", """
                super.stopRiding(suppressCancellation); // Paper - Force entity dismount during teleportation
                if (entity != null && entity != this.getVehicle() && !this.level().isClientSide && entity.valid) { // Paper - don't process on world gen
        """);
        source.replace("head LivingEntity/onItemPickup(ItemEntity)", "after LivingEntity/onItemPickup(ItemEntity)/entity", """
                Entity entity = item.thrower != null ? this.level().getGlobalPlayerByUUID(item.thrower) : null; // Paper - check global player list where appropriate
        """);
        source.replace("LivingEntity/take(Entity, int)/type_cast", """
                    ((ServerLevel) this.level()).getChunkSource().broadcastAndSend(this, new ClientboundTakeItemEntityPacket(item.getId(), this.getId(), count)); // Paper - broadcast with collector as source
        """);
        source.replace("LivingEntity/hasLineOfSight(Entity, ClipContext.Block, ClipContext.Fluid, DoubleSupplier)/equal_to", """
                    // Paper - diff on change - used in CraftLivingEntity#hasLineOfSight(Location) and CraftWorld#lineOfSightExists
                    return vec3d1.distanceToSqr(vec3d) > 128.0D * 128.0D ? false : this.level().clip(new ClipContext(vec3d, vec3d1, shapeType, fluidHandling, this)).getType() == HitResult.Type.MISS; // Paper - Perf: Use distance squared
        """);
        source.insert("before LivingEntity/isPushable()", """
            // Paper start - Climbing should not bypass cramming gamerule
        """);
        source.replace("head LivingEntity/isPushable()/block", "tail LivingEntity/isPushable()", """
                return this.isCollidable(this.level().paperConfig().collisions.fixClimbingBypassingCrammingRule);
            }

            @Override
            public boolean isCollidable(boolean ignoreClimbing) {
                return this.isAlive() && !this.isSpectator() && (ignoreClimbing || !this.onClimbable()) && this.collides; // CraftBukkit
                // Paper end - Climbing should not bypass cramming gamerule
        """);
        source.replace("head LivingEntity/setAbsorptionAmount(float)", "tail LivingEntity/setAbsorptionAmount(float)", """
                this.internalSetAbsorptionAmount(!Float.isNaN(absorptionAmount) ? Mth.clamp(absorptionAmount, 0.0F, this.getMaxAbsorption()) : 0.0F); // Paper - Check for NaN
        """);
        source.insert("before LivingEntity/updatingUsingItem()", """
            // Paper start - Properly cancel usable items
            public void resyncUsingItem(ServerPlayer serverPlayer) {
                this.resendPossiblyDesyncedDataValues(java.util.List.of(DATA_LIVING_ENTITY_FLAGS), serverPlayer);
            }
            // Paper end - Properly cancel usable items
            // Paper start - lag compensate eating
            protected long eatStartTime;
            protected int totalEatTimeTicks;
            // Paper end - lag compensate eating
        """);
        source.replace("before LivingEntity/updateUsingItem(ItemStack)/if", "after LivingEntity/updateUsingItem(ItemStack)/equal_to", """
                // Paper start - lag compensate eating
                // we add 1 to the expected time to avoid lag compensating when we should not
                final boolean shouldLagCompensate = this.useItem.has(DataComponents.FOOD) && this.eatStartTime != -1 && (System.nanoTime() - this.eatStartTime) > ((1L + this.totalEatTimeTicks) * 50L * (1000L * 1000L));
                if ((--this.useItemRemaining == 0 || shouldLagCompensate) && !this.level().isClientSide && !stack.useOnRelease()) {
                    this.useItemRemaining = 0;
                    // Paper end - lag compensate eating
        """);
        source.insert("head LivingEntity/startUsingItem(InteractionHand)", """
                // Paper start - Prevent consuming the wrong itemstack
                this.startUsingItem(hand, false);
            }
            public void startUsingItem(InteractionHand hand, boolean forceUpdate) {
                // Paper end - Prevent consuming the wrong itemstack
        """);
        source.replace("LivingEntity/startUsingItem(InteractionHand)/call isEmpty", """
                if (!itemstack.isEmpty() && !this.isUsingItem() || forceUpdate) { // Paper - Prevent consuming the wrong itemstack
        """);
        source.replace("LivingEntity/startUsingItem(InteractionHand)/call getUseDuration", """
                    // Paper start - lag compensate eating
                    this.useItemRemaining = this.totalEatTimeTicks = itemstack.getUseDuration(this);
                    this.eatStartTime = System.nanoTime();
                    // Paper end - lag compensate eating
        """);
        source.replace("LivingEntity/onSyncedDataUpdated(EntityDataAccessor<?>)/int_literal", """
                        // Paper start - lag compensate eating
                        this.useItemRemaining = this.totalEatTimeTicks = 0;
                        this.eatStartTime = -1L;
                        // Paper end - lag compensate eating
        """);
        source.insert("after LivingEntity/completeUsingItem()/call isEmpty", """
                            this.startUsingItem(this.getUsedItemHand(), true); // Paper - Prevent consuming the wrong itemstack
        """);
        source.insert("before LivingEntity/completeUsingItem()/instance_of", """
                            PlayerItemConsumeEvent event = null; // Paper
        """);
        source.replace("LivingEntity/completeUsingItem()/event", """
                                event = new PlayerItemConsumeEvent((Player) this.getBukkitEntity(), craftItem, hand); // Paper
        """);
        source.insert("before LivingEntity/completeUsingItem()/return", """
                                    this.stopUsingItem(); // Paper - event is using an item, clear active item to reset its use
        """);
        source.insert("after LivingEntity/completeUsingItem()/if [4/7]", """
                            // Paper start - save the default replacement item and change it if necessary
                            final ItemStack defaultReplacement = itemstack;
                            if (event != null && event.getReplacement() != null) {
                                itemstack = CraftItemStack.asNMSCopy(event.getReplacement());
                            }
                            // Paper end
        """);
        source.insert("after LivingEntity/completeUsingItem()/call stopUsingItem", """
                            // Paper start
                            if (this instanceof ServerPlayer) {
                                ((ServerPlayer) this).getBukkitEntity().updateInventory();
                            }
                            // Paper end
        """);
        source.insert("before LivingEntity/releaseUsingItem()/call level", """
                    if (this instanceof ServerPlayer) new io.papermc.paper.event.player.PlayerStopUsingItemEvent((Player) getBukkitEntity(), useItem.asBukkitMirror(), getTicksUsingItem()).callEvent(); // Paper - Add PlayerStopUsingItemEvent
        """);
        source.replace("before LivingEntity/stopUsingItem()/access useItemRemaining", "tail LivingEntity/stopUsingItem()", """
                // Paper start - lag compensate eating
                this.useItemRemaining = this.totalEatTimeTicks = 0;
                this.eatStartTime = -1L;
                // Paper end - lag compensate eating
        """);
        source.replace("LivingEntity/getItemBlockingWith()/minus", """
                    return item.getUseAnimation(this.useItem) != ItemUseAnimation.BLOCK ? null : (item.getUseDuration(this.useItem, this) - this.useItemRemaining < getShieldBlockingDelay() ? null : this.useItem); // Paper - Make shield blocking delay configurable
        """);
        source.insert("before LivingEntity/isSuppressingSlidingDownLadder()", """
            // Paper start - Make shield blocking delay configurable
            public HitResult getRayTrace(int maxDistance, ClipContext.Fluid fluidCollisionOption) {
                if (maxDistance < 1 || maxDistance > 120) {
                    throw new IllegalArgumentException("maxDistance must be between 1-120");
                }

                Vec3 start = new Vec3(getX(), getY() + getEyeHeight(), getZ());
                org.bukkit.util.Vector dir = getBukkitEntity().getLocation().getDirection().multiply(maxDistance);
                Vec3 end = new Vec3(start.x + dir.getX(), start.y + dir.getY(), start.z + dir.getZ());
                ClipContext raytrace = new ClipContext(start, end, ClipContext.Block.OUTLINE, fluidCollisionOption, this);

                return this.level().clip(raytrace);
            }

            public @Nullable net.minecraft.world.phys.EntityHitResult getTargetEntity(int maxDistance) {
                if (maxDistance < 1 || maxDistance > 120) {
                    throw new IllegalArgumentException("maxDistance must be between 1-120");
                }

                Vec3 start = this.getEyePosition(1.0F);
                Vec3 direction = this.getLookAngle();
                Vec3 end = start.add(direction.x * maxDistance, direction.y * maxDistance, direction.z * maxDistance);

                List<Entity> entityList = this.level().getEntities(this, getBoundingBox().expandTowards(direction.x * maxDistance, direction.y * maxDistance, direction.z * maxDistance).inflate(1.0D, 1.0D, 1.0D), EntitySelector.NO_SPECTATORS.and(Entity::isPickable));

                double distance = 0.0D;
                net.minecraft.world.phys.EntityHitResult result = null;

                for (Entity entity : entityList) {
                    final double inflationAmount = (double) entity.getPickRadius();
                    AABB aabb = entity.getBoundingBox().inflate(inflationAmount, inflationAmount, inflationAmount);
                    Optional<Vec3> rayTraceResult = aabb.clip(start, end);

                    if (rayTraceResult.isPresent()) {
                        Vec3 rayTrace = rayTraceResult.get();
                        double distanceTo = start.distanceToSqr(rayTrace);
                        if (distanceTo < distance || distance == 0.0D) {
                            result = new net.minecraft.world.phys.EntityHitResult(entity, rayTrace);
                            distance = distanceTo;
                        }
                    }
                }

                return result;
            }

            public int shieldBlockingDelay = this.level().paperConfig().misc.shieldBlockingDelay;

            public int getShieldBlockingDelay() {
                return shieldBlockingDelay;
            }

            public void setShieldBlockingDelay(int shieldBlockingDelay) {
                this.shieldBlockingDelay = shieldBlockingDelay;
            }
            // Paper end - Make shield blocking delay configurable

        """);
        source.replace("LivingEntity/randomTeleport(double, double, double, boolean, org.bukkit.event.player.PlayerTeleportEvent.TeleportCause)/call isCancelled", """
                                if (!teleport.isCancelled() && teleport.getTo() != null) { // Paper
        """);
    }
}
