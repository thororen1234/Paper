package io.papermc.paper.transforms.net.minecraft.world.entity.player;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Player implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("after Player/fishing", "after Player/hurtDir", """
            public float hurtDir; // Paper - protected -> public
            public boolean affectsSpawning = true; // Paper - Affects Spawning API
            public net.kyori.adventure.util.TriState flyingFallDamage = net.kyori.adventure.util.TriState.NOT_SET; // Paper - flying fall damage
        """);
        source.insert("before Player/tick()/if [4/15]", """
                    // Paper start - Add PlayerDeepSleepEvent
                    if (this.sleepCounter == SLEEP_DURATION) {
                        if (!new io.papermc.paper.event.player.PlayerDeepSleepEvent((org.bukkit.entity.Player) getBukkitEntity()).callEvent()) {
                            this.sleepCounter = Integer.MIN_VALUE;
                        }
                    }
                    // Paper end - Add PlayerDeepSleepEvent
        """);
        source.replace("after Player/tick()/null_literal", "after Player/tick()/call closeContainer", """
                    this.closeContainer(org.bukkit.event.inventory.InventoryCloseEvent.Reason.CANT_USE); // Paper - Inventory close reason
        """);
        source.insert("before Player/closeContainer()", """
            // Paper start - Inventory close reason; unused code, but to keep signatures aligned
            public void closeContainer(org.bukkit.event.inventory.InventoryCloseEvent.Reason reason) {
                closeContainer();
                this.containerMenu = this.inventoryMenu;
            }
            // Paper end - Inventory close reason
            // Paper start - special close for unloaded inventory
            public void closeUnloadedInventory(org.bukkit.event.inventory.InventoryCloseEvent.Reason reason) {
                this.containerMenu = this.inventoryMenu;
            }
            // Paper end - special close for unloaded inventory

        """);
        source.insert("after Player/aiStep()/conditional_or", """
                    if (!this.level().paperConfig().entities.behavior.parrotsAreUnaffectedByPlayerMovement) // Paper - Add option to make parrots stay
        """);
        source.insert("after Player/drop(ItemStack, boolean, boolean, boolean)/d0", """
                    // Paper start
                    ItemStack tmp = itemstack.copy();
                    itemstack.setCount(0);
                    itemstack = tmp;
                    // Paper end
        """);
        source.replace("after Player/drop(ItemStack, boolean, boolean, boolean)/if [6/7]", "before Player/drop(ItemStack, boolean, boolean, boolean)/return [4/4]", """
                    // CraftBukkit end
                    // Paper start - remove player from map on drop
                    if (itemstack.getItem() == Items.FILLED_MAP) {
                        net.minecraft.world.level.saveddata.maps.MapItemSavedData worldmap = net.minecraft.world.item.MapItem.getSavedData(itemstack, this.level());
                        if (worldmap != null) {
                            worldmap.tickCarriedBy(this, itemstack);
                        }
                    }
                    // Paper end

        """);
        source.replace("after Player/blockUsingShield(LivingEntity)/parenthesized", "after Player/blockUsingShield(LivingEntity)/boolean_literal", """
                    this.disableShield(true, attacker); // Paper - Add PlayerShieldDisableEvent
        """);
        source.replace("head Player/removeVehicle()/block", "before Player/removeVehicle()/assignment", """
                // Paper start - Force entity dismount during teleportation
                stopRiding(false);
            }
            @Override
            public void stopRiding(boolean suppressCancellation) {
                super.stopRiding(suppressCancellation);
                // Paper end - Force entity dismount during teleportation
        """);
        source.replace("head Player/isImmobile()/block", "tail Player/isImmobile()", """
                return super.isImmobile() || this.isSleeping() || this.isRemoved() || !valid; // Paper - player's who are dead or not in a world shouldn't move...
        """);
        source.replace("head Player/attack(Entity)", "before Player/attack(Entity)/f", """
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
        source.replace("before Player/attack(Entity)/access PLAYER_ATTACK_KNOCKBACK", "before Player/attack(Entity)/prefix_increment", """
                                sendSoundEffect(this, this.getX(), this.getY(), this.getZ(), SoundEvents.PLAYER_ATTACK_KNOCKBACK, this.getSoundSource(), 1.0F, 1.0F); // Paper - send while respecting visibility
        """);
        source.replace("Player/attack(Entity)/flag2", """
                            boolean flag2 = flag && this.fallDistance > 0.0F && !this.onGround() && !this.onClimbable() && !this.isInWater() && !this.hasEffect(MobEffects.BLINDNESS) && !this.isPassenger() && target instanceof LivingEntity; // Paper - Add critical damage API; diff on change
        """);
        source.insert("before Player/attack(Entity)/assignment [4/10]", """
                            flag2 = flag2 && !this.level().paperConfig().entities.behavior.disablePlayerCrits; // Paper - Toggleable player crits
        """);
        source.replace("after Player/attack(Entity)/vec3d", "after Player/attack(Entity)/flag5", """
                            boolean flag5 = target.hurt(this.damageSources().playerAttack(this).critical(flag2), f); // Paper - add critical damage API
        """);
        source.replace("Player/attack(Entity)/call push", """
                                        target.push((double) (-Mth.sin(this.getYRot() * 0.017453292F) * (float) i * 0.5F), 0.1D, (double) (Mth.cos(this.getYRot() * 0.017453292F) * (float) i * 0.5F), this); // Paper - Add EntityKnockbackByEntityEvent and EntityPushedByEntityAttackEvent
        """);
        source.replace("after Player/attack(Entity)/call multiply", "after Player/attack(Entity)/call setSprinting", """
                                    // Paper start - Configurable sprint interruption on attack
                                    if (!this.level().paperConfig().misc.disableSprintInterruptionOnAttack) {
                                        this.setSprinting(false);
                                    }
                                    // Paper end - Configurable sprint interruption on attack
        """);
        source.replace("Player/attack(Entity)/call sweep", """
                                            if (entityliving.hurt(this.damageSources().playerAttack(this).sweep().critical(flag2), f4)) { // Paper - add critical damage API
        """);
        source.replace("before Player/attack(Entity)/access PLAYER_ATTACK_SWEEP", "before Player/attack(Entity)/call sweepAttack", """
                                    sendSoundEffect(this, this.getX(), this.getY(), this.getZ(), SoundEvents.PLAYER_ATTACK_SWEEP, this.getSoundSource(), 1.0F, 1.0F); // Paper - send while respecting visibility
        """);
        source.replace("before Player/attack(Entity)/access PLAYER_ATTACK_CRIT", "before Player/attack(Entity)/call crit", """
                                    sendSoundEffect(this, this.getX(), this.getY(), this.getZ(), SoundEvents.PLAYER_ATTACK_CRIT, this.getSoundSource(), 1.0F, 1.0F); // Paper - send while respecting visibility
        """);
        source.replace("Player/attack(Entity)/access PLAYER_ATTACK_STRONG", """
                                        sendSoundEffect(this, this.getX(), this.getY(), this.getZ(), SoundEvents.PLAYER_ATTACK_STRONG, this.getSoundSource(), 1.0F, 1.0F); // Paper - send while respecting visibility
        """);
        source.replace("Player/attack(Entity)/access PLAYER_ATTACK_WEAK", """
                                        sendSoundEffect(this, this.getX(), this.getY(), this.getZ(), SoundEvents.PLAYER_ATTACK_WEAK, this.getSoundSource(), 1.0F, 1.0F); // Paper - send while respecting visibility
        """);
        source.replace("Player/attack(Entity)/access PLAYER_ATTACK_NODAMAGE", """
                                sendSoundEffect(this, this.getX(), this.getY(), this.getZ(), SoundEvents.PLAYER_ATTACK_NODAMAGE, this.getSoundSource(), 1.0F, 1.0F); // Paper - send while respecting visibility
        """);
        source.insert("before Player/disableShield(boolean)", """
            @io.papermc.paper.annotation.DoNotUse @Deprecated // Paper - Add PlayerShieldDisableEvent
        """);
        source.insert("head Player/disableShield(boolean)", """
                // Paper start - Add PlayerShieldDisableEvent
                disableShield(sprinting, null);
            }

            public void disableShield(boolean sprinting, @Nullable LivingEntity attacker) {
                // Paper end - Add PlayerShieldDisableEvent
        """);
        source.replace("after Player/disableShield(boolean)/less_than", "after Player/disableShield(boolean)/call addCooldown", """
                    // Paper start - Add PlayerShieldDisableEvent
                    final org.bukkit.entity.Entity finalAttacker = attacker != null ? attacker.getBukkitEntity() : null;
                    if (finalAttacker != null) {
                        final io.papermc.paper.event.player.PlayerShieldDisableEvent shieldDisableEvent = new io.papermc.paper.event.player.PlayerShieldDisableEvent((org.bukkit.entity.Player) getBukkitEntity(), finalAttacker, 100);
                        if (!shieldDisableEvent.callEvent()) return;
                        this.getCooldowns().addCooldown(Items.SHIELD, shieldDisableEvent.getCooldown());
                    } else {
                        this.getCooldowns().addCooldown(Items.SHIELD, 100);
                    }
                    // Paper end - Add PlayerShieldDisableEvent
        """);
        source.replace("after Player/causeFallDamage(float, float, DamageSource)/modifiers", "before Player/causeFallDamage(float, float, DamageSource)/boolean_literal", """
                if (this.abilities.mayfly && !this.flyingFallDamage.toBooleanOrElse(false)) { // Paper - flying fall damage
        """);
        source.replace("head Player/getXpNeededForNextLevel()", "tail Player/getXpNeededForNextLevel()", """
                return this.experienceLevel >= 30 ? 112 + (this.experienceLevel - 30) * 9 : (this.experienceLevel >= 15 ? 37 + (this.experienceLevel - 15) * 5 : 7 + this.experienceLevel * 2); // Paper - diff on change; calculateTotalExperiencePoints
        """);
        source.insert("after Player/getXpNeededForNextLevel()", """
            // Paper start - send while respecting visibility
            private static void sendSoundEffect(Player fromEntity, double x, double y, double z, SoundEvent soundEffect, SoundSource soundCategory, float volume, float pitch) {
                fromEntity.level().playSound(fromEntity, x, y, z, soundEffect, soundCategory, volume, pitch); // This will not send the effect to the entity himself
                if (fromEntity instanceof ServerPlayer) {
                    ((ServerPlayer) fromEntity).connection.send(new net.minecraft.network.protocol.game.ClientboundSoundPacket(net.minecraft.core.registries.BuiltInRegistries.SOUND_EVENT.wrapAsHolder(soundEffect), soundCategory, x, y, z, volume, pitch, fromEntity.random.nextLong()));
                }
            }
            // Paper end - send while respecting visibility
        """);
        source.insert("before Player/respawnEntityOnShoulder(CompoundTag)", """
            // Paper start
            public Entity releaseLeftShoulderEntity() {
                Entity entity = this.respawnEntityOnShoulder0(this.getShoulderEntityLeft());
                if (entity != null) {
                    this.setShoulderEntityLeft(new CompoundTag());
                }
                return entity;
            }

            public Entity releaseRightShoulderEntity() {
                Entity entity = this.respawnEntityOnShoulder0(this.getShoulderEntityRight());
                if (entity != null) {
                    this.setShoulderEntityRight(new CompoundTag());
                }
                return entity;
            }
            // Paper - maintain old signature

        """);
        source.replace("head Player/respawnEntityOnShoulder(CompoundTag)", "before Player/respawnEntityOnShoulder(CompoundTag)/entity", """
                return this.respawnEntityOnShoulder0(nbttagcompound) != null;
            }

            // Paper - return entity
            private Entity respawnEntityOnShoulder0(CompoundTag nbttagcompound) { // CraftBukkit void->boolean
                if (!this.level().isClientSide && nbttagcompound != null && !nbttagcompound.isEmpty()) {
        """);
        source.replace("after Player/respawnEntityOnShoulder(CompoundTag)/plus", "after Player/respawnEntityOnShoulder(CompoundTag)/call map", """
                        boolean addedToWorld = ((ServerLevel) this.level()).addWithUUID(entity, CreatureSpawnEvent.SpawnReason.SHOULDER_ENTITY); // CraftBukkit
                        return addedToWorld ? entity : null;
                    }).orElse(null); // CraftBukkit // Paper - true -> null
        """);
        source.replace("before Player/respawnEntityOnShoulder(CompoundTag)/return [3/3]", "tail Player/respawnEntityOnShoulder(CompoundTag)", """
                return null; // Paper - return null
        """);
        source.insert("after Player/respawnEntityOnShoulder(CompoundTag)", """
            // Paper end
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
        source.replace("Player/getProjectile(ItemStack)/predicate", """
                    Predicate<ItemStack> predicate = ((ProjectileWeaponItem) stack.getItem()).getSupportedHeldProjectiles().and(item -> tryReadyArrow(stack, item)); // Paper - PlayerReadyArrowEvent
        """);
        source.replace("Player/getProjectile(ItemStack)/assignment", """
                        predicate = ((ProjectileWeaponItem) stack.getItem()).getAllSupportedProjectiles().and(item -> tryReadyArrow(stack, item)); // Paper - PlayerReadyArrowEvent
        """);
        source.replace("head Player/isValidUsername(String)", "tail Player/isValidUsername(String)", """
                // Paper start - username validation overriding
                if (name == null || name.isEmpty() || name.length() > 16) {
                    return false;
                }

                for (int i = 0, len = name.length(); i < len; ++i) {
                    char c = name.charAt(i);

                    if ((c >= 'a' && c <= 'z') || (c >= 'A' && c <= 'Z') || (c >= '0' && c <= '9') || (c == '_' || c == '.')) {
                        continue;
                    }

                    return false;
                }

                return true;
                // Paper end - username validation overriding
        """);
    }
}
