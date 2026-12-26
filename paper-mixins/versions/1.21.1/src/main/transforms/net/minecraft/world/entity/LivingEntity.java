package io.papermc.paper.transforms.net.minecraft.world.entity;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class LivingEntity implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after access AABB", """
        import net.minecraft.world.phys.EntityHitResult;
        """);
        source.replace("access SpigotTimings", """
        import co.aikar.timings.MinecraftTimings; // Paper
        """);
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
        source.insert("after LivingEntity/addAdditionalSaveData(CompoundTag)/nbt", """
                // Paper start - Friction API
                if (this.frictionState != net.kyori.adventure.util.TriState.NOT_SET) {
                    nbt.putString("Paper.FrictionState", this.frictionState.toString());
                }
                // Paper end - Friction API
        """);
        source.replace("after LivingEntity/readAdditionalSaveData(CompoundTag)/nbt", "after LivingEntity/readAdditionalSaveData(CompoundTag)/call internalSetAbsorptionAmount", """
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
        source.insert("after LivingEntity/readAdditionalSaveData(CompoundTag)/if [11/12]", """
                    } // Paper - The sleeping pos will always also set the actual pos, so a desync suggests something is wrong
        """);
        source.replace("head LivingEntity/addEffect(MobEffectInstance, Entity, EntityPotionEffectEvent.Cause)", "after LivingEntity/addEffect(MobEffectInstance, Entity, EntityPotionEffectEvent.Cause)/call catchOp", """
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
        source.insert("after LivingEntity/addEffect(MobEffectInstance, Entity, EntityPotionEffectEvent.Cause)/event", """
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
        source.replace("LivingEntity/hurt(DamageSource, float)/f1", """
                    float f1 = amount; final float originalAmount = f1; // Paper - revert to vanilla #hurt - OBFHELPER
        """);
        source.replace("before LivingEntity/hurt(DamageSource, float)/if [8/36]", "before LivingEntity/hurt(DamageSource, float)/entityliving", """
                            if (entity instanceof LivingEntity && entity.distanceToSqr(this) <= (200.0D * 200.0D)) { // Paper - Check distance in entity interactions
        """);
        source.replace("before LivingEntity/hurt(DamageSource, float)/event", "after LivingEntity/hurt(DamageSource, float)/access HARD_HAT", """
                    EntityDamageEvent event; // Paper - move this into the actual invuln check....
        """);
        source.replace("after LivingEntity/hurt(DamageSource, float)/if [9/31]", "before LivingEntity/hurt(DamageSource, float)/if [13/36]", """

                        // Paper start - only call damage event when actuallyHurt will be called - move call logic down
                        event = this.handleEntityDamage(source, amount);
                        amount = computeAmountFromEntityDamageEvent(event);
                        // Paper end - only call damage event when actuallyHurt will be called - move call logic down

                        // CraftBukkit start
        """);
        source.insert("after LivingEntity/hurt(DamageSource, float)/if [10/31]", """
                        if (this instanceof ServerPlayer && event.getDamage() == 0 && originalAmount == 0) return false; // Paper - revert to vanilla damage - players are not affected by damage that is 0 - skip damage if the vanilla damage is 0 and was not modified by plugins in the event.
        """);
        source.insert("head LivingEntity/hurt(DamageSource, float)/block [16/42]", """
                        // Paper start - only call damage event when actuallyHurt will be called - move call logic down
                        event = this.handleEntityDamage(source, amount);
                        amount = computeAmountFromEntityDamageEvent(event);
                        // Paper end - only call damage event when actuallyHurt will be called - move call logic down
        """);
        source.insert("after LivingEntity/hurt(DamageSource, float)/if [11/31]", """
                        if (this instanceof ServerPlayer && event.getDamage() == 0 && originalAmount == 0) return false; // Paper - revert to vanilla damage - players are not affected by damage that is 0 - skip damage if the vanilla damage is 0 and was not modified by plugins in the event.
        """);
        source.insert("after LivingEntity/hurt(DamageSource, float)/if [22/31]", """
                            // Paper start - Check distance in entity interactions; see for loop in knockback method
                            if (Math.abs(d0) > 200) {
                                d0 = Math.random() - Math.random();
                            }
                            if (Math.abs(d1) > 200) {
                                d1 = Math.random() - Math.random();
                            }
                            // Paper end - Check distance in entity interactions
        """);
        source.replace("LivingEntity/hurt(DamageSource, float)/equal_to", """
                            this.knockback(0.4000000059604645D, d0, d1, entity1, entity1 == null ? io.papermc.paper.event.entity.EntityKnockbackEvent.Cause.DAMAGE : io.papermc.paper.event.entity.EntityKnockbackEvent.Cause.ENTITY_ATTACK); // CraftBukkit // Paper - knockback events
        """);
        source.replace("after LivingEntity/hurt(DamageSource, float)/call checkTotemDeathProtection", "after LivingEntity/hurt(DamageSource, float)/if [26/31]", """
                            // Paper start - moved into CraftEventFactory event caller for cancellable death event
                            this.silentDeath = !flag1; // mark entity as dying silently
                            // Paper end
        """);
        source.insert("after LivingEntity/hurt(DamageSource, float)/call die", """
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
        source.insert("before LivingEntity/die(DamageSource)/not_equal_to", """
                    /* // Paper - move down to make death event cancellable - this is the awardKillScore below
        """);
        source.insert("after LivingEntity/die(DamageSource)/if [4/7]", """
                     */ // Paper - move down to make death event cancellable - this is the awardKillScore below
        """);
        source.replace("after LivingEntity/die(DamageSource)/assignment", "before LivingEntity/die(DamageSource)/world", """
                    // Paper - moved into if below
        """);
        source.insert("after LivingEntity/die(DamageSource)/worldserver", """
                        // Paper - move below into if for onKill
        """);
        source.replace("LivingEntity/die(DamageSource)/equal_to", """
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

                            this.getCombatTracker().recheckStatus();
                            if (entity != null) {
                                entity.killedEntity((ServerLevel) this.level(), this);
                            }
        """);
        source.replace("after LivingEntity/die(DamageSource)/call gameEvent", "after LivingEntity/die(DamageSource)/call dropAllDeathLoot", """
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
        source.insert("after LivingEntity/die(DamageSource)/call setPose", """
                    }
                    // Paper end
        """);
        source.replace("LivingEntity/createWitherRose(LivingEntity)/instance_of", """
                    if (this.dead && adversary instanceof WitherBoss) { // Paper
        """);
        source.replace("before LivingEntity/dropAllDeathLoot(ServerLevel, DamageSource)", "head LivingEntity/dropAllDeathLoot(ServerLevel, DamageSource)", """
            // Paper start
            protected boolean clearEquipmentSlots = true;
            protected Set<EquipmentSlot> clearedEquipmentSlots = new java.util.HashSet<>();
            protected org.bukkit.event.entity.EntityDeathEvent dropAllDeathLoot(ServerLevel world, DamageSource damageSource) {
                // Paper end
        """);
        source.insert("after LivingEntity/dropAllDeathLoot(ServerLevel, DamageSource)/call dropFromLootTable", """
                    // Paper start
                    final boolean prev = this.clearEquipmentSlots;
                    this.clearEquipmentSlots = false;
                    this.clearedEquipmentSlots.clear();
                    // Paper end
        """);
        source.insert("after LivingEntity/dropAllDeathLoot(ServerLevel, DamageSource)/call dropCustomDeathLoot", """
                    this.clearEquipmentSlots = prev; // Paper
        """);
        source.replace("after LivingEntity/dropAllDeathLoot(ServerLevel, DamageSource)/if", "before LivingEntity/dropAllDeathLoot(ServerLevel, DamageSource)/assignment", """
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
        source.insert("head LivingEntity/dropEquipment()", """
            protected void postDeathDropItems(org.bukkit.event.entity.EntityDeathEvent event) {} // Paper - method for post death logic that cannot be ran before the event is potentially cancelled
        """);
        source.replace("LivingEntity/dropExperience(Entity)/type_cast", """
                    ExperienceOrb.award((ServerLevel) this.level(), this.position(), this.expToDrop, this instanceof ServerPlayer ? org.bukkit.entity.ExperienceOrb.SpawnReason.PLAYER_DEATH : org.bukkit.entity.ExperienceOrb.SpawnReason.ENTITY_DEATH, attacker, this); // Paper
        """);
        source.replace("before LivingEntity/knockback(double, double, double)/null_literal", "tail LivingEntity/knockback(double, double, double)", """
                this.knockback(strength, x, z, null, io.papermc.paper.event.entity.EntityKnockbackEvent.Cause.UNKNOWN); // Paper - knockback events
        """);
        source.replace("before LivingEntity/knockback(double, double, double, Entity, EntityKnockbackEvent.KnockbackCause)", "head LivingEntity/knockback(double, double, double, Entity, EntityKnockbackEvent.KnockbackCause)", """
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
        source.replace("LivingEntity/actuallyHurt(DamageSource, float, EntityDamageEvent)/call resetAttackStrengthTicker", """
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
        source.replace("before LivingEntity/actuallyHurt(DamageSource, float, EntityDamageEvent)/if [11/22]", "before LivingEntity/actuallyHurt(DamageSource, float, EntityDamageEvent)/call blockUsingShield", """
                        if (!damagesource.is(DamageTypeTags.IS_PROJECTILE) && entity instanceof LivingEntity && entity.distanceToSqr(this) <= (200.0D * 200.0D)) { // Paper - Fix shield disable inconsistency & Check distance in entity interactions
        """);
        source.replace("before LivingEntity/actuallyHurt(DamageSource, float, EntityDamageEvent)/access ENTITY_HURT_PLAYER", "before LivingEntity/actuallyHurt(DamageSource, float, EntityDamageEvent)/assignment", """
                                CriteriaTriggers.ENTITY_HURT_PLAYER.trigger((ServerPlayer) this, damagesource, originalDamage, f, true); // Paper - fix taken/dealt param order
        """);
        source.replace("LivingEntity/actuallyHurt(DamageSource, float, EntityDamageEvent)/access PLAYER_HURT_ENTITY", """
                                CriteriaTriggers.PLAYER_HURT_ENTITY.trigger((ServerPlayer) damagesource.getEntity(), this, damagesource, originalDamage, f, true); // Paper - fix taken/dealt param order
        """);
        source.replace("before LivingEntity/actuallyHurt(DamageSource, float, EntityDamageEvent)/return [3/5]", "tail LivingEntity/actuallyHurt(DamageSource, float, EntityDamageEvent)/block [21/25]", """
                            return !io.papermc.paper.configuration.GlobalConfiguration.get().unsupportedSettings.skipVanillaDamageTickWhenShieldBlocked; // Paper - this should always return true, however expose an unsupported setting to flip this to false to enable "shield stunning".
        """);
        source.replace("head LivingEntity/actuallyHurt(DamageSource, float, EntityDamageEvent)/block [25/25]", "tail LivingEntity/actuallyHurt(DamageSource, float, EntityDamageEvent)/block [25/25]", """
                            return true; // Paper - return false ONLY if event was cancelled
        """);
        source.replace("after LivingEntity/actuallyHurt(DamageSource, float, EntityDamageEvent)/if [1/21]", "tail LivingEntity/actuallyHurt(DamageSource, float, EntityDamageEvent)", """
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
        source.replace("after LivingEntity/jumpFromGround()/f1", "before LivingEntity/jumpFromGround()/new Vec3", """
                        if (canCrit) // Paper - Prevent excessive velocity through repeated crits
        """);
        source.replace("after LivingEntity/tick()/modifiers", "before LivingEntity/tick()/call tick", "");
        source.replace("after LivingEntity/tick()/call isRemoved", "before LivingEntity/tick()/call aiStep", "");
        source.replace("after LivingEntity/tick()/call aiStep", "tail LivingEntity/tick()/block [11/28]", "");
        source.replace("LivingEntity/tick()/block [17/28]", """
                // Paper start - stop large pitch and yaw changes from crashing the server
                this.yRotO += Math.round((this.getYRot() - this.yRotO) / 360.0F) * 360.0F;
        """);
        source.replace("LivingEntity/tick()/block [18/28]", """
                this.yBodyRotO += Math.round((this.yBodyRot - this.yBodyRotO) / 360.0F) * 360.0F;
        """);
        source.replace("LivingEntity/tick()/block [19/28]", """
                this.xRotO += Math.round((this.getXRot() - this.xRotO) / 360.0F) * 360.0F;
        """);
        source.replace("before LivingEntity/tick()/block [20/28]", "after LivingEntity/tick()/block [24/28]", """
                this.yHeadRotO += Math.round((this.yHeadRot - this.yHeadRotO) / 360.0F) * 360.0F;
                // Paper end
        """);
        source.replace("before LivingEntity/tick()/call stopTiming [2/2]", "tail LivingEntity/tick()", "");
        source.insert("before LivingEntity/collectEquipmentChanges()/equal_to", """
                        // Paper start - PlayerArmorChangeEvent
                        if (this instanceof ServerPlayer && enumitemslot.getType() == EquipmentSlot.Type.HUMANOID_ARMOR) {
                            final org.bukkit.inventory.ItemStack oldItem = CraftItemStack.asBukkitCopy(itemstack1);
                            final org.bukkit.inventory.ItemStack newItem = CraftItemStack.asBukkitCopy(itemstack2);
                            new com.destroystokyo.paper.event.player.PlayerArmorChangeEvent((Player) this.getBukkitEntity(), com.destroystokyo.paper.event.player.PlayerArmorChangeEvent.SlotType.valueOf(enumitemslot.name()), oldItem, newItem).callEvent();
                        }
                        // Paper end - PlayerArmorChangeEvent
        """);
        source.replace("before LivingEntity/handleEquipmentChanges(Map<EquipmentSlot, ItemStack>)/type_cast", "tail LivingEntity/handleEquipmentChanges(Map<EquipmentSlot, ItemStack>)", """
                ((ServerLevel) this.level()).getChunkSource().broadcast(this, new ClientboundSetEquipmentPacket(this.getId(), list, true)); // Paper - data sanitization
        """);
        source.replace("after LivingEntity/aiStep()/call push [1/6]", "before LivingEntity/aiStep()/call isImmobile", "");
        source.replace("after LivingEntity/aiStep()/if [8/19]", "after LivingEntity/aiStep()/call stopTiming [1/3]", "");
        source.insert("after LivingEntity/aiStep()/less_than_equal", """
                        if (new com.destroystokyo.paper.event.entity.EntityJumpEvent(getBukkitLivingEntity()).callEvent()) { // Paper - Entity Jump API
        """);
        source.insert("tail LivingEntity/aiStep()/block [17/28]", """
                        } else { this.setJumping(false); } // Paper - Entity Jump API; setJumping(false) stops a potential loop
        """);
        source.replace("before LivingEntity/aiStep()/call startTiming [2/3]", "before LivingEntity/aiStep()/labeled_statement", "");
        source.replace("after LivingEntity/aiStep()/labeled_statement", "after LivingEntity/aiStep()/call stopTiming [2/3]", "");
        source.replace("before LivingEntity/aiStep()/call isDeadOrDying", "before LivingEntity/aiStep()/i", """
                if (!this.level().isClientSide && !this.isDeadOrDying() && !this.freezeLocked) { // Paper - Freeze Tick Lock API
        """);
        source.replace("before LivingEntity/aiStep()/call startTiming [3/3]", "before LivingEntity/aiStep()/call pushEntities", "");
        source.replace("after LivingEntity/aiStep()/call pushEntities", "before LivingEntity/aiStep()/call pop [6/6]", "");
        source.insert("before LivingEntity/aiStep()/call isSensitiveToWater", """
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

                    int i = this.level().getGameRules().getInt(GameRules.RULE_MAX_ENTITY_CRAMMING);
                    if (i <= 0 && this.level().paperConfig().collisions.maxEntityCollisions <= 0) {
                        return;
                    }
                    // Paper end - don't run getEntities if we're not going to use its result
                    List<Entity> list = this.level().getEntities((Entity) this, this.getBoundingBox(), EntitySelector.pushable(this, this.level().paperConfig().collisions.fixClimbingBypassingCrammingRule)); // Paper - Climbing should not bypass cramming gamerule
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
        source.replace("before LivingEntity/stopRiding()/call stopRiding", "after LivingEntity/stopRiding()/call level", """
                super.stopRiding(suppressCancellation); // Paper - Force entity dismount during teleportation
                if (entity != null && entity != this.getVehicle() && !this.level().isClientSide && entity.valid) { // Paper - don't process on world gen
        """);
        source.replace("head LivingEntity/onItemPickup(ItemEntity)", "after LivingEntity/onItemPickup(ItemEntity)/entity", """
                Entity entity = item.thrower != null ? this.level().getGlobalPlayerByUUID(item.thrower) : null; // Paper - check global player list where appropriate
        """);
        source.replace("LivingEntity/take(Entity, int)/type_cast", """
                    ((ServerLevel) this.level()).getChunkSource().broadcastAndSend(this, new ClientboundTakeItemEntityPacket(item.getId(), this.getId(), count)); // Paper - broadcast with collector as source
        """);
        source.replace("LivingEntity/hasLineOfSight(Entity)/equal_to", """
                    // Paper - diff on change - used in CraftLivingEntity#hasLineOfSight(Location) and CraftWorld#lineOfSightExists
                    return vec3d1.distanceToSqr(vec3d) > 128.0D * 128.0D ? false : this.level().clipDirect(vec3d, vec3d1, net.minecraft.world.phys.shapes.CollisionContext.of(this)) == HitResult.Type.MISS; // Paper - Perf: Use distance squared & strip raytracing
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
        source.replace("LivingEntity/updateUsingItem(ItemStack)/equal_to", """
                // Paper start - lag compensate eating
                // we add 1 to the expected time to avoid lag compensating when we should not
                boolean shouldLagCompensate = this.useItem.has(DataComponents.FOOD) && this.eatStartTime != -1 && (System.nanoTime() - this.eatStartTime) > ((1L + this.totalEatTimeTicks) * 50L * (1000L * 1000L));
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
        source.replace("before LivingEntity/startUsingItem(InteractionHand)/call getUseDuration", "before LivingEntity/startUsingItem(InteractionHand)/call level", """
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
        source.insert("after LivingEntity/completeUsingItem()/itemstack", """
                            PlayerItemConsumeEvent event = null; // Paper
        """);
        source.replace("after LivingEntity/completeUsingItem()/hand", "after LivingEntity/completeUsingItem()/event", """
                                event = new PlayerItemConsumeEvent((Player) this.getBukkitEntity(), craftItem, hand); // Paper
        """);
        source.insert("after LivingEntity/completeUsingItem()/call isCancelled", """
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
        source.replace("after LivingEntity/stopUsingItem()/access EMPTY", "tail LivingEntity/stopUsingItem()", """
                // Paper start - lag compensate eating
                this.useItemRemaining = this.totalEatTimeTicks = 0;
                this.eatStartTime = -1L;
                // Paper end - lag compensate eating
        """);
        source.replace("LivingEntity/isBlocking()/minus", """
                    return item.getUseAnimation(this.useItem) != UseAnim.BLOCK ? false : item.getUseDuration(this.useItem, this) - this.useItemRemaining >= getShieldBlockingDelay(); // Paper - Make shield blocking delay configurable
        """);
        source.insert("after LivingEntity/isBlocking()", """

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

            public @Nullable EntityHitResult getTargetEntity(int maxDistance) {
                if (maxDistance < 1 || maxDistance > 120) {
                    throw new IllegalArgumentException("maxDistance must be between 1-120");
                }

                Vec3 start = this.getEyePosition(1.0F);
                Vec3 direction = this.getLookAngle();
                Vec3 end = start.add(direction.x * maxDistance, direction.y * maxDistance, direction.z * maxDistance);

                List<Entity> entityList = this.level().getEntities(this, getBoundingBox().expandTowards(direction.x * maxDistance, direction.y * maxDistance, direction.z * maxDistance).inflate(1.0D, 1.0D, 1.0D), EntitySelector.NO_SPECTATORS.and(Entity::isPickable));

                double distance = 0.0D;
                EntityHitResult result = null;

                for (Entity entity : entityList) {
                    final double inflationAmount = (double) entity.getPickRadius();
                    AABB aabb = entity.getBoundingBox().inflate(inflationAmount, inflationAmount, inflationAmount);
                    Optional<Vec3> rayTraceResult = aabb.clip(start, end);

                    if (rayTraceResult.isPresent()) {
                        Vec3 rayTrace = rayTraceResult.get();
                        double distanceTo = start.distanceToSqr(rayTrace);
                        if (distanceTo < distance || distance == 0.0D) {
                            result = new EntityHitResult(entity, rayTrace);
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
        source.replace("after LivingEntity/randomTeleport(double, double, double, boolean, org.bukkit.event.player.PlayerTeleportEvent.TeleportCause)/call callEvent", "before LivingEntity/randomTeleport(double, double, double, boolean, org.bukkit.event.player.PlayerTeleportEvent.TeleportCause)/to", """
                                if (!teleport.isCancelled() && teleport.getTo() != null) { // Paper
        """);
    }
}
