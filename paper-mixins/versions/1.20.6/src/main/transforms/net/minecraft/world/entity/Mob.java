package io.papermc.paper.transforms.net.minecraft.world.entity;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Mob implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after Mob/goalSelector", """
            @Nullable public net.minecraft.world.entity.ai.goal.FloatGoal goalFloat; // Paper - Allow nerfed mobs to jump and float
        """);
        source.insert("before Mob/getMoveControl()", """
            // Paper start
            @Override
            public void inactiveTick() {
                super.inactiveTick();
                if (this.goalSelector.inactiveTick()) {
                    this.goalSelector.tick();
                }
                if (this.targetSelector.inactiveTick()) {
                    this.targetSelector.tick();
                }
            }
            // Paper end

        """);
        source.insert("after Mob/getTarget()", """

            public org.bukkit.craftbukkit.entity.CraftMob getBukkitMob() { return (org.bukkit.craftbukkit.entity.CraftMob) super.getBukkitEntity(); } // Paper
        """);
        source.replace("Mob/readAdditionalSaveData(CompoundTag)/call create", """
                    this.lootTable = net.minecraft.Optionull.map(ResourceLocation.tryParse(nbt.getString("DeathLootTable")), rl -> ResourceKey.create(Registries.LOOT_TABLE, rl)); // Paper - Validate ResourceLocation
        """);
        source.insert("after Mob/aiStep()/call isEmpty", """
                            // Paper start - Item#canEntityPickup
                            if (!entityitem.canMobPickup) {
                                continue;
                            }
                            // Paper end - Item#canEntityPickup
        """);
        source.replace("Mob/checkDespawn()/entityhuman", """
                    Player entityhuman = this.level().findNearbyPlayer(this, -1.0D, EntitySelector.PLAYER_AFFECTS_SPAWNING); // Paper - Affects Spawning API
        """);
        source.replace("after Mob/checkDespawn()/d0", "after Mob/checkDespawn()/i", """
                        int i = this.level().paperConfig().entities.spawning.despawnRanges.get(this.getType().getCategory()).hard(); // Paper - Configurable despawn distances
        """);
        source.replace("Mob/checkDespawn()/k", """
                        int k = this.level().paperConfig().entities.spawning.despawnRanges.get(this.getType().getCategory()).soft(); // Paper - Configurable despawn distances
        """);
        source.replace("Mob/serverAiStep()/return", """
                // Paper start - Allow nerfed mobs to jump and float
                if (!this.aware) {
                    if (goalFloat != null) {
                        if (goalFloat.canUse()) goalFloat.tick();
                        this.getJumpControl().tick();
                    }
                    return;
                }
                // Paper end - Allow nerfed mobs to jump and float
        """);
        source.insert("after Mob/setItemSlot(EquipmentSlot, ItemStack)/slot", """
                // Paper start - Fix silent equipment change
                setItemSlot(slot, stack, false);
            }

            @Override
            public void setItemSlot(EquipmentSlot slot, ItemStack stack, boolean silent) {
                // Paper end - Fix silent equipment change
        """);
        source.replace("after Mob/setItemSlot(EquipmentSlot, ItemStack)/use HAND", "after Mob/setItemSlot(EquipmentSlot, ItemStack)/access handItems", """
                        this.onEquipItem(slot, (ItemStack) this.handItems.set(slot.getIndex(), stack), stack, silent); // Paper - Fix silent equipment change
        """);
        source.replace("after Mob/setItemSlot(EquipmentSlot, ItemStack)/use ARMOR", "after Mob/setItemSlot(EquipmentSlot, ItemStack)/access armorItems", """
                        this.onEquipItem(slot, (ItemStack) this.armorItems.set(slot.getIndex(), stack), stack, silent); // Paper - Fix silent equipment change
        """);
        source.replace("after Mob/setItemSlot(EquipmentSlot, ItemStack)/assignment", "after Mob/setItemSlot(EquipmentSlot, ItemStack)/use itemstack1", """
                        this.onEquipItem(slot, itemstack1, stack, silent); // Paper - Fix silent equipment change
        """);
        source.insert("after Mob/setItemSlot(EquipmentSlot, ItemStack)", """

            // Paper start
            protected boolean shouldSkipLoot(EquipmentSlot slot) { // method to avoid to fallback into the global mob loot logic (i.e fox)
                return false;
            }
            // Paper end
        """);
        source.insert("before Mob/dropCustomDeathLoot(DamageSource, int, boolean)/itemstack", """
                    if (this.shouldSkipLoot(enumitemslot)) continue; // Paper
        """);
        source.insert("before Mob/dropCustomDeathLoot(DamageSource, int, boolean)/call setItemSlot", """
                        if (this.clearEquipmentSlots) { // Paper
        """);
        source.insert("after Mob/dropCustomDeathLoot(DamageSource, int, boolean)/call setItemSlot", """
                        // Paper start
                        } else {
                            this.clearedEquipmentSlots.add(enumitemslot);
                        }
                        // Paper end
        """);
        source.replace("before Mob/interact(Player, InteractionHand)/call isCancelled", "before Mob/interact(Player, InteractionHand)/call send", """
                    // Paper start - Expand EntityUnleashEvent
                    org.bukkit.event.player.PlayerUnleashEntityEvent event = CraftEventFactory.callPlayerUnleashEntityEvent(this, player, hand, !player.hasInfiniteMaterials());
                    if (event.isCancelled()) {
                        // Paper end - Expand EntityUnleashEvent
        """);
        source.replace("Mob/interact(Player, InteractionHand)/call dropLeash", """
                    this.dropLeash(true, event.isDropLeash()); // Paper - Expand EntityUnleashEvent
        """);
        source.replace("after Mob/checkAndHandleImportantInteractions(Player, InteractionHand)/call isCancelled", "before Mob/checkAndHandleImportantInteractions(Player, InteractionHand)/call send", """
                        // ((ServerPlayer) player).resendItemInHands(); // SPIGOT-7615: Resend to fix client desync with used item // Paper - handled below
        """);
        source.insert("after Mob/checkAndHandleImportantInteractions(Player, InteractionHand)/call send", """
                        player.containerMenu.sendAllDataToRemote(); // Paper - Fix inventory desync
        """);
        source.replace("before Mob/tickLeash()/call level", "after Mob/tickLeash()/call dropLeash", """
                        // Paper start - Expand EntityUnleashEvent
                        EntityUnleashEvent event = new EntityUnleashEvent(this.getBukkitEntity(), (!this.isAlive()) ? EntityUnleashEvent.UnleashReason.PLAYER_UNLEASH : EntityUnleashEvent.UnleashReason.HOLDER_GONE, !this.leashHolder.pluginRemoved);
                        this.level().getCraftServer().getPluginManager().callEvent(event); // CraftBukkit
                        this.dropLeash(true, event.isDropLeash());
                        // Paper end - Expand EntityUnleashEvent
        """);
        source.replace("before Mob/startRiding(Entity, boolean)/call level", "after Mob/startRiding(Entity, boolean)/call dropLeash", """
                    // Paper start - Expand EntityUnleashEvent
                    EntityUnleashEvent event = new EntityUnleashEvent(this.getBukkitEntity(), EntityUnleashEvent.UnleashReason.UNKNOWN, true);
                    if (!event.callEvent()) { return flag1; }
                    this.dropLeash(true, event.isDropLeash());
                    // Paper end - Expand EntityUnleashEvent
        """);
        source.replace("Mob/doHurtTarget(Entity)/call sin", """
                        ((LivingEntity) target).knockback((double) (f1 * 0.5F), (double) Mth.sin(this.getYRot() * 0.017453292F), (double) (-Mth.cos(this.getYRot())) * 0.017453292F, this, io.papermc.paper.event.entity.EntityKnockbackEvent.Cause.ENTITY_ATTACK); // CraftBukkit // Paper - knockback events
        """);
        source.replace("before Mob/removeAfterChangingDimensions()/call level", "before Mob/removeAfterChangingDimensions()/itemstack", """
                // Paper start - Expand EntityUnleashEvent
                EntityUnleashEvent event = new EntityUnleashEvent(this.getBukkitEntity(), EntityUnleashEvent.UnleashReason.UNKNOWN, false);
                this.level().getCraftServer().getPluginManager().callEvent(event); // CraftBukkit
                this.dropLeash(true, event.isDropLeash());
                // Paper end - Expand EntityUnleashEvent
        """);
    }
}
