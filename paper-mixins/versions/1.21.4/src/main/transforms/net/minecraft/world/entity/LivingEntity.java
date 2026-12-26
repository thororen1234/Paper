package io.papermc.paper.transforms.net.minecraft.world.entity;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class LivingEntity implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before access ListTag", """
        import net.minecraft.nbt.FloatTag;
        import net.minecraft.nbt.IntTag;
        """);
        source.insert("before LivingEntity", """
        // CraftBukkit start
        import java.util.ArrayList;
        import java.util.HashSet;
        import java.util.Set;
        import java.util.LinkedList;
        import java.util.UUID;
        import net.minecraft.world.item.component.Consumable;
        import org.bukkit.Location;
        import org.bukkit.craftbukkit.attribute.CraftAttributeMap;
        import org.bukkit.craftbukkit.event.CraftEventFactory;
        import org.bukkit.craftbukkit.inventory.CraftItemStack;
        import org.bukkit.event.entity.ArrowBodyCountChangeEvent;
        import org.bukkit.event.entity.EntityDamageEvent;
        import org.bukkit.event.entity.EntityDamageEvent.DamageModifier;
        import org.bukkit.event.entity.EntityKnockbackEvent;
        import org.bukkit.event.entity.EntityPotionEffectEvent;
        import org.bukkit.event.entity.EntityRegainHealthEvent;
        import org.bukkit.event.entity.EntityRemoveEvent;
        import org.bukkit.event.entity.EntityResurrectEvent;
        import org.bukkit.event.entity.EntityTeleportEvent;
        import org.bukkit.event.player.PlayerItemConsumeEvent;
        // CraftBukkit end

        """);
        source.insert("after LivingEntity/appliedScale", """
            // CraftBukkit start
            public int expToDrop;
            public ArrayList<DefaultDrop> drops = new ArrayList<>(); // Paper - Restore vanilla drops behavior
            public final org.bukkit.craftbukkit.attribute.CraftAttributeMap craftAttributes;
            public boolean collides = true;
            public Set<UUID> collidableExemptions = new HashSet<>();
            public boolean bukkitPickUpLoot;
            public org.bukkit.craftbukkit.entity.CraftLivingEntity getBukkitLivingEntity() { return (org.bukkit.craftbukkit.entity.CraftLivingEntity) super.getBukkitEntity(); } // Paper
            public boolean silentDeath = false; // Paper - mark entity as dying silently for cancellable death event
            public net.kyori.adventure.util.TriState frictionState = net.kyori.adventure.util.TriState.NOT_SET; // Paper - Friction API

            @Override
            public float getBukkitYaw() {
                return this.getYHeadRot();
            }
            // CraftBukkit end
        """);
        source.replace("LivingEntity/<init>(EntityType<? extends LivingEntity>, Level)/call setHealth", """
                this.craftAttributes = new CraftAttributeMap(this.attributes); // CraftBukkit
                // CraftBukkit - this.setHealth(this.getMaxHealth()) inlined and simplified to skip the instanceof check for Player, as getBukkitEntity() is not initialized in constructor
                this.entityData.set(LivingEntity.DATA_HEALTH_ID, this.getMaxHealth());
        """);
        source.replace("LivingEntity/checkFallDamage(double, boolean, BlockState, BlockPos)/use i", """
                        // CraftBukkit start - visiblity api
                        if (this instanceof ServerPlayer) {
                            serverLevel.sendParticlesSource((ServerPlayer) this, new BlockParticleOption(ParticleTypes.BLOCK, state), false, false, x, y1, z, i, 0.0, 0.0, 0.0, 0.15F);
                        } else {
                            serverLevel.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, state), x, y1, z, i, 0.0, 0.0, 0.0, 0.15F);
                        }
                        // CraftBukkit end
        """);
        source.replace("LivingEntity/tickDeath()/use Entity", """
                    this.remove(Entity.RemovalReason.KILLED, EntityRemoveEvent.Cause.DEATH); // CraftBukkit - add Bukkit remove cause
        """);
        source.replace("head LivingEntity/shouldDiscardFriction()", "tail LivingEntity/shouldDiscardFriction()", """
                return !this.frictionState.toBooleanOrElse(!this.discardFriction); // Paper - Friction API
        """);
        source.insert("head LivingEntity/onEquipItem(EquipmentSlot, ItemStack, ItemStack)", """
                // CraftBukkit start
                this.onEquipItem(slot, oldItem, newItem, false);
            }
            public void onEquipItem(EquipmentSlot slot, ItemStack oldItem, ItemStack newItem, boolean silent) {
                // CraftBukkit end
        """);
        source.replace("LivingEntity/onEquipItem(EquipmentSlot, ItemStack, ItemStack)/equal_to", """
                        if (!this.isSilent() && equippable != null && slot == equippable.slot() && !silent) { // CraftBukkit
        """);
        source.insert("before LivingEntity/remove(Entity.RemovalReason)/if", """
                // CraftBukkit start - add Bukkit remove cause
                this.remove(reason, null);
            }

            @Override
            public void remove(Entity.RemovalReason reason, EntityRemoveEvent.Cause eventCause) {
                // CraftBukkit end
        """);
        source.replace("LivingEntity/remove(Entity.RemovalReason)/use super", """
                super.remove(reason, eventCause); // CraftBukkit
        """);
        source.insert("before LivingEntity/triggerOnDeathMobEffects(ServerLevel, Entity.RemovalReason)/call clear", """
                this.removeAllEffects(org.bukkit.event.entity.EntityPotionEffectEvent.Cause.DEATH); // CraftBukkit
        """);
        source.insert("before LivingEntity/addAdditionalSaveData(CompoundTag)/call getHealth", """
                // Paper start - Friction API
                if (this.frictionState != net.kyori.adventure.util.TriState.NOT_SET) {
                    compound.putString("Paper.FrictionState", this.frictionState.toString());
                }
                // Paper end - Friction API
        """);
        source.replace("LivingEntity/readAdditionalSaveData(CompoundTag)/call internalSetAbsorptionAmount", """
                // Paper start - Check for NaN
                float absorptionAmount = compound.getFloat("AbsorptionAmount");
                if (Float.isNaN(absorptionAmount)) {
                    absorptionAmount = 0;
                }
                this.internalSetAbsorptionAmount(absorptionAmount);
                // Paper end - Check for NaN
                // Paper start - Friction API
                if (compound.contains("Paper.FrictionState")) {
                    String frictionState = compound.getString("Paper.FrictionState");
                    try {
                        this.frictionState = net.kyori.adventure.util.TriState.valueOf(frictionState);
                    } catch (Exception ignored) {
                        LOGGER.error("Unknown friction state " + frictionState + " for " + this);
                    }
                }
                // Paper end - Friction API
        """);
        source.insert("before LivingEntity/readAdditionalSaveData(CompoundTag)/if [4/10]", """
                // CraftBukkit start
                if (compound.contains("Bukkit.MaxHealth")) {
                    Tag maxHealthTag = compound.get("Bukkit.MaxHealth");
                    if (maxHealthTag.getId() == 5) {
                        this.getAttribute(Attributes.MAX_HEALTH).setBaseValue(((FloatTag) maxHealthTag).getAsDouble());
                    } else if (maxHealthTag.getId() == 3) {
                        this.getAttribute(Attributes.MAX_HEALTH).setBaseValue(((IntTag) maxHealthTag).getAsDouble());
                    }
                }
                // CraftBukkit end
        """);
        source.insert("before LivingEntity/readAdditionalSaveData(CompoundTag)/flag", """
                    if (!this.level().paperConfig().scoreboards.allowNonPlayerEntitiesOnScoreboards && !(this instanceof net.minecraft.world.entity.player.Player)) { playerTeam = null; } // Paper - Perf: Disable Scoreboards for non players by default
        """);
        source.insert("before LivingEntity/readAdditionalSaveData(CompoundTag)/call setSleepingPos", """
                    if (this.position().distanceToSqr(blockPos.getX(), blockPos.getY(), blockPos.getZ()) < 16 * 16) { // Paper - The sleeping pos will always also set the actual pos, so a desync suggests something is wrong
        """);
        source.insert("tail LivingEntity/readAdditionalSaveData(CompoundTag)/block [10/12]", """
                    } // Paper - The sleeping pos will always also set the actual pos, so a desync suggests something is wrong
        """);
        source.insert("before LivingEntity/tickEffects()", """
            // CraftBukkit start
            private boolean isTickingEffects = false;
            private List<ProcessableEffect> effectsToProcess = Lists.newArrayList();

            private static class ProcessableEffect {

                private Holder<MobEffect> type;
                private MobEffectInstance effect;
                private final EntityPotionEffectEvent.Cause cause;

                private ProcessableEffect(MobEffectInstance effect, EntityPotionEffectEvent.Cause cause) {
                    this.effect = effect;
                    this.cause = cause;
                }

                private ProcessableEffect(Holder<MobEffect> type, EntityPotionEffectEvent.Cause cause) {
                    this.type = type;
                    this.cause = cause;
                }
            }
            // CraftBukkit end

        """);
        source.insert("before LivingEntity/tickEffects()/try", """
                this.isTickingEffects = true; // CraftBukkit
        """);
        source.insert("before LivingEntity/tickEffects()/call remove", """
                                // CraftBukkit start
                                EntityPotionEffectEvent event = CraftEventFactory.callEntityPotionEffectChangeEvent(this, mobEffectInstance, null, org.bukkit.event.entity.EntityPotionEffectEvent.Cause.EXPIRATION);
                                if (event.isCancelled()) {
                                    continue;
                                }
                                // CraftBukkit end
        """);
        source.insert("before LivingEntity/tickEffects()/if [4/7]", """
                // CraftBukkit start
                this.isTickingEffects = false;
                for (ProcessableEffect effect : this.effectsToProcess) {
                    if (effect.effect != null) {
                        this.addEffect(effect.effect, effect.cause);
                    } else {
                        this.removeEffect(effect.type, effect.cause);
                    }
                }
                this.effectsToProcess.clear();
                // CraftBukkit end
        """);
        source.insert("head LivingEntity/removeAllEffects()", """
                // CraftBukkit start
                return this.removeAllEffects(org.bukkit.event.entity.EntityPotionEffectEvent.Cause.UNKNOWN);
            }
            public boolean removeAllEffects(EntityPotionEffectEvent.Cause cause) {
                // CraftBukkit end
        """);
        source.replace("before LivingEntity/removeAllEffects()/map", "tail LivingEntity/removeAllEffects()/block [4/4]", """
                    // CraftBukkit start
                    List<MobEffectInstance> toRemove = new LinkedList<>();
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
        source.replace("head LivingEntity/addEffect(MobEffectInstance)", "tail LivingEntity/addEffect(MobEffectInstance)", """
                return this.addEffect(effectInstance, (Entity) null); // CraftBukkit
            }

            // CraftBukkit start
            public boolean addEffect(MobEffectInstance effectInstance, EntityPotionEffectEvent.Cause cause) {
                return this.addEffect(effectInstance, (Entity) null, cause);
        """);
        source.insert("head LivingEntity/addEffect(MobEffectInstance, Entity)", """
                return this.addEffect(effectInstance, entity, org.bukkit.event.entity.EntityPotionEffectEvent.Cause.UNKNOWN);
            }

            public boolean addEffect(MobEffectInstance effectInstance, @Nullable Entity entity, EntityPotionEffectEvent.Cause cause) {
                // Paper start - Don't fire sync event during generation
                return this.addEffect(effectInstance, entity, cause, true);
            }
            public boolean addEffect(MobEffectInstance effectInstance, @Nullable Entity entity, EntityPotionEffectEvent.Cause cause, boolean fireEvent) {
                // Paper end - Don't fire sync event during generation
                // org.spigotmc.AsyncCatcher.catchOp("effect add"); // Spigot // Paper - move to API
                if (this.isTickingEffects) {
                    this.effectsToProcess.add(new ProcessableEffect(effectInstance, cause));
                    return true;
                }
                // CraftBukkit end
        """);
        source.insert("before LivingEntity/addEffect(MobEffectInstance, Entity)/equal_to", """
                    // CraftBukkit start
                    boolean override = false;
                    if (mobEffectInstance != null) {
                        override = new MobEffectInstance(mobEffectInstance).update(effectInstance);
                    }

                    if (fireEvent) { // Paper - Don't fire sync event during generation
                    EntityPotionEffectEvent event = CraftEventFactory.callEntityPotionEffectChangeEvent(this, mobEffectInstance, effectInstance, cause, override);
                    override = event.isOverride(); // Paper - Don't fire sync event during generation
                    if (event.isCancelled()) {
                        return false;
                    }
                    } // Paper - Don't fire sync event during generation
                    // CraftBukkit end
        """);
        source.replace("LivingEntity/addEffect(MobEffectInstance, Entity)/call update", """
                        // CraftBukkit start
                    } else if (override) { // Paper - Don't fire sync event during generation
                        mobEffectInstance.update(effectInstance);
        """);
        source.insert("head LivingEntity/removeEffectNoUpdate(Holder<MobEffect>)/block", """
                // CraftBukkit start
                return this.removeEffectNoUpdate(effect, org.bukkit.event.entity.EntityPotionEffectEvent.Cause.UNKNOWN);
            }

            @Nullable
            public MobEffectInstance removeEffectNoUpdate(Holder<MobEffect> effect, EntityPotionEffectEvent.Cause cause) {
                if (this.isTickingEffects) {
                    this.effectsToProcess.add(new ProcessableEffect(effect, cause));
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

        """);
        source.replace("head LivingEntity/removeEffect(Holder<MobEffect>)", "after LivingEntity/removeEffect(Holder<MobEffect>)/use effect", """
                return this.removeEffect(effect, org.bukkit.event.entity.EntityPotionEffectEvent.Cause.UNKNOWN);
            }

            public boolean removeEffect(Holder<MobEffect> effect, EntityPotionEffectEvent.Cause cause) {
                MobEffectInstance mobEffectInstance = this.removeEffectNoUpdate(effect, cause);
                // CraftBukkit end
        """);
        source.insert("head LivingEntity/heal(float)", """
                // CraftBukkit start - Delegate so we can handle providing a reason for health being regained
                this.heal(healAmount, EntityRegainHealthEvent.RegainReason.CUSTOM);
            }

            public void heal(float healAmount, EntityRegainHealthEvent.RegainReason regainReason) {
                // Paper start - Forward
                this.heal(healAmount, regainReason, false);
            }

            public void heal(float healAmount, EntityRegainHealthEvent.RegainReason regainReason, boolean isFastRegen) {
                // Paper end - Forward
        """);
        source.replace("LivingEntity/heal(float)/plus", """
                    EntityRegainHealthEvent event = new EntityRegainHealthEvent(this.getBukkitEntity(), healAmount, regainReason, isFastRegen); // Paper
                    // Suppress during worldgen
                    if (this.valid) {
                        this.level().getCraftServer().getPluginManager().callEvent(event);
                    }

                    if (!event.isCancelled()) {
                        this.setHealth((float) (this.getHealth() + event.getAmount()));
                    }
                    // CraftBukkit end
        """);
        source.insert("head LivingEntity/getHealth()", """
                // CraftBukkit start - Use unscaled health
                if (this instanceof ServerPlayer serverPlayer) {
                    return (float) serverPlayer.getBukkitEntity().getHealth();
                }
                // CraftBukkit end
        """);
        source.insert("head LivingEntity/setHealth(float)", """
                // Paper start - Check for NaN
                if (Float.isNaN(health)) { health = getMaxHealth(); if (this.valid) {
                    System.err.println("[NAN-HEALTH] " + getScoreboardName() + " had NaN health set");
                } } // Paper end - Check for NaN
                // CraftBukkit start - Handle scaled health
                if (this instanceof ServerPlayer) {
                    org.bukkit.craftbukkit.entity.CraftPlayer player = ((ServerPlayer) this).getBukkitEntity();
                    // Squeeze
                    if (health < 0.0F) {
                        player.setRealHealth(0.0D);
                    } else if (health > player.getMaxHealth()) {
                        player.setRealHealth(player.getMaxHealth());
                    } else {
                        player.setRealHealth(health);
                    }

                    player.updateScaledHealth(false);
                    return;
                }
                // CraftBukkit end
        """);
        source.replace("before LivingEntity/hurtServer(ServerLevel, DamageSource, float)/if [2/27]", "after LivingEntity/hurtServer(ServerLevel, DamageSource, float)/block [2/32]", """
                } else if (this.isRemoved() || this.dead || this.getHealth() <= 0.0F) { // CraftBukkit - Don't allow entities that got set to dead/killed elsewhere to get damaged and die
        """);
        source.replace("before LivingEntity/hurtServer(ServerLevel, DamageSource, float)/f", "after LivingEntity/hurtServer(ServerLevel, DamageSource, float)/flag", """
                    float f = amount; final float originalAmount = amount; // Paper - revert to vanilla #hurt - OBFHELPER
                    boolean flag = amount > 0.0F && this.isDamageSourceBlocked(damageSource); // Copied from below;
        """);
        source.replace("LivingEntity/hurtServer(ServerLevel, DamageSource, float)/call isDamageSourceBlocked", """
                    // CraftBukkit - Moved into handleEntityDamage(DamageSource, float) for get f and actuallyHurt(DamageSource, float, EntityDamageEvent) for handle damage
                    if (false && amount > 0.0F && this.isDamageSourceBlocked(damageSource)) {
        """);
        source.replace("LivingEntity/hurtServer(ServerLevel, DamageSource, float)/livingEntity", """
                        if (!damageSource.is(DamageTypeTags.IS_PROJECTILE) && damageSource.getDirectEntity() instanceof LivingEntity livingEntity && livingEntity.distanceToSqr(this) <= (200.0D * 200.0D)) { // Paper - Check distance in entity interactions
        """);
        source.replace("LivingEntity/hurtServer(ServerLevel, DamageSource, float)/call getType", """
                    // CraftBukkit - Moved into handleEntityDamage(DamageSource, float) for get f
                    if (false && damageSource.is(DamageTypeTags.IS_FREEZING) && this.getType().is(EntityTypeTags.FREEZE_HURTS_EXTRA_TYPES)) {
        """);
        source.replace("LivingEntity/hurtServer(ServerLevel, DamageSource, float)/access HEAD", """
                    // CraftBukkit - Moved into handleEntityDamage(DamageSource, float) for get f and actuallyHurt(DamageSource, float, EntityDamageEvent) for handle damage
                    if (false && damageSource.is(DamageTypeTags.DAMAGES_HELMET) && !this.getItemBySlot(EquipmentSlot.HEAD).isEmpty()) {
        """);
        source.insert("before LivingEntity/hurtServer(ServerLevel, DamageSource, float)/call setSpeed", """
                    EntityDamageEvent event; // CraftBukkit // Paper - move this into the actual invuln check....
        """);
        source.replace("LivingEntity/hurtServer(ServerLevel, DamageSource, float)/access BYPASSES_COOLDOWN", """
                    if (this.invulnerableTime > (float) this.invulnerableDuration / 2.0F && !damageSource.is(DamageTypeTags.BYPASSES_COOLDOWN)) { // CraftBukkit - restore use of maxNoDamageTicks
        """);
        source.replace("LivingEntity/hurtServer(ServerLevel, DamageSource, float)/minus [1/3]", """
                        // Paper start - only call damage event when actuallyHurt will be called - move call logic down
                        event = this.handleEntityDamage(damageSource, amount, this.lastHurt); // Paper - fix invulnerability reduction in EntityDamageEvent - pass lastDamage reduction
                        amount = computeAmountFromEntityDamageEvent(event);
                        // Paper end - only call damage event when actuallyHurt will be called - move call logic down

                        // CraftBukkit start
                        if (!this.actuallyHurt(level, damageSource, (float) event.getFinalDamage(), event)) { // Paper - fix invulnerability reduction in EntityDamageEvent - no longer subtract lastHurt, that is part of the damage event calc now
                            return false;
                        }
                        if (this instanceof ServerPlayer && event.getDamage() == 0 && originalAmount == 0) return false; // Paper - revert to vanilla damage - players are not affected by damage that is 0 - skip damage if the vanilla damage is 0 and was not modified by plugins in the event.
                        // CraftBukkit end
        """);
        source.insert("head LivingEntity/hurtServer(ServerLevel, DamageSource, float)/block [15/32]", """
                        // Paper start - only call damage event when actuallyHurt will be called - move call logic down
                        event = this.handleEntityDamage(damageSource, amount, 0); // Paper - fix invulnerability reduction in EntityDamageEvent - pass lastDamage reduction (none in this branch)
                        amount = computeAmountFromEntityDamageEvent(event);
                        // Paper end - only call damage event when actuallyHurt will be called - move call logic down
                        // CraftBukkit start
                        if (!this.actuallyHurt(level, damageSource, (float) event.getFinalDamage(), event)) {
                            return false;
                        }
                        if (this instanceof ServerPlayer && event.getDamage() == 0 && originalAmount == 0) return false; // Paper - revert to vanilla damage - players are not affected by damage that is 0 - skip damage if the vanilla damage is 0 and was not modified by plugins in the event.
        """);
        source.replace("before LivingEntity/hurtServer(ServerLevel, DamageSource, float)/use this [19/43]", "after LivingEntity/hurtServer(ServerLevel, DamageSource, float)/use level [3/6]", """
                        this.invulnerableTime = this.invulnerableDuration; // CraftBukkit - restore use of maxNoDamageTicks
                        // this.actuallyHurt(level, damageSource, amount);
                        // CraftBukkit end
        """);
        source.replace("LivingEntity/hurtServer(ServerLevel, DamageSource, float)/access NO_IMPACT", """
                        if (!damageSource.is(DamageTypeTags.NO_IMPACT) && !flag) { // CraftBukkit - Prevent marking hurt if the damage is blocked
        """);
        source.insert("after LivingEntity/hurtServer(ServerLevel, DamageSource, float)/if [15/24]", """
                            // Paper start - Check distance in entity interactions; see for loop in knockback method
                            if (Math.abs(d) > 200) {
                                d = Math.random() - Math.random();
                            }
                            if (Math.abs(d1) > 200) {
                                d1 = Math.random() - Math.random();
                            }
                            // Paper end - Check distance in entity interactions
        """);
        source.replace("LivingEntity/hurtServer(ServerLevel, DamageSource, float)/call knockback", """
                            this.knockback(0.4F, d, d1, damageSource.getDirectEntity(), damageSource.getDirectEntity() == null ? io.papermc.paper.event.entity.EntityKnockbackEvent.Cause.DAMAGE : io.papermc.paper.event.entity.EntityKnockbackEvent.Cause.ENTITY_ATTACK); // CraftBukkit // Paper - knockback events
        """);
        source.replace("after LivingEntity/hurtServer(ServerLevel, DamageSource, float)/call checkTotemDeathProtection", "after LivingEntity/hurtServer(ServerLevel, DamageSource, float)/if [19/24]", """
                            // Paper start - moved into CraftEventFactory event caller for cancellable death event
                            this.silentDeath = !flag1; // mark entity as dying silently
                            // Paper end
        """);
        source.insert("after LivingEntity/hurtServer(ServerLevel, DamageSource, float)/call die", """
                            this.silentDeath = false; // Paper - cancellable death event - reset to default
        """);
        source.replace("LivingEntity/hurtServer(ServerLevel, DamageSource, float)/flag2", """
                    boolean flag2 = !flag; // CraftBukkit - Ensure to return false if damage is blocked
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
                defender.knockback(0.5, defender.getX() - this.getX(), defender.getZ() - this.getZ(), this, io.papermc.paper.event.entity.EntityKnockbackEvent.Cause.SHIELD_BLOCK); // CraftBukkit // Paper - fix attacker & knockback events
        """);
        source.insert("before LivingEntity/checkTotemDeathProtection(DamageSource)/call values", """
                    // CraftBukkit start
                    InteractionHand hand = null;
                    ItemStack itemInHand = ItemStack.EMPTY;
        """);
        source.replace("LivingEntity/checkTotemDeathProtection(DamageSource)/itemInHand", """
                        itemInHand = this.getItemInHand(interactionHand);
        """);
        source.insert("before LivingEntity/checkTotemDeathProtection(DamageSource)/call copy", """
                            hand = interactionHand; // CraftBukkit
        """);
        source.replace("LivingEntity/checkTotemDeathProtection(DamageSource)/call shrink", """
                            // itemInHand.shrink(1); // CraftBukkit
        """);
        source.replace("before LivingEntity/checkTotemDeathProtection(DamageSource)/if [3/4]", "after LivingEntity/checkTotemDeathProtection(DamageSource)/instance_of", """
                    final org.bukkit.inventory.EquipmentSlot handSlot = (hand != null) ? org.bukkit.craftbukkit.CraftEquipmentSlot.getHand(hand) : null;
                    final EntityResurrectEvent event = new EntityResurrectEvent((org.bukkit.entity.LivingEntity) this.getBukkitEntity(), handSlot);
                    event.setCancelled(itemStack == null);
                    this.level().getCraftServer().getPluginManager().callEvent(event);
                    if (event.isCancelled()) {
                        // Set death protection to null as the event was cancelled. Prevent any attempt at ressurection.
                        deathProtection = null;
                    } else {
                        if (!itemInHand.isEmpty() && itemStack != null) { // Paper - only reduce item if actual totem was found
                            itemInHand.shrink(1);
                        }
                        // Paper start - fix NPE when pre-cancelled EntityResurrectEvent is uncancelled
                        // restore the previous behavior in that case by defaulting to vanillas totem of undying efect
                        if (deathProtection == null) {
                            deathProtection = DeathProtection.TOTEM_OF_UNDYING;
                        }
                        // Paper end - fix NPE when pre-cancelled EntityResurrectEvent is uncancelled
                        if (itemStack != null && this instanceof final ServerPlayer serverPlayer) {
                    // CraftBukkit end
        """);
        source.insert("before LivingEntity/die(DamageSource)/not_equal_to", """
                    /* // Paper - move down to make death event cancellable - this is the awardKillScore below
        """);
        source.replace("LivingEntity/die(DamageSource)/call info", """
                        if (org.spigotmc.SpigotConfig.logNamedDeaths) LivingEntity.LOGGER.info("Named entity {} died: {}", this, this.getCombatTracker().getDeathMessage().getString()); // Spigot
        """);
        source.insert("after LivingEntity/die(DamageSource)/if [4/6]", """
                    */ // Paper - move down to make death event cancellable - this is the awardKillScore below
        """);
        source.replace("LivingEntity/die(DamageSource)/call recheckStatus", """
                    // Paper - moved into if below
        """);
        source.replace("LivingEntity/die(DamageSource)/equal_to", """
                        // Paper - move below into if for onKill
                        // Paper start
                        org.bukkit.event.entity.EntityDeathEvent deathEvent = this.dropAllDeathLoot(serverLevel, damageSource);
                        if (deathEvent == null || !deathEvent.isCancelled()) {
                            //if (entityliving != null) { // Paper - Fix item duplication and teleport issues; moved to be run earlier in #dropAllDeathLoot before destroying the drop items in CraftEventFactory#callEntityDeathEvent
                            //    entityliving.awardKillScore(this, damageSource);
                            //}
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
        source.replace("LivingEntity/die(DamageSource)/call dropAllDeathLoot", """
                        } else {
                            this.dead = false;
                            this.setHealth((float) deathEvent.getReviveHealth());
                        }
                        // Paper end
        """);
        source.insert("before LivingEntity/die(DamageSource)/type_cast", """
                    // Paper start
                    if (this.dead) { // Paper
        """);
        source.replace("after LivingEntity/die(DamageSource)/type_cast", "after LivingEntity/die(DamageSource)/if [5/6]", "");
        source.insert("after LivingEntity/die(DamageSource)/use Pose", """
                    }
                    // Paper end
        """);
        source.replace("LivingEntity/createWitherRose(LivingEntity)/use WitherBoss", """
                    if (this.dead && entitySource instanceof WitherBoss) { // Paper
        """);
        source.replace("before LivingEntity/createWitherRose(LivingEntity)/int_literal", "after LivingEntity/createWitherRose(LivingEntity)/assignment", """
                                var6 = org.bukkit.craftbukkit.event.CraftEventFactory.handleBlockFormEvent(this.level(), blockPos, blockState, 3, this); // CraftBukkit - call EntityBlockFormEvent for Wither Rose
        """);
        source.insert("before LivingEntity/createWitherRose(LivingEntity)/use itemEntity", """
                            // CraftBukkit start
                            org.bukkit.event.entity.EntityDropItemEvent event = new org.bukkit.event.entity.EntityDropItemEvent(this.getBukkitEntity(), (org.bukkit.entity.Item) itemEntity.getBukkitEntity());
                            CraftEventFactory.callEvent(event);
                            if (event.isCancelled()) {
                                return;
                            }
                            // CraftBukkit end
        """);
        source.replace("before LivingEntity/dropAllDeathLoot(ServerLevel, DamageSource)", "after LivingEntity/dropAllDeathLoot(ServerLevel, DamageSource)/level", """
            // Paper start
            protected boolean clearEquipmentSlots = true;
            protected Set<EquipmentSlot> clearedEquipmentSlots = new java.util.HashSet<>();
            protected org.bukkit.event.entity.EntityDeathEvent dropAllDeathLoot(ServerLevel level, DamageSource damageSource) {
                // Paper end
        """);
        source.insert("before LivingEntity/dropAllDeathLoot(ServerLevel, DamageSource)/if", """
                this.dropEquipment(level); // CraftBukkit - from below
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
        source.replace("LivingEntity/dropAllDeathLoot(ServerLevel, DamageSource)/call dropEquipment", """
                // CraftBukkit start - Call death event // Paper start - call advancement triggers with correct entity equipment
                org.bukkit.event.entity.EntityDeathEvent deathEvent = CraftEventFactory.callEntityDeathEvent(this, damageSource, this.drops, () -> {
                    final LivingEntity entityliving = this.getKillCredit();
                    if (entityliving != null) {
                        entityliving.awardKillScore(this, damageSource);
                    }
                }); // Paper end
                this.postDeathDropItems(deathEvent); // Paper
                this.drops = new ArrayList<>();
                // this.dropEquipment(level); // CraftBukkit - moved up
                // CraftBukkit end
        """);
        source.insert("tail LivingEntity/dropAllDeathLoot(ServerLevel, DamageSource)", """
                return deathEvent; // Paper
        """);
        source.insert("after LivingEntity/dropEquipment(ServerLevel)", """
            protected void postDeathDropItems(org.bukkit.event.entity.EntityDeathEvent event) {} // Paper - method for post death logic that cannot be ran before the event is potentially cancelled
        """);
        source.replace("before LivingEntity/dropExperience(ServerLevel, Entity)", "after LivingEntity/dropExperience(ServerLevel, Entity)/level", """
            public int getExpReward(ServerLevel level, @Nullable Entity entity) { // CraftBukkit
        """);
        source.replace("LivingEntity/dropExperience(ServerLevel, Entity)/call award", """
                    return this.getExperienceReward(level, entity); // CraftBukkit
                }
                return 0; // CraftBukkit
            }

            protected void dropExperience(ServerLevel level, @Nullable Entity entity) {
                // CraftBukkit start - Update getExpReward() above if the removed if() changes!
                if (!(this instanceof net.minecraft.world.entity.boss.enderdragon.EnderDragon)) { // CraftBukkit - SPIGOT-2420: Special case ender dragon will drop the xp over time
                    ExperienceOrb.award(level, this.position(), this.expToDrop, this instanceof ServerPlayer ? org.bukkit.entity.ExperienceOrb.SpawnReason.PLAYER_DEATH : org.bukkit.entity.ExperienceOrb.SpawnReason.ENTITY_DEATH, entity, this); // Paper
                    this.expToDrop = 0;
        """);
        source.insert("tail LivingEntity/dropExperience(ServerLevel, Entity)", """
                // CraftBukkit end
        """);
        source.insert("head LivingEntity/knockback(double, double, double)", """
                // CraftBukkit start - EntityKnockbackEvent
                this.knockback(strength, x, z, null, io.papermc.paper.event.entity.EntityKnockbackEvent.Cause.UNKNOWN); // Paper - knockback events
            }

            public void knockback(double strength, double x, double z, @Nullable Entity attacker, io.papermc.paper.event.entity.EntityKnockbackEvent.Cause eventCause) { // Paper - knockback events
        """);
        source.replace("before LivingEntity/knockback(double, double, double)/if", "after LivingEntity/knockback(double, double, double)/boolean_literal", """
                if (true || !(strength <= 0.0)) { // CraftBukkit - Call event even when force is 0
                    // this.hasImpulse = true; // CraftBukkit - Move down
        """);
        source.replace("before LivingEntity/knockback(double, double, double)/call setDeltaMovement", "after LivingEntity/knockback(double, double, double)/access setDeltaMovement", """
                    // Paper start - knockback events
                    Vec3 finalVelocity = new Vec3(
        """);
        source.insert("after LivingEntity/knockback(double, double, double)/call setDeltaMovement", """
                    Vec3 diff = finalVelocity.subtract(deltaMovement);
                    io.papermc.paper.event.entity.EntityKnockbackEvent event = CraftEventFactory.callEntityKnockbackEvent((org.bukkit.craftbukkit.entity.CraftLivingEntity) this.getBukkitEntity(), attacker, attacker, eventCause, strength, diff);
                    // Paper end - knockback events
                    if (event.isCancelled()) {
                        return;
                    }

                    this.hasImpulse = true;
                    this.setDeltaMovement(deltaMovement.add(event.getKnockback().getX(), event.getKnockback().getY(), event.getKnockback().getZ())); // Paper - knockback events
                    // CraftBukkit end
        """);
        source.insert("before LivingEntity/getLastClimbablePos()", """
            // CraftBukkit start - Add delegate methods
            public SoundEvent getHurtSound0(DamageSource damagesource) {
                return this.getHurtSound(damagesource);
            }

            public SoundEvent getDeathSound0() {
                return this.getDeathSound();
            }

            public SoundEvent getFallDamageSound0(int fallHeight) {
                return this.getFallDamageSound(fallHeight);
            }
            // CraftBukkit end

        """);
        source.replace("head LivingEntity/isAlive()/block", "tail LivingEntity/isAlive()", """
                return !this.isRemoved() && this.getHealth() > 0.0F && !this.dead; // Paper - Check this.dead
        """);
        source.insert("before LivingEntity/causeFallDamage(float, float, DamageSource)/float_literal", """
                    // CraftBukkit start
                    if (!this.hurtServer((ServerLevel) this.level(), source, (float) i)) {
                        return true;
                    }
                    // CraftBukkit end
        """);
        source.replace("LivingEntity/causeFallDamage(float, float, DamageSource)/call hurt", """
                    // this.hurt(source, i); // CraftBukkit - moved up
        """);
        source.replace("LivingEntity/getDamageAfterArmorAbsorb(DamageSource, float)/call hurtArmor", """
                    // this.hurtArmor(damageSource, damageAmount); // CraftBukkit - actuallyHurt(DamageSource, float, EntityDamageEvent) for damage handling
        """);
        source.replace("LivingEntity/getDamageAfterMagicAbsorb(DamageSource, float)/call hasEffect", """
                    // CraftBukkit - Moved to handleEntityDamage(DamageSource, float)
                    if (false && this.hasEffect(MobEffects.DAMAGE_RESISTANCE) && !damageSource.is(DamageTypeTags.BYPASSES_RESISTANCE)) {
        """);
        source.replace("before LivingEntity/actuallyHurt(ServerLevel, DamageSource, float)", "after LivingEntity/actuallyHurt(ServerLevel, DamageSource, float)/level", """
            // CraftBukkit start
            private EntityDamageEvent handleEntityDamage(final DamageSource damagesource, float amount, final float invulnerabilityRelatedLastDamage) { // Paper - fix invulnerability reduction in EntityDamageEvent
                float originalDamage = amount;
                // Paper start - fix invulnerability reduction in EntityDamageEvent
                final com.google.common.base.Function<Double, Double> invulnerabilityReductionEquation = d -> {
                    if (invulnerabilityRelatedLastDamage == 0) return 0D; // no last damage, no reduction
                    // last damage existed, this means the reduction *technically* is (new damage - last damage).
                    // If the event damage was changed to something less than invul damage, hard lock it at 0.
                    if (d < invulnerabilityRelatedLastDamage) return 0D;
                    return (double) -invulnerabilityRelatedLastDamage;
                };
                final float originalInvulnerabilityReduction = invulnerabilityReductionEquation.apply((double) amount).floatValue();
                amount += originalInvulnerabilityReduction;
                // Paper end - fix invulnerability reduction in EntityDamageEvent

                com.google.common.base.Function<Double, Double> freezing = new com.google.common.base.Function<Double, Double>() {
                    @Override
                    public Double apply(Double f) {
                        if (damagesource.is(DamageTypeTags.IS_FREEZING) && LivingEntity.this.getType().is(EntityTypeTags.FREEZE_HURTS_EXTRA_TYPES)) {
                            return -(f - (f * 5.0F));
                        }
                        return -0.0;
                    }
                };
                float freezingModifier = freezing.apply((double) amount).floatValue();
                amount += freezingModifier;

                com.google.common.base.Function<Double, Double> hardHat = new com.google.common.base.Function<Double, Double>() {
                    @Override
                    public Double apply(Double f) {
                        if (damagesource.is(DamageTypeTags.DAMAGES_HELMET) && !LivingEntity.this.getItemBySlot(EquipmentSlot.HEAD).isEmpty()) {
                            return -(f - (f * 0.75F));
                        }
                        return -0.0;
                    }
                };
                float hardHatModifier = hardHat.apply((double) amount).floatValue();
                amount += hardHatModifier;

                com.google.common.base.Function<Double, Double> blocking = new com.google.common.base.Function<Double, Double>() {
                    @Override
                    public Double apply(Double f) {
                        return -((LivingEntity.this.isDamageSourceBlocked(damagesource)) ? f : 0.0);
                    }
                };
                float blockingModifier = blocking.apply((double) amount).floatValue();
                amount += blockingModifier;

                com.google.common.base.Function<Double, Double> armor = new com.google.common.base.Function<Double, Double>() {
                    @Override
                    public Double apply(Double f) {
                        return -(f - LivingEntity.this.getDamageAfterArmorAbsorb(damagesource, f.floatValue()));
                    }
                };
                float armorModifier = armor.apply((double) amount).floatValue();
                amount += armorModifier;

                com.google.common.base.Function<Double, Double> resistance = new com.google.common.base.Function<Double, Double>() {
                    @Override
                    public Double apply(Double f) {
                        if (!damagesource.is(DamageTypeTags.BYPASSES_EFFECTS) && LivingEntity.this.hasEffect(MobEffects.DAMAGE_RESISTANCE) && !damagesource.is(DamageTypeTags.BYPASSES_RESISTANCE)) {
                            int i = (LivingEntity.this.getEffect(MobEffects.DAMAGE_RESISTANCE).getAmplifier() + 1) * 5;
                            int j = 25 - i;
                            float f1 = f.floatValue() * (float) j;

                            return -(f - Math.max(f1 / 25.0F, 0.0F));
                        }
                        return -0.0;
                    }
                };
                float resistanceModifier = resistance.apply((double) amount).floatValue();
                amount += resistanceModifier;

                com.google.common.base.Function<Double, Double> magic = new com.google.common.base.Function<Double, Double>() {
                    @Override
                    public Double apply(Double f) {
                        return -(f - LivingEntity.this.getDamageAfterMagicAbsorb(damagesource, f.floatValue()));
                    }
                };
                float magicModifier = magic.apply((double) amount).floatValue();
                amount += magicModifier;

                com.google.common.base.Function<Double, Double> absorption = new com.google.common.base.Function<Double, Double>() {
                    @Override
                    public Double apply(Double f) {
                        return -(Math.max(f - Math.max(f - LivingEntity.this.getAbsorptionAmount(), 0.0F), 0.0F));
                    }
                };
                float absorptionModifier = absorption.apply((double) amount).floatValue();

                // Paper start - fix invulnerability reduction in EntityDamageEvent
                return CraftEventFactory.handleLivingEntityDamageEvent(this, damagesource, originalDamage, freezingModifier, hardHatModifier, blockingModifier, armorModifier, resistanceModifier, magicModifier, absorptionModifier, freezing, hardHat, blocking, armor, resistance, magic, absorption, (damageModifierDoubleMap, damageModifierFunctionMap) -> {
                    damageModifierFunctionMap.put(DamageModifier.INVULNERABILITY_REDUCTION, invulnerabilityReductionEquation);
                    damageModifierDoubleMap.put(DamageModifier.INVULNERABILITY_REDUCTION, (double) originalInvulnerabilityReduction);
                });
                // Paper end - fix invulnerability reduction in EntityDamageEvent
            }

            protected boolean actuallyHurt(ServerLevel level, final DamageSource damageSource, float amount, final EntityDamageEvent event) { // void -> boolean, add final
        """);
        source.replace("before LivingEntity/actuallyHurt(ServerLevel, DamageSource, float)/call getDamageAfterArmorAbsorb", "after LivingEntity/actuallyHurt(ServerLevel, DamageSource, float)/f1", """
                    if (event.isCancelled()) {
                        return false;
                    }

                    if (damageSource.getEntity() instanceof net.minecraft.world.entity.player.Player) {
                        // Paper start - PlayerAttackEntityCooldownResetEvent
                        //((net.minecraft.world.entity.player.Player) damagesource.getEntity()).resetAttackStrengthTicker(); // Moved from EntityHuman in order to make the cooldown reset get called after the damage event is fired
                        if (damageSource.getEntity() instanceof ServerPlayer) {
                            ServerPlayer player = (ServerPlayer) damageSource.getEntity();
                            if (new com.destroystokyo.paper.event.player.PlayerAttackEntityCooldownResetEvent(player.getBukkitEntity(), this.getBukkitEntity(), player.getAttackStrengthScale(0F)).callEvent()) {
                                player.resetAttackStrengthTicker();
                            }
                        } else {
                            ((net.minecraft.world.entity.player.Player) damageSource.getEntity()).resetAttackStrengthTicker();
                        }
                        // Paper end - PlayerAttackEntityCooldownResetEvent
                    }

                    // Resistance
                    if (event.getDamage(DamageModifier.RESISTANCE) < 0) {
                        float f3 = (float) -event.getDamage(DamageModifier.RESISTANCE);
                        if (f3 > 0.0F && f3 < 3.4028235E37F) {
                            if (this instanceof ServerPlayer) {
                                ((ServerPlayer) this).awardStat(Stats.DAMAGE_RESISTED, Math.round(f3 * 10.0F));
                            } else if (damageSource.getEntity() instanceof ServerPlayer) {
                                ((ServerPlayer) damageSource.getEntity()).awardStat(Stats.DAMAGE_DEALT_RESISTED, Math.round(f3 * 10.0F));
                            }
                        }
                    }

                    // Apply damage to helmet
                    if (damageSource.is(DamageTypeTags.DAMAGES_HELMET) && !this.getItemBySlot(EquipmentSlot.HEAD).isEmpty()) {
                        this.hurtHelmet(damageSource, amount);
                    }

                    // Apply damage to armor
                    if (!damageSource.is(DamageTypeTags.BYPASSES_ARMOR)) {
                        float armorDamage = (float) (event.getDamage() + event.getDamage(DamageModifier.BLOCKING) + event.getDamage(DamageModifier.HARD_HAT));
                        this.hurtArmor(damageSource, armorDamage);
                    }

                    // Apply blocking code // PAIL: steal from above
                    if (event.getDamage(DamageModifier.BLOCKING) < 0) {
                        this.hurtCurrentlyUsedShield((float) -event.getDamage(DamageModifier.BLOCKING));
                        Entity entity = damageSource.getDirectEntity();

                        if (!damageSource.is(DamageTypeTags.IS_PROJECTILE) && entity instanceof LivingEntity && entity.distanceToSqr(this) <= (200.0D * 200.0D)) { // Paper - Fix shield disable inconsistency & Check distance in entity interactions
                            this.blockUsingShield((LivingEntity) entity);
                        }
                    }

                    boolean human = this instanceof net.minecraft.world.entity.player.Player;
                    float originalDamage = (float) event.getDamage();
                    float absorptionModifier = (float) -event.getDamage(DamageModifier.ABSORPTION);
                    this.setAbsorptionAmount(Math.max(this.getAbsorptionAmount() - absorptionModifier, 0.0F));
                    float f1 = absorptionModifier;

                    if (f1 > 0.0F && f1 < 3.4028235E37F && this instanceof Player player) {
                        player.awardStat(Stats.DAMAGE_ABSORBED, Math.round(f1 * 10.0F));
                    }
                    // CraftBukkit end
        """);
        source.replace("before LivingEntity/actuallyHurt(ServerLevel, DamageSource, float)/not_equal_to", "before LivingEntity/actuallyHurt(ServerLevel, DamageSource, float)/use GameEvent", """
                    // CraftBukkit start
                    if (amount > 0 || !human) {
                        if (human) {
                            // PAIL: Be sure to drag all this code from the EntityHuman subclass each update.
                            ((net.minecraft.world.entity.player.Player) this).causeFoodExhaustion(damageSource.getFoodExhaustion(), org.bukkit.event.entity.EntityExhaustionEvent.ExhaustionReason.DAMAGED); // CraftBukkit - EntityExhaustionEvent
                            if (amount < 3.4028235E37F) {
                                ((net.minecraft.world.entity.player.Player) this).awardStat(Stats.DAMAGE_TAKEN, Math.round(amount * 10.0F));
                            }
                        }
                        // CraftBukkit end
                        this.getCombatTracker().recordDamage(damageSource, amount);
                        this.setHealth(this.getHealth() - amount);
                        // CraftBukkit start
                        if (!human) {
                            this.setAbsorptionAmount(this.getAbsorptionAmount() - amount);
                        }
        """);
        source.insert("after LivingEntity/actuallyHurt(ServerLevel, DamageSource, float)/use GameEvent", """
                        return true;
                    } else {
                        // Duplicate triggers if blocking
                        if (event.getDamage(DamageModifier.BLOCKING) < 0) {
                            if (this instanceof ServerPlayer) {
                                CriteriaTriggers.ENTITY_HURT_PLAYER.trigger((ServerPlayer) this, damageSource, originalDamage, amount, true); // Paper - fix taken/dealt param order
                                f1 = (float) -event.getDamage(DamageModifier.BLOCKING);
                                if (f1 > 0.0F && f1 < 3.4028235E37F) {
                                    ((ServerPlayer) this).awardStat(Stats.DAMAGE_BLOCKED_BY_SHIELD, Math.round(originalDamage * 10.0F));
                                }
                            }

                            if (damageSource.getEntity() instanceof ServerPlayer) {
                                CriteriaTriggers.PLAYER_HURT_ENTITY.trigger((ServerPlayer) damageSource.getEntity(), this, damageSource, originalDamage, amount, true); // Paper - fix taken/dealt param order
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
        source.replace("head LivingEntity/setArrowCount(int)", "tail LivingEntity/setArrowCount(int)", """
                // CraftBukkit start
                this.setArrowCount(count, false);
            }

            public final void setArrowCount(int count, boolean reset) {
                ArrowBodyCountChangeEvent event = CraftEventFactory.callArrowBodyCountChangeEvent(this, this.getArrowCount(), count, reset);
                if (event.isCancelled()) {
                    return;
                }
                this.entityData.set(DATA_ARROW_COUNT_ID, event.getNewAmount());
                // CraftBukkit end
        """);
        source.replace("head LivingEntity/onBelowWorld()/block", "tail LivingEntity/onBelowWorld()", """
                this.hurt(this.damageSources().fellOutOfWorld(), this.level().getWorld().getVoidDamageAmount()); // Paper - use configured void damage amount
        """);
        source.insert("tail LivingEntity/setItemSlot(EquipmentSlot, ItemStack)", """
            // CraftBukkit start
            public void setItemSlot(EquipmentSlot enumitemslot, ItemStack itemstack, boolean silent) {
                this.setItemSlot(enumitemslot, itemstack);
            }
            // CraftBukkit end

        """);
        source.insert("before LivingEntity/jumpFromGround()", """
            protected long lastJumpTime = 0L; // Paper - Prevent excessive velocity through repeated crits
        """);
        source.insert("before LivingEntity/jumpFromGround()/access x", """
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
        source.insert("before LivingEntity/jumpFromGround()/use f", """
                        if (canCrit) // Paper - Prevent excessive velocity through repeated crits
        """);
        source.replace("head LivingEntity/getFlyingSpeed()", "tail LivingEntity/getFlyingSpeed()", """
                return this.getControllingPassenger() instanceof net.minecraft.world.entity.player.Player ? this.getSpeed() * 0.1F : 0.02F;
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
        source.replace("LivingEntity/tick()/call detectEquipmentUpdates", """
                    this.detectEquipmentUpdatesPublic(); // CraftBukkit
        """);
        source.replace("before LivingEntity/tick()/block [17/28]", "after LivingEntity/tick()/block [21/28]", """
                // Paper start - stop large pitch and yaw changes from crashing the server
                this.yRotO += Math.round((this.getYRot() - this.yRotO) / 360.0F) * 360.0F;
        """);
        source.replace("LivingEntity/tick()/block [22/28]", """
                this.yBodyRotO += Math.round((this.yBodyRot - this.yBodyRotO) / 360.0F) * 360.0F;
        """);
        source.replace("LivingEntity/tick()/block [23/28]", """
                this.xRotO += Math.round((this.getXRot() - this.xRotO) / 360.0F) * 360.0F;
        """);
        source.replace("LivingEntity/tick()/block [24/28]", """
                this.yHeadRotO += Math.round((this.yHeadRot - this.yHeadRotO) / 360.0F) * 360.0F;
        """);
        source.replace("before LivingEntity/detectEquipmentUpdates()", "after LivingEntity/detectEquipmentUpdates()/modifiers", """
            public void detectEquipmentUpdatesPublic() { // CraftBukkit
        """);
        source.insert("before LivingEntity/collectEquipmentChanges()/equal_to", """
                        // Paper start - PlayerArmorChangeEvent
                        if (this instanceof ServerPlayer && equipmentSlot.getType() == EquipmentSlot.Type.HUMANOID_ARMOR) {
                            final org.bukkit.inventory.ItemStack oldItem = CraftItemStack.asBukkitCopy(itemStack);
                            final org.bukkit.inventory.ItemStack newItem = CraftItemStack.asBukkitCopy(itemBySlot);
                            new com.destroystokyo.paper.event.player.PlayerArmorChangeEvent((org.bukkit.entity.Player) this.getBukkitEntity(), com.destroystokyo.paper.event.player.PlayerArmorChangeEvent.SlotType.valueOf(equipmentSlot.name()), oldItem, newItem).callEvent();
                        }
                        // Paper end - PlayerArmorChangeEvent
        """);
        source.replace("before LivingEntity/handleEquipmentChanges(Map<EquipmentSlot, ItemStack>)/type_cast", "tail LivingEntity/handleEquipmentChanges(Map<EquipmentSlot, ItemStack>)", """
                ((ServerLevel)this.level()).getChunkSource().broadcast(this, new ClientboundSetEquipmentPacket(this.getId(), list, true)); // Paper - data sanitization
        """);
        source.insert("before LivingEntity/aiStep()/call jumpFromGround", """
                                if (new com.destroystokyo.paper.event.entity.EntityJumpEvent(getBukkitLivingEntity()).callEvent()) { // Paper - Entity Jump API
        """);
        source.insert("tail LivingEntity/aiStep()/block [16/30]", """
                                } else { this.setJumping(false); } // Paper - Entity Jump API; setJumping(false) stops a potential loop
        """);
        source.replace("LivingEntity/aiStep()/call isDeadOrDying", """
                if (!this.level().isClientSide && !this.isDeadOrDying() && !this.freezeLocked) { // Paper - Freeze Tick Lock API
        """);
        source.insert("before LivingEntity/aiStep()/call isSensitiveToWater", """
                // Paper start - Add EntityMoveEvent
                if (((ServerLevel) this.level()).hasEntityMoveEvent && !(this instanceof Player)) {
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
        source.insert("before LivingEntity/updateFallFlying()/boolean_literal", """
                        if (this.getSharedFlag(7) != false && !CraftEventFactory.callToggleGlideEvent(this, false).isCancelled()) // CraftBukkit
        """);
        source.replace("LivingEntity/pushEntities()/entities", """
                    // Paper start - don't run getEntities if we're not going to use its result
                    if (!this.isPushable()) {
                        return;
                    }

                    net.minecraft.world.scores.Team team = this.getTeam();
                    if (team != null && team.getCollisionRule() == net.minecraft.world.scores.Team.CollisionRule.NEVER) {
                        return;
                    }

                    int _int = serverLevel.getGameRules().getInt(GameRules.RULE_MAX_ENTITY_CRAMMING);
                    if (_int <= 0 && this.level().paperConfig().collisions.maxEntityCollisions <= 0) {
                        return;
                    }
                    // Paper end - don't run getEntities if we're not going to use its result
                    List<Entity> entities = this.level().getEntities(this, this.getBoundingBox(), EntitySelector.pushable(this, this.level().paperConfig().collisions.fixClimbingBypassingCrammingRule)); // Paper - Climbing should not bypass cramming gamerule
        """);
        source.replace("LivingEntity/pushEntities()/_int", """
                        // Paper - don't run getEntities if we're not going to use its result; moved up
        """);
        source.insert("before LivingEntity/pushEntities()/entity1", """
                        // Paper start - Cap entity collisions
                        this.numCollisions = Math.max(0, this.numCollisions - this.level().paperConfig().collisions.maxEntityCollisions);
        """);
        source.insert("before LivingEntity/pushEntities()/call doPush", """
                            if (this.numCollisions >= this.level().paperConfig().collisions.maxEntityCollisions) {
                                break;
                            }

                            entity1.numCollisions++;
                            this.numCollisions++;
                            // Paper end - Cap entity collisions
        """);
        source.insert("before LivingEntity/stopRiding()/vehicle", """
                // Paper start - Force entity dismount during teleportation
                this.stopRiding(false);
            }

            @Override
            public void stopRiding(boolean suppressCancellation) {
                // Paper end - Force entity dismount during teleportation
        """);
        source.replace("before LivingEntity/stopRiding()/use super", "after LivingEntity/stopRiding()/call level", """
                super.stopRiding(suppressCancellation); // Paper - Force entity dismount during teleportation
                if (vehicle != null && vehicle != this.getVehicle() && !this.level().isClientSide && vehicle.valid) { // Paper - don't process on world gen
        """);
        source.replace("head LivingEntity/onItemPickup(ItemEntity)", "after LivingEntity/onItemPickup(ItemEntity)/owner", """
                Entity owner = itemEntity.thrower != null ? this.level().getGlobalPlayerByUUID(itemEntity.thrower) : null; // Paper - check global player list where appropriate
        """);
        source.replace("LivingEntity/take(Entity, int)/type_cast", """
                    ((ServerLevel)this.level()).getChunkSource().broadcastAndSend(this, new ClientboundTakeItemEntityPacket(entity.getId(), this.getId(), amount)); // Paper - broadcast with collector as source
        """);
        source.replace("LivingEntity/hasLineOfSight(Entity, ClipContext.Block, ClipContext.Fluid, double)/equal_to", """
                    // Paper - diff on change - used in CraftLivingEntity#hasLineOfSight(Location) and CraftWorld#lineOfSightExists
                    return !(vec31.distanceToSqr(vec3) > 128.0D * 128.0D) && this.level().clip(new ClipContext(vec3, vec31, block, fluid, this)).getType() == HitResult.Type.MISS; // Paper - Perf: Use distance squared
        """);
        source.replace("head LivingEntity/isPickable()/block", "tail LivingEntity/isPickable()", """
                return !this.isRemoved() && this.collides; // CraftBukkit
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
            }

            // CraftBukkit start - collidable API
            @Override
            public boolean canCollideWithBukkit(Entity entity) {
                return this.isPushable() && this.collides != this.collidableExemptions.contains(entity.getUUID());
        """);
        source.insert("after LivingEntity/isPushable()", """
            // CraftBukkit end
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
                if ((--this.useItemRemaining == 0 || shouldLagCompensate) && !this.level().isClientSide && !usingItem.useOnRelease()) {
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
                if (!itemInHand.isEmpty() && !this.isUsingItem() || forceUpdate) { // Paper - Prevent consuming the wrong itemstack
        """);
        source.replace("LivingEntity/startUsingItem(InteractionHand)/call getUseDuration", """
                    // Paper start - lag compensate eating
                    this.useItemRemaining = this.totalEatTimeTicks = itemInHand.getUseDuration(this);
                    this.eatStartTime = System.nanoTime();
                    // Paper end - lag compensate eating
        """);
        source.replace("LivingEntity/onSyncedDataUpdated(EntityDataAccessor<?>)/int_literal", """
                        // Paper start - lag compensate eating
                        this.useItemRemaining = this.totalEatTimeTicks = 0;
                        this.eatStartTime = -1L;
                        // Paper end - lag compensate eating
        """);
        source.replace("LivingEntity/completeUsingItem()/itemStack", """
                            this.startUsingItem(this.getUsedItemHand(), true); // Paper - Prevent consuming the wrong itemstack
                            // CraftBukkit start - fire PlayerItemConsumeEvent
                            ItemStack itemStack;
                            PlayerItemConsumeEvent event = null; // Paper
                            if (this instanceof ServerPlayer serverPlayer) {
                                org.bukkit.inventory.ItemStack craftItem = CraftItemStack.asBukkitCopy(this.useItem);
                                org.bukkit.inventory.EquipmentSlot hand = org.bukkit.craftbukkit.CraftEquipmentSlot.getHand(usedItemHand);
                                event = new PlayerItemConsumeEvent((org.bukkit.entity.Player) this.getBukkitEntity(), craftItem, hand); // Paper
                                this.level().getCraftServer().getPluginManager().callEvent(event);

                                if (event.isCancelled()) {
                                    // Update client
                                    Consumable consumable = this.useItem.get(DataComponents.CONSUMABLE);
                                    if (consumable != null) {
                                        consumable.cancelUsingItem(serverPlayer, this.useItem);
                                    }
                                    serverPlayer.getBukkitEntity().updateInventory();
                                    serverPlayer.getBukkitEntity().updateScaledHealth();
                                    this.stopUsingItem(); // Paper - event is using an item, clear active item to reset its use
                                    return;
                                }

                                itemStack = (craftItem.equals(event.getItem())) ? this.useItem.finishUsingItem(this.level(), this) : CraftItemStack.asNMSCopy(event.getItem()).finishUsingItem(this.level(), this);
                            } else {
                                itemStack = this.useItem.finishUsingItem(this.level(), this);
                            }
                            // Paper start - save the default replacement item and change it if necessary
                            final ItemStack defaultReplacement = itemStack;
                            if (event != null && event.getReplacement() != null) {
                                itemStack = CraftItemStack.asNMSCopy(event.getReplacement());
                            }
                            // Paper end
                            // CraftBukkit end
        """);
        source.insert("after LivingEntity/completeUsingItem()/call stopUsingItem", """
                            // Paper start
                            if (this instanceof ServerPlayer) {
                                ((ServerPlayer) this).getBukkitEntity().updateInventory();
                            }
                            // Paper end
        """);
        source.insert("before LivingEntity/releaseUsingItem()/call level", """
                    if (this instanceof ServerPlayer) new io.papermc.paper.event.player.PlayerStopUsingItemEvent((org.bukkit.entity.Player) getBukkitEntity(), useItem.asBukkitMirror(), getTicksUsingItem()).callEvent(); // Paper - Add PlayerStopUsingItemEvent
        """);
        source.replace("before LivingEntity/stopUsingItem()/access useItemRemaining", "tail LivingEntity/stopUsingItem()", """
                // Paper start - lag compensate eating
                this.useItemRemaining = this.totalEatTimeTicks = 0;
                this.eatStartTime = -1L;
                // Paper end - lag compensate eating
        """);
        source.replace("LivingEntity/getItemBlockingWith()/minus", """
                        return item.getUseDuration(this.useItem, this) - this.useItemRemaining < this.getShieldBlockingDelay() ? null : this.useItem; // Paper - Make shield blocking delay configurable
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
        source.insert("head LivingEntity/randomTeleport(double, double, double, boolean)", """
                // CraftBukkit start
                return this.randomTeleport(x, y, z, broadcastTeleport, org.bukkit.event.player.PlayerTeleportEvent.TeleportCause.UNKNOWN).orElse(false);
            }

            public Optional<Boolean> randomTeleport(double x, double y, double z, boolean broadcastTeleport, org.bukkit.event.player.PlayerTeleportEvent.TeleportCause cause) {
                // CraftBukkit end
        """);
        source.replace("head LivingEntity/randomTeleport(double, double, double, boolean)/block [6/11]", "before LivingEntity/randomTeleport(double, double, double, boolean)/call noCollision", """
                        // CraftBukkit start - Teleport event
                        // first set position, to check if the place to teleport is valid
                        this.setPos(x, d, z);
        """);
        source.insert("tail LivingEntity/randomTeleport(double, double, double, boolean)/block [6/11]", """
                        // now revert and call event if the teleport place is valid
                        this.setPos(x1, y1, z1);

                        if (flag) {
                            if (!(this instanceof ServerPlayer)) {
                                EntityTeleportEvent teleport = new EntityTeleportEvent(this.getBukkitEntity(), new Location(this.level().getWorld(), x1, y1, z1), new Location(this.level().getWorld(), x, d, z));
                                this.level().getCraftServer().getPluginManager().callEvent(teleport);
                                if (!teleport.isCancelled() && teleport.getTo() != null) { // Paper
                                    Location to = teleport.getTo();
                                    this.teleportTo(to.getX(), to.getY(), to.getZ());
                                } else {
                                    return Optional.empty();
                                }
                            } else {
                                // player teleport event is called in the underlining code
                                if (!((ServerPlayer) this).connection.teleport(x, d, z, this.getYRot(), this.getXRot(), cause)) {
                                    return Optional.empty();
                                }
                            }
                        }
                        // CraftBukkit end
        """);
        source.replace("before LivingEntity/randomTeleport(double, double, double, boolean)/use x1", "tail LivingEntity/randomTeleport(double, double, double, boolean)/block [8/11]", """
                    // this.teleportTo(x1, y1, z1); // CraftBukkit - already set the location back
                    return Optional.of(false); // CraftBukkit
        """);
        source.replace("before LivingEntity/randomTeleport(double, double, double, boolean)/return [2/2]", "tail LivingEntity/randomTeleport(double, double, double, boolean)/block [9/11]", """
                    return Optional.of(true); // CraftBukkit
        """);
    }
}
