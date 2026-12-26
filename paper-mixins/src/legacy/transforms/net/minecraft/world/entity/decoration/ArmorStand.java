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
            // Paper end
        """);
        source.insert("after ArmorStand/<init>(EntityType<? extends ArmorStand>, Level)/call super",
        //? if >= 1.19.4 {
            """
                if (world != null) this.canTick = world.paperConfig().entities.armorStands.tick; // Paper - armour stand ticking
        """);
        source.insert("tail ArmorStand/setItemSlot(net.minecraft.world.entity.EquipmentSlot, ItemStack, boolean)",
        //?} else if >= 1.18.2 {
        /*    """
                if (world != null) this.canTick = world.paperConfig.armorStandTick; // Paper - armour stand ticking
        """);
        source.insert("tail ArmorStand/setItemSlot(net.minecraft.world.entity.EquipmentSlot, ItemStack, boolean)",
        *///?} else {
        /*    """
                if (world != null) this.canTick = world.paperConfig.armorStandTick; // Paper - armour stand ticking
        """);
        source.insert("tail ArmorStand/setSlot(net.minecraft.world.entity.EquipmentSlot, ItemStack, boolean)",
        *///?}
            """
                this.noTickEquipmentDirty = true; // Paper - Allow equipment to be updated even when tick disabled
        """);
        source.insert("tail ArmorStand/addAdditionalSaveData(CompoundTag)", """
                if (this.canTickSetByAPI) nbt.putBoolean("Paper.CanTickOverride", this.canTick); // Paper - persist no tick setting
        """);
        source.insert("after ArmorStand/readAdditionalSaveData(CompoundTag)/call hasPhysics", """
                // Paper start - persist no tick
                if (nbt.contains("Paper.CanTickOverride")) {
                    this.canTick = nbt.getBoolean("Paper.CanTickOverride");
                    this.canTickSetByAPI = true;
                }
                // Paper end
        """);
        source.replace("head ArmorStand/isPushable()", "head ArmorStand/isPushable()/block", """
            public boolean isCollidable(boolean ignoreClimbing) { // Paper
        """);
        source.insert("before ArmorStand/pushEntities()/list",
        //? if >= 1.19.4 {
            """
                if (!level.paperConfig().entities.armorStands.doCollisionEntityLookups) return; // Paper
        """);
        source.replace("ArmorStand/hurt(DamageSource, float)/call brokenByPlayer", """
                                        org.bukkit.event.entity.EntityDeathEvent event = this.brokenByPlayer(source); // Paper
        """);
        source.insert("before ArmorStand/hurt(DamageSource, float)/call discard", """
                                        if (!event.isCancelled()) // Paper
        """);
        source.replace("before ArmorStand/brokenByPlayer(DamageSource)", "head ArmorStand/brokenByPlayer(DamageSource)", """
            private org.bukkit.event.entity.EntityDeathEvent brokenByPlayer(DamageSource damageSource) { // Paper
        """);
        source.replace("after ArmorStand/brokenByPlayer(DamageSource)/call add", "tail ArmorStand/brokenByPlayer(DamageSource)", """
                return this.brokenByAnything(damageSource); // Paper
        """);
        source.replace("before ArmorStand/brokenByAnything(DamageSource)", "head ArmorStand/brokenByAnything(DamageSource)", """
            private org.bukkit.event.entity.EntityDeathEvent brokenByAnything(DamageSource damageSource) { // Paper
        """);
        //?} else {
        /*    """
                if (!level.paperConfig.armorStandEntityLookups) return; // Paper
        """);
        *///?}
        source.replace("head ArmorStand/brokenByAnything(DamageSource)/block [3/5]", "after ArmorStand/brokenByAnything(DamageSource)/call add [1/2]", """
                        drops.add(org.bukkit.craftbukkit.inventory.CraftItemStack.asCraftMirror(itemstack)); // CraftBukkit - add to drops // Paper - mirror so we can destroy it later - though this call site was safe
        """);
        source.replace("head ArmorStand/brokenByAnything(DamageSource)/block [5/5]", "after ArmorStand/brokenByAnything(DamageSource)/call add [2/2]", """
                        drops.add(org.bukkit.craftbukkit.inventory.CraftItemStack.asCraftMirror(itemstack)); // CraftBukkit - add to drops // Paper - mirror so we can destroy it later - though this call site was safe
        """);
        //? if >= 1.19.4 {
        source.replace("ArmorStand/brokenByAnything(DamageSource)/call dropAllDeathLoot", """
                return this.dropAllDeathLoot(damageSource); // CraftBukkit - moved from above // Paper
        """);
        //?}
        source.insert("after ArmorStand/tick()/modifiers", """
                // Paper start
                if (!this.canTick) {
                    if (this.noTickPoseDirty) {
                        this.noTickPoseDirty = false;
                        this.updatePose();
                    }

                    if (this.noTickEquipmentDirty) {
                        this.noTickEquipmentDirty = false;
                        this.detectEquipmentUpdates();
                    }

                    return;
                }
                // Paper end

        """);
        source.insert("after ArmorStand/tick()/call tick", """
                // Paper start - Split into separate method
                updatePose();
            }

            public void updatePose() {
                // Paper end
        """);
        source.replace("head ArmorStand/kill()/block", "before ArmorStand/kill()/call remove", """
                org.bukkit.event.entity.EntityDeathEvent event = org.bukkit.craftbukkit.event.CraftEventFactory.callEntityDeathEvent(this, drops); // CraftBukkit - call event // Paper - make cancellable
                if (event.isCancelled()) return; // Paper - make cancellable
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

            // Paper start
            @Override
            public boolean canBreatheUnderwater() { // Skips a bit of damage handling code, probably a micro-optimization
                return true;
            }
            // Paper end
            // Paper end
        """);
    }
}
