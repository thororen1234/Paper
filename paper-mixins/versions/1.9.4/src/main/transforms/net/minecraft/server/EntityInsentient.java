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
        import org.bukkit.event.entity.EntityTargetLivingEntityEvent;
        import org.bukkit.event.entity.EntityTargetEvent;
        import org.bukkit.event.entity.EntityUnleashEvent;
        import org.bukkit.event.entity.EntityUnleashEvent.UnleashReason;
        // CraftBukkit end
        """);
        source.insert("after EntityInsentient/bF", """
            public PathfinderGoalFloat goalFloat; // Paper
        """);
        source.insert("tail EntityInsentient/<init>(World)", """
                // CraftBukkit start - default persistance to type's persistance value
                this.persistent = !isTypeNotPersistent();
                // CraftBukkit end
        """);
        source.replace("head EntityInsentient/a(PathType)", "after EntityInsentient/a(PathType)/call get", """
                // CraftBukkit - decompile error
                Float ofloat = (Float) this.bA.get(pathtype);
        """);
        source.replace("before EntityInsentient/a(PathType)/return", "tail EntityInsentient/a(PathType)", """
                return ofloat == null ? pathtype.a() : ofloat.floatValue();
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
        source.insert("after EntityInsentient/a(NBTTagCompound)/call a", """

                // CraftBukkit start - If looting or persistence is false only use it if it was set after we started using it
        """);
        source.replace("EntityInsentient/a(NBTTagCompound)/call l", """
                    boolean data = nbttagcompound.getBoolean("CanPickUpLoot");
                    if (isLevelAtLeast(nbttagcompound, 1) || data) {
                        this.l(data);
                    }
        """);
        source.replace("before EntityInsentient/a(NBTTagCompound)/access persistent", "before EntityInsentient/a(NBTTagCompound)/nbttaglist", """
                boolean data = nbttagcompound.getBoolean("PersistenceRequired");
                if (isLevelAtLeast(nbttagcompound, 1) || data) {
                    this.persistent = data;
                }
                // CraftBukkit end
        """);
        source.replace("EntityInsentient/L()/entityhuman", """
                    EntityHuman entityhuman = this.world.findNearbyPlayer(this, -1.0D, EntityHuman.affectsSpawningFilter()); // Paper - affectsSpawning filter
        """);
        source.replace("before EntityInsentient/L()/if [3/5]", "head EntityInsentient/L()/block [5/7]", """
                        if (d3 > world.paperConfig.hardDespawnDistance) { // CraftBukkit - remove isTypeNotPersistent() check // Paper - custom despawn distances
        """);
        source.replace("EntityInsentient/L()/equal_to", """
                        if (this.ticksFarFromPlayer > 600 && this.random.nextInt(800) == 0 && d3 > world.paperConfig.softDespawnDistance) { // CraftBukkit - remove isTypeNotPersistent() check // Paper - custom despawn distances
        """);
        source.replace("EntityInsentient/L()/less_than", """
                        } else if (d3 < world.paperConfig.softDespawnDistance) { // Paper - custom despawn distances
        """);
        source.insert("after EntityInsentient/doTick()/call b [1/9]", """
                // Spigot Start
                if ( this.fromMobSpawner )
                {
                    // Paper start - Allow nerfed mobs to jump and float
                    if (goalFloat != null) {
                        if (goalFloat.a()) goalFloat.e();
                        this.g.b();
                    }
                    // Paper end
                    return;
                }
                // Spigot End
        """);
        source.insert("before EntityInsentient/a(EntityHuman, ItemStack, EnumHand)/call unleash", """
                    // CraftBukkit start - fire PlayerUnleashEntityEvent
                    if (CraftEventFactory.callPlayerUnleashEntityEvent(this, entityhuman).isCancelled()) {
                        ((EntityPlayer) entityhuman).playerConnection.sendPacket(new PacketPlayOutAttachEntity(this, this.getLeashHolder()));
                        return false;
                    }
                    // CraftBukkit end
        """);
        source.insert("after EntityInsentient/a(EntityHuman, ItemStack, EnumHand)/not_equal_to", """
                    // CraftBukkit start - fire PlayerLeashEntityEvent
                    if (CraftEventFactory.callPlayerLeashEntityEvent(this, entityhuman, entityhuman).isCancelled()) {
                        ((EntityPlayer) entityhuman).playerConnection.sendPacket(new PacketPlayOutAttachEntity(this, this.getLeashHolder()));
                        return false;
                    }
                    // CraftBukkit end
        """);
        source.insert("after EntityInsentient/cP()/call isAlive", """
                        this.world.getServer().getPluginManager().callEvent(new EntityUnleashEvent(this.getBukkitEntity(), UnleashReason.PLAYER_UNLEASH)); // CraftBukkit
        """);
        source.insert("after EntityInsentient/cP()/equal_to", """
                        this.world.getServer().getPluginManager().callEvent(new EntityUnleashEvent(this.getBukkitEntity(), UnleashReason.HOLDER_GONE)); // CraftBukkit
        """);
        source.insert("before EntityInsentient/unleash(boolean, boolean)/int_literal", """
                        this.forceDrops = true; // CraftBukkit
        """);
        source.insert("after EntityInsentient/unleash(boolean, boolean)/int_literal", """
                        this.forceDrops = false; // CraftBukkit
        """);
        source.insert("before EntityInsentient/cU()/call unleash", """
                        this.world.getServer().getPluginManager().callEvent(new EntityUnleashEvent(this.getBukkitEntity(), UnleashReason.UNKNOWN)); // CraftBukkit
        """);
    }
}
