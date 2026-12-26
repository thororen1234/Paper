package io.papermc.paper.transforms.net.minecraft.world.entity.player;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Player implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("after Player/fishing", "after Player/hurtDir", """
            public float hurtDir; // Paper - protected -> public
            // Paper start
            public boolean affectsSpawning = true;
            public net.kyori.adventure.util.TriState flyingFallDamage = net.kyori.adventure.util.TriState.NOT_SET;
            // Paper end
        """);
        source.insert("before Player/tick()/if [4/15]", """
                    // Paper start
                    if (this.sleepCounter == 100) {
                        if (!new io.papermc.paper.event.player.PlayerDeepSleepEvent((org.bukkit.entity.Player) getBukkitEntity()).callEvent()) { this.sleepCounter = Integer.MIN_VALUE; }
                    }
                    // Paper end
        """);
        source.replace("after Player/tick()/null_literal", "after Player/tick()/call closeContainer", """
                    this.closeContainer(org.bukkit.event.inventory.InventoryCloseEvent.Reason.CANT_USE); // Paper
        """);
        source.insert("before Player/closeContainer()", """
            // Paper start - unused code, but to keep signatures aligned
            public void closeContainer(org.bukkit.event.inventory.InventoryCloseEvent.Reason reason) {
                closeContainer();
                this.containerMenu = this.inventoryMenu;
            }
            // Paper end
            // Paper start - special close for unloaded inventory
            public void closeUnloadedInventory(org.bukkit.event.inventory.InventoryCloseEvent.Reason reason) {
                this.containerMenu = this.inventoryMenu;
            }
            // Paper end - special close for unloaded inventory

        """);
        source.replace("after Player/aiStep()/conditional_or", "after Player/aiStep()/call removeEntitiesOnShoulder", """
                    if (!this.level.paperConfig().entities.behavior.parrotsAreUnaffectedByPlayerMovement) this.removeEntitiesOnShoulder(); // Paper - Hang on!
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
                        net.minecraft.world.level.saveddata.maps.MapItemSavedData worldmap = net.minecraft.world.item.MapItem.getSavedData(itemstack, this.level);
                        if (worldmap != null) {
                            worldmap.tickCarriedBy(this, itemstack);
                        }
                    }
                    // Paper end

        """);
        source.replace("head Player/removeVehicle()/block", "before Player/removeVehicle()/assignment", """
                // Paper start
                stopRiding(false);
            }
            @Override
            public void stopRiding(boolean suppressCancellation) {
                // Paper end
                super.stopRiding(suppressCancellation); // Paper - suppress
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
                // Paper end
        """);
        source.replace("before Player/attack(Entity)/access PLAYER_ATTACK_KNOCKBACK", "before Player/attack(Entity)/prefix_increment", """
                                sendSoundEffect(this, this.getX(), this.getY(), this.getZ(), SoundEvents.PLAYER_ATTACK_KNOCKBACK, this.getSoundSource(), 1.0F, 1.0F); // Paper - send while respecting visibility
        """);
        source.replace("Player/attack(Entity)/flag2", """
                            boolean flag2 = flag && this.fallDistance > 0.0F && !this.onGround && !this.onClimbable() && !this.isInWater() && !this.hasEffect(MobEffects.BLINDNESS) && !this.isPassenger() && target instanceof LivingEntity; // Paper - Add critical damage API - conflict on change
        """);
        source.insert("before Player/attack(Entity)/assignment [4/10]", """
                            flag2 = flag2 && !level.paperConfig().entities.behavior.disablePlayerCrits; // Paper
        """);
        source.replace("after Player/attack(Entity)/vec3d", "after Player/attack(Entity)/flag5", """
                            boolean flag5 = target.hurt(this.damageSources().playerAttack(this).critical(flag2), f); // Paper - add critical damage API
        """);
        source.replace("head Player/attack(Entity)/block [16/41]", "tail Player/attack(Entity)/block [16/41]", """
                                        ((LivingEntity) target).knockback((double) ((float) i * 0.5F), (double) Mth.sin(this.getYRot() * 0.017453292F), (double) (-Mth.cos(this.getYRot() * 0.017453292F)), this); // Paper
        """);
        source.replace("Player/attack(Entity)/call push", """
                                        target.push((double) (-Mth.sin(this.getYRot() * 0.017453292F) * (float) i * 0.5F), 0.1D, (double) (Mth.cos(this.getYRot() * 0.017453292F) * (float) i * 0.5F), this); // Paper
        """);
        source.replace("after Player/attack(Entity)/call multiply", "after Player/attack(Entity)/call setSprinting", """
                                    // Paper start - Configuration option to disable automatic sprint interruption
                                    if (!level.paperConfig().misc.disableSprintInterruptionOnAttack) {
                                        this.setSprinting(false);
                                    }
                                    // Paper end
        """);
        source.replace("before Player/attack(Entity)/call sweep", "tail Player/attack(Entity)/block [21/41]", """
                                            if (entityliving.hurt(this.damageSources().playerAttack(this).sweep().critical(flag2), f4)) { // Paper - add critical damage API
                                            entityliving.knockback(0.4000000059604645D, (double) Mth.sin(this.getYRot() * 0.017453292F), (double) (-Mth.cos(this.getYRot() * 0.017453292F)), this); // Pa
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
        source.replace("after Player/causeFallDamage(float, float, DamageSource)/modifiers", "before Player/causeFallDamage(float, float, DamageSource)/boolean_literal", """
                if (this.abilities.mayfly && !this.flyingFallDamage.toBooleanOrElse(false)) { // Paper - flying fall damage
        """);
        source.insert("after Player/getXpNeededForNextLevel()", """
            // Paper start - send SoundEffect to everyone who can see fromEntity
            private static void sendSoundEffect(Player fromEntity, double x, double y, double z, SoundEvent soundEffect, SoundSource soundCategory, float volume, float pitch) {
                fromEntity.level.playSound(fromEntity, x, y, z, soundEffect, soundCategory, volume, pitch); // This will not send the effect to the entity himself
                if (fromEntity instanceof ServerPlayer) {
                    ((ServerPlayer) fromEntity).connection.send(new net.minecraft.network.protocol.game.ClientboundSoundPacket(net.minecraft.core.registries.BuiltInRegistries.SOUND_EVENT.wrapAsHolder(soundEffect), soundCategory, x, y, z, volume, pitch, fromEntity.random.nextLong()));
                }
            }
            // Paper end
        """);
        source.insert("before Player/spawnEntityFromShoulder(CompoundTag)", """
            // Paper start
            public Entity releaseLeftShoulderEntity() {
                Entity entity = this.spawnEntityFromShoulder0(this.getShoulderEntityLeft());
                if (entity != null) {
                    this.setShoulderEntityLeft(new CompoundTag());
                }
                return entity;
            }

            public Entity releaseRightShoulderEntity() {
                Entity entity = this.spawnEntityFromShoulder0(this.getShoulderEntityRight());
                if (entity != null) {
                    this.setShoulderEntityRight(new CompoundTag());
                }
                return entity;
            }
            // Paper - maintain old signature
        """);
        source.replace("head Player/spawnEntityFromShoulder(CompoundTag)", "before Player/spawnEntityFromShoulder(CompoundTag)/entity", """
                return spawnEntityFromShoulder0(nbttagcompound) != null;
            }

            // Paper - return entity
            private Entity spawnEntityFromShoulder0(@Nullable CompoundTag nbttagcompound) {
                if (!this.level.isClientSide && nbttagcompound != null && !nbttagcompound.isEmpty()) {
        """);
        source.replace("after Player/spawnEntityFromShoulder(CompoundTag)/plus", "after Player/spawnEntityFromShoulder(CompoundTag)/call map", """
                        boolean addedToWorld = ((ServerLevel) this.level).addWithUUID(entity, CreatureSpawnEvent.SpawnReason.SHOULDER_ENTITY); // CraftBukkit
                        return addedToWorld ? entity : null;
                    }).orElse(null); // CraftBukkit // Paper - true -> null
        """);
        source.replace("before Player/spawnEntityFromShoulder(CompoundTag)/return [3/3]", "tail Player/spawnEntityFromShoulder(CompoundTag)", """
                return null; // Paper - return null
        """);
        source.insert("after Player/spawnEntityFromShoulder(CompoundTag)", """
            // Paper end
        """);
        source.insert("before Player/getProjectile(ItemStack)", """
            // Paper start
            protected boolean tryReadyArrow(ItemStack bow, ItemStack itemstack) {
                return !(this instanceof ServerPlayer) ||
                        new com.destroystokyo.paper.event.player.PlayerReadyArrowEvent(
                            ((ServerPlayer) this).getBukkitEntity(),
                            org.bukkit.craftbukkit.inventory.CraftItemStack.asCraftMirror(bow),
                            org.bukkit.craftbukkit.inventory.CraftItemStack.asCraftMirror(itemstack)
                        ).callEvent();
                // Paper end
            }

        """);
        source.replace("Player/getProjectile(ItemStack)/predicate", """
                    Predicate<ItemStack> predicate = ((ProjectileWeaponItem) stack.getItem()).getSupportedHeldProjectiles().and(item -> tryReadyArrow(stack, item)); // Paper
        """);
        source.replace("Player/getProjectile(ItemStack)/assignment", """
                        predicate = ((ProjectileWeaponItem) stack.getItem()).getAllSupportedProjectiles().and(item -> tryReadyArrow(stack, item)); // Paper
        """);
    }
}
