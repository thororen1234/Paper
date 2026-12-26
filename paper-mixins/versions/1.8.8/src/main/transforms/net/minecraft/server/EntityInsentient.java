package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntityInsentient implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after access UUID", """

        // CraftBukkit start
        import org.bukkit.craftbukkit.event.CraftEventFactory;
        import org.bukkit.craftbukkit.entity.CraftLivingEntity;
        import org.bukkit.event.entity.EntityTargetLivingEntityEvent;
        import org.bukkit.event.entity.EntityTargetEvent;
        import org.bukkit.event.entity.EntityUnleashEvent;
        import org.bukkit.event.entity.EntityUnleashEvent.UnleashReason;
        // CraftBukkit end
        """);
        source.insert("after EntityInsentient/bq", """
            public PathfinderGoalFloat goalFloat; // PaperSpigot
        """);
        source.insert("tail EntityInsentient/<init>(World)", """
                // CraftBukkit start - default persistance to type's persistance value
                this.persistent = !isTypeNotPersistent();
                // CraftBukkit end
        """);
        source.insert("head EntityInsentient/setGoalTarget(EntityLiving)", """
                // CraftBukkit start - fire event
                setGoalTarget(entityliving, EntityTargetEvent.TargetReason.UNKNOWN, true);
            }

            public void setGoalTarget(EntityLiving entityliving, EntityTargetEvent.TargetReason reason, boolean fireEvent) {
                if (getGoalTarget() == entityliving) return;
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
                        return;
                    }

                    if (event.getTarget() != null) {
                        entityliving = ((CraftLivingEntity) event.getTarget()).getHandle();
                    } else {
                        entityliving = null;
                    }
                }
        """);
        source.insert("tail EntityInsentient/setGoalTarget(EntityLiving)", """
                // CraftBukkit end
        """);
        source.insert("before EntityInsentient/dropDeathLoot(boolean, int)", """
            protected ItemStack headDrop = null; // CraftBukkit
        """);
        source.insert("tail EntityInsentient/dropDeathLoot(boolean, int)", """
                // CraftBukkit start
                if (headDrop != null) {
                    this.a(headDrop, 0.0F);
                    headDrop = null;
                }
                // CraftBukkit end
        """);
        source.insert("after EntityInsentient/a(NBTTagCompound)/call a", """
        \s\s\s\s\s\s\s\s
                // CraftBukkit start - If looting or persistence is false only use it if it was set after we started using it
        """);
        source.replace("EntityInsentient/a(NBTTagCompound)/call j", """
                    boolean data = nbttagcompound.getBoolean("CanPickUpLoot");
                    if (isLevelAtLeast(nbttagcompound, 1) || data) {
                        this.j(data);
                    }
        """);
        source.replace("before EntityInsentient/a(NBTTagCompound)/access persistent", "before EntityInsentient/a(NBTTagCompound)/nbttaglist", """
                boolean data = nbttagcompound.getBoolean("PersistenceRequired");
                if (isLevelAtLeast(nbttagcompound, 1) || data) {
                    this.persistent = data;
                }
                // CraftBukkit end
        """);
        source.replace("EntityInsentient/D()/entityhuman", """
                    EntityHuman entityhuman = this.world.findNearbyPlayerWhoAffectsSpawning(this, -1.0D); // PaperSpigot - Affects Spawning API
        """);
        source.replace("before EntityInsentient/D()/if [3/5]", "head EntityInsentient/D()/block [5/7]", """
                        if (d3 > this.world.paperSpigotConfig.hardDespawnDistance) { // CraftBukkit - remove isTypeNotPersistent() check // PaperSpigot - custom despawn distances
        """);
        source.replace("EntityInsentient/D()/equal_to", """
                        if (this.ticksFarFromPlayer > 600 && this.random.nextInt(800) == 0 && d3 > this.world.paperSpigotConfig.softDespawnDistance) { // CraftBukkit - remove isTypeNotPersistent() check // PaperSpigot - custom despawn distance
        """);
        source.replace("EntityInsentient/D()/less_than", """
                        } else if (d3 < this.world.paperSpigotConfig.softDespawnDistance) { // PaperSpigot - custom despawn distances
        """);
        source.insert("after EntityInsentient/doTick()/call b [1/9]", """
                // Spigot Start
                if ( this.fromMobSpawner )
                {
                    // PaperSpigot start - Allow nerfed mobs to jump
                    if (goalFloat != null) {
                        if (goalFloat.a()) goalFloat.e();
                        this.g.b();
                    }
                    // PaperSpigot end
                    return;
                }
                // Spigot End
        """);
        source.insert("after EntityInsentient/e(EntityHuman)/call cc", """
                    // CraftBukkit start - fire PlayerUnleashEntityEvent
                    if (CraftEventFactory.callPlayerUnleashEntityEvent(this, entityhuman).isCancelled()) {
                        ((EntityPlayer) entityhuman).playerConnection.sendPacket(new PacketPlayOutAttachEntity(1, this, this.getLeashHolder()));
                        return false;
                    }
                    // CraftBukkit end
        """);
        source.insert("after EntityInsentient/e(EntityHuman)/instance_of", """
                            // CraftBukkit start - fire PlayerLeashEntityEvent
                            if (CraftEventFactory.callPlayerLeashEntityEvent(this, entityhuman, entityhuman).isCancelled()) {
                                ((EntityPlayer) entityhuman).playerConnection.sendPacket(new PacketPlayOutAttachEntity(1, this, this.getLeashHolder()));
                                return false;
                            }
                            // CraftBukkit end
        """);
        source.insert("after EntityInsentient/e(EntityHuman)/use EntityLiving", """
                            // CraftBukkit start - fire PlayerLeashEntityEvent
                            if (CraftEventFactory.callPlayerLeashEntityEvent(this, entityhuman, entityhuman).isCancelled()) {
                                ((EntityPlayer) entityhuman).playerConnection.sendPacket(new PacketPlayOutAttachEntity(1, this, this.getLeashHolder()));
                                return false;
                            }
                            // CraftBukkit end
        """);
        source.insert("after EntityInsentient/ca()/call isAlive", """
                        this.world.getServer().getPluginManager().callEvent(new EntityUnleashEvent(this.getBukkitEntity(), UnleashReason.PLAYER_UNLEASH)); // CraftBukkit
        """);
        source.insert("after EntityInsentient/ca()/equal_to", """
                        this.world.getServer().getPluginManager().callEvent(new EntityUnleashEvent(this.getBukkitEntity(), UnleashReason.HOLDER_GONE)); // CraftBukkit
        """);
        source.insert("before EntityInsentient/n()/call unleash", """
                        this.world.getServer().getPluginManager().callEvent(new EntityUnleashEvent(this.getBukkitEntity(), UnleashReason.UNKNOWN)); // CraftBukkit
        """);
    }
}
