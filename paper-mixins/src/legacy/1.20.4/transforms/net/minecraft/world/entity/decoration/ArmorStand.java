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
        source.insert("after ArmorStand/<init>(EntityType<? extends ArmorStand>, Level)/call super", """
                if (world != null) this.canTick = world.paperConfig().entities.armorStands.tick; // Paper - Allow ArmorStands not to tick
        """);
        source.insert("tail ArmorStand/setItemSlot(net.minecraft.world.entity.EquipmentSlot, ItemStack, boolean)", """
                this.noTickEquipmentDirty = true; // Paper - Allow ArmorStands not to tick; Still update equipment
        """);
        source.insert("tail ArmorStand/addAdditionalSaveData(CompoundTag)", """
                if (this.canTickSetByAPI) nbt.putBoolean("Paper.CanTickOverride", this.canTick); // Paper - Allow ArmorStands not to tick
        """);
        source.insert("after ArmorStand/readAdditionalSaveData(CompoundTag)/call hasPhysics", """
                // Paper start - Allow ArmorStands not to tick
                if (nbt.contains("Paper.CanTickOverride")) {
                    this.canTick = nbt.getBoolean("Paper.CanTickOverride");
                    this.canTickSetByAPI = true;
                }
                // Paper end - Allow ArmorStands not to tick
        """);
        source.replace("head ArmorStand/isPushable()", "head ArmorStand/isPushable()/block", """
            public boolean isCollidable(boolean ignoreClimbing) { // Paper - Climbing should not bypass cramming gamerule
        """);
        source.replace("ArmorStand/pushEntities()/list", """
                if (!this.level().paperConfig().entities.armorStands.doCollisionEntityLookups) return; // Paper - Option to prevent armor stands from doing entity lookups
                List<AbstractMinecart> list = this.level().getEntitiesOfClass(AbstractMinecart.class, this.getBoundingBox(), ArmorStand.RIDABLE_MINECARTS); // Paper - optimise collisions
        """);
        source.replace("before ArmorStand/hurt(DamageSource, float)/call brokenByAnything", "before ArmorStand/hurt(DamageSource, float)/return [4/12]",
        //? if >= 1.20.6 {
            """
                            // Paper start - avoid duplicate event call
                            org.bukkit.event.entity.EntityDeathEvent event = this.brokenByAnything(source);
                            if (!event.isCancelled()) this.kill(source, false); // CraftBukkit
                            // Paper end
        """);
        //?} else {
        /*    """
                            // Paper start - avoid duplicate event call
                            org.bukkit.event.entity.EntityDeathEvent event = this.brokenByAnything(source);
                            if (!event.isCancelled()) this.kill(false);
                            // Paper end
        """);
        *///?}
        source.replace("ArmorStand/hurt(DamageSource, float)/call brokenByPlayer", """
                                        org.bukkit.event.entity.EntityDeathEvent event = this.brokenByPlayer(source); // Paper
        """);
        source.replace("ArmorStand/hurt(DamageSource, float)/call discard",
        //? if >= 1.20.6 {
            """
                                        if (!event.isCancelled()) this.kill(source, false); // Paper - we still need to kill to follow vanilla logic (emit the game event etc...)
        """);
        //?} else {
        /*    """
                                        if (!event.isCancelled()) this.kill(false); // Paper - we still need to kill to follow vanilla logic (emit the game event etc...)
        """);
        *///?}
        source.replace("after ArmorStand/causeDamage(DamageSource, float)/parenthesized", "after ArmorStand/causeDamage(DamageSource, float)/call kill",
        //? if >= 1.20.6 {
            """
                    // Paper start - avoid duplicate event call
                    org.bukkit.event.entity.EntityDeathEvent event = this.brokenByAnything(damageSource);
                    if (!event.isCancelled()) this.kill(damageSource, false); // CraftBukkit
                    // Paper end
        """);
        //?} else {
        /*    """
                    // Paper start - avoid duplicate event call
                    org.bukkit.event.entity.EntityDeathEvent event = this.brokenByAnything(damageSource);
                    if (!event.isCancelled()) this.kill(false);
                    // Paper end
        """);
        *///?}
        source.replace("before ArmorStand/brokenByPlayer(DamageSource)", "head ArmorStand/brokenByPlayer(DamageSource)", """
            private org.bukkit.event.entity.EntityDeathEvent brokenByPlayer(DamageSource damageSource) { // Paper
        """);
        source.replace(
            //? if >= 1.20.6 {
            "after ArmorStand/brokenByPlayer(DamageSource)/call set", "tail ArmorStand/brokenByPlayer(DamageSource)",
            //?} else {
            /*"before ArmorStand/brokenByPlayer(DamageSource)/call add", "tail ArmorStand/brokenByPlayer(DamageSource)",
            *///?}
            """
                this.drops.add(new DefaultDrop(itemstack, stack -> Block.popResource(this.level(), this.blockPosition(), stack))); // CraftBukkit - add to drops // Paper - Restore vanilla drops behavior
                return this.brokenByAnything(damageSource); // Paper
        """);
        source.replace("before ArmorStand/brokenByAnything(DamageSource)", "head ArmorStand/brokenByAnything(DamageSource)", """
            private org.bukkit.event.entity.EntityDeathEvent brokenByAnything(DamageSource damageSource) { // Paper
        """);
        source.replace("head ArmorStand/brokenByAnything(DamageSource)/block [3/5]", "after ArmorStand/brokenByAnything(DamageSource)/call add [1/2]", """
                        this.drops.add(new DefaultDrop(itemstack, stack -> Block.popResource(this.level(), this.blockPosition().above(), stack))); // CraftBukkit - add to drops // Paper - Restore vanilla drops behavior; mirror so we can destroy it later - though this call site was safe & spawn drops correctly
        """);
        source.replace("head ArmorStand/brokenByAnything(DamageSource)/block [5/5]", "after ArmorStand/brokenByAnything(DamageSource)/call add [2/2]", """
                        this.drops.add(new DefaultDrop(itemstack, stack -> Block.popResource(this.level(), this.blockPosition().above(), stack))); // CraftBukkit - add to drops // Paper - Restore vanilla drops behavior; mirror so we can destroy it later - though this call site was safe & spawn drops correctly
        """);
        source.replace("ArmorStand/brokenByAnything(DamageSource)/call dropAllDeathLoot", """
                return this.dropAllDeathLoot(damageSource); // CraftBukkit - moved from above // Paper
        """);
        source.insert("after ArmorStand/tick()/modifiers", """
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
        source.insert("after ArmorStand/tick()/call tick", """
                // Paper start - Allow ArmorStands not to tick
                updatePose();
            }

            public void updatePose() {
                // Paper end - Allow ArmorStands not to tick
        """);
        //? if >= 1.20.6 {
        source.replace("head ArmorStand/kill(DamageSource)", "after ArmorStand/kill(DamageSource)/equal_to", """
                // Paper start - make cancellable
                this.kill(damageSource, true);
            }
            public void kill(DamageSource damageSource, boolean callEvent) {
                if (callEvent) {
                    org.bukkit.event.entity.EntityDeathEvent event = org.bukkit.craftbukkit.event.CraftEventFactory.callEntityDeathEvent(this, (damageSource == null ? this.damageSources().genericKill() : damageSource), this.drops); // CraftBukkit - call event
                    if (event.isCancelled()) return;
                }
                // Paper end
        """);
        //?} else {
        /*source.replace("head ArmorStand/kill()/block", "before ArmorStand/kill()/call remove", """
                // Paper start
                kill(true);
            }

            public void kill(boolean callEvent) {
                if (callEvent) {
                // Paper end
                org.bukkit.event.entity.EntityDeathEvent event = org.bukkit.craftbukkit.event.CraftEventFactory.callEntityDeathEvent(this, this.drops); // CraftBukkit - call event // Paper - make cancellable
                if (event.isCancelled()) return; // Paper - make cancellable
                } // Paper
        """);
        *///?}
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
