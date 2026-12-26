package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntityInsentient implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before EntityInsentient", """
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
            // public boolean canPickUpLoot; // CraftBukkit - moved up to EntityLiving
        """);
        source.insert("tail EntityInsentient/<init>(EntityTypes<?>, World)", """
                // CraftBukkit start - default persistance to type's persistance value
                this.persistent = !isTypeNotPersistent();
                // CraftBukkit end
        """);
        source.insert("before EntityInsentient/getControllerMove()", """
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
        source.insert("after EntityInsentient/tick()/call tick", """
                if (isTypeNotPersistent() && hasBeenCounted == this.isPersistent()) ((com.destroystokyo.paper.PaperWorldEntityList) this.world.entityList).updateEntityCount(this, hasBeenCounted ? -1 : 1); // Paper - adjust count if persistence state changes
        """);
        source.insert("after EntityInsentient/a(NBTTagCompound)/use super", """

                // CraftBukkit start - If looting or persistence is false only use it if it was set after we started using it
        """);
        source.replace("EntityInsentient/a(NBTTagCompound)/call p", """
                    boolean data = nbttagcompound.getBoolean("CanPickUpLoot");
                    if (isLevelAtLeast(nbttagcompound, 1) || data) {
                        this.p(data);
                    }
        """);
        source.replace("before EntityInsentient/a(NBTTagCompound)/access persistent", "before EntityInsentient/a(NBTTagCompound)/nbttaglist", """
                boolean data = nbttagcompound.getBoolean("PersistenceRequired");
                if (isLevelAtLeast(nbttagcompound, 1) || data) {
                    this.persistent = data;
                }
                // CraftBukkit end
        """);
        source.insert("after EntityInsentient/getDefaultLootTable()", """
            // CraftBukkit - start
            public MinecraftKey getLootTable() {
                return getDefaultLootTable();
            }
            // CraftBukkit - end
        """);
        source.insert("after EntityInsentient/movementTick()/call q", """
                            // Paper Start
                            if (!entityitem.canMobPickup) {
                                continue;
                            }
                            // Paper End
        """);
        source.replace("before EntityInsentient/a(EntityItem)/call d", "before EntityInsentient/a(EntityItem)/d0", """
                // CraftBukkit start
                boolean canPickup = flag && this.d(itemstack);

                EntityPickupItemEvent entityEvent = new EntityPickupItemEvent((LivingEntity) getBukkitEntity(), (org.bukkit.entity.Item) entityitem.getBukkitEntity(), 0);
                entityEvent.setCancelled(!canPickup);
                this.world.getServer().getPluginManager().callEvent(entityEvent);
                canPickup = !entityEvent.isCancelled();
                if (canPickup) {
                    // CraftBukkit end
        """);
        source.insert("after EntityInsentient/a(EntityItem)/minus", """
                        this.forceDrops = true; // CraftBukkit
        """);
        source.insert("after EntityInsentient/a(EntityItem)/call a_", """
                        this.forceDrops = false; // CraftBukkit
        """);
        source.insert("before EntityInsentient/I()/entityhuman", """
                    Chunk currentChunk = getChunkAtLocation(); // Paper
                    if (currentChunk != null && currentChunk.scheduledForUnload != null) return; // Paper
        """);
        source.replace("before EntityInsentient/I()/not_equal_to", "before EntityInsentient/I()/d0", """
                    if (entityhuman != null && entityhuman.affectsSpawning) { // Paper - Affects Spawning API
        """);
        source.replace("before EntityInsentient/I()/if [3/5]", "head EntityInsentient/I()/block [5/7]", """
                        if (d3 > world.paperConfig.hardDespawnDistance) { // CraftBukkit - remove isTypeNotPersistent() check // Paper - custom despawn distances
        """);
        source.replace("EntityInsentient/I()/equal_to", """
                        if (this.ticksFarFromPlayer > 600 && this.random.nextInt(800) == 0 && d3 > world.paperConfig.softDespawnDistance) { // CraftBukkit - remove isTypeNotPersistent() check // Paper - custom despawn distances
        """);
        source.replace("EntityInsentient/I()/less_than", """
                        } else if (d3 < world.paperConfig.softDespawnDistance) { // Paper - custom despawn distances
        """);
        source.insert("after EntityInsentient/doTick()/call exit [1/8]", """
                // Spigot Start
                if ( this.fromMobSpawner )
                {
                    // Paper start - Allow nerfed mobs to jump and float
                    if (goalFloat != null) {
                        if (goalFloat.validConditions()) goalFloat.update();
                        this.getControllerJump().jumpIfSet();
                    }
                    // Paper end
                    return;
                }
                // Spigot End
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
        source.insert("after EntityInsentient/dl()/call isAlive", """
                        this.world.getServer().getPluginManager().callEvent(new EntityUnleashEvent(this.getBukkitEntity(), UnleashReason.PLAYER_UNLEASH)); // CraftBukkit
        """);
        source.insert("after EntityInsentient/dl()/equal_to", """
                        this.world.getServer().getPluginManager().callEvent(new EntityUnleashEvent(this.getBukkitEntity(), UnleashReason.HOLDER_GONE)); // CraftBukkit
        """);
        source.insert("after EntityInsentient/unleash(boolean, boolean)/use flag1", """
                        this.forceDrops = true; // CraftBukkit
        """);
        source.insert("after EntityInsentient/unleash(boolean, boolean)/use Items", """
                        this.forceDrops = false; // CraftBukkit
        """);
        source.insert("before EntityInsentient/dr()/call unleash", """
                        this.world.getServer().getPluginManager().callEvent(new EntityUnleashEvent(this.getBukkitEntity(), UnleashReason.UNKNOWN)); // CraftBukkit
        """);
        source.replace("EntityInsentient/B(Entity)/call setOnFire", """
                        // CraftBukkit start - Call a combust event when somebody hits with a fire enchanted item
                        EntityCombustByEntityEvent combustEvent = new EntityCombustByEntityEvent(this.getBukkitEntity(), entity.getBukkitEntity(), j * 4);
                        org.bukkit.Bukkit.getPluginManager().callEvent(combustEvent);

                        if (!combustEvent.isCancelled()) {
                            entity.setOnFire(combustEvent.getDuration(), false);
                        }
                        // CraftBukkit end
        """);
        source.insert("before EntityInsentient/dq()", """
            public boolean isInDaylight() { return dq(); } // Paper - OBFHELPER
        """);
    }
}
