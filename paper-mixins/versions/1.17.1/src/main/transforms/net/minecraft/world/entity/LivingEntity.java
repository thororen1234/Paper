package io.papermc.paper.transforms.net.minecraft.world.entity;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class LivingEntity implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before access Objects", """
        import com.destroystokyo.paper.event.player.PlayerArmorChangeEvent; // Paper
        """);
        source.insert("after access AABB", """
        import net.minecraft.world.phys.EntityHitResult;
        """);
        source.replace("access SpigotTimings", """
        import co.aikar.timings.MinecraftTimings; // Paper
        """);
        source.insert("after LivingEntity/bukkitPickUpLoot", """
            public org.bukkit.craftbukkit.entity.CraftLivingEntity getBukkitLivingEntity() { return (org.bukkit.craftbukkit.entity.CraftLivingEntity) super.getBukkitEntity(); } // Paper
            public boolean silentDeath = false; // Paper - mark entity as dying silently for cancellable death event
        """);
        source.replace("after LivingEntity/readAdditionalSaveData(CompoundTag)/nbt", "after LivingEntity/readAdditionalSaveData(CompoundTag)/call setAbsorptionAmount", """
                // Paper start - jvm keeps optimizing the setter
                float absorptionAmount = nbt.getFloat("AbsorptionAmount");
                if (Float.isNaN(absorptionAmount)) {
                    absorptionAmount = 0;
                }
                this.setAbsorptionAmount(absorptionAmount);
                // Paper end
        """);
        source.insert("before LivingEntity/readAdditionalSaveData(CompoundTag)/flag", """
                    if (!level.paperConfig.nonPlayerEntitiesOnScoreboards && !(this instanceof net.minecraft.world.entity.player.Player)) { scoreboardteam = null; } // Paper
        """);
        source.replace("LivingEntity/canBeAffected(MobEffectInstance)/conditional_or", """
                    if ((mobeffectlist == MobEffects.REGENERATION || mobeffectlist == MobEffects.POISON) && this.level.paperConfig.undeadImmuneToCertainEffects) { // Paper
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
                // Paper start
                if (Float.isNaN(health)) { health = getMaxHealth(); if (this.valid) {
                    System.err.println("[NAN-HEALTH] " + getScoreboardName() + " had NaN health set");
                } } // Paper end
        """);
        source.replace("before LivingEntity/hurt(DamageSource, float)/if [8/38]", "before LivingEntity/hurt(DamageSource, float)/call blockUsingShield", """
                            if (entity instanceof LivingEntity && entity.distanceToSqr(this) <= (200.0D * 200.0D)) { // Paper
        """);
        source.insert("before LivingEntity/hurt(DamageSource, float)/if [22/38]", """
                    boolean knockbackCancelled = level.paperConfig.disableExplosionKnockback && source.isExplosion() && this instanceof net.minecraft.world.entity.player.Player; // Paper - Disable explosion knockback
        """);
        source.insert("before LivingEntity/hurt(DamageSource, float)/expression_statement [34/48]", """
                            if (!knockbackCancelled) // Paper - Disable explosion knockback
        """);
        source.replace("LivingEntity/hurt(DamageSource, float)/d0", """
                            final boolean far = entity1.distanceToSqr(this) > (200.0 * 200.0); // Paper
                            double d0 = far ? (Math.random() - Math.random()) : entity1.getX() - this.getX(); // Paper
        """);
        source.replace("LivingEntity/hurt(DamageSource, float)/plus", """
                            for (d1 = far ? Math.random() - Math.random() : entity1.getZ() - this.getZ(); d0 * d0 + d1 * d1 < 1.0E-4D; d1 = (Math.random() - Math.random()) * 0.01D) { // Paper
        """);
        source.replace("after LivingEntity/hurt(DamageSource, float)/call atan2", "after LivingEntity/hurt(DamageSource, float)/call knockback", """
                            this.knockback(0.4000000059604645D, d0, d1, entity1);
        """);
        source.insert("before LivingEntity/hurt(DamageSource, float)/call isDeadOrDying", """
                    if (knockbackCancelled) this.level.broadcastEntityEvent(this, (byte) 2); // Paper - Disable explosion knockback
        """);
        source.replace("before LivingEntity/hurt(DamageSource, float)/soundeffect", "after LivingEntity/hurt(DamageSource, float)/if [25/30]", """
                            // Paper start - moved into CraftEventFactory event caller for cancellable death event
                            this.silentDeath = !flag1; // mark entity as dying silently
                            // Paper end
        """);
        source.insert("after LivingEntity/hurt(DamageSource, float)/call die", """
                            this.silentDeath = false; // Paper - cancellable death event - reset to default
        """);
        source.replace("head LivingEntity/blockedByShield(LivingEntity)", "tail LivingEntity/blockedByShield(LivingEntity)", """
                target.knockback(0.5D, target.getX() - this.getX(), target.getZ() - this.getZ(), this);
        """);
        source.replace("after LivingEntity/die(DamageSource)/entityliving", "before LivingEntity/die(DamageSource)/greater_than_equal", """
                    /* // Paper - move down to make death event cancellable - this is the awardKillScore below
        """);
        source.insert("after LivingEntity/die(DamageSource)/if [4/7]", """
                     */ // Paper - move down to make death event cancellable - this is the awardKillScore below
        """);
        source.replace("after LivingEntity/die(DamageSource)/assignment", "before LivingEntity/die(DamageSource)/instance_of", """
                    // Paper - moved into if below
        """);
        source.replace("LivingEntity/die(DamageSource)/call killed", """
                            // Paper - move below into if for onKill
        """);
        source.replace("LivingEntity/die(DamageSource)/call dropAllDeathLoot", """
                        // Paper start
                        org.bukkit.event.entity.EntityDeathEvent deathEvent = this.dropAllDeathLoot(source);
                        if (deathEvent == null || !deathEvent.isCancelled()) {
                            // if (this.deathScore >= 0 && entityliving != null) { // Paper - moved to be run earlier in #dropAllDeathLoot before destroying the drop items in CraftEventFactory#callEntityDeathEvent
                            //     entityliving.awardKillScore(this, this.deathScore, source);
                            // }
                            if (this instanceof Mob) { // Clear equipment slots marked as cleared
                                for (EquipmentSlot slot : this.clearedEquipmentSlots) {
                                    this.setItemSlot(slot, ItemStack.EMPTY);
                                }
                                this.clearedEquipmentSlots.clear();
                            }

                            if (this.isSleeping()) {
                                this.stopSleeping();
                            }

                            if (!this.level.isClientSide && this.hasCustomName()) {
                                if (org.spigotmc.SpigotConfig.logNamedDeaths) LivingEntity.LOGGER.info("Named entity {} died: {}", this, this.getCombatTracker().getDeathMessage().getString()); // Spigot
                            }

                            this.getCombatTracker().recheckStatus();
                            if (entity != null) {
                                entity.killed((ServerLevel) this.level, this);
                            }
                        } else {
                            this.dead = false;
                            this.setHealth((float) deathEvent.getReviveHealth());
                        }
                        // Paper end
        """);
        source.insert("before LivingEntity/die(DamageSource)/call broadcastEntityEvent", """
                    if (this.dead) { // Paper
        """);
        source.insert("after LivingEntity/die(DamageSource)/call setPose", """
                    } // Paper
        """);
        source.replace("LivingEntity/createWitherRose(LivingEntity)/instance_of", """
                    if (this.dead && adversary instanceof WitherBoss) { // Paper
        """);
        source.replace("before LivingEntity/dropAllDeathLoot(DamageSource)", "head LivingEntity/dropAllDeathLoot(DamageSource)", """
            // Paper start
            protected boolean clearEquipmentSlots = true;
            protected Set<EquipmentSlot> clearedEquipmentSlots = new HashSet<>();
            protected org.bukkit.event.entity.EntityDeathEvent dropAllDeathLoot(DamageSource source) {
            // Paper end
        """);
        source.insert("after LivingEntity/dropAllDeathLoot(DamageSource)/call dropFromLootTable", """
                    // Paper start - collect cleared slots, but don't clear to run advancement triggers
                    final boolean prev = this.clearEquipmentSlots;
                    this.clearEquipmentSlots = false;
                    this.clearedEquipmentSlots.clear();
                    // Paper end
        """);
        source.insert("after LivingEntity/dropAllDeathLoot(DamageSource)/call dropCustomDeathLoot", """
                    this.clearEquipmentSlots = prev; // Paper
        """);
        source.replace("after LivingEntity/dropAllDeathLoot(DamageSource)/if [2/2]", "before LivingEntity/dropAllDeathLoot(DamageSource)/new ArrayList<>", """
                // CraftBukkit start - Call death event // Paper start - run advancement triggers before destroying drop itemstacks
                org.bukkit.event.entity.EntityDeathEvent deathEvent = CraftEventFactory.callEntityDeathEvent(this, this.drops, () -> {
                    final LivingEntity entityliving = this.getKillCredit();
                    if (this.deathScore >= 0 && entityliving != null) {
                        entityliving.awardKillScore(this, this.deathScore, source);
                    }
                });
                // Paper end
                this.postDeathDropItems(deathEvent); // Paper
        """);
        source.insert("tail LivingEntity/dropAllDeathLoot(DamageSource)", """
                return deathEvent; // Paper
        """);
        source.insert("head LivingEntity/dropEquipment()", """
            protected void postDeathDropItems(org.bukkit.event.entity.EntityDeathEvent event) {} // Paper - method for post death logic that cannot be ran before the event is potentially cancelled
        """);
        source.replace("LivingEntity/dropExperience()/type_cast", """
                    LivingEntity attacker = this.lastHurtByPlayer != null ? this.lastHurtByPlayer : this.lastHurtByMob; // Paper
                    ExperienceOrb.award((ServerLevel) this.level, this.position(), this.expToDrop, this instanceof ServerPlayer ? org.bukkit.entity.ExperienceOrb.SpawnReason.PLAYER_DEATH : org.bukkit.entity.ExperienceOrb.SpawnReason.ENTITY_DEATH, attacker, this); // Paper
        """);
        source.insert("head LivingEntity/knockback(double, double, double)", """
                // Paper start - add knockbacking entity parameter
                this.knockback(strength, x, z, null);
            }
            public void knockback(double strength, double x, double z, Entity knockingBackEntity) {
                // Paper end - add knockbacking entity parameter
        """);
        source.insert("after LivingEntity/knockback(double, double, double)/plus", """
                    // Paper start - call EntityKnockbackByEntityEvent
                    Vec3 currentMovement = this.getDeltaMovement();
                    org.bukkit.util.Vector delta = new org.bukkit.util.Vector(currentMovement.x - vec3d.x, currentMovement.y - vec3d.y, currentMovement.z - vec3d.z);
                    // Restore old velocity to be able to access it in the event
                    this.setDeltaMovement(vec3d);
                    if (knockingBackEntity == null || new com.destroystokyo.paper.event.entity.EntityKnockbackByEntityEvent((org.bukkit.entity.LivingEntity) getBukkitEntity(), knockingBackEntity.getBukkitEntity(), (float) strength, delta).callEvent()) {
                        this.setDeltaMovement(vec3d.x + delta.getX(), vec3d.y + delta.getY(), vec3d.z + delta.getZ());
                    }
                    // Paper end
        """);
        source.replace("LivingEntity/damageEntity0(DamageSource, float)/call resetAttackStrengthTicker", """
                        // Paper start - PlayerAttackEntityCooldownResetEvent
                        if (damagesource.getEntity() instanceof ServerPlayer) {
                            ServerPlayer player = (ServerPlayer) damagesource.getEntity();
                            if (new com.destroystokyo.paper.event.player.PlayerAttackEntityCooldownResetEvent(player.getBukkitEntity(), this.getBukkitEntity(), player.getAttackStrengthScale(0F)).callEvent()) {
                                player.resetAttackStrengthTicker();
                            }
                        } else {
                            ((net.minecraft.world.entity.player.Player) damagesource.getEntity()).resetAttackStrengthTicker();
                        }
                        // Paper end
        """);
        source.replace("before LivingEntity/damageEntity0(DamageSource, float)/if [11/21]", "before LivingEntity/damageEntity0(DamageSource, float)/call blockUsingShield", """
                        if (entity instanceof LivingEntity && entity.distanceToSqr(this) <= (200.0D * 200.0D)) { // Paper
        """);
        source.insert("before LivingEntity/jumpFromGround()", """
            protected long lastJumpTime = 0L; // Paper - add critical damage API
        """);
        source.insert("after LivingEntity/jumpFromGround()/vec3d", """
                // Paper start - add critical damage API
                long time = System.nanoTime();
                boolean canCrit = true;
                if (this instanceof net.minecraft.world.entity.player.Player) {
                    canCrit = false;
                    if (time - this.lastJumpTime > (long)(0.250e9)) {
                        this.lastJumpTime = time;
                        canCrit = true;
                    }
                }
                // Paper end - add critical damage API
        """);
        source.replace("LivingEntity/jumpFromGround()/call add", """
                    if (canCrit) this.setDeltaMovement(this.getDeltaMovement().add((double) (-Mth.sin(f) * 0.2F), 0.0D, (double) (Mth.cos(f) * 0.2F))); // Paper - add critical damage API
        """);
        source.replace("after LivingEntity/tick()/modifiers", "before LivingEntity/tick()/call tick", "");
        source.replace("before LivingEntity/tick()/call stopTiming [1/2]", "before LivingEntity/tick()/call aiStep", "");
        source.replace("after LivingEntity/tick()/call aiStep", "before LivingEntity/tick()/d0", "");
        source.replace("after LivingEntity/tick()/if [15/15]", "tail LivingEntity/tick()", "");
        source.insert("before LivingEntity/collectEquipmentChanges()/equal_to", """
                        // Paper start - PlayerArmorChangeEvent
                        if (this instanceof ServerPlayer && enumitemslot.getType() == EquipmentSlot.Type.ARMOR) {
                            final org.bukkit.inventory.ItemStack oldItem = CraftItemStack.asBukkitCopy(itemstack);
                            final org.bukkit.inventory.ItemStack newItem = CraftItemStack.asBukkitCopy(itemstack1);
                            new PlayerArmorChangeEvent((Player) this.getBukkitEntity(), PlayerArmorChangeEvent.SlotType.valueOf(enumitemslot.name()), oldItem, newItem).callEvent();
                        }
                        // Paper end
        """);
        source.replace("after LivingEntity/aiStep()/call push [1/6]", "before LivingEntity/aiStep()/call isImmobile", "");
        source.replace("after LivingEntity/aiStep()/if [8/16]", "after LivingEntity/aiStep()/call stopTiming [1/3]", "");
        source.insert("after LivingEntity/aiStep()/less_than_equal", """
                        if (new com.destroystokyo.paper.event.entity.EntityJumpEvent(getBukkitLivingEntity()).callEvent()) { // Paper
        """);
        source.insert("tail LivingEntity/aiStep()/block [17/24]", """
                        } else { this.setJumping(false); } // Paper - setJumping(false) stops a potential loop
        """);
        source.replace("before LivingEntity/aiStep()/call startTiming [2/3]", "before LivingEntity/aiStep()/new Vec3", """
                // SpigotTimings.timerEntityAIMove.startTiming(); // Spigot // Paper
        """);
        source.replace("after LivingEntity/aiStep()/new Vec3", "before LivingEntity/aiStep()/call pop [4/6]", """
                // SpigotTimings.timerEntityAIMove.stopTiming(); // Spigot // Paper
        """);
        source.replace("before LivingEntity/aiStep()/call startTiming [3/3]", "before LivingEntity/aiStep()/call pushEntities", "");
        source.replace("after LivingEntity/aiStep()/call pushEntities", "before LivingEntity/aiStep()/call pop [6/6]", "");
        source.insert("before LivingEntity/aiStep()/call isSensitiveToWater", """
                // Paper start
                if (((ServerLevel) this.level).hasEntityMoveEvent && !(this instanceof net.minecraft.world.entity.player.Player)) {
                    if (this.xo != getX() || this.yo != this.getY() || this.zo != this.getZ() || this.yRotO != this.getYRot() || this.xRotO != this.getXRot()) {
                        Location from = new Location(this.level.getWorld(), this.xo, this.yo, this.zo, this.yRotO, this.xRotO);
                        Location to = new Location (this.level.getWorld(), this.getX(), this.getY(), this.getZ(), this.getYRot(), this.getXRot());
                        io.papermc.paper.event.entity.EntityMoveEvent event = new io.papermc.paper.event.entity.EntityMoveEvent(this.getBukkitLivingEntity(), from, to.clone());
                        if (!event.callEvent()) {
                            absMoveTo(from.getX(), from.getY(), from.getZ(), from.getYaw(), from.getPitch());
                        } else if (!to.equals(event.getTo())) {
                            absMoveTo(event.getTo().getX(), event.getTo().getY(), event.getTo().getZ(), event.getTo().getYaw(), event.getTo().getPitch());
                        }
                    }
                }
                // Paper end
        """);
        source.replace("head LivingEntity/pushEntities()", "after LivingEntity/pushEntities()/list", """
                // Paper start - don't run getEntities if we're not going to use its result
                int i = this.level.getGameRules().getInt(GameRules.RULE_MAX_ENTITY_CRAMMING);
                if (i <= 0 && level.paperConfig.maxCollisionsPerEntity <= 0) {
                    return;
                }
                // Paper end - don't run getEntities if we're not going to use its result
                List<Entity> list = this.level.getEntities(this, this.getBoundingBox(), EntitySelector.pushable(this, level.paperConfig.fixClimbingBypassingCrammingRule)); // Paper - fix climbing bypassing cramming rule
        """);
        source.replace("LivingEntity/pushEntities()/i", """
                    // Paper - move up
        """);
        source.replace("before LivingEntity/pushEntities()/block [7/7]", "before LivingEntity/pushEntities()/entity", """
                    this.numCollisions = Math.max(0, this.numCollisions - this.level.paperConfig.maxCollisionsPerEntity); // Paper
                    for (j = 0; j < list.size() && this.numCollisions < this.level.paperConfig.maxCollisionsPerEntity; ++j) { // Paper
        """);
        source.insert("after LivingEntity/pushEntities()/entity", """
                        entity.numCollisions++; // Paper
                        this.numCollisions++; // Paper
        """);
        source.replace("before LivingEntity/stopRiding()", "before LivingEntity/stopRiding()/entity", """
            // Paper start
            @Override public void stopRiding() { stopRiding(false); }
            @Override public void stopRiding(boolean suppressCancellation) {
                // Paper end
        """);
        source.replace("before LivingEntity/stopRiding()/call stopRiding", "after LivingEntity/stopRiding()/not_equal_to", """
                super.stopRiding(suppressCancellation); // Paper - suppress
                if (entity != null && entity != this.getVehicle() && !this.level.isClientSide && entity.valid) { // Paper - don't process on world gen
        """);
        source.replace("LivingEntity/hasLineOfSight(Entity)/equal_to", """
                    // Paper - diff on change - used in CraftLivingEntity#hasLineOfSight(Location) and CraftWorld#lineOfSightExists
                    return vec3d1.distanceToSqr(vec3d) > 128D * 128D ? false : this.level.clip(new ClipContext(vec3d, vec3d1, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, this)).getType() == HitResult.Type.MISS; // Paper - use distanceToSqr
        """);
        source.insert("before LivingEntity/isPushable()", """
            // Paper start
        """);
        source.replace("head LivingEntity/isPushable()/block", "tail LivingEntity/isPushable()", """
                return this.isCollidable(level.paperConfig.fixClimbingBypassingCrammingRule);
            }

            @Override
            public boolean isCollidable(boolean ignoreClimbing) {
                return this.isAlive() && !this.isSpectator() && (ignoreClimbing || !this.onClimbable()) && this.collides; // CraftBukkit
                // Paper end
        """);
        source.replace("head LivingEntity/setAbsorptionAmount(float)", "after LivingEntity/setAbsorptionAmount(float)/less_than", """
                if (amount < 0.0F || Float.isNaN(amount)) { // Paper
        """);
        source.insert("before LivingEntity/updatingUsingItem()", """
            // Paper start - lag compensate eating
            protected long eatStartTime;
            protected int totalEatTimeTicks;
            // Paper end

        """);
        source.replace("after LivingEntity/updateUsingItem(ItemStack)/if [1/2]", "after LivingEntity/updateUsingItem(ItemStack)/equal_to", """
                // Paper start - lag compensate eating
                // we add 1 to the expected time to avoid lag compensating when we should not
                boolean shouldLagCompensate = this.useItem.getItem().isEdible() && this.eatStartTime != -1 && (System.nanoTime() - this.eatStartTime) > ((1 + this.totalEatTimeTicks) * 50 * (1000 * 1000));
                if ((--this.useItemRemaining == 0 || shouldLagCompensate) && !this.level.isClientSide && !this.useItem.useOnRelease()) {
                    this.useItemRemaining = 0;
                    // Paper end
        """);
        source.replace("before LivingEntity/startUsingItem(InteractionHand)", "after LivingEntity/startUsingItem(InteractionHand)/itemstack", """
            // Paper start -- OBFHELPER and forwarder to method with forceUpdate parameter
            public void startUsingItem(InteractionHand hand) { this.updateActiveItem(hand, false); }
            public void updateActiveItem(InteractionHand enumhand, boolean forceUpdate) {
            // Paper end
                ItemStack itemstack = this.getItemInHand(enumhand);
        """);
        source.replace("LivingEntity/startUsingItem(InteractionHand)/call isEmpty", """
                if (!itemstack.isEmpty() && !this.isUsingItem() || forceUpdate) { // Paper use override flag
        """);
        source.replace("LivingEntity/startUsingItem(InteractionHand)/call getUseDuration", """
                    // Paper start - lag compensate eating
                    this.useItemRemaining = this.totalEatTimeTicks = itemstack.getUseDuration();
                    this.eatStartTime = System.nanoTime();
                    // Paper end
        """);
        source.replace("LivingEntity/startUsingItem(InteractionHand)/equal_to", """
                        this.setLivingEntityFlag(2, enumhand == InteractionHand.OFF_HAND);
        """);
        source.replace("LivingEntity/onSyncedDataUpdated(EntityDataAccessor<?>)/int_literal", """
                        // Paper start - lag compensate eating
                        this.useItemRemaining = this.totalEatTimeTicks = 0;
                        this.eatStartTime = -1L;
                        // Paper end
        """);
        source.insert("after LivingEntity/completeUsingItem()/call isEmpty", """
                        this.updateActiveItem(this.getUsedItemHand(), true); // Paper
        """);
        source.insert("after LivingEntity/completeUsingItem()/itemstack", """
                        PlayerItemConsumeEvent event = null; // Paper
        """);
        source.replace("LivingEntity/completeUsingItem()/event", """
                            event = new PlayerItemConsumeEvent((Player) this.getBukkitEntity(), craftItem); // Paper
        """);
        source.insert("after LivingEntity/completeUsingItem()/call isCancelled", """
                                this.stopUsingItem(); // Paper - event is using an item, clear active item to reset its use
        """);
        source.insert("after LivingEntity/completeUsingItem()/if [3/5]", """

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
        source.replace("after LivingEntity/stopUsingItem()/access EMPTY", "tail LivingEntity/stopUsingItem()", """
                // Paper start - lag compensate eating
                this.useItemRemaining = this.totalEatTimeTicks = 0;
                this.eatStartTime = -1L;
                // Paper end
        """);
        source.replace("LivingEntity/isBlocking()/minus", """
                    return item.getUseAnimation(this.useItem) != UseAnim.BLOCK ? false : item.getUseDuration(this.useItem) - this.useItemRemaining >= getShieldBlockingDelay(); // Paper - shieldBlockingDelay
        """);
        source.insert("after LivingEntity/isBlocking()", """

            // Paper start
            public HitResult getRayTrace(int maxDistance) {
                return getRayTrace(maxDistance, ClipContext.Fluid.NONE);
            }

            public HitResult getRayTrace(int maxDistance, ClipContext.Fluid fluidCollisionOption) {
                if (maxDistance < 1 || maxDistance > 120) {
                    throw new IllegalArgumentException("maxDistance must be between 1-120");
                }

                Vec3 start = new Vec3(getX(), getY() + getEyeHeight(), getZ());
                org.bukkit.util.Vector dir = getBukkitEntity().getLocation().getDirection().multiply(maxDistance);
                Vec3 end = new Vec3(start.x + dir.getX(), start.y + dir.getY(), start.z + dir.getZ());
                ClipContext raytrace = new ClipContext(start, end, ClipContext.Block.OUTLINE, fluidCollisionOption, this);

                return level.clip(raytrace);
            }

            public EntityHitResult getTargetEntity(int maxDistance) {
                if (maxDistance < 1 || maxDistance > 120) {
                    throw new IllegalArgumentException("maxDistance must be between 1-120");
                }

                Vec3 start = this.getEyePosition(1.0F);
                Vec3 direction = this.getLookAngle();
                Vec3 end = start.add(direction.x * maxDistance, direction.y * maxDistance, direction.z * maxDistance);

                List<Entity> entityList = level.getEntities(this, getBoundingBox().expandTowards(direction.x * maxDistance, direction.y * maxDistance, direction.z * maxDistance).inflate(1.0D, 1.0D, 1.0D), EntitySelector.NO_CREATIVE_OR_SPECTATOR.and(Entity::isPickable));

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

            public int shieldBlockingDelay = level.paperConfig.shieldBlockingDelay;

            public int getShieldBlockingDelay() {
                return shieldBlockingDelay;
            }

            public void setShieldBlockingDelay(int shieldBlockingDelay) {
                this.shieldBlockingDelay = shieldBlockingDelay;
            }
            // Paper end
        """);
    }
}
