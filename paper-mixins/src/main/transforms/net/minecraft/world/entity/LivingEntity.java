package io.papermc.paper.transforms.net.minecraft.world.entity;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class LivingEntity implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before LivingEntity", """
        // CraftBukkit start
        import org.bukkit.Location;
        import org.bukkit.craftbukkit.event.CraftEventFactory;
        import org.bukkit.craftbukkit.inventory.CraftItemStack;
        import org.bukkit.event.entity.EntityDamageEvent;
        import org.bukkit.event.entity.EntityDamageEvent.DamageModifier;
        import org.bukkit.event.entity.EntityPotionEffectEvent;
        import org.bukkit.event.entity.EntityRegainHealthEvent;
        import org.bukkit.event.entity.EntityResurrectEvent;
        // CraftBukkit end

        """);
        if (source.version().equals("26.3")) {
            source.replace("LivingEntity/lastDamageSource", "    protected @Nullable DamageSource lastDamageSource; // Paper - Backport MC-311924 fix\n");
        }
        source.insert("after LivingEntity/currentImpulseImpactPos", """
            // CraftBukkit start
            public int expToDrop;
            public @Nullable List<DefaultDrop> deathDropItems = null;
            public final org.bukkit.craftbukkit.attribute.CraftAttributeMap craftAttributes;
            public boolean collides = true;
            public Set<UUID> collidableExemptions = new java.util.HashSet<>();
            public boolean bukkitPickUpLoot;
            public boolean silentDeath = true; // Paper - mark entity as dying silently for cancellable death event
            public net.kyori.adventure.util.TriState frictionState = net.kyori.adventure.util.TriState.NOT_SET; // Paper - Friction API
            public int invulnerableDuration = LivingEntity.DAMAGE_COOLDOWN_DURATION; // Paper - configurable invulnerable duration
            // CraftBukkit end
        """);
        source.replace("LivingEntity/<init>(EntityType<? extends LivingEntity>, Level)/call setHealth", """
                this.craftAttributes = new org.bukkit.craftbukkit.attribute.CraftAttributeMap(this.attributes); // CraftBukkit
                // CraftBukkit - this.setHealth(this.getMaxHealth()) inlined and simplified to skip the instanceof check for Player, as getBukkitEntity() is not initialized in constructor
                this.entityData.set(LivingEntity.DATA_HEALTH_ID, this.getMaxHealth());
        """);
        if (source.version().equals("26.3")) {
            source.insert("before LivingEntity/checkFallDamage(double, boolean, BlockState, BlockPos)/call sendParticles", """
                            // CraftBukkit start - visibility API
                            if (this instanceof ServerPlayer) {
                                level.sendParticlesSource(this, new BlockParticleOption(ParticleTypes.BLOCK, onState), false, false, x, y, z, particles, 0.0, 0.0, 0.0, 0.15F);
                            } else {
            """);
            source.insert("after LivingEntity/checkFallDamage(double, boolean, BlockState, BlockPos)/call sendParticles", """
                            }
                            // CraftBukkit end - visibility API
            """);
        } else {
            source.insert("before LivingEntity/checkFallDamage(boolean, BlockState, BlockPos)/call sendParticles", """
                            // CraftBukkit start - visibility API
                            if (this instanceof ServerPlayer) {
                                level.sendParticlesSource(this, new BlockParticleOption(ParticleTypes.BLOCK, onState), false, false, x, y, z, particles, 0.0, 0.0, 0.0, 0.15F);
                            } else {
            """);
            source.insert("after LivingEntity/checkFallDamage(boolean, BlockState, BlockPos)/call sendParticles", """
                            }
                            // CraftBukkit end - visibility API
            """);
        }
        source.replace("LivingEntity/tickDeath()/call remove", """
                    this.remove(Entity.RemovalReason.KILLED, org.bukkit.event.entity.EntityRemoveEvent.Cause.DEATH); // CraftBukkit - add Bukkit remove cause
        """);
        source.replace("LivingEntity/shouldDiscardFriction()/use this", """
                return !this.frictionState.toBooleanOrElse(!this.discardFriction); // Paper - Friction API
        """);
        source.insert("before LivingEntity/onEquipItem(EquipmentSlot, ItemStack, ItemStack)/call isSpectator", """
                // CraftBukkit start
                this.onEquipItem(slot, oldStack, stack, false);
            }
            public void onEquipItem(final EquipmentSlot slot, final ItemStack oldStack, final ItemStack stack, final boolean silent) {
                // CraftBukkit end
        """);
        source.replace("LivingEntity/onEquipItem(EquipmentSlot, ItemStack, ItemStack)/call slot", """
                        if (!this.isSilent() && equippable != null && slot == equippable.slot() && !silent) { // CraftBukkit
        """);
        source.replace("LivingEntity/remove(Entity.RemovalReason)/reason", """
            public void remove(final Entity.RemovalReason reason, org.bukkit.event.entity.EntityRemoveEvent.@Nullable Cause eventCause) { // CraftBukkit - add Bukkit remove cause
        """);
        source.replace("LivingEntity/remove(Entity.RemovalReason)/call remove", "        super.remove(reason, eventCause); // CraftBukkit\n");
        source.insert("before LivingEntity/triggerOnDeathMobEffects(ServerLevel, Entity.RemovalReason)/call clear", """
                this.removeAllEffects(org.bukkit.event.entity.EntityPotionEffectEvent.Cause.DEATH); // CraftBukkit
        """);
        source.insert("before LivingEntity/addAdditionalSaveData(ValueOutput)/call getHealth", """
                // Paper start - Friction API
                if (this.frictionState != net.kyori.adventure.util.TriState.NOT_SET) {
                    output.putString("Paper.FrictionState", this.frictionState.toString());
                }
                // Paper end - Friction API
        """);
        source.replace("LivingEntity/drop(ItemStack, boolean, Prediction)/itemStack", """
            // Paper start - Extend dropItem API
            public final @Nullable ItemEntity drop(final ItemStack itemStack, final boolean thrownFromHand, final Prediction prediction) {
                return this.drop(itemStack, thrownFromHand, prediction, true, null);
            }

            public @Nullable ItemEntity drop(final ItemStack itemStack, final boolean thrownFromHand, final Prediction prediction, final boolean callEvent, final java.util.function.@Nullable Consumer<org.bukkit.entity.Item> entityOperation) {
                return this.drop(itemStack, thrownFromHand, prediction, false, callEvent, entityOperation);
            }

            public @Nullable ItemEntity drop(final ItemStack itemStack, final boolean thrownFromHand, final Prediction prediction, final boolean randomly, final boolean callEvent, final java.util.function.@Nullable Consumer<org.bukkit.entity.Item> entityOperation) {
                // Paper end - Extend dropItem API
        """);
        source.replace("LivingEntity/drop(ItemStack, boolean, Prediction)/call createItemStackToDrop", """
                ItemEntity entity = this.createItemStackToDrop(itemStack, randomly, thrownFromHand); // Paper - Extend dropItem API (allow change randomly)
        """);
        source.insert("before LivingEntity/drop(ItemStack, boolean, Prediction)/call addFreshEntity", """
                    // CraftBukkit start - fire PlayerDropItemEvent
                    if (entityOperation != null) entityOperation.accept((org.bukkit.entity.Item) entity.getBukkitEntity());
                    if (callEvent && this.getBukkitEntity() instanceof org.bukkit.entity.Player player) {
                        org.bukkit.entity.Item drop = (org.bukkit.entity.Item) entity.getBukkitEntity();

                        org.bukkit.event.player.PlayerDropItemEvent event = new org.bukkit.event.player.PlayerDropItemEvent(player, drop);
                        this.level().getCraftServer().getPluginManager().callEvent(event);

                        if (event.isCancelled()) {
                            org.bukkit.inventory.ItemStack inHandItem = player.getInventory().getItemInMainHand();
                            if (thrownFromHand && inHandItem.getAmount() == 0) {
                                // The complete stack was dropped
                                player.getInventory().setItemInMainHand(drop.getItemStack());
                            } else if (thrownFromHand && inHandItem.isSimilar(drop.getItemStack()) && inHandItem.getAmount() < inHandItem.getMaxStackSize() && drop.getItemStack().getAmount() == 1) {
                                // Only one item is dropped
                                inHandItem.setAmount(inHandItem.getAmount() + 1);
                                player.getInventory().setItemInMainHand(inHandItem);
                            } else {
                                // Fallback
                                player.getInventory().addItem(drop.getItemStack());
                            }
                            return null;
                        }
                    }
                    // CraftBukkit end
        """);
        source.replace("LivingEntity/readAdditionalSaveData(ValueInput)/call internalSetAbsorptionAmount", """
                // Paper start - Check for NaN
                float absorptionAmount = input.getFloatOr("AbsorptionAmount", 0.0F);
                if (Float.isNaN(absorptionAmount)) {
                    absorptionAmount = 0;
                }
                this.internalSetAbsorptionAmount(absorptionAmount);
                // Paper end - Check for NaN
                // Paper start - Friction API
                input.getString("Paper.FrictionState").ifPresent(frictionState -> {
                    try {
                        this.frictionState = net.kyori.adventure.util.TriState.valueOf(frictionState);
                    } catch (Exception ignored) {
                        LOGGER.error("Unknown friction state {} for {}", frictionState, this);
                    }
                });
                // Paper end - Friction API
        """);
        source.replace("LivingEntity/readAdditionalSaveData(ValueInput)/call setHealth", """
                // CraftBukkit start
                input.read("Bukkit.MaxHealth", com.mojang.serialization.Codec.DOUBLE).ifPresent(maxHealth -> {
                    this.getAttribute(Attributes.MAX_HEALTH).setBaseValue(maxHealth);
                });
                // CraftBukkit end
                this.setHealth(input.getFloatOr("Health", this.getMaxHealth()), false); // Paper - Fix MC-17876
        """);
        source.insert("before LivingEntity/readAdditionalSaveData(ValueInput)/call setSleepingPos", """
                    if (this.position().distanceToSqr(sleepingPos.getX(), sleepingPos.getY(), sleepingPos.getZ()) < Mth.square(16)) { // Paper - The sleeping pos will always also set the actual pos, so a desync suggests something is wrong
        """);
        source.insert("before LivingEntity/readAdditionalSaveData(ValueInput)/member_reference [2/4]", """
                    } // Paper - The sleeping pos will always also set the actual pos, so a desync suggests something is wrong
        """);
        source.insert("before LivingEntity/tickEffects()", """
            private boolean tickingEffects = false; // CraftBukkit
            private final java.util.Queue<Runnable> deferredEffectUpdates = new java.util.concurrent.ConcurrentLinkedQueue<>(); // CraftBukkit

        """);
        source.insert("before LivingEntity/tickEffects()/try", "            this.tickingEffects = true; // CraftBukkit\n");
        source.insert("before LivingEntity/tickEffects()/call remove", """
                                // CraftBukkit start
                                EntityPotionEffectEvent event = CraftEventFactory.callEntityPotionEffectChangeEvent(this, effect, null, org.bukkit.event.entity.EntityPotionEffectEvent.Cause.EXPIRATION);
                                if (event.isCancelled()) {
                                    continue;
                                }
                                // CraftBukkit end
        """);
        source.insert("after LivingEntity/tickEffects()/try", """
                    // CraftBukkit start
                    this.tickingEffects = false;
                    Runnable task;
                    while ((task = this.deferredEffectUpdates.poll()) != null) {
                        task.run();
                    }
                    // CraftBukkit end
        """);
        source.insert("before LivingEntity/removeAllEffects()/call level", """
                // CraftBukkit start
                return this.removeAllEffects(org.bukkit.event.entity.EntityPotionEffectEvent.Cause.UNKNOWN);
            }
            public boolean removeAllEffects(EntityPotionEffectEvent.Cause cause) {
                // CraftBukkit end
        """);
        if (source.version().equals("26.3")) {
            source.replace("before LivingEntity/removeAllEffects()/call newHashMap", "tail LivingEntity/removeAllEffects()", """
                    // CraftBukkit start
                    List<MobEffectInstance> toRemove = new java.util.LinkedList<>();
                    Iterator<MobEffectInstance> iterator = this.activeEffects.values().iterator();
                    while (iterator.hasNext()) {
                        MobEffectInstance effect = iterator.next();
                        EntityPotionEffectEvent event = CraftEventFactory.callEntityPotionEffectChangeEvent(this, effect, null, cause, EntityPotionEffectEvent.Action.CLEARED);
                        if (event.isCancelled()) {
                            continue;
                        }

                        iterator.remove();
                        toRemove.add(effect);
                    }

                    this.onEffectsRemoved(toRemove);
                    return !toRemove.isEmpty();
                    // CraftBukkit end
            """);
        } else {
            source.replace("before LivingEntity/removeAllEffects()/copy", "tail LivingEntity/removeAllEffects()", """
                    // CraftBukkit start
                    List<MobEffectInstance> toRemove = new java.util.LinkedList<>();
                    Iterator<MobEffectInstance> iterator = this.activeEffects.values().iterator();
                    while (iterator.hasNext()) {
                        MobEffectInstance effect = iterator.next();
                        EntityPotionEffectEvent event = CraftEventFactory.callEntityPotionEffectChangeEvent(this, effect, null, cause, EntityPotionEffectEvent.Action.CLEARED);
                        if (event.isCancelled()) {
                            continue;
                        }

                        iterator.remove();
                        toRemove.add(effect);
                    }

                    this.onEffectsRemoved(toRemove);
                    return !toRemove.isEmpty();
                    // CraftBukkit end
            """);
        }
        source.replace("LivingEntity/addEffect(MobEffectInstance)/call addEffect", """
                return this.addEffect(newEffect, (Entity)null); // CraftBukkit
            }

            // CraftBukkit start
            public boolean addEffect(final MobEffectInstance newEffect, final EntityPotionEffectEvent.Cause cause) {
                return this.addEffect(newEffect, (Entity)null, cause);
        """);
        source.insert("before LivingEntity/addEffect(MobEffectInstance, Entity)/call canBeAffected", """
                return this.addEffect(newEffect, source, org.bukkit.event.entity.EntityPotionEffectEvent.Cause.UNKNOWN);
            }

            public boolean addEffect(final MobEffectInstance newEffect, final @Nullable Entity source, final EntityPotionEffectEvent.Cause cause) {
                // Paper start - Don't fire sync event during generation
                return this.addEffect(newEffect, source, cause, true);
            }

            public boolean addEffect(final MobEffectInstance newEffect, final @Nullable Entity source, final EntityPotionEffectEvent.Cause cause, final boolean fireEvent) {
                // Paper end - Don't fire sync event during generation
                if (this.tickingEffects) {
                    this.deferredEffectUpdates.offer(() -> this.addEffect(newEffect, source, cause, fireEvent));
                    return true;
                }
                // CraftBukkit end
        """);
        source.insert("before LivingEntity/addEffect(MobEffectInstance, Entity)/equal_to", """
                // Paper start
                boolean override = false;
                boolean addAsHiddenEffect = false;
                if (effect != null) {
                    override = new MobEffectInstance(effect).update(newEffect);
                    addAsHiddenEffect = effect.getAmplifier() > newEffect.getAmplifier() && effect.isShorterDurationThan(newEffect);
                }

                if (fireEvent) {
                    EntityPotionEffectEvent event = CraftEventFactory.callEntityPotionEffectChangeEvent(this, effect, newEffect, source, cause, null, override);
                    override = event.isOverride();
                    if (event.isCancelled()) {
                        return false;
                    }
                }
                // Paper end
        """);
        source.replace("LivingEntity/addEffect(MobEffectInstance, Entity)/call update", """
                } else if (override) { // Paper - Don't fire sync event during generation
                    effect.update(newEffect); // Paper
        """);
        source.insert("after LivingEntity/addEffect(MobEffectInstance, Entity)/use changed [2/3]", """
                    // Paper start - Properly update hidden effects
                } else if (addAsHiddenEffect) {
                    if (effect.hiddenEffect == null) {
                        effect.hiddenEffect = new MobEffectInstance(newEffect);
                    } else {
                        effect.hiddenEffect.update(newEffect);
                    }
                    // Paper end - Properly update hidden effects
        """);
        if (source.version().equals("26.4.1")) {
            source.replace("LivingEntity/canBeAffected(MobEffectInstance)/access WITHER", """
                        && (!newEffect.is(MobEffects.WITHER) || !(this.is(EntityTypeTags.IMMUNE_TO_WITHER) && this.level().paperConfig().entities.mobEffects.configWitherImmunityOrTrue(this))) // Paper - effect immunity config options
            """);
        }
        source.insert("before LivingEntity/removeEffectNoUpdate(Holder<MobEffect>)/call remove", """
                // CraftBukkit start
                return this.removeEffectNoUpdate(effect, org.bukkit.event.entity.EntityPotionEffectEvent.Cause.UNKNOWN);
            }

            public final @Nullable MobEffectInstance removeEffectNoUpdate(final Holder<MobEffect> effect, final EntityPotionEffectEvent.Cause cause) {
                if (this.tickingEffects) {
                    this.deferredEffectUpdates.offer(() -> this.removeEffectNoUpdate(effect, cause));
                    return null;
                }

                MobEffectInstance effectInstance = this.activeEffects.get(effect);
                if (effectInstance == null) {
                    return null;
                }

                EntityPotionEffectEvent event = CraftEventFactory.callEntityPotionEffectChangeEvent(this, effectInstance, null, cause);
                if (event.isCancelled()) {
                    return null;
                }
                // CraftBukkit end
        """);
        source.replace("LivingEntity/removeEffect(Holder<MobEffect>)/call removeEffectNoUpdate", """
                return this.removeEffect(effect, org.bukkit.event.entity.EntityPotionEffectEvent.Cause.UNKNOWN);
            }

            public boolean removeEffect(final Holder<MobEffect> effect, final EntityPotionEffectEvent.Cause cause) {
                if (this.tickingEffects) {
                    this.deferredEffectUpdates.offer(() -> this.removeEffect(effect, cause));
                    return true;
                }

                MobEffectInstance effectInstance = this.removeEffectNoUpdate(effect, cause);
                // CraftBukkit end
        """);
        source.insert("before LivingEntity/heal(float)/call getHealth", """
                // CraftBukkit start - Delegate so we can handle providing a reason for health being regained
                this.heal(heal, EntityRegainHealthEvent.RegainReason.CUSTOM);
            }

            public void heal(final float heal, final EntityRegainHealthEvent.RegainReason regainReason) {
                // Paper start - Forward
                this.heal(heal, regainReason, false);
            }

            public void heal(final float heal, final EntityRegainHealthEvent.RegainReason regainReason, final boolean isFastRegen) {
                // Paper end - Forward
        """);
        source.replace("LivingEntity/heal(float)/call setHealth", """
                    EntityRegainHealthEvent event = new EntityRegainHealthEvent(this.getBukkitEntity(), heal, regainReason, isFastRegen); // Paper
                    // Suppress during worldgen
                    if (this.valid) {
                        this.level().getCraftServer().getPluginManager().callEvent(event);
                    }

                    if (!event.isCancelled()) {
                        this.setHealth((float) (this.getHealth() + event.getAmount()));
                    }
                    // CraftBukkit end
        """);
        if (source.version().equals("26.4.1")) {
            source.insert("before LivingEntity/healNaturally(float)/call canHealNaturally", """
                    // Paper start - EntityRegainHealthEvent
                    this.healNaturally(heal, EntityRegainHealthEvent.RegainReason.CUSTOM);
                }
                public void healNaturally(final float heal, final EntityRegainHealthEvent.RegainReason regainReason) {
                    this.healNaturally(heal, regainReason, false);
                }
                public void healNaturally(final float heal, final EntityRegainHealthEvent.RegainReason regainReason, final boolean isFastRegen) {
                    // Paper end - EntityRegainHealthEvent
            """);
            source.replace("LivingEntity/healNaturally(float)/call min", """
                        // Paper start - EntityRegainHealthEvent
                        final EntityRegainHealthEvent event = new EntityRegainHealthEvent(this.getBukkitEntity(), heal, regainReason, isFastRegen);
                        if (valid) event.callEvent();
                        if (!event.isCancelled()) {
                        this.setHealth(Math.min(this.getHealth() + (float) event.getAmount(), this.getMaxHealth()));
                        }
                        // Paper end - EntityRegainHealthEvent
            """);
        }
        source.insert("before LivingEntity/getHealth()/call get", """
                // CraftBukkit start - Use unscaled health
                if (this instanceof ServerPlayer player) {
                    return (float) player.getBukkitEntity().getHealth();
                }
                // CraftBukkit end
        """);
        source.insert("before LivingEntity/setHealth(float)", """
            // Paper start - Check for NaN
            public void setHealth(float health, final boolean clamp) { // Paper - Fix MC-17876 - add clamp parameter
                if (Float.isNaN(health)) { health = getMaxHealth(); if (this.valid) {
                    System.err.println("[NAN-HEALTH] " + getScoreboardName() + " had NaN health set");
                } } // Paper end - Check for NaN
                // CraftBukkit start - Handle scaled health
                if (this instanceof ServerPlayer) {
                    org.bukkit.craftbukkit.entity.CraftPlayer player = ((ServerPlayer) this).getBukkitEntity();
                    // Squeeze
                    if (health < 0.0F) {
                        player.setRealHealth(0.0);
                    } else if (clamp && health > player.getMaxHealth()) { // Paper - Fix MC-17876
                        player.setRealHealth(player.getMaxHealth());
                    } else {
                        player.setRealHealth(health);
                    }

                    player.updateScaledHealth(false);
                    return;
                }
                // CraftBukkit end
                // Paper start - Fix MC-17876
                if (clamp) {
                    health = Math.clamp(health, 0.0F, this.getMaxHealth());
                } else {
                    health = Math.max(health, 0.0F);
                }

                this.entityData.set(DATA_HEALTH_ID, health);
            }
        """);
        source.replace("LivingEntity/setHealth(float)/call set", """
                this.setHealth(health, true);
                // Paper end - Fix MC-17876
        """);
        source.replace("LivingEntity/hurtServer(ServerLevel, DamageSource, float)/call isDeadOrDying [1/2]", """
                if (this.isRemoved() || this.dead || this.getHealth() <= 0.0F) { // CraftBukkit - Don't allow entities that got set to dead/killed elsewhere to get damaged and die
        """);
        if (source.version().equals("26.3")) {
            source.replace("before LivingEntity/hurtServer(ServerLevel, DamageSource, float)/call applyItemBlocking", "after LivingEntity/hurtServer(ServerLevel, DamageSource, float)/minus_assignment", """
                    float damageBlocked = this.applyItemBlocking(level, source, damage, true); // Paper
                    // damage -= damageBlocked; // CraftBukkit - Moved into handleEntityDamage(DamageSource, float) to allow modification
            """);
            source.replace("LivingEntity/hurtServer(ServerLevel, DamageSource, float)/access IS_FREEZING", """
                    // CraftBukkit - Moved into handleEntityDamage(DamageSource, float) to get amount
                    if (false && source.is(DamageTypeTags.IS_FREEZING) && this.is(EntityTypeTags.FREEZE_HURTS_EXTRA_TYPES)) {
            """);
        } else {
            source.replace("LivingEntity/hurtServer(ServerLevel, DamageSource, float)/call applyItemBlocking", """
                    Optional<Float> damageBlocked = this.applyItemBlocking(level, source, damage, true); // Paper
            """);
            source.replace("LivingEntity/hurtServer(ServerLevel, DamageSource, float)/use blocked [1/8]", """
                    if (false && blocked) { // CraftBukkit - Moved into handleEntityDamage(DamageSource, float) to allow modification
            """);
            source.replace("after LivingEntity/hurtServer(ServerLevel, DamageSource, float)/if [6/23]", "after LivingEntity/hurtServer(ServerLevel, DamageSource, float)/access IS_FREEZING", """
                    // CraftBukkit - Moved into handleEntityDamage(DamageSource, float) to get amount
                    if (false && source.is(DamageTypeTags.IS_FREEZING) && this.is(EntityTypeTags.FREEZE_HURTS_EXTRA_TYPES)) {
            """);
        }
        source.replace("LivingEntity/hurtServer(ServerLevel, DamageSource, float)/call isEmpty", """
                // CraftBukkit - Moved into handleEntityDamage(DamageSource, float) to get amount and actuallyHurt(DamageSource, float, EntityDamageEvent) for handle damage
                if (false && source.is(DamageTypeTags.DAMAGES_HELMET) && !this.getItemBySlot(EquipmentSlot.HEAD).isEmpty()) {
        """);
        source.insert("before LivingEntity/hurtServer(ServerLevel, DamageSource, float)/tookFullDamage", """
                EntityDamageEvent event; // CraftBukkit // Paper - move this into the actual invuln check....
        """);
        source.replace("LivingEntity/hurtServer(ServerLevel, DamageSource, float)/access BYPASSES_COOLDOWN", """
                if (this.damageCooldownTime > (float)this.invulnerableDuration / 2.0F && !source.is(DamageTypeTags.BYPASSES_COOLDOWN)) { // CraftBukkit - restore use of maxNoDamageTicks
        """);
        source.insert("before LivingEntity/hurtServer(ServerLevel, DamageSource, float)/return [4/5]", """
                        this.applyItemBlocking(level, source, damage); // Paper - fix shields not being disabled during damage cooldown
        """);
        if (source.version().equals("26.3")) {
            source.replace("LivingEntity/hurtServer(ServerLevel, DamageSource, float)/minus", """
                        // Paper start - only call damage event when actuallyHurt will be called - move call logic down
                        event = this.handleEntityDamage(source, damage, this.lastHurt); // Paper - fix invulnerability reduction in EntityDamageEvent - pass lastDamage reduction
                        damage = this.computeAmountFromEntityDamageEvent(event);
                        // Paper end - only call damage event when actuallyHurt will be called - move call logic down

                        // CraftBukkit start
                        if (!this.actuallyHurt(level, source, (float)event.getFinalDamage(), event)) { // Paper - fix invulnerability reduction in EntityDamageEvent - no longer subtract lastHurt, that is part of the damage event calc now
                            return false;
                        }
                        if (this instanceof ServerPlayer && event.getDamage() == 0 && originalDamage == 0) return false; // Paper - revert to vanilla damage - players are not affected by damage that is 0 - skip damage if the vanilla damage is 0 and was not modified by plugins in the event.
                        // CraftBukkit end
            """);
            source.insert("before LivingEntity/hurtServer(ServerLevel, DamageSource, float)/use this [16/39]", """
                        // Paper start - only call damage event when actuallyHurt will be called - move call logic down
                        event = this.handleEntityDamage(source, damage, 0); // Paper - fix invulnerability reduction in EntityDamageEvent - pass lastDamage reduction (none in this branch)
                        damage = this.computeAmountFromEntityDamageEvent(event);
                        // Paper end - only call damage event when actuallyHurt will be called - move call logic down
                        // CraftBukkit start
                        if (!this.actuallyHurt(level, source, (float)event.getFinalDamage(), event)) {
                            return false;
                        }
                        if (this instanceof ServerPlayer && event.getDamage() == 0 && originalDamage == 0) return false; // Paper - revert to vanilla damage - players are not affected by damage that is 0 - skip damage if the vanilla damage is 0 and was not modified by plugins in the event.
            """);
            source.replace("before LivingEntity/hurtServer(ServerLevel, DamageSource, float)/use this [17/39]", "after LivingEntity/hurtServer(ServerLevel, DamageSource, float)/call actuallyHurt [2/2]", """
                        this.damageCooldownTime = this.invulnerableDuration; // CraftBukkit - restore use of maxNoDamageTicks
                        // this.actuallyHurt(level, source, damage);
                        // CraftBukkit end
            """);
        } else {
            source.replace("LivingEntity/hurtServer(ServerLevel, DamageSource, float)/minus", """
                        // Paper start - only call damage event when actuallyHurt will be called - move call logic down
                        event = this.handleEntityDamage(source, damage, this.lastHurt); // Paper - fix invulnerability reduction in EntityDamageEvent - pass lastDamage reduction
                        damage = this.computeAmountFromEntityDamageEvent(event);
                        // Paper end - only call damage event when actuallyHurt will be called - move call logic down

                        // CraftBukkit start
                        if (!this.actuallyHurt(level, source, (float)event.getFinalDamage(), event)) { // Paper - fix invulnerability reduction in EntityDamageEvent - no longer subtract lastHurt, that is part of the damage event calc now
                            return false;
                        }
                        if (this instanceof ServerPlayer && event.getDamage() == 0 && originalDamage == 0 && (source.getWeaponItem() == null || !source.getWeaponItem().is(ItemTags.KNOCKS_BACK_PLAYERS_EVEN_WITH_ZERO_DAMAGE))) return false; // Paper - revert to vanilla damage - players are not affected by damage that is 0 - skip damage if the vanilla damage is 0 and was not modified by plugins in the event.
                        // CraftBukkit end
            """);
            source.insert("before LivingEntity/hurtServer(ServerLevel, DamageSource, float)/use this [16/38]", """
                        // Paper start - only call damage event when actuallyHurt will be called - move call logic down
                        event = this.handleEntityDamage(source, damage, 0); // Paper - fix invulnerability reduction in EntityDamageEvent - pass lastDamage reduction (none in this branch)
                        damage = this.computeAmountFromEntityDamageEvent(event);
                        // Paper end - only call damage event when actuallyHurt will be called - move call logic down
                        // CraftBukkit start
                        if (!this.actuallyHurt(level, source, (float)event.getFinalDamage(), event)) {
                            return false;
                        }
                        if (this instanceof ServerPlayer && event.getDamage() == 0 && originalDamage == 0 && (source.getWeaponItem() == null || !source.getWeaponItem().is(ItemTags.KNOCKS_BACK_PLAYERS_EVEN_WITH_ZERO_DAMAGE))) return false; // Paper - revert to vanilla damage - players are not affected by damage that is 0 - skip damage if the vanilla damage is 0 and was not modified by plugins in the event.
            """);
            source.replace("before LivingEntity/hurtServer(ServerLevel, DamageSource, float)/use this [17/38]", "after LivingEntity/hurtServer(ServerLevel, DamageSource, float)/call actuallyHurt [2/2]", """
                        this.damageCooldownTime = this.invulnerableDuration; // CraftBukkit - restore use of maxNoDamageTicks
                        // this.actuallyHurt(level, source, damage);
                        // CraftBukkit end
            """);
        }
        source.replace("LivingEntity/hurtServer(ServerLevel, DamageSource, float)/access NO_IMPACT", """
                    if (!source.is(DamageTypeTags.NO_IMPACT) && !blocked) { // CraftBukkit - Prevent marking hurt if the damage is blocked
        """);
        if (source.version().equals("26.3")) {
            source.replace("LivingEntity/hurtServer(ServerLevel, DamageSource, float)/if [17/22]", """
                            this.silentDeath = !tookFullDamage; // Paper - moved into CraftEventFactory event caller for configurable death event
            """);
        } else {
            source.replace("LivingEntity/hurtServer(ServerLevel, DamageSource, float)/if [18/23]", """
                            this.silentDeath = !tookFullDamage; // Paper - moved into CraftEventFactory event caller for configurable death event
            """);
        }
        source.insert("after LivingEntity/hurtServer(ServerLevel, DamageSource, float)/call die", "                this.silentDeath = true; // Paper\n");
        source.replace("LivingEntity/hurtServer(ServerLevel, DamageSource, float)/success", """
                boolean success = !blocked; // CraftBukkit - Ensure to return false if damage is blocked
        """);
        source.replace("LivingEntity/dealDefaultKnockback(DamageSource, float, boolean)/call knockback", """
                // Paper start - Check distance in entity interactions; see for loop in knockback method
                if (Math.abs(xd) > 200) {
                    xd = Math.random() - Math.random();
                }
                if (Math.abs(zd) > 200) {
                    zd = Math.random() - Math.random();
                }
                // Paper end - Check distance in entity interactions

                this.knockback(0.4F, xd, zd, source, damage, source.getDirectEntity(), source.getDirectEntity() == null ? io.papermc.paper.event.entity.EntityKnockbackEvent.Cause.DAMAGE : io.papermc.paper.event.entity.EntityKnockbackEvent.Cause.ENTITY_ATTACK); // CraftBukkit // Paper - knockback events
        """);
        if (source.version().equals("26.3")) {
            source.insert("before LivingEntity/applyItemBlocking(ServerLevel, DamageSource, float)/less_than_equal", """
                    // Paper start
                    return this.applyItemBlocking(level, source, damage, false);
                }

                public float applyItemBlocking(final ServerLevel level, final DamageSource source, final float damage, final boolean dryRun) {
                    // Paper end
            """);
        } else {
            source.insert("before LivingEntity/applyItemBlocking(ServerLevel, DamageSource, float)/call getItemBlockingWith", """
                    // Paper start
                    return this.applyItemBlocking(level, source, damage, false);
                }

                public Optional<Float> applyItemBlocking(final ServerLevel level, final DamageSource source, final float damage, final boolean dryRun) {
                    // Paper end
            """);
        }
        source.insert("before LivingEntity/applyItemBlocking(ServerLevel, DamageSource, float)/call level", "                if (!dryRun) { // Paper\n");
        if (source.version().equals("26.3")) {
            source.replace("LivingEntity/applyItemBlocking(ServerLevel, DamageSource, float)/call is", """
                            if (damageBlocked > 0.0F && !source.is(DamageTypeTags.IS_PROJECTILE) && source.getDirectEntity() instanceof LivingEntity livingEntity && livingEntity.distanceToSqr(this) <= Mth.square(200.0)) { // Paper - Fix shield disable inconsistency & Check distance in entity interactions
            """);
        } else {
            source.replace("LivingEntity/applyItemBlocking(ServerLevel, DamageSource, float)/call isPresent", """
                            if (damageBlocked.isPresent() && !source.is(DamageTypeTags.IS_PROJECTILE) && source.getDirectEntity() instanceof LivingEntity livingEntity && livingEntity.distanceToSqr(this) <= Mth.square(200.0)) { // Paper - Fix shield disable inconsistency & Check distance in entity interactions
            """);
        }
        source.insert("after LivingEntity/applyItemBlocking(ServerLevel, DamageSource, float)/if [6/6]", "                } // Paper\n");
        if (source.version().equals("26.3")) {
            source.insert("before LivingEntity/playSecondaryHurtSound(DamageSource)", """
                // Paper start - copied from above split by relevant part
                public boolean canBlockAttack(DamageSource source, float damage) {
                    if (damage <= 0.0F) {
                        return false;
                    }

                    ItemStack blockingWith = this.getItemBlockingWith();
                    if (blockingWith == null) {
                        return false;
                    }

                    BlocksAttacks blocksAttacks = blockingWith.get(DataComponents.BLOCKS_ATTACKS);
                    if (blocksAttacks != null && !blocksAttacks.bypassedBy().map(t -> t.contains(source.typeHolder())).orElse(false)) {
                        if (source.getDirectEntity() instanceof AbstractArrow abstractArrow && abstractArrow.getPierceLevel() > 0) {
                            return false;
                        } else {
                            return true;
                        }
                    } else {
                        return false;
                    }
                }

                public float resolveBlockedDamage(DamageSource source, float damage) {
                    Vec3 sourcePosition = source.getSourcePosition();
                    double angle;
                    if (sourcePosition != null) {
                        Vec3 viewVector = this.calculateViewVector(0.0F, this.getYHeadRot());
                        Vec3 vectorTo = sourcePosition.subtract(this.position());
                        vectorTo = new Vec3(vectorTo.x, 0.0, vectorTo.z).normalize();
                        angle = Math.acos(vectorTo.dot(viewVector));
                    } else {
                        angle = (float) Math.PI;
                    }

                    BlocksAttacks blocksAttacks = this.getItemBlockingWith().get(DataComponents.BLOCKS_ATTACKS);
                    return blocksAttacks.resolveBlockedDamage(source, damage, angle);
                }

                public void blockingItemEffects(ServerLevel level, DamageSource source, final float damage, float damageBlocked) {
                    ItemStack blockingWith = this.getItemBlockingWith();
                    if (blockingWith == null) return;

                    BlocksAttacks blocksAttacks = blockingWith.get(DataComponents.BLOCKS_ATTACKS);
                    if (blocksAttacks == null) return;

                    blocksAttacks.hurtBlockingItem(this.level(), blockingWith, this, this.getUsedItemHand(), damageBlocked);
                    if (damageBlocked > 0.0F && !source.is(DamageTypeTags.IS_PROJECTILE) && source.getDirectEntity() instanceof LivingEntity livingEntity && livingEntity.distanceToSqr(this) <= Mth.square(200.0)) { // Paper - Fix shield disable inconsistency & Check distance in entity interactions
                        this.blockUsingItem(level, livingEntity, source, damage, damageBlocked >= damage);
                    }
                }
                // Paper end - copied from above split by relevant part

            """);
        } else {
            source.insert("before LivingEntity/playSecondaryHurtSound(DamageSource)", """
                // Paper start - copied from above split by relevant part
                public boolean canBlockAttack(DamageSource source, float damage) {
                    if (damage <= 0.0F) {
                        if (source.getWeaponItem() == null || !source.getWeaponItem().is(ItemTags.KNOCKS_BACK_PLAYERS_EVEN_WITH_ZERO_DAMAGE)) return false;
                    }

                    ItemStack blockingWith = this.getItemBlockingWith();
                    if (blockingWith == null) {
                        return false;
                    }

                    BlocksAttacks blocksAttacks = blockingWith.get(DataComponents.BLOCKS_ATTACKS);
                    if (blocksAttacks != null && !blocksAttacks.bypassedBy().map(t -> t.contains(source.typeHolder())).orElse(false)) {
                        if (source.getDirectEntity() instanceof AbstractArrow abstractArrow && abstractArrow.getPierceLevel() > 0) {
                            return false;
                        } else {
                            return true;
                        }
                    } else {
                        return false;
                    }
                }

                public float resolveBlockedDamage(DamageSource source, float damage) {
                    Vec3 sourcePosition = source.getSourcePosition();
                    double angle;
                    if (sourcePosition != null) {
                        Vec3 viewVector = this.calculateViewVector(0.0F, this.getYHeadRot());
                        Vec3 vectorTo = sourcePosition.subtract(this.position());
                        vectorTo = new Vec3(vectorTo.x, 0.0, vectorTo.z).normalize();
                        angle = Math.acos(vectorTo.dot(viewVector));
                    } else {
                        angle = (float) Math.PI;
                    }

                    BlocksAttacks blocksAttacks = this.getItemBlockingWith().get(DataComponents.BLOCKS_ATTACKS);
                    return blocksAttacks.resolveBlockedDamage(source, damage, angle).orElse(0f);
                }

                public void blockingItemEffects(ServerLevel level, DamageSource source, final float damage, float damageBlocked) {
                    ItemStack blockingWith = this.getItemBlockingWith();
                    if (blockingWith == null) return;

                    BlocksAttacks blocksAttacks = blockingWith.get(DataComponents.BLOCKS_ATTACKS);
                    if (blocksAttacks == null) return;

                    blocksAttacks.hurtBlockingItem(this.level(), blockingWith, this, this.getUsedItemHand(), damageBlocked);
                    if (damageBlocked > 0.0F && !source.is(DamageTypeTags.IS_PROJECTILE) && source.getDirectEntity() instanceof LivingEntity livingEntity && livingEntity.distanceToSqr(this) <= Mth.square(200.0)) { // Paper - Fix shield disable inconsistency & Check distance in entity interactions
                        this.blockUsingItem(level, livingEntity, source, damage, damageBlocked >= damage);
                    }
                }
                // Paper end - copied from above split by relevant part

            """);
        }
        source.insert("before LivingEntity/blockUsingItem(ServerLevel, LivingEntity, DamageSource, float, boolean)", """
            // Paper start - only call damage event when actuallyHurt will be called - move out amount computation logic
            private float computeAmountFromEntityDamageEvent(final EntityDamageEvent event) {
                // Taken from hurtServer()'s craftbukkit diff.
                float amount = 0;
                amount += (float) event.getDamage(DamageModifier.BASE);
                amount += (float) event.getDamage(DamageModifier.BLOCKING);
                amount += (float) event.getDamage(DamageModifier.FREEZING);
                amount += (float) event.getDamage(DamageModifier.HARD_HAT);
                return amount;
            }
            // Paper end - only call damage event when actuallyHurt will be called - move out amount computation logic

        """);
        source.replace("LivingEntity/blockedByItem(LivingEntity, DamageSource, float, boolean)/call getX", """
                    defender.knockback(0.5, defender.getX() - this.getX(), defender.getZ() - this.getZ(), source, damage, this, io.papermc.paper.event.entity.EntityKnockbackEvent.Cause.SHIELD_BLOCK); // CraftBukkit // Paper - fix attacker & knockback events
        """);
        source.insert("before LivingEntity/checkTotemDeathProtection(DamageSource)/call values", """
                // CraftBukkit start
                InteractionHand usedHand = null;
                ItemStack itemStack = ItemStack.EMPTY;
        """);
        source.replace("LivingEntity/checkTotemDeathProtection(DamageSource)/call getItemInHand", "            itemStack = this.getItemInHand(hand);\n");
        source.insert("before LivingEntity/checkTotemDeathProtection(DamageSource)/call copy", "                usedHand = hand;\n");
        source.replace("LivingEntity/checkTotemDeathProtection(DamageSource)/call shrink", "                // itemStack.shrink(1);\n");
        source.replace("before LivingEntity/checkTotemDeathProtection(DamageSource)/not_equal_to [2/3]", "after LivingEntity/checkTotemDeathProtection(DamageSource)/player", """
                final org.bukkit.inventory.EquipmentSlot handSlot = (usedHand != null) ? org.bukkit.craftbukkit.CraftEquipmentSlot.getHand(usedHand) : null;
                final EntityResurrectEvent event = new EntityResurrectEvent(this.getBukkitEntity(), handSlot);
                event.setCancelled(protectionItem == null);
                this.level().getCraftServer().getPluginManager().callEvent(event);
                if (event.isCancelled()) {
                    // Set death protection to null as the event was cancelled. Prevent any attempt at resurrection.
                    protection = null;
                } else {
                    if (!itemStack.isEmpty() && protectionItem != null) { // Paper - only reduce item if actual totem was found
                        itemStack.shrink(1);
                    }
                    // Paper start - fix NPE when pre-cancelled EntityResurrectEvent is uncancelled
                    // restore the previous behavior in that case by defaulting to vanilla's totem of undying effect
                    if (protection == null) {
                        protection = DeathProtection.TOTEM_OF_UNDYING;
                    }
                    // Paper end - fix NPE when pre-cancelled EntityResurrectEvent is uncancelled
                    if (protectionItem != null && this instanceof final ServerPlayer player) {
                        // CraftBukkit end
        """);
        source.insert("before LivingEntity/die(DamageSource)", """
            public List<Runnable> postDeathEventTasks = new java.util.ArrayList<>(); // Paper - after death event and death (no revive as converted entity in killedEntity)

        """);
        source.insert("before LivingEntity/die(DamageSource)/not_equal_to", "            Runnable afterEvent = () -> { // Paper\n");
        if (source.version().equals("26.3")) {
            source.replace("LivingEntity/die(DamageSource)/call info", """
                            if (org.spigotmc.SpigotConfig.logNamedDeaths) LOGGER.info("Named entity {} died: {}", this, this.getCombatTracker().getDeathMessage().getString()); // Spigot
            """);
        } else {
            source.replace("LivingEntity/die(DamageSource)/call info", """
                            if (io.papermc.paper.configuration.GlobalConfiguration.get().logging.namedLivingEntityDeaths) LOGGER.info("Named entity {} died: {}", this, this.getCombatTracker().getDeathMessage().getString()); // Spigot
            """);
        }
        source.insert("before LivingEntity/die(DamageSource)/instance_of", "            }; // Paper\n");
        source.insert("before LivingEntity/die(DamageSource)/call killedEntity", """
                        // Paper start
                        this.deathDropItems = new java.util.ArrayList<>();
                        if (sourceEntity != null) {
                            sourceEntity.killedEntityPreEvent(serverLevel, this, source); // safe to ignore the boolean if always true
                        }
                        this.dropAllDeathLoot(serverLevel, source);
                        org.bukkit.event.entity.EntityDeathEvent deathEvent = CraftEventFactory.callEntityDeathEvent(serverLevel, this, source, this.deathDropItems, true);
                        this.deathDropItems = null;
                        if (deathEvent.isCancelled()) {
                            this.dead = false;
                            this.postDeathEventTasks.clear();
                            this.setHealth((float) deathEvent.getReviveHealth());
                            return;
                        }

                        afterEvent.run();
                        // Paper end

        """);
        source.replace("LivingEntity/die(DamageSource)/call dropAllDeathLoot", "                    this.postDeathEventTasks.forEach(Runnable::run); // Paper\n");
        source.insert("before LivingEntity/die(DamageSource)/call broadcastEntityEvent", "                this.postDeathEventTasks.clear(); // Paper\n");
        source.replace("before LivingEntity/createWitherRose(LivingEntity)/call setBlockAndUpdate", "after LivingEntity/createWitherRose(LivingEntity)/assignment", """
                                var6 = CraftEventFactory.handleBlockFormEvent(this.level(), pos, state, Block.UPDATE_ALL, this); // CraftBukkit - call EntityBlockFormEvent for Wither Rose
        """);
        source.insert("before LivingEntity/createWitherRose(LivingEntity)/call addFreshEntity", """
                            // CraftBukkit start
                            org.bukkit.event.entity.EntityDropItemEvent event = new org.bukkit.event.entity.EntityDropItemEvent(this.getBukkitEntity(), (org.bukkit.entity.Item) itemEntity.getBukkitEntity());
                            if (!event.callEvent()) {
                                return;
                            }
                            // CraftBukkit end
        """);
        source.replace("LivingEntity/dropAllDeathLoot(ServerLevel, DamageSource)/call getEntity", """
                this.postDeathEventTasks.add(() -> this.dropExperience(level, source.getEntity())); // Paper
        """);
        source.replace("LivingEntity/dropExperience(ServerLevel, Entity)/level", """
            public int getExpReward(final ServerLevel level, final @Nullable Entity killer) { // CraftBukkit
        """);
        source.replace("LivingEntity/dropExperience(ServerLevel, Entity)/call award", "            return this.getExperienceReward(level, killer); // CraftBukkit\n");
        source.insert("after LivingEntity/dropExperience(ServerLevel, Entity)/if", """
                return 0; // CraftBukkit
            }

            protected void dropExperience(ServerLevel level, @Nullable Entity entity) {
                // CraftBukkit start - Update getExpReward() above if the removed if() changes!
                if (!(this instanceof net.minecraft.world.entity.boss.enderdragon.EnderDragon)) { // CraftBukkit - SPIGOT-2420: Special case ender dragon will drop the xp over time
                    ExperienceOrb.awardWithDirection(level, this.position(), Vec3.ZERO, this.expToDrop, this instanceof ServerPlayer ? org.bukkit.entity.ExperienceOrb.SpawnReason.PLAYER_DEATH : org.bukkit.entity.ExperienceOrb.SpawnReason.ENTITY_DEATH, entity, this); // Paper
                    this.expToDrop = 0;
                }
                // CraftBukkit end
        """);
        source.insert("before LivingEntity/knockback(double, double, double, DamageSource, float, boolean)/call getAttributeValue", """
                // CraftBukkit start - EntityKnockbackEvent
                this.knockback(power, xd, zd, source, damage, comesFromEffect, null, io.papermc.paper.event.entity.EntityKnockbackEvent.Cause.UNKNOWN); // Paper - knockback events
            }

            public void knockback(double power, double xd, double zd, final DamageSource source, final float damage, final boolean comesFromEffect, @Nullable Entity attacker, io.papermc.paper.event.entity.EntityKnockbackEvent.Cause eventCause) { // Paper - knockback events
        """);
        source.replace("before LivingEntity/knockback(double, double, double, DamageSource, float, boolean)/less_than_equal", "after LivingEntity/knockback(double, double, double, DamageSource, float, boolean)/access needsSync", """
                if (true || !(power <= 0.0)) { // CraftBukkit - Call event even when force is 0
                    // this.needsSync = true; // Paper - moved down
        """);
        source.replace("LivingEntity/knockback(double, double, double, DamageSource, float, boolean)/access setDeltaMovement", """
                    Vec3 targetMovement = new Vec3( // Paper - knockback events
        """);
        source.insert("after LivingEntity/knockback(double, double, double, DamageSource, float, boolean)/call setDeltaMovement", """
                    // Paper start - knockback events
                    Vec3 knockback = targetMovement.subtract(deltaMovement);
                    io.papermc.paper.event.entity.EntityKnockbackEvent event = CraftEventFactory.callEntityKnockbackEvent(this.getBukkitEntity(), attacker, attacker, eventCause, power, knockback);
                    if (event.isCancelled()) {
                        return;
                    }

                    this.needsSync = true;
                    this.setDeltaMovement(deltaMovement.add(event.getKnockback().getX(), event.getKnockback().getY(), event.getKnockback().getZ()));
                    // Paper end - knockback events
        """);
        source.replace("LivingEntity/knockback(double, double, double, DamageSource, float)/call knockback", """
                // Paper start - knockback events
                this.knockback(power, xd, zd, source, damage, null, io.papermc.paper.event.entity.EntityKnockbackEvent.Cause.UNKNOWN);
            }

            public void knockback(double power, double xd, double zd, final DamageSource source, final float damage, @Nullable Entity attacker, io.papermc.paper.event.entity.EntityKnockbackEvent.Cause eventCause) {
                this.knockback(power, xd, zd, source, damage, false, attacker, eventCause);
                // Paper end - knockback events
        """);
        source.insert("after LivingEntity/skipDropExperience()/use this", "        this.expToDrop = 0; // Paper\n");
        source.replace("LivingEntity/isAlive()/call isRemoved", """
                return !this.isRemoved() && this.getHealth() > 0.0F && !this.dead; // Paper - Check this.dead
        """);
        source.insert("after LivingEntity/causeFallDamage(double, float, DamageSource)/greater_than", """
                    // CraftBukkit start
                    if (!this.hurtServer((ServerLevel)this.level(), damageSource, (float)dmg)) {
                        return true;
                    }
                    // CraftBukkit end
        """);
        source.replace("LivingEntity/causeFallDamage(double, float, DamageSource)/call hurt", """
                    // this.hurt(damageSource, dmg); // CraftBukkit - moved up
        """);
        source.replace("LivingEntity/getDamageAfterArmorAbsorb(DamageSource, float)/call hurtArmor", """
                    // this.hurtArmor(damageSource, damage); // CraftBukkit - actuallyHurt(DamageSource, float, EntityDamageEvent) for damage handling
        """);
        source.replace("LivingEntity/getDamageAfterMagicAbsorb(DamageSource, float)/call hasEffect", """
                // CraftBukkit - Moved to handleEntityDamage(DamageSource, float)
                if (false && this.hasEffect(MobEffects.RESISTANCE) && !damageSource.is(DamageTypeTags.BYPASSES_RESISTANCE)) {
        """);
        source.replace("LivingEntity/actuallyHurt(ServerLevel, DamageSource, float)/dmg", """
            // CraftBukkit start
            private EntityDamageEvent handleEntityDamage(final DamageSource damagesource, float damage, final float invulnerabilityRelatedLastDamage) { // Paper - fix invulnerability reduction in EntityDamageEvent
                float originalDamage = damage;
                // Paper start - fix invulnerability reduction in EntityDamageEvent
                final com.google.common.base.Function<Double, Double> invulnerabilityReductionEquation = mod -> {
                    if (invulnerabilityRelatedLastDamage == 0) return 0.0; // no last damage, no reduction
                    // last damage existed, this means the reduction *technically* is (new damage - last damage).
                    // If the event damage was changed to something less than invul damage, hard lock it at 0.
                    //
                    // Cast the passed in double down to a float as double -> float -> double is lossy.
                    // If last damage is a (float) 3.2 (since the events use doubles), we cannot compare
                    // the new damage value of this damage instance by upcasting it again to a double as 3.2 != (double) (float) 3.2.
                    if (mod.floatValue() < invulnerabilityRelatedLastDamage) return 0.0;
                    return (double) -invulnerabilityRelatedLastDamage;
                };
                final float originalInvulnerabilityReduction = invulnerabilityReductionEquation.apply((double) damage).floatValue();
                damage += originalInvulnerabilityReduction;
                // Paper end - fix invulnerability reduction in EntityDamageEvent

                com.google.common.base.Function<Double, Double> freezing = mod -> {
                    if (damagesource.is(DamageTypeTags.IS_FREEZING) && LivingEntity.this.is(EntityTypeTags.FREEZE_HURTS_EXTRA_TYPES)) {
                        return -(mod - mod * 5.0F);
                    }
                    return -0.0;
                };
                float freezingModifier = freezing.apply((double) damage).floatValue();
                damage += freezingModifier;

                com.google.common.base.Function<Double, Double> hardHat = mod -> {
                    if (damagesource.is(DamageTypeTags.DAMAGES_HELMET) && !LivingEntity.this.getItemBySlot(EquipmentSlot.HEAD).isEmpty()) {
                        return -(mod - mod * 0.75F);
                    }
                    return -0.0;
                };
                float hardHatModifier = hardHat.apply((double) damage).floatValue();
                damage += hardHatModifier;

                com.google.common.base.Function<Double, Double> blocking = mod -> {
                    if (!LivingEntity.this.canBlockAttack(damagesource, mod.floatValue())) {
                        return 0D;
                    }
                    return (double) -LivingEntity.this.resolveBlockedDamage(damagesource, mod.floatValue());
                };
                float blockingModifier = blocking.apply((double) damage).floatValue();
                damage += blockingModifier;

                com.google.common.base.Function<Double, Double> armor = mod -> -(mod - LivingEntity.this.getDamageAfterArmorAbsorb(damagesource, mod.floatValue()));
                float armorModifier = armor.apply((double) damage).floatValue();
                damage += armorModifier;

                com.google.common.base.Function<Double, Double> resistance = mod -> {
                    if (!damagesource.is(DamageTypeTags.BYPASSES_EFFECTS) && LivingEntity.this.hasEffect(MobEffects.RESISTANCE) && !damagesource.is(DamageTypeTags.BYPASSES_RESISTANCE)) {
                        int absorbValue = (LivingEntity.this.getEffect(net.minecraft.world.effect.MobEffects.RESISTANCE).getAmplifier() + 1) * 5;
                        int absorb = 25 - absorbValue;
                        float v = mod.floatValue() * (float) absorb;

                        return -(mod - Math.max(v / 25.0F, 0.0F));
                    }
                    return -0.0;
                };
                float resistanceModifier = resistance.apply((double) damage).floatValue();
                damage += resistanceModifier;

                com.google.common.base.Function<Double, Double> magic = mod -> -(mod - LivingEntity.this.getDamageAfterMagicAbsorb(damagesource, mod.floatValue()));
                float magicModifier = magic.apply((double) damage).floatValue();
                damage += magicModifier;

                com.google.common.base.Function<Double, Double> absorption = mod -> -(Math.max(mod - Math.max(mod - LivingEntity.this.getAbsorptionAmount(), 0.0F), 0.0F));
                float absorptionModifier = absorption.apply((double) damage).floatValue();

                // Paper start - fix invulnerability reduction in EntityDamageEvent
                return CraftEventFactory.handleLivingEntityDamageEvent(this, damagesource, originalDamage, freezingModifier, hardHatModifier, blockingModifier, armorModifier, resistanceModifier, magicModifier, absorptionModifier, freezing, hardHat, blocking, armor, resistance, magic, absorption, (damageModifierDoubleMap, damageModifierFunctionMap) -> {
                    damageModifierFunctionMap.put(DamageModifier.INVULNERABILITY_REDUCTION, invulnerabilityReductionEquation);
                    damageModifierDoubleMap.put(DamageModifier.INVULNERABILITY_REDUCTION, (double) originalInvulnerabilityReduction);
                });
                // Paper end - fix invulnerability reduction in EntityDamageEvent
            }

            protected boolean actuallyHurt(ServerLevel level, final DamageSource source, float dmg, final EntityDamageEvent event) { // void -> boolean, add final
        """);
        source.replace("before LivingEntity/actuallyHurt(ServerLevel, DamageSource, float)/call getDamageAfterArmorAbsorb", "after LivingEntity/actuallyHurt(ServerLevel, DamageSource, float)/absorbedDamage", """
                    if (event.isCancelled()) {
                        return false;
                    }
                    float originalDamage = (float)event.getDamage();

                    // Resistance
                    if (event.getDamage(DamageModifier.RESISTANCE) < 0) {
                        float damageResisted = (float)-event.getDamage(DamageModifier.RESISTANCE);
                        if (damageResisted > 0.0F && damageResisted < 3.4028235E37F) {
                            if (this instanceof ServerPlayer) {
                                ((ServerPlayer)this).awardStat(Stats.DAMAGE_RESISTED, Math.round(damageResisted * 10.0F));
                            } else if (source.getEntity() instanceof ServerPlayer) {
                                ((ServerPlayer)source.getEntity()).awardStat(Stats.DAMAGE_DEALT_RESISTED, Math.round(damageResisted * 10.0F));
                            }
                        }
                    }

                    // Apply damage to helmet
                    if (source.is(DamageTypeTags.DAMAGES_HELMET) && !this.getItemBySlot(EquipmentSlot.HEAD).isEmpty()) {
                        float helmetDamage = originalDamage;
                        helmetDamage += (float)event.getDamage(DamageModifier.INVULNERABILITY_REDUCTION);
                        helmetDamage += (float)event.getDamage(DamageModifier.BLOCKING);
                        helmetDamage += (float)event.getDamage(DamageModifier.FREEZING);
                        this.hurtHelmet(source, helmetDamage);
                    }

                    // Apply damage to armor
                    if (!source.is(DamageTypeTags.BYPASSES_ARMOR)) {
                        float armorDamage = originalDamage;
                        armorDamage += (float)event.getDamage(DamageModifier.INVULNERABILITY_REDUCTION);
                        armorDamage += (float)event.getDamage(DamageModifier.BLOCKING);
                        armorDamage += (float)event.getDamage(DamageModifier.FREEZING);
                        armorDamage += (float)event.getDamage(DamageModifier.HARD_HAT);
                        this.hurtArmor(source, armorDamage);
                    }

                    // Apply blocking code
                    if (event.getDamage(DamageModifier.BLOCKING) < 0) {
                        this.blockingItemEffects(level, source, originalDamage, (float)-event.getDamage(DamageModifier.BLOCKING));
                    }

                    boolean human = this instanceof net.minecraft.world.entity.player.Player;
                    float absorptionModifier = (float)-event.getDamage(DamageModifier.ABSORPTION);
                    this.setAbsorptionAmount(Math.max(this.getAbsorptionAmount() - absorptionModifier, 0.0F));
                    float absorbedDamage = absorptionModifier;

                    if (absorbedDamage > 0.0F && absorbedDamage < 3.4028235E37F && this instanceof Player player) {
                        player.awardStat(Stats.DAMAGE_ABSORBED, Math.round(absorbedDamage * 10.0F));
                    }
                    // CraftBukkit end
        """);
        source.replace("LivingEntity/actuallyHurt(ServerLevel, DamageSource, float)/not_equal_to", """
                    // CraftBukkit start
                    if (dmg > 0.0F || !human) {
                        if (human) {
                            // PAIL: Be sure to drag all this code from the Player subclass each update.
                            ((net.minecraft.world.entity.player.Player)this).causeFoodExhaustion(source.getFoodExhaustion(), org.bukkit.event.entity.EntityExhaustionEvent.ExhaustionReason.DAMAGED); // CraftBukkit - EntityExhaustionEvent
                            if (dmg < 3.4028235E37F) {
                                ((net.minecraft.world.entity.player.Player)this).awardStat(Stats.DAMAGE_TAKEN, Math.round(dmg * 10.0F));
                            }
                        }
                        // CraftBukkit end
        """);
        source.insert("after LivingEntity/actuallyHurt(ServerLevel, DamageSource, float)/call setHealth", """
                        // CraftBukkit start
                        if (!human) {
        """);
        source.insert("before LivingEntity/actuallyHurt(ServerLevel, DamageSource, float)/call gameEvent", "                }\n");
        source.insert("after LivingEntity/actuallyHurt(ServerLevel, DamageSource, float)/call gameEvent", """
                        return true;
                    } else {
                        // Duplicate triggers if blocking
                        if (event.getDamage(DamageModifier.BLOCKING) < 0) {
                            if (this instanceof ServerPlayer serverPlayer) {
                                CriteriaTriggers.ENTITY_HURT_PLAYER.trigger(serverPlayer, source, originalDamage, dmg, true); // Paper - fix taken/dealt param order
                                float damageBlocked = (float)-event.getDamage(DamageModifier.BLOCKING);
                                if (damageBlocked > 0.0F && damageBlocked < 3.4028235E37F) {
                                    serverPlayer.awardStat(Stats.DAMAGE_BLOCKED_BY_SHIELD, Math.round(damageBlocked * 10.0F));
                                }
                            }

                            if (source.getEntity() instanceof ServerPlayer sourcePlayer) {
                                CriteriaTriggers.PLAYER_HURT_ENTITY.trigger(sourcePlayer, this, source, originalDamage, dmg, true); // Paper - fix taken/dealt param order
                            }

                            return !io.papermc.paper.configuration.GlobalConfiguration.get().unsupportedSettings.skipVanillaDamageTickWhenShieldBlocked; // Paper - this should always return true, however expose an unsupported setting to flip this to false to enable "shield stunning".
                        } else {
                            return true; // Paper - return false ONLY if event was cancelled
                        }
                        // CraftBukkit end
        """);
        source.insert("tail LivingEntity/actuallyHurt(ServerLevel, DamageSource, float)", """
                return true; // CraftBukkit // Paper - return false ONLY if event was cancelled
        """);
        source.replace("LivingEntity/setArrowCount(int)/call set", """
                // CraftBukkit start
                this.setArrowCount(count, false);
            }

            public final void setArrowCount(final int count, final boolean reset) {
                org.bukkit.event.entity.ArrowBodyCountChangeEvent event = CraftEventFactory.callArrowBodyCountChangeEvent(this, this.getArrowCount(), count, reset);
                if (event.isCancelled()) {
                    return;
                }
                this.entityData.set(DATA_ARROW_COUNT_ID, event.getNewAmount());
                // CraftBukkit end
        """);
        source.replace("LivingEntity/handleDamageEvent(DamageSource)/access damageCooldownTime", """
                this.damageCooldownTime = this.invulnerableDuration; // Paper - configurable invulnerable duration
        """);
        source.replace("LivingEntity/onBelowWorld()/call hurt", """
                this.hurt(this.damageSources().fellOutOfWorld(), this.level().getWorld().getVoidDamageAmount()); // Paper - use configured void damage amount
        """);
        source.replace("LivingEntity/setItemSlot(EquipmentSlot, ItemStack)/call set", """
                // Paper start
                this.setItemSlot(slot, itemStack, false);
            }

            public void setItemSlot(final EquipmentSlot slot, final ItemStack itemStack, final boolean silent) {
                this.onEquipItem(slot, this.equipment.set(slot, itemStack), itemStack, silent);
                // Paper end
        """);
        source.insert("before LivingEntity/jumpFromGround()", "    protected long lastJumpTime = 0L; // Paper - Prevent excessive velocity through repeated crits\n");
        source.insert("before LivingEntity/jumpFromGround()/call max", """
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
        source.insert("before LivingEntity/jumpFromGround()/call sin", "                if (canCrit) // Paper - Prevent excessive velocity through repeated crits\n");
        source.insert("after LivingEntity/stopFallFlying()/modifiers", """
                if (!org.bukkit.craftbukkit.event.CraftEventFactory.callToggleGlideEvent(this, false).isCancelled()) { // Paper
        """);
        source.insert("tail LivingEntity/stopFallFlying()", "        } // Paper\n");
        source.replace("LivingEntity/causeExtraKnockback(Entity, float, Vec3, DamageSource, float, boolean)/call sin", """
                        knockback, Mth.sin(this.getYRot() * Mth.DEG_TO_RAD), -Mth.cos(this.getYRot() * Mth.DEG_TO_RAD), damageSource, damage, comesFromEffect, this, io.papermc.paper.event.entity.EntityKnockbackEvent.Cause.ENTITY_ATTACK  // Paper - knockback events
        """);
        source.insert("before LivingEntity/tick()", """
            // Paper start - EAR 2
            @Override
            public void inactiveTick() {
                super.inactiveTick();
                ++this.noActionTime; // Above all the floats
            }
            // Paper end - EAR 2

        """);
        if (source.version().equals("26.3")) {
            source.replace("LivingEntity/tick()/while_loop [1/8]", """
                    // Paper start - stop large pitch and yaw changes from crashing the server
                    this.yRotO += Math.round((this.getYRot() - this.yRotO) / 360.0F) * 360.0F;
            """);
            source.replace("LivingEntity/tick()/while_loop [2/8]", "        this.yBodyRotO += Math.round((this.yBodyRot - this.yBodyRotO) / 360.0F) * 360.0F;\n");
            source.replace("LivingEntity/tick()/while_loop [3/8]", "        this.xRotO += Math.round((this.getXRot() - this.xRotO) / 360.0F) * 360.0F;\n");
            source.replace("before LivingEntity/tick()/minus [13/17]", "after LivingEntity/tick()/while_loop [8/8]", """
                    this.yHeadRotO += Math.round((this.yHeadRot - this.yHeadRotO) / 360.0F) * 360.0F;
                    // Paper end - stop large pitch and yaw changes from crashing the server
            """);
        } else {
            source.replace("before LivingEntity/tick()/call getYRot [3/4]", "after LivingEntity/tick()/while_loop [3/8]", """
                    // Paper start - stop large pitch and yaw changes from crashing the server
                    this.yRotO += Math.round((this.getYRot() - this.yRotO) / 360.0F) * 360.0F;
            """);
            source.replace("LivingEntity/tick()/while_loop [4/8]", "        this.yBodyRotO += Math.round((this.yBodyRot - this.yBodyRotO) / 360.0F) * 360.0F;\n");
            source.replace("LivingEntity/tick()/while_loop [5/8]", "        this.xRotO += Math.round((this.getXRot() - this.xRotO) / 360.0F) * 360.0F;\n");
            source.replace("before LivingEntity/tick()/call getXRot [2/2]", "after LivingEntity/tick()/while_loop [8/8]", """
                    this.yHeadRotO += Math.round((this.yHeadRot - this.yHeadRotO) / 360.0F) * 360.0F;
                    // Paper end - stop large pitch and yaw changes from crashing the server
            """);
        }
        source.insert("after LivingEntity/onAttack()/modifiers", """
                // Paper start
                this.onAttack(null);
            }
            public void onAttack(Entity entity) {
                // Paper end
        """);
        source.insert("after LivingEntity/collectEquipmentChanges(Map<EquipmentSlot, ItemStack>)/changedItems", """
                // Paper start - EntityEquipmentChangedEvent
                record EquipmentChangeImpl(org.bukkit.inventory.ItemStack oldItem, org.bukkit.inventory.ItemStack newItem) implements io.papermc.paper.event.entity.EntityEquipmentChangedEvent.EquipmentChange {
                    @Override
                    public org.bukkit.inventory.ItemStack oldItem() {
                        return this.oldItem.clone();
                    }

                    @Override
                    public org.bukkit.inventory.ItemStack newItem() {
                        return this.newItem.clone();
                    }
                }
                Map<org.bukkit.inventory.EquipmentSlot, io.papermc.paper.event.entity.EntityEquipmentChangedEvent.EquipmentChange> equipmentChanges = null;
                // Paper end - EntityEquipmentChangedEvent
        """);
        source.insert("before LivingEntity/collectEquipmentChanges(Map<EquipmentSlot, ItemStack>)/equal_to", """
                        // Paper start - EntityEquipmentChangedEvent, PlayerArmorChangeEvent
                        final org.bukkit.inventory.ItemStack oldItem = CraftItemStack.asBukkitCopy(previous);
                        final org.bukkit.inventory.ItemStack newItem = CraftItemStack.asBukkitCopy(current);
                        if (this instanceof ServerPlayer && slot.getType() == EquipmentSlot.Type.HUMANOID_ARMOR) {
                            new com.destroystokyo.paper.event.player.PlayerArmorChangeEvent((org.bukkit.entity.Player)this.getBukkitEntity(), com.destroystokyo.paper.event.player.PlayerArmorChangeEvent.SlotType.valueOf(slot.name()), oldItem, newItem).callEvent();
                        }
                        // Paper end - EntityEquipmentChangedEvent, PlayerArmorChangeEvent
        """);
        if (source.version().equals("26.3")) {
            source.insert("after LivingEntity/collectEquipmentChanges(Map<EquipmentSlot, ItemStack>)/call newEnumMap", """
                                equipmentChanges = Maps.newEnumMap(org.bukkit.inventory.EquipmentSlot.class); // Paper - EntityEquipmentChangedEvent
            """);
        } else {
            source.insert("after LivingEntity/collectEquipmentChanges(Map<EquipmentSlot, ItemStack>)/new EnumMap<>", """
                                equipmentChanges = new EnumMap<>(org.bukkit.inventory.EquipmentSlot.class); // Paper - EntityEquipmentChangedEvent
            """);
        }
        source.insert("before LivingEntity/collectEquipmentChanges(Map<EquipmentSlot, ItemStack>)/call getAttributes", """
                        equipmentChanges.put(org.bukkit.craftbukkit.CraftEquipmentSlot.getSlot(slot), new EquipmentChangeImpl(oldItem, newItem)); // Paper - EntityEquipmentChangedEvent
        """);
        source.insert("after LivingEntity/collectEquipmentChanges(Map<EquipmentSlot, ItemStack>)/enhanced_for_loop [2/2]", """

                    new io.papermc.paper.event.entity.EntityEquipmentChangedEvent(this.getBukkitEntity(), equipmentChanges).callEvent(); // Paper - EntityEquipmentChangedEvent
        """);
        source.replace("LivingEntity/updatePlayersWithNewEquipment(ServerLevel, List<Pair<EquipmentSlot, ItemStack>>)/call getId", """
                level.getChunkSource().sendToTrackingPlayers(this, new ClientboundSetEquipmentPacket(this.getId(), itemsToSend, true)); // Paper - data sanitization
        """);
        if (source.version().equals("26.3")) {
            source.insert("before LivingEntity/aiStep()/call jumpFromGround", """
                                    if (new com.destroystokyo.paper.event.entity.EntityJumpEvent(this.getBukkitEntity()).callEvent()) { // Paper - Entity Jump API
            """);
            source.insert("after LivingEntity/aiStep()/use this [29/59]", """
                                    } else { this.setJumping(false); } // Paper - Entity Jump API; setJumping(false) stops a potential loop
            """);
            source.replace("LivingEntity/aiStep()/access isInPowderSnow", """
                        if ((!this.isInPowderSnow || !this.canFreeze()) && !this.freezeLocked) { // Paper - Freeze Tick Lock API
            """);
        } else {
            source.insert("before LivingEntity/aiStep()/call jumpFromGround", """
                            if (new com.destroystokyo.paper.event.entity.EntityJumpEvent(this.getBukkitEntity()).callEvent()) { // Paper - Entity Jump API
            """);
            source.insert("after LivingEntity/aiStep()/use this [24/52]", """
                            } else { this.setJumping(false); } // Paper - Entity Jump API; setJumping(false) stops a potential loop
            """);
            source.replace("LivingEntity/aiStep()/call max", """
                            if (!this.freezeLocked) this.setTicksFrozen(Math.max(0, this.getTicksFrozen() - 2)); // Paper - Freeze Tick Lock API
            """);
        }
        source.insert("before LivingEntity/aiStep()/call isInWaterOrRain", """
                // Paper start - Add EntityMoveEvent
                if (((ServerLevel) this.level()).hasEntityMoveEvent && !(this instanceof Player)) {
                    if (this.xo != this.getX() || this.yo != this.getY() || this.zo != this.getZ() || this.yRotO != this.getYRot() || this.xRotO != this.getXRot()) {
                        Location from = new Location(this.level().getWorld(), this.xo, this.yo, this.zo, this.yRotO, this.xRotO);
                        Location to = new Location(this.level().getWorld(), this.getX(), this.getY(), this.getZ(), this.getYRot(), this.getXRot());
                        io.papermc.paper.event.entity.EntityMoveEvent event = new io.papermc.paper.event.entity.EntityMoveEvent(this.getBukkitEntity(), from, to.clone());
                        if (!event.callEvent()) {
                            this.absSnapTo(from.getX(), from.getY(), from.getZ(), from.getYaw(), from.getPitch());
                        } else if (!to.equals(event.getTo())) {
                            this.absSnapTo(event.getTo().getX(), event.getTo().getY(), event.getTo().getZ(), event.getTo().getYaw(), event.getTo().getPitch());
                        }
                    }
                }
                // Paper end - Add EntityMoveEvent
        """);
        source.insert("before LivingEntity/updateFallFlying()/call setSharedFlag", """
                        if (this.getSharedFlag(Entity.FLAG_FALL_FLYING) && !CraftEventFactory.callToggleGlideEvent(this, false).isCancelled()) // CraftBukkit
        """);
        source.insert("before LivingEntity/pushEntities()/call getBoundingBox", """
                // Paper start - don't run getEntities if we're not going to use its result
                if (!this.isPushable()) {
                    return;
                }

                net.minecraft.world.scores.Team team = this.getTeam();
                if (team != null && team.getCollisionRule() == net.minecraft.world.scores.Team.CollisionRule.NEVER) {
                    return;
                }

                int maxCramming = ((ServerLevel) this.level()).getGameRules().get(GameRules.MAX_ENTITY_CRAMMING);
                if (maxCramming <= 0 && this.level().paperConfig().collisions.maxEntityCollisions <= 0) {
                    return;
                }
                // Paper end - don't run getEntities if we're not going to use its result
        """);
        source.replace("LivingEntity/pushEntities()/call get", "                // Paper - don't run getEntities if we're not going to use its result; moved up\n");
        source.insert("before LivingEntity/pushEntities()/entity [2/2]", """
                    // Paper start - Cap entity collisions
                    this.numCollisions = Math.max(0, this.numCollisions - this.level().paperConfig().collisions.maxEntityCollisions);
        """);
        source.insert("before LivingEntity/pushEntities()/call doPush", """
                        if (this.numCollisions >= this.level().paperConfig().collisions.maxEntityCollisions) {
                            break;
                        }

                        entity.numCollisions++;
                        this.numCollisions++;
                        // Paper end - Cap entity collisions
        """);
        source.insert("before LivingEntity/checkAutoSpinAttack(AABB, AABB)/call isEmpty", """
                int skippedAttackedEntitiesCounter = 0; // Paper - entity attempt spin attack event / hidden entities - count entities that are retroactively not part of the list
        """);
        source.insert("before LivingEntity/checkAutoSpinAttack(AABB, AABB)/instance_of", """
                        // Paper start - entity attempt spin attack event / hidden entities - skip hidden entities
                        if (this instanceof final ServerPlayer serverPlayer && !serverPlayer.getBukkitEntity().canSee(entity.getBukkitEntity())) {
                            ++skippedAttackedEntitiesCounter;
                            continue;
                        }
                        // Paper end - entity attempt spin attack event / hidden entities - skip hidden entities
        """);
        source.insert("before LivingEntity/checkAutoSpinAttack(AABB, AABB)/call doAutoAttackOnTouch", """
                            // Paper start - entity attempt spin attack event / hidden entities - skip hidden entities
                            if (!new io.papermc.paper.event.entity.EntityAttemptSpinAttackEvent(
                                this.getBukkitEntity(),
                                livingEntity.getBukkitEntity()
                            ).callEvent()) {
                                ++skippedAttackedEntitiesCounter;
                                continue;
                            }
                            // Paper end - entity attempt spin attack event / hidden entities - skip hidden entities
        """);
        source.replace("LivingEntity/checkAutoSpinAttack(AABB, AABB)/access horizontalCollision", """
                } if (this.horizontalCollision && skippedAttackedEntitiesCounter == entities.size()) { // Paper - entity attempt spin attack event - only check if above list was either empty (size is 0, counter is 0 because of it) or filled completely with skipped entities.
        """);
        source.replace("LivingEntity/stopRiding()/primitive_type", """
            public void stopRiding(final boolean suppressCancellation) { // Paper - Force entity dismount during teleportation
        """);
        source.replace("before LivingEntity/stopRiding()/call stopRiding", "after LivingEntity/stopRiding()/call level", """
                super.stopRiding(suppressCancellation); // Paper - Force entity dismount during teleportation
                if (oldVehicle != null && oldVehicle != this.getVehicle() && !this.level().isClientSide() && oldVehicle.valid) { // Paper - don't process on world gen
        """);
        source.replace("LivingEntity/onItemPickup(ItemEntity)/call getOwner", """
                if (EntityReference.getEntity(entity.thrower, this.level()::getGlobalPlayerByUUID, Entity.class) instanceof ServerPlayer serverPlayer) { // Paper - check global player list where appropriate
        """);
        source.replace("LivingEntity/take(Entity, int)/call getId", """
                        .sendToTrackingPlayersAndSelf(entity, new ClientboundTakeItemEntityPacket(entity.getId(), this.getId(), orgCount)); // Paper - broadcast with collector as source
        """);
        source.replace("LivingEntity/hasLineOfSight(Entity, ClipContext.Block, ClipContext.Fluid, double)/call distanceTo", """
                // Paper - diff on change - used in CraftLivingEntity#hasLineOfSight(Location) and CraftWorld#lineOfSightExists
                return !(to.distanceToSqr(from) > Mth.square(128.0)) // Paper - Perf: Use distance squared
        """);
        source.replace("LivingEntity/isPickable()/call isRemoved", "        return !this.isRemoved() && this.collides; // CraftBukkit\n");
        source.insert("before LivingEntity/isPushable()/call level", """
                // Paper start - Climbing should not bypass cramming gamerule
                return this.isCollidable(this.level().paperConfig().collisions.fixClimbingBypassingCrammingRule);
            }

            @Override
            public boolean isCollidable(boolean ignoreClimbing) {
                // Paper end - Climbing should not bypass cramming gamerule
        """);
        source.replace("LivingEntity/isPushable()/call onClimbable", """
                    && this.collides // Paper - setCollidable API
                    && (ignoreClimbing || !this.onClimbable()); // Paper - Climbing should not bypass cramming gamerule
        """);
        source.insert("before LivingEntity/getYHeadRot()", """
            // CraftBukkit start - collidable API
            @Override
            public boolean canCollideWithBukkit(Entity entity) {
                return this.isPushable() && this.collides != this.collidableExemptions.contains(entity.getUUID());
            }
            // CraftBukkit end

        """);
        if (source.version().equals("26.3")) {
            source.replace("LivingEntity/setAbsorptionAmount(float)/call clamp", """
                    this.internalSetAbsorptionAmount(!Float.isNaN(absorptionAmount) ? Mth.clamp(absorptionAmount, 0.0F, this.getMaxAbsorption()) : 0.0F); // Paper - Check for NaN
            """);
        } else {
            source.replace("LivingEntity/setAbsorptionAmount(float)/call clamp", """
                    this.internalSetAbsorptionAmount(!Float.isNaN(absorptionAmount) ? Math.clamp(absorptionAmount, 0.0F, this.getMaxAbsorption()) : 0.0F); // Paper - Check for NaN
            """);
        }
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
        source.replace("LivingEntity/updateUsingItem(ItemStack)/call isClientSide", """
                // Paper start - lag compensate eating
                // we add 1 to the expected time to avoid lag compensating when we should not
                final boolean shouldLagCompensate = this.useItem.has(DataComponents.FOOD) && this.eatStartTime != -1 && (System.nanoTime() - this.eatStartTime) > ((1L + this.totalEatTimeTicks) * 50L * (1000L * 1000L));
                if ((--this.useItemRemaining == 0 || shouldLagCompensate) && !this.level().isClientSide() && !useItem.useOnRelease()) {
                    this.useItemRemaining = 0;
                    // Paper end - lag compensate eating
        """);
        source.insert("before LivingEntity/startUsingItem(InteractionHand)/call getItemInHand", """
                // Paper start - Prevent consuming the wrong itemstack
                this.startUsingItem(hand, false);
            }

            public void startUsingItem(final InteractionHand hand, final boolean forceUpdate) {
                // Paper end - Prevent consuming the wrong itemstack
        """);
        source.replace("LivingEntity/startUsingItem(InteractionHand)/call isEmpty", """
                if ((!itemStack.isEmpty() && !this.isUsingItem()) || forceUpdate) { // Paper - Prevent consuming the wrong itemstack
        """);
        source.replace("LivingEntity/startUsingItem(InteractionHand)/call getUseDuration", """
                    // Paper start - lag compensate eating
                    this.useItemRemaining = this.totalEatTimeTicks = itemStack.getUseDuration(this);
                    this.eatStartTime = System.nanoTime();
                    // Paper end - lag compensate eating
        """);
        source.replace("LivingEntity/onSyncedDataUpdated(EntityDataAccessor<?>)/int_literal", """
                        // Paper start - lag compensate eating
                        this.useItemRemaining = this.totalEatTimeTicks = 0;
                        this.eatStartTime = -1L;
                        // Paper end - lag compensate eating
        """);
        source.replace("LivingEntity/completeUsingItem()/call finishUsingItem", """
                            this.startUsingItem(this.getUsedItemHand(), true); // Paper - Prevent consuming the wrong itemstack
                            // CraftBukkit start - fire PlayerItemConsumeEvent
                            ItemStack result;
                            org.bukkit.event.player.PlayerItemConsumeEvent event = null; // Paper
                            if (this instanceof ServerPlayer serverPlayer) {
                                org.bukkit.inventory.ItemStack craftItem = CraftItemStack.asBukkitCopy(this.useItem);
                                org.bukkit.inventory.EquipmentSlot handSlot = org.bukkit.craftbukkit.CraftEquipmentSlot.getHand(hand);
                                event = new org.bukkit.event.player.PlayerItemConsumeEvent((org.bukkit.entity.Player)this.getBukkitEntity(), craftItem, handSlot); // Paper
                                this.level().getCraftServer().getPluginManager().callEvent(event);

                                if (event.isCancelled()) {
                                    net.minecraft.world.item.component.Consumable consumable = this.useItem.get(DataComponents.CONSUMABLE);
                                    if (consumable != null) {
                                        consumable.cancelUsingItem(serverPlayer, this.useItem);
                                    }
                                    serverPlayer.containerMenu.forceHeldSlot(hand);
                                    serverPlayer.getBukkitEntity().updateScaledHealth();
                                    this.stopUsingItem(); // Paper - event is using an item, clear active item to reset its use
                                    return;
                                }

                                result = (craftItem.equals(event.getItem())) ? this.useItem.finishUsingItem(this.level(), this) : CraftItemStack.asNMSCopy(event.getItem()).finishUsingItem(this.level(), this);
                            } else {
                                result = this.useItem.finishUsingItem(this.level(), this);
                            }
                            // Paper start - save the default replacement item and change it if necessary
                            final ItemStack defaultReplacement = result;
                            if (event != null && event.getReplacement() != null) {
                                result = CraftItemStack.asNMSCopy(event.getReplacement());
                            }
                            // Paper end
                            // CraftBukkit end
        """);
        source.insert("after LivingEntity/completeUsingItem()/call setItemInHand", """
                                if (event != null && event.getReplacement() != null && this instanceof final ServerPlayer player) player.containerMenu.forceHeldSlot(hand); // Paper - Fix inventory desync; Paper#13253
        """);
        source.insert("before LivingEntity/releaseUsingItem()/call level", """
                    if (this instanceof ServerPlayer) new io.papermc.paper.event.player.PlayerStopUsingItemEvent((org.bukkit.entity.Player) getBukkitEntity(), CraftItemStack.asBukkitMirror(this.useItem), getTicksUsingItem()).callEvent(); // Paper - Add PlayerStopUsingItemEvent
        """);
        source.replace("LivingEntity/stopUsingItem()/access useItemRemaining", """
                // Paper start - lag compensate eating
                this.useItemRemaining = this.totalEatTimeTicks = 0;
                this.eatStartTime = -1L;
                // Paper end - lag compensate eating
        """);
        source.insert("before LivingEntity/isSuppressingSlidingDownLadder()", """
            // CraftBukkit start
            @Override
            public float getBukkitYaw() {
                return this.getYHeadRot();
            }
            // CraftBukkit end

            // Paper start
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

            public net.minecraft.world.phys.@Nullable EntityHitResult getTargetEntity(int maxDistance) {
                if (maxDistance < 1 || maxDistance > 120) {
                    throw new IllegalArgumentException("maxDistance must be between 1-120");
                }

                Vec3 start = this.getEyePosition(1.0F);
                Vec3 direction = this.getLookAngle();
                Vec3 end = start.add(direction.x * maxDistance, direction.y * maxDistance, direction.z * maxDistance);

                List<Entity> entityList = this.level().getEntities(this, getBoundingBox().expandTowards(direction.x * maxDistance, direction.y * maxDistance, direction.z * maxDistance).inflate(1.0), EntitySelector.NO_SPECTATORS.and(Entity::isPickable));

                double distance = 0.0;
                net.minecraft.world.phys.EntityHitResult result = null;

                for (Entity entity : entityList) {
                    final double inflationAmount = entity.getPickRadius();
                    AABB aabb = entity.getBoundingBox().inflate(inflationAmount, inflationAmount, inflationAmount);
                    Optional<Vec3> rayTraceResult = aabb.clip(start, end);

                    if (rayTraceResult.isPresent()) {
                        Vec3 rayTrace = rayTraceResult.get();
                        double distanceTo = start.distanceToSqr(rayTrace);
                        if (distanceTo < distance || distance == 0.0) {
                            result = new net.minecraft.world.phys.EntityHitResult(entity, rayTrace);
                            distance = distanceTo;
                        }
                    }
                }

                return result;
            }
            // Paper end

        """);
        source.replace("LivingEntity/randomTeleport(double, double, double, boolean, TagKey<Block>)/call is", """
                // Paper start - teleport cause API
                return this.randomTeleport(xx, yy, zz, showParticles, avoidanceTag, org.bukkit.event.player.PlayerTeleportEvent.TeleportCause.UNKNOWN).isSuccess();
            }
            public enum RandomTeleportResult {
                SUCCESS,
                FAILURE,
                EVENT_CANCELLED;

                public boolean isSuccess() {
                    return this == SUCCESS;
                }
            }
            public RandomTeleportResult randomTeleport(final double xx, final double yy, final double zz, final boolean showParticles, final TagKey<Block> avoidanceTag, final org.bukkit.event.player.PlayerTeleportEvent.TeleportCause cause) {
                return this.randomTeleport(xx, yy, zz, showParticles, state -> state.is(avoidanceTag), cause);
                // Paper end - teleport cause API
        """);
        source.insert("before LivingEntity/randomTeleport(double, double, double, boolean, Predicate<BlockState>)/y", """
                // Paper start - teleport cause API
                return this.randomTeleport(xx, yy, zz, showParticles, isInvalidPosition, org.bukkit.event.player.PlayerTeleportEvent.TeleportCause.UNKNOWN).isSuccess();
            }
            public RandomTeleportResult randomTeleport(final double xx, final double yy, final double zz, final boolean showParticles, final Predicate<BlockState> isInvalidPosition, final org.bukkit.event.player.PlayerTeleportEvent.TeleportCause cause) {
                // Paper end - teleport cause API
        """);
        source.replace("LivingEntity/randomTeleport(double, double, double, boolean, Predicate<BlockState>)/call checkPositionAndTeleport", """
                            return this.checkPositionAndTeleport(clamped.x, y, clamped.z, showParticles, isInvalidPosition, state, level, cause); // Paper - teleport cause API
        """);
        source.replace("LivingEntity/randomTeleport(double, double, double, boolean, Predicate<BlockState>)/boolean_literal", """
                return RandomTeleportResult.FAILURE; // Paper - teleport event
        """);
        source.replace("LivingEntity/checkPositionAndTeleport(double, double, double, boolean, Predicate<BlockState>, BlockState, Level)/modifiers [1/8]", """
            private RandomTeleportResult checkPositionAndTeleport( // Paper - teleport event
        """);
        source.insert("after LivingEntity/checkPositionAndTeleport(double, double, double, boolean, Predicate<BlockState>, BlockState, Level)/level", """
                , final org.bukkit.event.player.PlayerTeleportEvent.TeleportCause cause // Paper - teleport cause API
        """);
        source.replace("LivingEntity/checkPositionAndTeleport(double, double, double, boolean, Predicate<BlockState>, BlockState, Level)/return [1/5]", """
                    return RandomTeleportResult.FAILURE; // Paper - teleport event
        """);
        source.replace("LivingEntity/checkPositionAndTeleport(double, double, double, boolean, Predicate<BlockState>, BlockState, Level)/return [2/5]", """
                        return RandomTeleportResult.FAILURE; // Paper - teleport event
        """);
        if (source.version().equals("26.3")) {
            source.replace("LivingEntity/checkPositionAndTeleport(double, double, double, boolean, Predicate<BlockState>, BlockState, Level)/call teleportTo", """
                            // Paper start - teleport event
                            if (this instanceof net.minecraft.server.level.ServerPlayer player) {
                                // player teleport event is called in the underlining code
                                if (!player.connection.teleport(xx, y, zz, this.getYRot(), this.getXRot(), cause)) {
                                    return net.minecraft.world.entity.LivingEntity.RandomTeleportResult.EVENT_CANCELLED;
                                }
                            } else {
                                org.bukkit.event.entity.EntityTeleportEvent teleport = new org.bukkit.event.entity.EntityTeleportEvent(this.getBukkitEntity(), org.bukkit.craftbukkit.util.CraftLocation.toBukkit(this.oldPosition(), this.level()), new org.bukkit.Location(this.level().getWorld(), xx, y, zz));
                                this.level().getCraftServer().getPluginManager().callEvent(teleport);
                                if (!teleport.isCancelled() && teleport.getTo() != null) { // Paper
                                    org.bukkit.Location to = teleport.getTo();
                                    this.teleportTo(to.getX(), to.getY(), to.getZ());
                                } else {
                                    return net.minecraft.world.entity.LivingEntity.RandomTeleportResult.EVENT_CANCELLED;
                                }
                            }
                            // Paper end - teleport event
            """);
        } else {
            source.replace("LivingEntity/checkPositionAndTeleport(double, double, double, boolean, Predicate<BlockState>, BlockState, Level)/call teleportTo", """
                            // Paper start - teleport event
                            if (this instanceof net.minecraft.server.level.ServerPlayer player) {
                                // player teleport event is called in the underlining code
                                if (!player.connection.teleport(x, y, z, this.getYRot(), this.getXRot(), cause)) {
                                    return net.minecraft.world.entity.LivingEntity.RandomTeleportResult.EVENT_CANCELLED;
                                }
                            } else {
                                org.bukkit.event.entity.EntityTeleportEvent teleport = new org.bukkit.event.entity.EntityTeleportEvent(this.getBukkitEntity(), org.bukkit.craftbukkit.util.CraftLocation.toBukkit(this.oldPosition(), this.level()), new org.bukkit.Location(this.level().getWorld(), x, y, z));
                                this.level().getCraftServer().getPluginManager().callEvent(teleport);
                                if (!teleport.isCancelled() && teleport.getTo() != null) { // Paper
                                    org.bukkit.Location to = teleport.getTo();
                                    this.teleportTo(to.getX(), to.getY(), to.getZ());
                                } else {
                                    return net.minecraft.world.entity.LivingEntity.RandomTeleportResult.EVENT_CANCELLED;
                                }
                            }
                            // Paper end - teleport event
            """);
        }
        source.replace("LivingEntity/checkPositionAndTeleport(double, double, double, boolean, Predicate<BlockState>, BlockState, Level)/return [3/5]", """
                        return RandomTeleportResult.SUCCESS; // Paper - teleport event
        """);
        source.replace("LivingEntity/checkPositionAndTeleport(double, double, double, boolean, Predicate<BlockState>, BlockState, Level)/return [4/5]", """
                        return RandomTeleportResult.FAILURE; // Paper - teleport event
        """);
        source.replace("LivingEntity/checkPositionAndTeleport(double, double, double, boolean, Predicate<BlockState>, BlockState, Level)/return [5/5]", """
                    return RandomTeleportResult.FAILURE; // Paper - teleport event
        """);
        source.insert("before LivingEntity/Fallsounds", """
            // Paper start
            @Override
            public org.bukkit.craftbukkit.entity.CraftLivingEntity getBukkitEntity() {
                return (org.bukkit.craftbukkit.entity.CraftLivingEntity) super.getBukkitEntity();
            }
            // Paper end

        """);
    }
}
