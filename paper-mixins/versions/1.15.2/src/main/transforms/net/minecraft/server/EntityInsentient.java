package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntityInsentient implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after use javax", """

        // CraftBukkit start
        import org.bukkit.craftbukkit.event.CraftEventFactory;
        import org.bukkit.craftbukkit.entity.CraftLivingEntity;
        import org.bukkit.entity.LivingEntity;
        import org.bukkit.event.entity.EntityCombustByEntityEvent;
        import org.bukkit.event.entity.EntityPickupItemEvent;
        import org.bukkit.event.entity.EntityTargetLivingEntityEvent;
        import org.bukkit.event.entity.EntityTargetEvent;
        import org.bukkit.event.entity.EntityUnleashEvent;
        import org.bukkit.event.entity.EntityUnleashEvent.UnleashReason;
        // CraftBukkit end
        """);
        source.insert("after EntityInsentient/goalSelector", """
            @Nullable public PathfinderGoalFloat goalFloat; // Paper
        """);
        source.replace("before EntityInsentient/canPickUpLoot", "before EntityInsentient/persistent", """
            // private boolean canPickUpLoot; // CraftBukkit - moved up to EntityLiving
        """);
        source.replace("before EntityInsentient/use Entity", "before EntityInsentient/bF", """
            public Entity leashHolder; // Paper
        """);
        source.insert("after EntityInsentient/bI", """

            public boolean aware = true; // CraftBukkit
        """);
        source.insert("tail EntityInsentient/<init>(EntityTypes<? extends EntityInsentient>, World)", """
                // CraftBukkit start - default persistance to type's persistance value
                this.persistent = !isTypeNotPersistent(0);
                // CraftBukkit end
        """);
        source.insert("after EntityInsentient/getControllerLook()", """

            // Paper start
            @Override
            public void inactiveTick() {
                super.inactiveTick();
                this.goalSelector.inactiveTick();
                if (this.targetSelector.inactiveTick()) {
                    this.targetSelector.doTick();
                }
            }
            // Paper end
        """);
        source.insert("before EntityInsentient/setGoalTarget(EntityLiving)", """
            public org.bukkit.craftbukkit.entity.CraftMob getBukkitMob() { return (org.bukkit.craftbukkit.entity.CraftMob) super.getBukkitEntity(); } // Paper
        """);
        source.insert("head EntityInsentient/setGoalTarget(EntityLiving)", """
                // CraftBukkit start - fire event
                setGoalTarget(entityliving, EntityTargetEvent.TargetReason.UNKNOWN, true);
            }

            public boolean setGoalTarget(EntityLiving entityliving, EntityTargetEvent.TargetReason reason, boolean fireEvent) {
                if (getGoalTarget() == entityliving) return false;
                if (fireEvent) {
                    if (reason == EntityTargetEvent.TargetReason.UNKNOWN && getGoalTarget() != null && entityliving == null) {
                        reason = getGoalTarget().isAlive() ? EntityTargetEvent.TargetReason.FORGOT_TARGET : EntityTargetEvent.TargetReason.TARGET_DIED;
                    }
                    if (reason == EntityTargetEvent.TargetReason.UNKNOWN) {
                        world.getServer().getLogger().log(java.util.logging.Level.WARNING, "Unknown target reason, please report on the issue tracker", new Exception());
                    }
                    CraftLivingEntity ctarget = null;
                    if (entityliving != null) {
                        ctarget = (CraftLivingEntity) entityliving.getBukkitEntity();
                    }
                    EntityTargetLivingEntityEvent event = new EntityTargetLivingEntityEvent(this.getBukkitEntity(), ctarget, reason);
                    world.getServer().getPluginManager().callEvent(event);
                    if (event.isCancelled()) {
                        return false;
                    }

                    if (event.getTarget() != null) {
                        entityliving = ((CraftLivingEntity) event.getTarget()).getHandle();
                    } else {
                        entityliving = null;
                    }
                }
        """);
        source.insert("tail EntityInsentient/setGoalTarget(EntityLiving)", """
                return true;
                // CraftBukkit end
        """);
        source.insert("tail EntityInsentient/b(NBTTagCompound)", """
                nbttagcompound.setBoolean("Bukkit.Aware", this.aware); // CraftBukkit
        """);
        source.insert("after EntityInsentient/a(NBTTagCompound)/use super", """

                // CraftBukkit start - If looting or persistence is false only use it if it was set after we started using it
        """);
        source.replace("EntityInsentient/a(NBTTagCompound)/call setCanPickupLoot", """
                    boolean data = nbttagcompound.getBoolean("CanPickUpLoot");
                    if (isLevelAtLeast(nbttagcompound, 1) || data) {
                        this.setCanPickupLoot(data);
                    }
        """);
        source.replace("before EntityInsentient/a(NBTTagCompound)/access persistent", "before EntityInsentient/a(NBTTagCompound)/nbttaglist", """
                boolean data = nbttagcompound.getBoolean("PersistenceRequired");
                if (isLevelAtLeast(nbttagcompound, 1) || data) {
                    this.persistent = data;
                }
                // CraftBukkit end
        """);
        source.insert("tail EntityInsentient/a(NBTTagCompound)", """
                // CraftBukkit start
                if (nbttagcompound.hasKey("Bukkit.Aware")) {
                    this.aware = nbttagcompound.getBoolean("Bukkit.Aware");
                }
                // CraftBukkit end
        """);
        source.insert("after EntityInsentient/a(DamageSource, boolean)", """
            // CraftBukkit - start
            public MinecraftKey getLootTable() {
                return getDefaultLootTable();
            }
            // CraftBukkit - end
        """);
        source.insert("after EntityInsentient/movementTick()/call p", """
                            // Paper Start
                            if (!entityitem.canMobPickup) {
                                continue;
                            }
                            // Paper End
        """);
        source.replace("before EntityInsentient/a(EntityItem)/call g", "before EntityInsentient/a(EntityItem)/d0", """
                // CraftBukkit start
                boolean canPickup = flag && this.g(itemstack);
                canPickup = !org.bukkit.craftbukkit.event.CraftEventFactory.callEntityPickupItemEvent(this, entityitem, 0, !canPickup).isCancelled();
                if (canPickup) {
                    // CraftBukkit end
        """);
        source.insert("after EntityInsentient/a(EntityItem)/minus", """
                        this.forceDrops = true; // CraftBukkit
        """);
        source.insert("tail EntityInsentient/a(EntityItem)/block [3/3]", """
                        this.forceDrops = false; // CraftBukkit
        """);
        source.replace("before EntityInsentient/checkDespawn()/not_equal_to", "before EntityInsentient/checkDespawn()/d0", """
                    if (entityhuman != null && entityhuman.affectsSpawning) { // Paper - Affects Spawning API
        """);
        source.replace("before EntityInsentient/checkDespawn()/if [4/6]", "head EntityInsentient/checkDespawn()/block [5/8]", """
                        if (d0 > world.paperConfig.hardDespawnDistance) { // CraftBukkit - remove isTypeNotPersistent() check // Paper - custom despawn distances
        """);
        source.replace("EntityInsentient/checkDespawn()/call nextInt", """
                        if (this.ticksFarFromPlayer > 600 && this.random.nextInt(800) == 0 && d0 > world.paperConfig.softDespawnDistance) { // CraftBukkit - remove isTypeNotPersistent() check // Paper - custom despawn distances
        """);
        source.insert("after EntityInsentient/doTick()/prefix_increment", """
                if (!this.aware) { // Paper start - Allow nerfed mobs to jump, float and take water damage
                    if (goalFloat != null) {
                        if (goalFloat.validConditions()) goalFloat.update();
                        this.getControllerJump().jumpIfSet();
                    }
                    if ((this instanceof EntityBlaze || this instanceof EntityEnderman) && isInWaterOrRainOrBubble()) {
                        damageEntity(DamageSource.DROWN, 1.0F);
                    }
                    return;
                }
                // Paper end
        """);
        source.insert("before EntityInsentient/b(EntityHuman, EnumHand)/call unleash", """
                    // CraftBukkit start - fire PlayerUnleashEntityEvent
                    if (CraftEventFactory.callPlayerUnleashEntityEvent(this, entityhuman).isCancelled()) {
                        ((EntityPlayer) entityhuman).playerConnection.sendPacket(new PacketPlayOutAttachEntity(this, this.getLeashHolder()));
                        return false;
                    }
                    // CraftBukkit end
        """);
        source.insert("after EntityInsentient/b(EntityHuman, EnumHand)/call getItem", """
                        // CraftBukkit start - fire PlayerLeashEntityEvent
                        if (CraftEventFactory.callPlayerLeashEntityEvent(this, entityhuman, entityhuman).isCancelled()) {
                            ((EntityPlayer) entityhuman).playerConnection.sendPacket(new PacketPlayOutAttachEntity(this, this.getLeashHolder()));
                            return false;
                        }
                        // CraftBukkit end
        """);
        source.insert("after EntityInsentient/eh()/call isAlive", """
                        this.world.getServer().getPluginManager().callEvent(new EntityUnleashEvent(this.getBukkitEntity(), (!this.isAlive()) ? UnleashReason.PLAYER_UNLEASH : UnleashReason.HOLDER_GONE)); // CraftBukkit
        """);
        source.insert("before EntityInsentient/unleash(boolean, boolean)/call a", """
                        this.forceDrops = true; // CraftBukkit
        """);
        source.insert("after EntityInsentient/unleash(boolean, boolean)/call a", """
                        this.forceDrops = false; // CraftBukkit
        """);
        source.insert("before EntityInsentient/eo()/call unleash", """
                        this.world.getServer().getPluginManager().callEvent(new EntityUnleashEvent(this.getBukkitEntity(), UnleashReason.UNKNOWN)); // CraftBukkit
        """);
        source.insert("before EntityInsentient/q(boolean)", """
            public boolean isArmsRaisedZombie() { return (this.datawatcher.get(EntityInsentient.b) & 4) != 0; } // Paper - OBFHELPER
            public void setArmsRaisedZombie(boolean flag) { this.q(flag); } // Paper - OBFHELPER
        """);
        source.replace("EntityInsentient/B(Entity)/call setOnFire", """
                    // CraftBukkit start - Call a combust event when somebody hits with a fire enchanted item
                    EntityCombustByEntityEvent combustEvent = new EntityCombustByEntityEvent(this.getBukkitEntity(), entity.getBukkitEntity(), i * 4);
                    org.bukkit.Bukkit.getPluginManager().callEvent(combustEvent);

                    if (!combustEvent.isCancelled()) {
                        entity.setOnFire(combustEvent.getDuration(), false);
                    }
                    // CraftBukkit end
        """);
        source.insert("before EntityInsentient/en()", """
            public boolean isInDaylight() { return this.en(); } // Paper - OBFHELPER
        """);
    }
}
