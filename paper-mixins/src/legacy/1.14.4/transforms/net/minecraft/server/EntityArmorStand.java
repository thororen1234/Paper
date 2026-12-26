package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntityArmorStand implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after use javax", """

        // CraftBukkit start
        import org.bukkit.inventory.EquipmentSlot;
        import org.bukkit.craftbukkit.CraftEquipmentSlot;
        import org.bukkit.craftbukkit.inventory.CraftItemStack;
        import org.bukkit.entity.ArmorStand;
        import org.bukkit.entity.Player;
        import org.bukkit.event.player.PlayerArmorStandManipulateEvent;
        // CraftBukkit end
        """);
        //? if >= 1.15.2 {
        source.replace("after EntityArmorStand/bq", "after EntityArmorStand/bB", """
            private int bB; public void setDisabledSlots(int i) { bB = i; } public int getDisabledSlots() { return bB; } // Paper - OBFHELPER
        """);
        //?} else {
        /*source.replace("after EntityArmorStand/bt", "after EntityArmorStand/bE", """
            private int bE; public void setDisabledSlots(int i) { bE = i;} public int getDisabledSlots() { return bE ;} // Paper - OBFHELPER
        """);
        *///?}
        source.insert("after EntityArmorStand/rightLegPose", """
            public boolean canMove = true; // Paper
            // Paper start - Allow ArmorStands not to tick
            public boolean canTick = true;
            public boolean canTickSetByAPI = false;
            private boolean noTickPoseDirty = false;
            private boolean noTickEquipmentDirty = false;
            // Paper end
        """);
        source.insert("before EntityArmorStand/<init>(EntityTypes<? extends EntityArmorStand>, World)/float_literal", """
                if (world != null) this.canTick = world.paperConfig.armorStandTick; // Paper - armour stand ticking
        """);
        source.insert("after EntityArmorStand/<init>(World, double, double, double)", """

            // CraftBukkit start - SPIGOT-3607, SPIGOT-3637
            @Override
            public float getBukkitYaw() {
                return this.yaw;
            }
            // CraftBukkit end
        """);
        source.insert("tail EntityArmorStand/setSlot(EnumItemSlot, ItemStack)", """
                this.noTickEquipmentDirty = true; // Paper - Allow equipment to be updated even when tick disabled
        """);
        source.insert("tail EntityArmorStand/b(NBTTagCompound)", """
                if (this.canTickSetByAPI) nbttagcompound.setBoolean("Paper.CanTickOverride", this.canTick); // Paper - persist no tick setting
        """);
        source.insert("after EntityArmorStand/a(NBTTagCompound)/call A", """
                // Paper start - persist no tick
                if (nbttagcompound.hasKey("Paper.CanTickOverride")) {
                    this.canTick = nbttagcompound.getBoolean("Paper.CanTickOverride");
                    this.canTickSetByAPI = true;
                }
                // Paper end
        """);
        source.insert("before EntityArmorStand/d(EnumItemSlot)", """
            public boolean isSlotDisabled(EnumItemSlot slot) { return this.d(slot); } // Paper - OBFHELPER
        """);
        source.insert("after EntityArmorStand/a(EntityHuman, EnumItemSlot, ItemStack, EnumHand)/itemstack2",
        //? if >= 1.15.2 {
            """
                    // CraftBukkit start
                    org.bukkit.inventory.ItemStack armorStandItem = CraftItemStack.asCraftMirror(itemstack1);
                    org.bukkit.inventory.ItemStack playerHeldItem = CraftItemStack.asCraftMirror(itemstack);

                    Player player = (Player) entityhuman.getBukkitEntity();
                    ArmorStand self = (ArmorStand) this.getBukkitEntity();

                    EquipmentSlot slot = CraftEquipmentSlot.getSlot(enumitemslot);
                    PlayerArmorStandManipulateEvent armorStandManipulateEvent = new PlayerArmorStandManipulateEvent(player,self,playerHeldItem,armorStandItem,slot);
                    this.world.getServer().getPluginManager().callEvent(armorStandManipulateEvent);

                    if (armorStandManipulateEvent.isCancelled()) {
                        return true;
                    }
                    // CraftBukkit end
        """);
        //?} else {
        /*    """
                        // CraftBukkit start
                        org.bukkit.inventory.ItemStack armorStandItem = CraftItemStack.asCraftMirror(itemstack1);
                        org.bukkit.inventory.ItemStack playerHeldItem = CraftItemStack.asCraftMirror(itemstack);

                        Player player = (Player) entityhuman.getBukkitEntity();
                        ArmorStand self = (ArmorStand) this.getBukkitEntity();

                        EquipmentSlot slot = CraftEquipmentSlot.getSlot(enumitemslot);
                        PlayerArmorStandManipulateEvent armorStandManipulateEvent = new PlayerArmorStandManipulateEvent(player,self,playerHeldItem,armorStandItem,slot);
                        this.world.getServer().getPluginManager().callEvent(armorStandManipulateEvent);

                        if (armorStandManipulateEvent.isCancelled()) {
                            return;
                        }
                        // CraftBukkit end
        """);
        *///?}
        source.replace("after EntityArmorStand/damageEntity(DamageSource, float)/access OUT_OF_WORLD", "after EntityArmorStand/damageEntity(DamageSource, float)/call die [1/4]", """
                        // CraftBukkit start
                        if (org.bukkit.craftbukkit.event.CraftEventFactory.handleNonLivingEntityDamageEvent(this, damagesource, f)) {
                            return false;
                        }
                        // CraftBukkit end
                        this.killEntity(); // CraftBukkit - this.die() -> this.killEntity()
        """);
        source.replace("EntityArmorStand/damageEntity(DamageSource, float)/call isMarker",
        //? if >= 1.15.2 {
            """
                    } else if (!this.isInvulnerable(damagesource) && (true || !this.armorStandInvisible) && !this.isMarker()) { // CraftBukkit
                        // CraftBukkit start
                        if (org.bukkit.craftbukkit.event.CraftEventFactory.handleNonLivingEntityDamageEvent(this, damagesource, f, true, this.armorStandInvisible)) {
                            return false;
                        }
                        // CraftBukkit end
        """);
        //?} else {
        /*    """
                    } else if (!this.isInvulnerable(damagesource) && (true || !this.bD) && !this.isMarker()) { // CraftBukkit
                        // CraftBukkit start
                        if (org.bukkit.craftbukkit.event.CraftEventFactory.handleNonLivingEntityDamageEvent(this, damagesource, f, true, this.bD)) { // PAIL: armorStandInvisible
                            return false;
                        }
                        // CraftBukkit end
        """);
        *///?}
        source.replace("after EntityArmorStand/damageEntity(DamageSource, float)/call g", "after EntityArmorStand/damageEntity(DamageSource, float)/call die [2/4]", """
                            this.killEntity(); // CraftBukkit - this.die() -> this.killEntity()
        """);
        source.replace("after EntityArmorStand/damageEntity(DamageSource, float)/call D [1/2]", "before EntityArmorStand/damageEntity(DamageSource, float)/use flag1", """
                                this.killEntity(); // CraftBukkit - this.die() -> this.killEntity()
        """);
        source.replace("after EntityArmorStand/damageEntity(DamageSource, float)/call D [2/2]", "tail EntityArmorStand/damageEntity(DamageSource, float)/block [16/18]", """
                                    this.die(); // CraftBukkit - SPIGOT-4890: remain as this.die() since above damagesource method will call death event
        """);
        source.replace("after EntityArmorStand/e(DamageSource, float)/call g", "after EntityArmorStand/e(DamageSource, float)/call die", """
                    this.killEntity(); // CraftBukkit - this.die() -> this.killEntity()
        """);
        source.replace("head EntityArmorStand/f(DamageSource)", "after EntityArmorStand/f(DamageSource)/call a", """
                drops.add(org.bukkit.craftbukkit.inventory.CraftItemStack.asBukkitCopy(new ItemStack(Items.ARMOR_STAND))); // CraftBukkit - add to drops
        """);
        source.replace("after EntityArmorStand/g(DamageSource)/call F", "after EntityArmorStand/g(DamageSource)/call d", """
                // this.d(damagesource); // CraftBukkit - moved down
        """);
        source.replace("head EntityArmorStand/g(DamageSource)/block [3/5]", "after EntityArmorStand/g(DamageSource)/call a [1/2]",
        //? if >= 1.15.2 {
            """
                        drops.add(org.bukkit.craftbukkit.inventory.CraftItemStack.asCraftMirror(itemstack)); // CraftBukkit - add to drops // Paper - mirror so we can destroy it later - though this call site was safe
        """);
        //?} else {
        /*    """
                        drops.add(org.bukkit.craftbukkit.inventory.CraftItemStack.asBukkitCopy(itemstack)); // CraftBukkit - add to drops
        """);
        *///?}
        source.replace("head EntityArmorStand/g(DamageSource)/block [5/5]", "after EntityArmorStand/g(DamageSource)/call a [2/2]",
        //? if >= 1.15.2 {
            """
                        drops.add(org.bukkit.craftbukkit.inventory.CraftItemStack.asCraftMirror(itemstack)); // CraftBukkit - add to drops // Paper - mirror so we can destroy it later - though this call site was safe
        """);
        //?} else {
        /*    """
                        drops.add(org.bukkit.craftbukkit.inventory.CraftItemStack.asBukkitCopy(itemstack)); // CraftBukkit - add to drops
        """);
        *///?}
        source.insert("after EntityArmorStand/g(DamageSource)/block [4/5]", """
                this.d(damagesource); // CraftBukkit - moved from above
        """);
        source.insert("after EntityArmorStand/tick()/modifiers", """
                // Paper start
                if (!this.canTick) {
                    if (this.noTickPoseDirty) {
                        this.noTickPoseDirty = false;
                        this.updatePose();
                    }

                    if (this.noTickEquipmentDirty) {
                        this.noTickEquipmentDirty = false;
                        this.updateEntityEquipment();
                    }

                    return;
                }
                // Paper end

        """);
        source.insert("after EntityArmorStand/tick()/call tick", """
                // Paper start - Split into separate method
                updatePose();
            }

            public void updatePose() {
                // Paper end
        """);
        source.insert("before EntityArmorStand/killEntity()", """
            // CraftBukkit start
            @Override
            protected boolean isDropExperience() {
                return true; // MC-157395, SPIGOT-5193 even baby (small) armor stands should drop
            }
            // CraftBukkit end

        """);
        source.insert("head EntityArmorStand/killEntity()/block", """
                org.bukkit.event.entity.EntityDeathEvent event = org.bukkit.craftbukkit.event.CraftEventFactory.callEntityDeathEvent(this, drops); // CraftBukkit - call event // Paper - make cancellable
                if (event.isCancelled()) return; // Paper - make cancellable
        """);
        source.insert("tail EntityArmorStand/setHeadPose(Vector3f)", """
                this.noTickPoseDirty = true; // Paper - Allow updates when not ticking
        """);
        source.insert("tail EntityArmorStand/setBodyPose(Vector3f)", """
                this.noTickPoseDirty = true; // Paper - Allow updates when not ticking
        """);
        source.insert("tail EntityArmorStand/setLeftArmPose(Vector3f)", """
                this.noTickPoseDirty = true; // Paper - Allow updates when not ticking
        """);
        source.insert("tail EntityArmorStand/setRightArmPose(Vector3f)", """
                this.noTickPoseDirty = true; // Paper - Allow updates when not ticking
        """);
        source.insert("tail EntityArmorStand/setLeftLegPose(Vector3f)", """
                this.noTickPoseDirty = true; // Paper - Allow updates when not ticking
        """);
        source.insert("tail EntityArmorStand/setRightLegPose(Vector3f)", """
                this.noTickPoseDirty = true; // Paper - Allow updates when not ticking
        """);
        source.insert("tail EntityArmorStand", """

            // Paper start
            @Override
            public void move(EnumMoveType moveType, Vec3D vec3d) {
                if (this.canMove) {
                    super.move(moveType, vec3d);
                }
            }

            @Override
            public boolean canBreatheUnderwater() { // Skips a bit of damage handling code, probably a micro-optimization
                return true;
            }
            // Paper end
        """);
    }
}
