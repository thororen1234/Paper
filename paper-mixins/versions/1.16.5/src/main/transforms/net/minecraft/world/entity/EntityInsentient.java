package io.papermc.paper.transforms.net.minecraft.world.entity;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntityInsentient implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after access PathfinderGoal", """
        import net.minecraft.world.entity.ai.goal.PathfinderGoalFloat;
        """);
        source.insert("before access monster", """
        import net.minecraft.world.entity.monster.EntityBlaze;
        import net.minecraft.world.entity.monster.EntityEnderman;
        """);
        source.insert("before EntityInsentient", """
        // CraftBukkit start
        import net.minecraft.server.level.EntityPlayer;
        import org.bukkit.craftbukkit.event.CraftEventFactory;
        import org.bukkit.craftbukkit.entity.CraftLivingEntity;
        import org.bukkit.event.entity.CreatureSpawnEvent;
        import org.bukkit.event.entity.EntityCombustByEntityEvent;
        import org.bukkit.event.entity.EntityTargetLivingEntityEvent;
        import org.bukkit.event.entity.EntityTargetEvent;
        import org.bukkit.event.entity.EntityTransformEvent;
        import org.bukkit.event.entity.EntityUnleashEvent;
        import org.bukkit.event.entity.EntityUnleashEvent.UnleashReason;
        import org.bukkit.event.player.PlayerUnleashEntityEvent; // Paper
        // CraftBukkit end

        """);
        source.replace("after EntityInsentient/b", "after EntityInsentient/e", """
            public int e;public void setAmbientSoundTime(int time) { this.e = time; } // Paper - OBFHELPER
        """);
        source.insert("after EntityInsentient/goalSelector", """
            @Nullable public PathfinderGoalFloat goalFloat; // Paper
        """);
        source.replace("before EntityInsentient/canPickUpLoot", "before EntityInsentient/persistent", """
            // private boolean canPickUpLoot; // CraftBukkit - moved up to EntityLiving
        """);
        source.replace("before EntityInsentient/use Entity", "before EntityInsentient/bx", """
            public Entity leashHolder; // Paper - private -> public
        """);
        source.insert("after EntityInsentient/bA", """

            public boolean aware = true; // CraftBukkit
        """);
        source.insert("tail EntityInsentient/<init>(EntityTypes<? extends EntityInsentient>, World)", """
                // CraftBukkit start - default persistance to type's persistance value
                this.persistent = !isTypeNotPersistent(0);
                // CraftBukkit end
        """);
        source.insert("before EntityInsentient/getControllerMove()", """
            // Paper start
            @Override
            public void inactiveTick() {
                super.inactiveTick();
                if (this.goalSelector.inactiveTick()) {
                    this.goalSelector.doTick();
                }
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
        source.insert("before EntityInsentient/D()", """
            public int getAmbientSoundInterval() { return D(); } // Paper - OBFHELPER
        """);
        source.insert("tail EntityInsentient/saveData(NBTTagCompound)", """
                nbttagcompound.setBoolean("Bukkit.Aware", this.aware); // CraftBukkit
        """);
        source.insert("after EntityInsentient/loadData(NBTTagCompound)/call loadData", """

                // CraftBukkit start - If looting or persistence is false only use it if it was set after we started using it
        """);
        source.replace("EntityInsentient/loadData(NBTTagCompound)/call setCanPickupLoot", """
                    boolean data = nbttagcompound.getBoolean("CanPickUpLoot");
                    if (isLevelAtLeast(nbttagcompound, 1) || data) {
                        this.setCanPickupLoot(data);
                    }
        """);
        source.replace("before EntityInsentient/loadData(NBTTagCompound)/access persistent", "before EntityInsentient/loadData(NBTTagCompound)/nbttaglist", """
                boolean data = nbttagcompound.getBoolean("PersistenceRequired");
                if (isLevelAtLeast(nbttagcompound, 1) || data) {
                    this.persistent = data;
                }
                // CraftBukkit end
        """);
        source.insert("tail EntityInsentient/loadData(NBTTagCompound)", """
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
        source.replace("before EntityInsentient/b(EntityItem)/if", "after EntityInsentient/b(EntityItem)/call g", """
                if (this.g(itemstack, entityitem)) { // CraftBukkit - add item
        """);
        source.insert("head EntityInsentient/g(ItemStack)", """
                // CraftBukkit start - add item
                return this.g(itemstack, null);
            }

            public boolean g(ItemStack itemstack, EntityItem entityitem) {
                // CraftBukkit end
        """);
        source.replace("before EntityInsentient/g(ItemStack)/call canPickup", "before EntityInsentient/g(ItemStack)/d0", """
                // CraftBukkit start
                boolean canPickup = flag && this.canPickup(itemstack);
                if (entityitem != null) {
                    canPickup = !org.bukkit.craftbukkit.event.CraftEventFactory.callEntityPickupItemEvent(this, entityitem, 0, !canPickup).isCancelled();
                }
                if (canPickup) {
                    // CraftBukkit end
        """);
        source.insert("after EntityInsentient/g(ItemStack)/minus", """
                        this.forceDrops = true; // CraftBukkit
        """);
        source.insert("tail EntityInsentient/g(ItemStack)/block [3/4]", """
                        this.forceDrops = false; // CraftBukkit
        """);
        source.replace("EntityInsentient/checkDespawn()/entityhuman", """
                    EntityHuman entityhuman = this.world.findNearbyPlayer(this, -1.0D, IEntitySelector.affectsSpawning); // Paper
        """);
        source.replace("EntityInsentient/checkDespawn()/d0", """
                        double d0 = entityhuman.h((Entity) this); // CraftBukkit - decompile error
        """);
        source.replace("EntityInsentient/checkDespawn()/use j", """
                        if (d0 > (double) world.paperConfig.hardDespawnDistance) { // CraftBukkit - remove isTypeNotPersistent() check // Paper - custom despawn distances
        """);
        source.replace("EntityInsentient/checkDespawn()/call nextInt", """
                        if (this.ticksFarFromPlayer > 600 && this.random.nextInt(800) == 0 && d0 > world.paperConfig.softDespawnDistance) { // CraftBukkit - remove isTypeNotPersistent() check // Paper - custom despawn distances
        """);
        source.replace("EntityInsentient/checkDespawn()/less_than", """
                        } else if (d0 < world.paperConfig.softDespawnDistance) { // Paper - custom despawn distances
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
        source.insert("before EntityInsentient/O()", """
            public int getMaxHeadXRot() { return O(); } // Paper - OBFHELPER
        """);
        source.insert("before EntityInsentient/Q()", """
            public int getMaxHeadYRot() { return Q(); } // Paper - OBFHELPER
        """);
        source.insert("before EntityInsentient/ep()", """
            public int getHeadRotSpeed() { return ep(); } // Paper - OBFHELPER
        """);
        source.replace("after EntityInsentient/a(EntityHuman, EnumHand)/equal_to", "after EntityInsentient/a(EntityHuman, EnumHand)/call unleash", """
                    // CraftBukkit start - fire PlayerUnleashEntityEvent
                    // Paper start - drop leash variable
                    PlayerUnleashEntityEvent event = CraftEventFactory.callPlayerUnleashEntityEvent(this, entityhuman, !entityhuman.abilities.canInstantlyBuild);
                    if (event.isCancelled()) {
                        // Paper end
                        ((EntityPlayer) entityhuman).playerConnection.sendPacket(new PacketPlayOutAttachEntity(this, this.getLeashHolder()));
                        return EnumInteractionResult.PASS;
                    }
                    // CraftBukkit end
                    this.unleash(true, event.isDropLeash()); // Paper - drop leash variable
        """);
        source.insert("after EntityInsentient/c(EntityHuman, EnumHand)/conditional_and", """
                    // CraftBukkit start - fire PlayerLeashEntityEvent
                    if (CraftEventFactory.callPlayerLeashEntityEvent(this, entityhuman, entityhuman).isCancelled()) {
                        ((EntityPlayer) entityhuman).playerConnection.sendPacket(new PacketPlayOutAttachEntity(this, this.getLeashHolder()));
                        return EnumInteractionResult.PASS;
                    }
                    // CraftBukkit end
        """);
        source.replace("EntityInsentient/c(EntityHuman, EnumHand)/optional", """
                            Optional<EntityInsentient> optional = itemmonsteregg.a(entityhuman, this, (EntityTypes<? extends EntityInsentient>) this.getEntityType(), (WorldServer) this.world, this.getPositionVector(), itemstack); // CraftBukkit - decompile error
        """);
        source.insert("before EntityInsentient/a(EntityTypes<T>, boolean)", """
            // CraftBukkit start
        """);
        source.insert("after EntityInsentient/a(EntityTypes<T>, boolean)/flag", """
                return this.a(entitytypes, flag, EntityTransformEvent.TransformReason.UNKNOWN, CreatureSpawnEvent.SpawnReason.DEFAULT);
            }

            @Nullable
            public <T extends EntityInsentient> T a(EntityTypes<T> entitytypes, boolean flag, EntityTransformEvent.TransformReason transformReason, CreatureSpawnEvent.SpawnReason spawnReason) {
                // CraftBukkit end
        """);
        source.replace("EntityInsentient/a(EntityTypes<T>, boolean)/t0", """
                    T t0 = entitytypes.a(this.world); // CraftBukkit - decompile error
        """);
        source.replace("EntityInsentient/a(EntityTypes<T>, boolean)/call addEntity", """
                    // CraftBukkit start
                    if (CraftEventFactory.callEntityTransformEvent(this, t0, transformReason).isCancelled()) {
                        return null;
                    }
                    this.world.addEntity(t0, spawnReason);
                    // CraftBukkit end
        """);
        source.replace("after EntityInsentient/eA()/call isAlive", "after EntityInsentient/eA()/call unleash", """
                        // Paper start - drop leash variable
                        EntityUnleashEvent event = new EntityUnleashEvent(this.getBukkitEntity(), (!this.isAlive()) ? UnleashReason.PLAYER_UNLEASH : UnleashReason.HOLDER_GONE, true);
                        this.world.getServer().getPluginManager().callEvent(event); // CraftBukkit
                        this.unleash(true, event.isDropLeash());
                        // Paper end
        """);
        source.insert("before EntityInsentient/unleash(boolean, boolean)/call a", """
                        this.forceDrops = true; // CraftBukkit
        """);
        source.insert("after EntityInsentient/unleash(boolean, boolean)/call a", """
                        this.forceDrops = false; // CraftBukkit
        """);
        source.replace("after EntityInsentient/a(Entity, boolean)/parenthesized", "after EntityInsentient/a(Entity, boolean)/call unleash", """
                    // Paper start - drop leash variable
                    EntityUnleashEvent event = new EntityUnleashEvent(this.getBukkitEntity(), UnleashReason.UNKNOWN, true);
                    this.world.getServer().getPluginManager().callEvent(event); // CraftBukkit
                    this.unleash(true, event.isDropLeash());
                    // Paper end
        """);
        source.replace("EntityInsentient/attackEntity(Entity)/call setOnFire", """
                    // CraftBukkit start - Call a combust event when somebody hits with a fire enchanted item
                    EntityCombustByEntityEvent combustEvent = new EntityCombustByEntityEvent(this.getBukkitEntity(), entity.getBukkitEntity(), i * 4);
                    org.bukkit.Bukkit.getPluginManager().callEvent(combustEvent);

                    if (!combustEvent.isCancelled()) {
                        entity.setOnFire(combustEvent.getDuration(), false);
                    }
                    // CraftBukkit end
        """);
        source.replace("before EntityInsentient/attackEntity(Entity)/call sin", "before EntityInsentient/attackEntity(Entity)/call d", """
                        ((EntityLiving) entity).doKnockback(f1 * 0.5F, (double) MathHelper.sin(this.yaw * 0.017453292F), (double) (-MathHelper.cos(this.yaw * 0.017453292F)), this); // Paper
        """);
        source.insert("before EntityInsentient/eG()", """
            public boolean isInDaylight() { return this.eG(); } // Paper - OBFHELPER
        """);
        source.replace("after EntityInsentient/bN()/call bN", "tail EntityInsentient/bN()", """
                // Paper start - drop leash variable
                EntityUnleashEvent event = new EntityUnleashEvent(this.getBukkitEntity(), UnleashReason.UNKNOWN, false);
                this.world.getServer().getPluginManager().callEvent(event); // CraftBukkit
                this.unleash(true, event.isDropLeash());
                // Paper end
        """);
    }
}
