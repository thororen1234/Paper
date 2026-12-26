package io.papermc.paper.transforms.net.minecraft.world.entity.player;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Player implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after access game", """
        import net.minecraft.network.protocol.game.ClientboundSoundPacket;
        """);
        source.insert("after access Items", """
        import net.minecraft.world.item.MapItem; // Paper
        """);
        source.insert("before access AABB", """
        import net.minecraft.world.level.saveddata.maps.MapItemSavedData; // Paper
        """);
        source.replace("Player/gameProfile", """
            public GameProfile gameProfile; // Paper - private->public
        """);
        source.insert("after Player/fishing", """
            // Paper start
            public boolean affectsSpawning = true;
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
                    if (!this.level.paperConfig.parrotsHangOnBetter) this.removeEntitiesOnShoulder(); // Paper - Hang on!
        """);
        source.insert("after Player/drop(ItemStack, boolean, boolean)/stack", """
                // Paper start - Fix duplicating /give items on item drop cancel
                return this.drop(stack, throwRandomly, retainOwnership, false);
            }

            @Nullable
            public ItemEntity drop(ItemStack stack, boolean throwRandomly, boolean retainOwnership, boolean alwaysSucceed) {
                // Paper end
        """);
        source.insert("after Player/drop(ItemStack, boolean, boolean)/d0", """
                    // Paper start
                    ItemStack tmp = stack.copy();
                    stack.setCount(0);
                    stack = tmp;
                    // Paper end
        """);
        source.replace("before Player/drop(ItemStack, boolean, boolean)/call isCancelled", "before Player/drop(ItemStack, boolean, boolean)/cur", """
                    if (event.isCancelled() && !alwaysSucceed) { // Paper - Fix duplicating /give items on item drop cancel
        """);
        source.replace("after Player/drop(ItemStack, boolean, boolean)/if [5/6]", "before Player/drop(ItemStack, boolean, boolean)/return [3/3]", """
                    // CraftBukkit end
                    // Paper start - remove player from map on drop
                    if (stack.getItem() == Items.FILLED_MAP) {
                        MapItemSavedData worldmap = MapItem.getSavedData(stack, this.level);
                        if (worldmap != null) {
                            worldmap.tickCarriedBy(this, stack);
                        }
                    }
                    // Paper end

        """);
        source.replace("before Player/removeVehicle()", "before Player/removeVehicle()/assignment", """
            // Paper start
            @Override public void removeVehicle() { stopRiding(false); }
            @Override public void stopRiding(boolean suppressCancellation) {
                // Paper end
                super.stopRiding(suppressCancellation); // Paper - suppress
        """);
        source.replace("head Player/isImmobile()/block", "tail Player/isImmobile()", """
                return super.isImmobile() || this.isSleeping() || this.isRemoved() || !valid; // Paper - player's who are dead or not in a world shouldn't move...
        """);
        source.replace("before Player/attack(Entity)/access PLAYER_ATTACK_KNOCKBACK", "before Player/attack(Entity)/prefix_increment", """
                                sendSoundEffect(this, this.getX(), this.getY(), this.getZ(), SoundEvents.PLAYER_ATTACK_KNOCKBACK, this.getSoundSource(), 1.0F, 1.0F); // Paper - send while respecting visibility
        """);
        source.replace("Player/attack(Entity)/flag2", """
                            boolean flag2 = flag && this.fallDistance > 0.0F && !this.onGround && !this.onClimbable() && !this.isInWater() && !this.hasEffect(MobEffects.BLINDNESS) && !this.isPassenger() && target instanceof LivingEntity; // Paper - Add critical damage API - conflict on change
        """);
        source.insert("before Player/attack(Entity)/assignment [4/10]", """
                            flag2 = flag2 && !level.paperConfig.disablePlayerCrits; // Paper
        """);
        source.replace("after Player/attack(Entity)/vec3d", "after Player/attack(Entity)/flag5", """
                            boolean flag5 = target.hurt(DamageSource.playerAttack(this).critical(flag2), f); // Paper - add critical damage API
        """);
        source.replace("head Player/attack(Entity)/block [16/41]", "tail Player/attack(Entity)/block [16/41]", """
                                        ((LivingEntity) target).knockback((double) ((float) i * 0.5F), (double) Mth.sin(this.getYRot() * 0.017453292F), (double) (-Mth.cos(this.getYRot() * 0.017453292F)), this); // Paper
        """);
        source.replace("after Player/attack(Entity)/call multiply", "after Player/attack(Entity)/call setSprinting", """
                                    // Paper start - Configuration option to disable automatic sprint interruption
                                    if (!level.paperConfig.disableSprintInterruptionOnAttack) {
                                        this.setSprinting(false);
                                    }
                                    // Paper end
        """);
        source.replace("before Player/attack(Entity)/call sweep", "tail Player/attack(Entity)/block [21/41]", """
                                            if (entityliving.hurt(DamageSource.playerAttack(this).sweep().critical(flag2), f4)) { // Paper - add critical damage API
                                            entityliving.knockback(0.4000000059604645D, (double) Mth.sin(this.getYRot() * 0.017453292F), (double) (-Mth.cos(this.getYRot() * 0.017453292F)), this); // Paper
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
        source.insert("after Player/getXpNeededForNextLevel()", """
            // Paper start - send SoundEffect to everyone who can see fromEntity
            private static void sendSoundEffect(Player fromEntity, double x, double y, double z, SoundEvent soundEffect, SoundSource soundCategory, float volume, float pitch) {
                fromEntity.level.playSound(fromEntity, x, y, z, soundEffect, soundCategory, volume, pitch); // This will not send the effect to the entity himself
                if (fromEntity instanceof ServerPlayer) {
                    ((ServerPlayer) fromEntity).connection.send(new ClientboundSoundPacket(soundEffect, soundCategory, x, y, z, volume, pitch));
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
                        boolean addedToWorld = ((ServerLevel) this.level).addEntitySerialized(entity, CreatureSpawnEvent.SpawnReason.SHOULDER_ENTITY); // CraftBukkit
                        return addedToWorld ? entity : null;
                    }).orElse(null); // CraftBukkit // Paper - false -> null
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
        source.replace("Player/getProjectile(ItemStack)/call test", """
                            if (predicate.test(itemstack2) && tryReadyArrow(stack, itemstack2)) { // Paper
        """);
    }
}
