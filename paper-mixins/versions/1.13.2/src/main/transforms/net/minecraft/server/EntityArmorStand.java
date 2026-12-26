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
        source.replace("after EntityArmorStand/h", "after EntityArmorStand/bH", """
            private int bH;public void setDisabledSlots(int i) { bH = i;} public int getDisabledSlots() { return bH ;} // Paper - OBFHELPER
        """);
        source.insert("after EntityArmorStand/rightLegPose", """
            public boolean canMove = true; // Paper
            // Paper start - Allow ArmorStands not to tick
            public boolean canTick = true;
            public boolean canTickSetByAPI = false;
            private boolean noTickPoseDirty = false;
            private boolean noTickEquipmentDirty = false;
            // Paper end
        """);
        source.insert("before EntityArmorStand/<init>(World)/call setSize", """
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
        source.insert("after EntityArmorStand/a(NBTTagCompound)/call isNoGravity", """
                // Paper start - persist no tick
                if (nbttagcompound.hasKey("Paper.CanTickOverride")) {
                    this.canTick = nbttagcompound.getBoolean("Paper.CanTickOverride");
                    this.canTickSetByAPI = true;
                }
                // Paper end
        """);
        source.insert("before EntityArmorStand/c(EnumItemSlot)", """
            public boolean isSlotDisabled(EnumItemSlot slot) { return this.c(slot); } // Paper - OBFHELPER
        """);
        source.insert("after EntityArmorStand/a(EntityHuman, EnumItemSlot, ItemStack, EnumHand)/itemstack2", """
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
        source.insert("head EntityArmorStand/damageEntity(DamageSource, float)", """
                // CraftBukkit start
                if (org.bukkit.craftbukkit.event.CraftEventFactory.handleNonLivingEntityDamageEvent(this, damagesource, f)) {
                    return false;
                }
                // CraftBukkit end
        """);
        source.replace("after EntityArmorStand/damageEntity(DamageSource, float)/access OUT_OF_WORLD", "after EntityArmorStand/damageEntity(DamageSource, float)/call die [1/4]", """
                        this.killEntity(); // CraftBukkit - this.die() -> this.killEntity()
        """);
        source.replace("after EntityArmorStand/damageEntity(DamageSource, float)/call D", "after EntityArmorStand/damageEntity(DamageSource, float)/call die [2/4]", """
                            this.killEntity(); // CraftBukkit - this.die() -> this.killEntity()
        """);
        source.replace("after EntityArmorStand/damageEntity(DamageSource, float)/call A [1/2]", "after EntityArmorStand/damageEntity(DamageSource, float)/call die [3/4]", """
                                this.killEntity(); // CraftBukkit - this.die() -> this.killEntity()
        """);
        source.replace("after EntityArmorStand/damageEntity(DamageSource, float)/call A [2/2]", "tail EntityArmorStand/damageEntity(DamageSource, float)/block [16/18]", """
                                    this.killEntity(); // CraftBukkit - this.die() -> this.killEntity()
        """);
        source.replace("after EntityArmorStand/a(float)/call D", "after EntityArmorStand/a(float)/call die", """
                    this.killEntity(); // CraftBukkit - this.die() -> this.killEntity()
        """);
        source.replace("head EntityArmorStand/B()", "after EntityArmorStand/B()/call a", """
                drops.add(org.bukkit.craftbukkit.inventory.CraftItemStack.asBukkitCopy(new ItemStack(Items.ARMOR_STAND))); // CraftBukkit - add to drops
        """);
        source.replace("head EntityArmorStand/D()/block [3/5]", "after EntityArmorStand/D()/call a [1/2]", """
                        drops.add(org.bukkit.craftbukkit.inventory.CraftItemStack.asBukkitCopy(itemstack)); // CraftBukkit - add to drops
        """);
        source.replace("head EntityArmorStand/D()/block [5/5]", "after EntityArmorStand/D()/call a [2/2]", """
                        drops.add(org.bukkit.craftbukkit.inventory.CraftItemStack.asBukkitCopy(itemstack)); // CraftBukkit - add to drops
        """);
        source.insert("head EntityArmorStand/tick()", """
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
        source.insert("head EntityArmorStand/killEntity()", """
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
            public void move(EnumMoveType moveType, double x, double y, double z) {
                if (this.canMove) {
                    super.move(moveType, x, y, z);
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
