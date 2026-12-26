package io.papermc.paper.transforms.net.minecraft.world.entity.decoration;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ArmorStand implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after ArmorStand/rightLegPose", """
            public boolean canMove = true; // Paper
            // Paper start - Allow ArmorStands not to tick
            public boolean canTick = true;
            public boolean canTickSetByAPI = false;
            private boolean noTickPoseDirty = false;
            private boolean noTickEquipmentDirty = false;
            // Paper end - Allow ArmorStands not to tick
        """);
        source.insert("tail ArmorStand/<init>(EntityType<? extends ArmorStand>, Level)", """
                if (level != null) this.canTick = level.paperConfig().entities.armorStands.tick; // Paper - Allow ArmorStands not to tick
        """);
        source.insert("before ArmorStand/refreshDimensions()", """
            // CraftBukkit start - SPIGOT-3607, SPIGOT-3637
            @Override
            public float getBukkitYaw() {
                return this.getYRot();
            }
            // CraftBukkit end

        """);
        source.insert("head ArmorStand/setItemSlot(EquipmentSlot, ItemStack)/block", """
                // CraftBukkit start
                this.setItemSlot(slot, stack, false);
            }

            @Override
            public void setItemSlot(net.minecraft.world.entity.EquipmentSlot slot, ItemStack stack, boolean silent) {
                // CraftBukkit end
        """);
        source.replace("ArmorStand/setItemSlot(EquipmentSlot, ItemStack)/access handItems", """
                        this.onEquipItem(slot, this.handItems.set(slot.getIndex(), stack), stack, silent); // CraftBukkit
        """);
        source.replace("ArmorStand/setItemSlot(EquipmentSlot, ItemStack)/access armorItems", """
                        this.onEquipItem(slot, this.armorItems.set(slot.getIndex(), stack), stack, silent); // CraftBukkit
        """);
        source.insert("tail ArmorStand/setItemSlot(EquipmentSlot, ItemStack)", """
                this.noTickEquipmentDirty = true; // Paper - Allow ArmorStands not to tick; Still update equipment
        """);
        source.insert("tail ArmorStand/addAdditionalSaveData(CompoundTag)", """
                if (this.canTickSetByAPI) compound.putBoolean("Paper.CanTickOverride", this.canTick); // Paper - Allow ArmorStands not to tick
        """);
        source.insert("before ArmorStand/readAdditionalSaveData(CompoundTag)/compound2", """
                // Paper start - Allow ArmorStands not to tick
                if (compound.contains("Paper.CanTickOverride")) {
                    this.canTick = compound.getBoolean("Paper.CanTickOverride");
                    this.canTickSetByAPI = true;
                }
                // Paper end - Allow ArmorStands not to tick
        """);
        source.replace("head ArmorStand/isPushable()", "after ArmorStand/isPushable()/modifiers", """
            public boolean isCollidable(boolean ignoreClimbing) { // Paper - Climbing should not bypass cramming gamerule
        """);
        source.replace("ArmorStand/pushEntities()/entity", """
                if (!this.level().paperConfig().entities.armorStands.doCollisionEntityLookups) return; // Paper - Option to prevent armor stands from doing entity lookups
                for (Entity entity : this.level().getEntitiesOfClass(AbstractMinecart.class, this.getBoundingBox(), RIDABLE_MINECARTS)) { // Paper - optimise collisions
        """);
        source.replace("ArmorStand/swapItem(Player, EquipmentSlot, ItemStack, InteractionHand)/call hasInfiniteMaterials", """
                    // CraftBukkit start
                } else {
                    org.bukkit.inventory.ItemStack armorStandItem = org.bukkit.craftbukkit.inventory.CraftItemStack.asCraftMirror(itemBySlot);
                    org.bukkit.inventory.ItemStack playerHeldItem = org.bukkit.craftbukkit.inventory.CraftItemStack.asCraftMirror(stack);

                    org.bukkit.entity.Player player1 = (org.bukkit.entity.Player) player.getBukkitEntity();
                    org.bukkit.entity.ArmorStand self = (org.bukkit.entity.ArmorStand) this.getBukkitEntity();

                    org.bukkit.inventory.EquipmentSlot slot1 = org.bukkit.craftbukkit.CraftEquipmentSlot.getSlot(slot);
                    org.bukkit.inventory.EquipmentSlot hand1 = org.bukkit.craftbukkit.CraftEquipmentSlot.getHand(hand);
                    org.bukkit.event.player.PlayerArmorStandManipulateEvent armorStandManipulateEvent = new org.bukkit.event.player.PlayerArmorStandManipulateEvent(player1, self, playerHeldItem, armorStandItem, slot1, hand1);
                    this.level().getCraftServer().getPluginManager().callEvent(armorStandManipulateEvent);

                    if (armorStandManipulateEvent.isCancelled()) {
                        return true;
                    }

                if (player.hasInfiniteMaterials() && itemBySlot.isEmpty() && !stack.isEmpty()) {
                    // CraftBukkit end
        """);
        source.insert("tail ArmorStand/swapItem(Player, EquipmentSlot, ItemStack, InteractionHand)", """
                } // CraftBukkit
        """);
        source.replace("after ArmorStand/hurtServer(ServerLevel, DamageSource, float)/access BYPASSES_INVULNERABILITY", "after ArmorStand/hurtServer(ServerLevel, DamageSource, float)/call kill [1/4]", """
                    // CraftBukkit start
                    if (org.bukkit.craftbukkit.event.CraftEventFactory.handleNonLivingEntityDamageEvent(this, damageSource, amount)) {
                        return false;
                    }
                    this.kill(level, damageSource); // CraftBukkit
                    // CraftBukkit end
        """);
        source.replace("ArmorStand/hurtServer(ServerLevel, DamageSource, float)/call isMarker", """
                } else if (this.isInvulnerableTo(level, damageSource) /*|| this.invisible*/ || this.isMarker()) { // CraftBukkit
        """);
        source.replace("before ArmorStand/hurtServer(ServerLevel, DamageSource, float)/call brokenByAnything", "after ArmorStand/hurtServer(ServerLevel, DamageSource, float)/call kill [2/4]", """
                    // CraftBukkit start
                    if (org.bukkit.craftbukkit.event.CraftEventFactory.handleNonLivingEntityDamageEvent(this, damageSource, amount, true, this.invisible)) {
                        return false;
                    }
                    // CraftBukkit end
                    // Paper start - avoid duplicate event call
                    org.bukkit.event.entity.EntityDeathEvent event = this.brokenByAnything(level, damageSource);
                    if (!event.isCancelled()) this.kill(level, damageSource, false); // CraftBukkit
                    // Paper end
        """);
        source.insert("before ArmorStand/hurtServer(ServerLevel, DamageSource, float)/call isOnFire", """
                    // CraftBukkit start
                    if (org.bukkit.craftbukkit.event.CraftEventFactory.handleNonLivingEntityDamageEvent(this, damageSource, amount, true, this.invisible)) {
                        return false;
                    }
                    // CraftBukkit end
        """);
        source.insert("after ArmorStand/hurtServer(ServerLevel, DamageSource, float)/call getHealth", """
                    // CraftBukkit start
                    if (org.bukkit.craftbukkit.event.CraftEventFactory.handleNonLivingEntityDamageEvent(this, damageSource, amount, true, this.invisible)) {
                        return false;
                    }
                    // CraftBukkit end
        """);
        source.insert("before ArmorStand/hurtServer(ServerLevel, DamageSource, float)/isCanBreakArmorStand", """
                    // CraftBukkit start
                    if (org.bukkit.craftbukkit.event.CraftEventFactory.handleNonLivingEntityDamageEvent(this, damageSource, amount, true, this.invisible)) {
                        return false;
                    }
                    // CraftBukkit end
        """);
        source.replace("ArmorStand/hurtServer(ServerLevel, DamageSource, float)/call kill [3/4]", """
                        this.kill(level, damageSource); // CraftBukkit
        """);
        source.replace("ArmorStand/hurtServer(ServerLevel, DamageSource, float)/call brokenByPlayer", """
                            org.bukkit.event.entity.EntityDeathEvent event = this.brokenByPlayer(level, damageSource); // Paper
        """);
        source.replace("before ArmorStand/hurtServer(ServerLevel, DamageSource, float)/call kill [4/4]", "tail ArmorStand/hurtServer(ServerLevel, DamageSource, float)/block [17/17]", """
                            if (!event.isCancelled()) this.kill(level, damageSource, false); // Paper - we still need to kill to follow vanilla logic (emit the game event etc...)
        """);
        source.replace("ArmorStand/causeDamage(ServerLevel, DamageSource, float)/call kill", """
                    // Paper start - avoid duplicate event call
                    org.bukkit.event.entity.EntityDeathEvent event = this.brokenByAnything(level, damageSource);
                    if (!event.isCancelled()) this.kill(level, damageSource, false); // CraftBukkit
                    // Paper end
        """);
        source.replace("before ArmorStand/brokenByPlayer(ServerLevel, DamageSource)", "after ArmorStand/brokenByPlayer(ServerLevel, DamageSource)/level", """
            private org.bukkit.event.entity.EntityDeathEvent brokenByPlayer(ServerLevel level, DamageSource damageSource) { // Paper
        """);
        source.replace("before ArmorStand/brokenByPlayer(ServerLevel, DamageSource)/use Block", "tail ArmorStand/brokenByPlayer(ServerLevel, DamageSource)", """
                this.drops.add(new DefaultDrop(itemStack, stack -> Block.popResource(this.level(), this.blockPosition(), stack))); // CraftBukkit - add to drops // Paper - Restore vanilla drops behavior
                return this.brokenByAnything(level, damageSource); // Paper
        """);
        source.replace("before ArmorStand/brokenByAnything(ServerLevel, DamageSource)", "after ArmorStand/brokenByAnything(ServerLevel, DamageSource)/level", """
            private org.bukkit.event.entity.EntityDeathEvent brokenByAnything(ServerLevel level, DamageSource damageSource) { // Paper
        """);
        source.replace("ArmorStand/brokenByAnything(ServerLevel, DamageSource)/use level", """
                // this.dropAllDeathLoot(level, damageSource); // CraftBukkit - moved down
        """);
        source.replace("head ArmorStand/brokenByAnything(ServerLevel, DamageSource)/block [3/5]", "after ArmorStand/brokenByAnything(ServerLevel, DamageSource)/use Block [1/2]", """
                        this.drops.add(new DefaultDrop(itemStack, stack -> Block.popResource(this.level(), this.blockPosition().above(), stack))); // CraftBukkit - add to drops // Paper - Restore vanilla drops behavior; mirror so we can destroy it later - though this call site was safe & spawn drops correctly
        """);
        source.replace("head ArmorStand/brokenByAnything(ServerLevel, DamageSource)/block [5/5]", "after ArmorStand/brokenByAnything(ServerLevel, DamageSource)/use Block [2/2]", """
                        this.drops.add(new DefaultDrop(itemStack, stack -> Block.popResource(this.level(), this.blockPosition().above(), stack))); // CraftBukkit - add to drops // Paper - Restore vanilla drops behavior; mirror so we can destroy it later - though this call site was safe & spawn drops correctly
        """);
        source.insert("tail ArmorStand/brokenByAnything(ServerLevel, DamageSource)", """
                return this.dropAllDeathLoot(level, damageSource); // CraftBukkit - moved from above // Paper
        """);
        source.insert("before ArmorStand/tick()/call tick", """
                // Paper start - Allow ArmorStands not to tick
                if (!this.canTick) {
                    if (this.noTickPoseDirty) {
                        this.noTickPoseDirty = false;
                        this.updatePose();
                    }

                    if (this.noTickEquipmentDirty) {
                        this.noTickEquipmentDirty = false;
                        this.detectEquipmentUpdatesPublic();
                    }

                    return;
                }
                // Paper end - Allow ArmorStands not to tick
        """);
        source.insert("before ArmorStand/tick()/rotations", """
                // Paper start - Allow ArmorStands not to tick
                this.updatePose();
            }

            public void updatePose() {
                // Paper end - Allow ArmorStands not to tick
        """);
        source.insert("before ArmorStand/kill(ServerLevel)", """
            // CraftBukkit start
             @Override
            public boolean shouldDropExperience() {
                return true; // MC-157395, SPIGOT-5193 even baby (small) armor stands should drop
            }
            // CraftBukkit end

        """);
        source.replace("head ArmorStand/kill(ServerLevel)/block", "after ArmorStand/kill(ServerLevel)/use Entity", """
                // CraftBukkit start - pass DamageSource for kill
                this.kill(level, null);
            }

            public void kill(ServerLevel level, @Nullable DamageSource damageSource) {
                // Paper start - make cancellable
                this.kill(level, damageSource, true);
            }

            public void kill(ServerLevel level, @Nullable DamageSource damageSource, boolean callEvent) {
                if (callEvent) {
                    org.bukkit.event.entity.EntityDeathEvent event = org.bukkit.craftbukkit.event.CraftEventFactory.callEntityDeathEvent(this, (damageSource == null ? this.damageSources().genericKill() : damageSource), this.drops); // CraftBukkit - call event
                    if (event.isCancelled()) return;
                }
                // Paper end
                this.remove(Entity.RemovalReason.KILLED, org.bukkit.event.entity.EntityRemoveEvent.Cause.DEATH); // CraftBukkit - add Bukkit remove cause
                // CraftBukkit end
        """);
        source.insert("tail ArmorStand/setHeadPose(Rotations)", """
                this.noTickPoseDirty = true; // Paper - Allow updates when not ticking
        """);
        source.insert("tail ArmorStand/setBodyPose(Rotations)", """
                this.noTickPoseDirty = true; // Paper - Allow updates when not ticking
        """);
        source.insert("tail ArmorStand/setLeftArmPose(Rotations)", """
                this.noTickPoseDirty = true; // Paper - Allow updates when not ticking
        """);
        source.insert("tail ArmorStand/setRightArmPose(Rotations)", """
                this.noTickPoseDirty = true; // Paper - Allow updates when not ticking
        """);
        source.insert("tail ArmorStand/setLeftLegPose(Rotations)", """
                this.noTickPoseDirty = true; // Paper - Allow updates when not ticking
        """);
        source.insert("tail ArmorStand/setRightLegPose(Rotations)", """
                this.noTickPoseDirty = true; // Paper - Allow updates when not ticking
        """);
        source.insert("tail ArmorStand", """

            // Paper start
            @Override
            public void move(net.minecraft.world.entity.MoverType type, Vec3 movement) {
                if (this.canMove) {
                    super.move(type, movement);
                }
            }
            // Paper end
        """);
    }
}
