package io.papermc.paper.transforms.net.minecraft.world.entity.player;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Player implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("Player/enderChestInventory", """
            protected PlayerEnderChestContainer enderChestInventory = new PlayerEnderChestContainer(this); // CraftBukkit - add "this" to constructor
        """);
        source.replace("Player/hurtDir", """
            public float hurtDir; // Paper - protected -> public
        """);
        source.insert("after Player/currentImpulseContextResetGraceTime", """
            public boolean affectsSpawning = true; // Paper - Affects Spawning API
            public net.kyori.adventure.util.TriState flyingFallDamage = net.kyori.adventure.util.TriState.NOT_SET; // Paper - flying fall damage

            // CraftBukkit start
            public boolean fauxSleeping;
            public int oldLevel = -1;

            @Override
            public org.bukkit.craftbukkit.entity.CraftHumanEntity getBukkitEntity() {
                return (org.bukkit.craftbukkit.entity.CraftHumanEntity) super.getBukkitEntity();
            }
            // CraftBukkit end
        """);
        source.insert("before Player/tick()/if [4/17]", """
                    // Paper start - Add PlayerDeepSleepEvent
                    if (this.sleepCounter == SLEEP_DURATION) {
                        if (!new io.papermc.paper.event.player.PlayerDeepSleepEvent((org.bukkit.entity.Player) getBukkitEntity()).callEvent()) {
                            this.sleepCounter = Integer.MIN_VALUE;
                        }
                    }
                    // Paper end - Add PlayerDeepSleepEvent
        """);
        source.replace("Player/tick()/call closeContainer", """
                    this.closeContainer(org.bukkit.event.inventory.InventoryCloseEvent.Reason.CANT_USE); // Paper - Inventory close reason
        """);
        source.replace("head Player/turtleHelmetTick()", "tail Player/turtleHelmetTick()", """
                this.addEffect(new MobEffectInstance(MobEffects.WATER_BREATHING, 200, 0, false, false, true), org.bukkit.event.entity.EntityPotionEffectEvent.Cause.TURTLE_HELMET); // CraftBukkit
        """);
        source.insert("before Player/closeContainer()", """
            // Paper start - Inventory close reason; unused code, but to keep signatures aligned
            public void closeContainer(org.bukkit.event.inventory.InventoryCloseEvent.Reason reason) {
                this.closeContainer();
                this.containerMenu = this.inventoryMenu;
            }
            // Paper end - Inventory close reason
            // Paper start - special close for unloaded inventory
            public void closeUnloadedInventory(org.bukkit.event.inventory.InventoryCloseEvent.Reason reason) {
                this.containerMenu = this.inventoryMenu;
            }
            // Paper end - special close for unloaded inventory

        """);
        source.replace("before Player/rideTick()/boolean_literal", "before Player/rideTick()/use super", """
                    // CraftBukkit start - SPIGOT-7316: no longer passenger, dismount and return
                    if (!this.isPassenger()) {
                        this.setShiftKeyDown(false);
                        return;
                    }
                }
                {
                    // CraftBukkit end
        """);
        source.insert("before Player/aiStep()/call removeEntitiesOnShoulder", """
                    if (!this.level().paperConfig().entities.behavior.parrotsAreUnaffectedByPlayerMovement) // Paper - Add option to make parrots stay
        """);
        source.insert("before Player/drop(ItemStack, boolean, boolean)/if", """
                // CraftBukkit start - SPIGOT-2942: Add boolean to call event
                return this.drop(droppedItem, dropAround, includeThrowerName, true);
            }

            @Nullable
            public ItemEntity drop(ItemStack droppedItem, boolean dropAround, boolean includeThrowerName, boolean callEvent) {
                // CraftBukkit end
        """);
        source.replace("Player/hurtServer(ServerLevel, DamageSource, float)/call removeEntitiesOnShoulder", """
                        // this.removeEntitiesOnShoulder(); // CraftBukkit - moved down
        """);
        source.replace("after Player/hurtServer(ServerLevel, DamageSource, float)/access PEACEFUL", "tail Player/hurtServer(ServerLevel, DamageSource, float)/block [8/10]", """
                                return false; // CraftBukkit - f = 0.0f -> return false
        """);
        source.replace("Player/hurtServer(ServerLevel, DamageSource, float)/use super", """
                        // return amount != 0.0F && super.hurtServer(level, damageSource, amount);
                        // CraftBukkit start - Don't filter out 0 damage
                        boolean damaged = super.hurtServer(level, damageSource, amount);
                        if (damaged) {
                            this.removeEntitiesOnShoulder();
                        }
                        return damaged;
                        // CraftBukkit end
        """);
        source.replace("Player/blockUsingShield(LivingEntity)/call disableShield", """
                    this.disableShield(itemBlockingWith, entity); // Paper - Add PlayerShieldDisableEvent
        """);
        source.replace("head Player/canHarmPlayer(Player)", "tail Player/canHarmPlayer(Player)", """
                // CraftBukkit start - Change to check OTHER player's scoreboard team according to API
                // To summarize this method's logic, it's "Can parameter hurt this"
                org.bukkit.scoreboard.Team team;
                if (other instanceof ServerPlayer) {
                    ServerPlayer thatPlayer = (ServerPlayer) other;
                    team = thatPlayer.getBukkitEntity().getScoreboard().getPlayerTeam(thatPlayer.getBukkitEntity());
                    if (team == null || team.allowFriendlyFire()) {
                        return true;
                    }
                } else {
                    // This should never be called, but is implemented anyway
                    org.bukkit.OfflinePlayer thisPlayer = other.level().getCraftServer().getOfflinePlayer(other.getScoreboardName());
                    team = other.level().getCraftServer().getScoreboardManager().getMainScoreboard().getPlayerTeam(thisPlayer);
                    if (team == null || team.allowFriendlyFire()) {
                        return true;
                    }
                }

                if (this instanceof ServerPlayer) {
                    return !team.hasPlayer(((ServerPlayer) this).getBukkitEntity());
                }
                return !team.hasPlayer(this.level().getCraftServer().getOfflinePlayer(this.getScoreboardName()));
                // CraftBukkit end
        """);
        source.replace("head Player/actuallyHurt(ServerLevel, DamageSource, float)", "after Player/actuallyHurt(ServerLevel, DamageSource, float)/level", """
            // CraftBukkit start
            protected boolean actuallyHurt(ServerLevel level, DamageSource damageSource, float amount, org.bukkit.event.entity.EntityDamageEvent event) { // void -> boolean
                if (true) {
                    return super.actuallyHurt(level, damageSource, amount, event);
                }
                // CraftBukkit end
        """);
        source.replace("Player/actuallyHurt(ServerLevel, DamageSource, float)/call getFoodExhaustion", """
                        this.causeFoodExhaustion(damageSource.getFoodExhaustion(), org.bukkit.event.entity.EntityExhaustionEvent.ExhaustionReason.DAMAGED); // CraftBukkit - EntityExhaustionEvent
        """);
        source.insert("tail Player/actuallyHurt(ServerLevel, DamageSource, float)", """
                return false; // CraftBukkit
        """);
        source.replace("head Player/removeVehicle()/block", "after Player/removeVehicle()/use super", """
                // Paper start - Force entity dismount during teleportation
                this.removeVehicle(false);
            }
            @Override
            public void removeVehicle(boolean suppressCancellation) {
                super.removeVehicle(suppressCancellation);
                // Paper end - Force entity dismount during teleportation
        """);
        source.replace("head Player/isImmobile()/block", "tail Player/isImmobile()", """
                return super.isImmobile() || this.isSleeping() || this.isRemoved() || !valid; // Paper - player's who are dead or not in a world shouldn't move...
        """);
        source.replace("head Player/attack(Entity)", "after Player/attack(Entity)/call skipAttackInteraction", """
                // Paper start - PlayerAttackEntityEvent
                boolean willAttack = target.isAttackable() && !target.skipAttackInteraction(this); // Vanilla logic
                io.papermc.paper.event.player.PrePlayerAttackEntityEvent playerAttackEntityEvent = new io.papermc.paper.event.player.PrePlayerAttackEntityEvent(
                    (org.bukkit.entity.Player) this.getBukkitEntity(),
                    target.getBukkitEntity(),
                    willAttack
                );

                if (playerAttackEntityEvent.callEvent() && willAttack) { // Logic moved to willAttack local variable.
                    {
                // Paper end - PlayerAttackEntityEvent
        """);
        source.replace("Player/attack(Entity)/call resetAttackStrengthTicker", """
                        // this.resetAttackStrengthTicker(); // CraftBukkit - Moved to EntityLiving to reset the cooldown after the damage is dealt
        """);
        source.replace("before Player/attack(Entity)/projectile", "after Player/attack(Entity)/block [4/37]", """
                            && target instanceof Projectile projectile) {
                                // CraftBukkit start
                                if (org.bukkit.craftbukkit.event.CraftEventFactory.handleNonLivingEntityDamageEvent(target, damageSource, f1, false)) {
                                    return;
                                }
                                if (projectile.deflect(ProjectileDeflection.AIM_DEFLECT, this, this, true)) {
                                    this.level().playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.PLAYER_ATTACK_NODAMAGE, this.getSoundSource());
                                    return;
                                }
                        }
                        {
                            // CraftBukkit end
        """);
        source.replace("head Player/attack(Entity)/block [7/37]", "after Player/attack(Entity)/access PLAYER_ATTACK_KNOCKBACK", """
                                    this.sendSoundEffect(this, this.getX(), this.getY(), this.getZ(), SoundEvents.PLAYER_ATTACK_KNOCKBACK, this.getSoundSource(), 1.0F, 1.0F); // Paper - send while respecting visibility
        """);
        source.insert("after Player/attack(Entity)/flag2", """
                                flag2 = flag2 && !this.level().paperConfig().entities.behavior.disablePlayerCrits; // Paper - Toggleable player crits
        """);
        source.insert("head Player/attack(Entity)/block [9/37]", """
                                    damageSource = damageSource.critical(true); // Paper start - critical damage API
        """);
        source.insert("after Player/attack(Entity)/divide [1/4]", """
                                                , this, io.papermc.paper.event.entity.EntityKnockbackEvent.Cause.ENTITY_ATTACK // Paper - knockback events
        """);
        source.insert("after Player/attack(Entity)/divide [3/4]", """
                                                , this // Paper - Add EntityKnockbackByEntityEvent and EntityPushedByEntityAttackEvent
        """);
        source.insert("before Player/attack(Entity)/call setSprinting", """
                                        // Paper start - Configurable sprint interruption on attack
                                        if (!this.level().paperConfig().misc.disableSprintInterruptionOnAttack) {
        """);
        source.insert("after Player/attack(Entity)/call setSprinting", """
                                        }
                                        // Paper end - Configurable sprint interruption on attack
        """);
        source.insert("after Player/attack(Entity)/f6", """
                                                // CraftBukkit start - Only apply knockback if the damage hits
                                                if (!livingEntity2.hurtServer((ServerLevel) this.level(), this.damageSources().playerAttack(this).sweep().critical(flag2), f6)) { // Paper - add critical damage API
                                                    continue;
                                                }
                                                // CraftBukkit end
        """);
        source.insert("after Player/attack(Entity)/divide [4/4]", """
                                                    , this, io.papermc.paper.event.entity.EntityKnockbackEvent.Cause.SWEEP_ATTACK // CraftBukkit // Paper - knockback events
        """);
        source.replace("Player/attack(Entity)/use f6", """
                                                // CraftBukkit - moved up
        """);
        source.replace("before Player/attack(Entity)/use this [38/62]", "after Player/attack(Entity)/access PLAYER_ATTACK_SWEEP", """
                                        this.sendSoundEffect(this, this.getX(), this.getY(), this.getZ(), SoundEvents.PLAYER_ATTACK_SWEEP, this.getSoundSource(), 1.0F, 1.0F); // Paper - send while respecting visibility
        """);
        source.insert("before Player/attack(Entity)/call send", """
                                        // CraftBukkit start - Add Velocity Event
                                        boolean cancelled = false;
                                        org.bukkit.entity.Player player = (org.bukkit.entity.Player) target.getBukkitEntity();
                                        org.bukkit.util.Vector velocity = org.bukkit.craftbukkit.util.CraftVector.toBukkit(deltaMovement);

                                        org.bukkit.event.player.PlayerVelocityEvent event = new org.bukkit.event.player.PlayerVelocityEvent(player, velocity.clone());
                                        this.level().getCraftServer().getPluginManager().callEvent(event);

                                        if (event.isCancelled()) {
                                            cancelled = true;
                                        } else if (!velocity.equals(event.getVelocity())) {
                                            player.setVelocity(event.getVelocity());
                                        }

                                        if (!cancelled) {
        """);
        source.insert("after Player/attack(Entity)/use deltaMovement", """
                                        }
                                        // CraftBukkit end
        """);
        source.replace("head Player/attack(Entity)/block [22/37]", "after Player/attack(Entity)/access PLAYER_ATTACK_CRIT", """
                                        this.sendSoundEffect(this, this.getX(), this.getY(), this.getZ(), SoundEvents.PLAYER_ATTACK_CRIT, this.getSoundSource(), 1.0F, 1.0F); // Paper - send while respecting visibility
        """);
        source.replace("head Player/attack(Entity)/block [24/37]", "after Player/attack(Entity)/access PLAYER_ATTACK_STRONG", """
                                            this.sendSoundEffect(
                                                    this, this.getX(), this.getY(), this.getZ(), SoundEvents.PLAYER_ATTACK_STRONG, this.getSoundSource(), 1.0F, 1.0F // Paper - send while respecting visibility
        """);
        source.replace("head Player/attack(Entity)/block [25/37]", "after Player/attack(Entity)/access PLAYER_ATTACK_WEAK", """
                                            this.sendSoundEffect(
                                                    this, this.getX(), this.getY(), this.getZ(), SoundEvents.PLAYER_ATTACK_WEAK, this.getSoundSource(), 1.0F, 1.0F // Paper - send while respecting visibility
        """);
        source.replace("Player/attack(Entity)/call causeFoodExhaustion", """
                                    this.causeFoodExhaustion(this.level().spigotConfig.combatExhaustion, org.bukkit.event.entity.EntityExhaustionEvent.ExhaustionReason.ATTACK); // CraftBukkit - EntityExhaustionEvent // Spigot - Change to use configurable value
        """);
        source.replace("head Player/attack(Entity)/block [37/37]", "tail Player/attack(Entity)/block [37/37]", """
                                    this.sendSoundEffect(this, this.getX(), this.getY(), this.getZ(), SoundEvents.PLAYER_ATTACK_NODAMAGE, this.getSoundSource(), 1.0F, 1.0F); // Paper - send while respecting visibility
                                    // CraftBukkit start - resync on cancelled event
                                    if (this instanceof ServerPlayer) {
                                        ((ServerPlayer) this).getBukkitEntity().updateInventory();
                                    }
                                    // CraftBukkit end
        """);
        source.insert("before Player/disableShield(ItemStack)", """
            @io.papermc.paper.annotation.DoNotUse @Deprecated // Paper - Add PlayerShieldDisableEvent
        """);
        source.replace("head Player/disableShield(ItemStack)", "after Player/disableShield(ItemStack)/use stack", """
                // Paper start - Add PlayerShieldDisableEvent
                this.disableShield(stack, null);
            }
            public void disableShield(ItemStack stack, @Nullable LivingEntity attacker) {
                final org.bukkit.entity.Entity finalAttacker = attacker != null ? attacker.getBukkitEntity() : null;
                if (finalAttacker != null) {
                    final io.papermc.paper.event.player.PlayerShieldDisableEvent shieldDisableEvent = new io.papermc.paper.event.player.PlayerShieldDisableEvent((org.bukkit.entity.Player) getBukkitEntity(), finalAttacker, 100);
                    if (!shieldDisableEvent.callEvent()) return;
                    this.getCooldowns().addCooldown(stack, shieldDisableEvent.getCooldown());
                } else {
                    this.getCooldowns().addCooldown(stack, 100);
                }
                // Paper end - Add PlayerShieldDisableEvent
        """);
        source.replace("Player/remove(Entity.RemovalReason)/use super", """
                // CraftBukkit start - add Bukkit remove cause
                this.remove(reason, null);
            }

            @Override
            public void remove(Entity.RemovalReason reason, org.bukkit.event.entity.EntityRemoveEvent.Cause eventCause) {
                super.remove(reason, eventCause);
                // CraftBukkit end
        """);
        source.insert("head Player/startSleepInBed(BlockPos)", """
                // CraftBukkit start
                return this.startSleepInBed(bedPos, false);
            }

            public Either<Player.BedSleepingProblem, Unit> startSleepInBed(BlockPos bedPos, boolean force) {
                // CraftBukkit end
        """);
        source.replace("Player/causeFallDamage(float, float, DamageSource)/access mayfly", """
                if (this.abilities.mayfly && !this.flyingFallDamage.toBooleanOrElse(false)) { // Paper - flying fall damage
        """);
        source.replace("head Player/startFallFlying()", "tail Player/startFallFlying()", """
                // CraftBukkit start
                if (!org.bukkit.craftbukkit.event.CraftEventFactory.callToggleGlideEvent(this, true).isCancelled()) {
                    this.setSharedFlag(7, true);
                } else {
                    // SPIGOT-5542: must toggle like below
                    this.setSharedFlag(7, true);
                    this.setSharedFlag(7, false);
                }
                // CraftBukkit end
        """);
        source.insert("head Player/stopFallFlying()", """
                // CraftBukkit start
                if (!org.bukkit.craftbukkit.event.CraftEventFactory.callToggleGlideEvent(this, false).isCancelled()) {
        """);
        source.insert("tail Player/stopFallFlying()", """
                }
                // CraftBukkit end
        """);
        source.replace("tail Player/getXpNeededForNextLevel()/block [2/3]", "before Player/getXpNeededForNextLevel()/conditional_expression", """
                } else { // Paper - diff on change; calculateTotalExperiencePoints
        """);
        source.insert("before Player/causeFoodExhaustion(float)", """
            // Paper start - send while respecting visibility
            private static void sendSoundEffect(Player fromEntity, double x, double y, double z, SoundEvent soundEffect, SoundSource soundCategory, float volume, float pitch) {
                fromEntity.level().playSound(fromEntity, x, y, z, soundEffect, soundCategory, volume, pitch); // This will not send the effect to the entity itself
                if (fromEntity instanceof ServerPlayer serverPlayer) {
                    serverPlayer.connection.send(new net.minecraft.network.protocol.game.ClientboundSoundPacket(net.minecraft.core.registries.BuiltInRegistries.SOUND_EVENT.wrapAsHolder(soundEffect), soundCategory, x, y, z, volume, pitch, fromEntity.random.nextLong()));
                }
            }
            // Paper end - send while respecting visibility

        """);
        source.insert("head Player/causeFoodExhaustion(float)", """
                // CraftBukkit start
                this.causeFoodExhaustion(exhaustion, org.bukkit.event.entity.EntityExhaustionEvent.ExhaustionReason.UNKNOWN);
            }

            public void causeFoodExhaustion(float exhaustion, org.bukkit.event.entity.EntityExhaustionEvent.ExhaustionReason reason) {
                // CraftBukkit end
        """);
        source.replace("Player/causeFoodExhaustion(float)/use exhaustion", """
                        // CraftBukkit start
                        org.bukkit.event.entity.EntityExhaustionEvent event = org.bukkit.craftbukkit.event.CraftEventFactory.callPlayerExhaustionEvent(this, reason, exhaustion);
                        if (!event.isCancelled()) {
                            this.foodData.addExhaustion(event.getExhaustion());
                        }
                        // CraftBukkit end
        """);
        source.insert("before Player/setItemSlot(EquipmentSlot, ItemStack)/call verifyEquippedItem", """
                // CraftBukkit start
                this.setItemSlot(slot, stack, false);
            }

            @Override
            public void setItemSlot(EquipmentSlot slot, ItemStack stack, boolean silent) {
                // CraftBukkit end
        """);
        source.replace("Player/setItemSlot(EquipmentSlot, ItemStack)/access items", """
                    this.onEquipItem(slot, this.inventory.items.set(this.inventory.selected, stack), stack, silent); // CraftBukkit
        """);
        source.replace("Player/setItemSlot(EquipmentSlot, ItemStack)/int_literal", """
                    this.onEquipItem(slot, this.inventory.offhand.set(0, stack), stack, silent); // CraftBukkit
        """);
        source.replace("Player/setItemSlot(EquipmentSlot, ItemStack)/access armor", """
                    this.onEquipItem(slot, this.inventory.armor.set(slot.getIndex(), stack), stack, silent); // CraftBukkit
        """);
        source.replace("Player/removeEntitiesOnShoulder()/call getShoulderEntityLeft", """
                    // CraftBukkit start
                    if (this.respawnEntityOnShoulder(this.getShoulderEntityLeft())) {
                        this.setShoulderEntityLeft(new CompoundTag());
                    }
                    if (this.respawnEntityOnShoulder(this.getShoulderEntityRight())) {
                        this.setShoulderEntityRight(new CompoundTag());
                    }
                    // CraftBukkit end
                }
            }

            // Paper start - release entity api
            public Entity releaseLeftShoulderEntity() {
                Entity entity = this.respawnEntityOnShoulder0(this.getShoulderEntityLeft());
                if (entity != null) {
        """);
        source.replace("Player/removeEntitiesOnShoulder()/call getShoulderEntityRight", """
                }
                return entity;
            }

            public Entity releaseRightShoulderEntity() {
                Entity entity = this.respawnEntityOnShoulder0(this.getShoulderEntityRight());
                if (entity != null) {
        """);
        source.insert("tail Player/removeEntitiesOnShoulder()", """
                return entity;
        """);
        source.insert("after Player/removeEntitiesOnShoulder()", """
            // Paper end - release entity api
        """);
        source.replace("before Player/respawnEntityOnShoulder(CompoundTag)", "after Player/respawnEntityOnShoulder(CompoundTag)/modifiers", """
            private boolean respawnEntityOnShoulder(CompoundTag entityCompound) { // CraftBukkit void->boolean
            // Paper start - release entity api - return entity - overload
                return this.respawnEntityOnShoulder0(entityCompound) != null;
            }
            @Nullable
            private Entity respawnEntityOnShoulder0(CompoundTag entityCompound) { // CraftBukkit void->boolean
            // Paper end - release entity api - return entity - overload
        """);
        source.replace("Player/respawnEntityOnShoulder(CompoundTag)/entity", """
                    return EntityType.create(entityCompound, this.level(), EntitySpawnReason.LOAD).map((entity) -> { // CraftBukkit
        """);
        source.replace("before Player/respawnEntityOnShoulder(CompoundTag)/use ServerLevel", "after Player/respawnEntityOnShoulder(CompoundTag)/call ifPresent", """
                        return ((ServerLevel)this.level()).addWithUUID(entity, org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason.SHOULDER_ENTITY) ? entity : null; // CraftBukkit // Paper start - release entity api - return entity
                    }).orElse(null); // CraftBukkit // Paper end - release entity api - return entity
        """);
        source.insert("tail Player/respawnEntityOnShoulder(CompoundTag)", """
                return null; // Paper - return null
        """);
        source.insert("before Player/getProjectile(ItemStack)", """
            // Paper start - PlayerReadyArrowEvent
            protected boolean tryReadyArrow(ItemStack bow, ItemStack itemstack) {
                return !(this instanceof ServerPlayer) ||
                        new com.destroystokyo.paper.event.player.PlayerReadyArrowEvent(
                            ((ServerPlayer) this).getBukkitEntity(),
                            org.bukkit.craftbukkit.inventory.CraftItemStack.asCraftMirror(bow),
                            org.bukkit.craftbukkit.inventory.CraftItemStack.asCraftMirror(itemstack)
                        ).callEvent();
            }
            // Paper end - PlayerReadyArrowEvent

        """);
        source.replace("Player/getProjectile(ItemStack)/use Predicate", """
                    Predicate<ItemStack> supportedHeldProjectiles = ((ProjectileWeaponItem)shootable.getItem()).getSupportedHeldProjectiles().and(item -> this.tryReadyArrow(shootable, item)); // Paper - PlayerReadyArrowEvent
        """);
        source.replace("Player/getProjectile(ItemStack)/assignment", """
                        supportedHeldProjectiles = ((ProjectileWeaponItem)shootable.getItem()).getAllSupportedProjectiles().and(item -> this.tryReadyArrow(shootable, item)); // Paper - PlayerReadyArrowEvent
        """);
    }
}
