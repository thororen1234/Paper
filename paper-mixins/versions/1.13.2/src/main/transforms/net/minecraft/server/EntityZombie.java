package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntityZombie implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before EntityZombie", """
        // CraftBukkit start
        import org.bukkit.craftbukkit.event.CraftEventFactory;
        import org.bukkit.event.entity.CreatureSpawnEvent;
        import org.bukkit.event.entity.EntityCombustByEntityEvent;
        import org.bukkit.event.entity.EntityTargetEvent;
        import org.bukkit.event.entity.EntityTransformEvent;
        // CraftBukkit end

        """);
        source.replace("EntityZombie/b", """
            private final AttributeModifier babyModifier = new AttributeModifier(EntityZombie.a, "Baby speed boost", world.paperConfig.babyZombieMovementSpeed, 1); // Paper - Remove static - Make baby speed configurable
        """);
        source.replace("after EntityZombie/bD", "before EntityZombie/bG", """
            private static final DataWatcherObject<Boolean> bE = DataWatcher.a(EntityZombie.class, DataWatcherRegistry.i);  private static final DataWatcherObject<Boolean> armsRaised = bE; // Paper - OBFHELPER
            public static final DataWatcherObject<Boolean> DROWN_CONVERTING = DataWatcher.a(EntityZombie.class, DataWatcherRegistry.i); private static final DataWatcherObject<Boolean> drowning = DROWN_CONVERTING; // Paper - OBFHELPER
        """);
        source.insert("after EntityZombie/bL", """
            private int lastTick = MinecraftServer.currentTick; // CraftBukkit - add field
            private boolean shouldBurnInDay = true; // Paper
        """);
        source.replace("after EntityZombie/l()/use EntityHuman", "after EntityZombie/l()/use EntityVillager", """
                if ( world.spigotConfig.zombieAggressiveTowardsVillager ) this.targetSelector.a(3, new PathfinderGoalNearestAttackableTarget<>(this, EntityVillager.class, false)); // Spigot
        """);
        source.insert("before EntityZombie/isDrownConverting()", """
            public boolean isDrowning() { return isDrownConverting(); } // Paper - OBFHELPER
        """);
        source.insert("before EntityZombie/s(boolean)", """
            public void setArmsRaised(boolean raised) { s(raised); } // Paper - OBFHELPER
        """);
        source.insert("after EntityZombie/s(boolean)", """

            // Paper start
            public boolean isArmsRaised() {
                return ((Boolean) this.getDataWatcher().get(EntityZombie.armsRaised)).booleanValue();
            }
            // Paper end
        """);
        source.replace("EntityZombie/setBaby(boolean)/call c", """
                    attributeinstance.c(this.babyModifier); // Paper
        """);
        source.replace("EntityZombie/setBaby(boolean)/call b", """
                        attributeinstance.b(this.babyModifier); // Paper
        """);
        source.replace("after EntityZombie/tick()/logical_complement", "before EntityZombie/tick()/less_than", """
                    // CraftBukkit start - Use wall time instead of ticks for conversion
                    if (this.isDrownConverting() && this.isAlive()) {
                        int elapsedTicks = MinecraftServer.currentTick - this.lastTick;
                        this.lastTick = MinecraftServer.currentTick;
                        this.drownedConversionTime -= elapsedTicks;
                        // CraftBukkit end
        """);
        source.insert("after EntityZombie/tick()/call startDrownedConversion", """
                                this.lastTick = MinecraftServer.currentTick; // Paper - Make sure this is set at start of process - GH-1887
        """);
        source.insert("before EntityZombie/dE()", """
            // Paper start
            public void stopDrowning() {
                this.drownedConversionTime = -1;
                this.getDataWatcher().set(EntityZombie.drowning, Boolean.valueOf(false));
            }
            // Paper end

        """);
        source.replace("head EntityZombie/dE()", "before EntityZombie/dE()/int_literal", """
                this.a((EntityZombie) EntityTypes.DROWNED.create(world)); // Paper
        """);
        source.replace("before EntityZombie/a(EntityZombie)/call addEntity", "before EntityZombie/a(EntityZombie)/call die", """
                    // CraftBukkit start
                    if (CraftEventFactory.callEntityTransformEvent(this, entityzombie, EntityTransformEvent.TransformReason.DROWNED).isCancelled()) {
                        return;
                    }
                    // CraftBukkit end
                    if (!new com.destroystokyo.paper.event.entity.EntityTransformedEvent(this.getBukkitEntity(), entityzombie.getBukkitEntity(), com.destroystokyo.paper.event.entity.EntityTransformedEvent.TransformedReason.DROWNED).callEvent()) return; // Paper
                    this.world.addEntity(entityzombie, CreatureSpawnEvent.SpawnReason.DROWNED); // CraftBukkit - added spawn reason
        """);
        source.insert("before EntityZombie/L_()", """
            public boolean shouldBurnInDay() { return L_(); } // Paper - OBFHELPER
        """);
        source.replace("head EntityZombie/L_()", "tail EntityZombie/L_()", """
                return shouldBurnInDay; // Paper
        """);
        source.insert("after EntityZombie/L_()", """

            // Paper start
            public void setShouldBurnInDay(boolean shouldBurnInDay) {
                this.shouldBurnInDay = shouldBurnInDay;
            }
            // Paper end
        """);
        source.replace("after EntityZombie/damageEntity(DamageSource, float)/k", "after EntityZombie/damageEntity(DamageSource, float)/entityzombie", """
                        EntityZombie entityzombie = EntityTypes.ZOMBIE.create(world); // Paper
        """);
        source.replace("EntityZombie/damageEntity(DamageSource, float)/minus", """
                            if (this.world.getType(new BlockPosition(i1, j1 - 1, k1)).q() && !this.world.isLightLevel(new BlockPosition(i1, j1, k1), 10)) { // Paper
        """);
        source.replace("after EntityZombie/damageEntity(DamageSource, float)/call a_", "before EntityZombie/damageEntity(DamageSource, float)/call prepare", """
                                    this.world.addEntity(entityzombie, CreatureSpawnEvent.SpawnReason.REINFORCEMENTS); // CraftBukkit
                                    entityzombie.setGoalTarget(entityliving, EntityTargetEvent.TargetReason.REINFORCEMENT_TARGET, true); // CraftBukkit
        """);
        source.replace("after EntityZombie/B(Entity)/less_than", "after EntityZombie/B(Entity)/type_cast", """
                        // CraftBukkit start
                        EntityCombustByEntityEvent event = new EntityCombustByEntityEvent(this.getBukkitEntity(), entity.getBukkitEntity(), 2 * (int) f); // PAIL: fixme
                        this.world.getServer().getPluginManager().callEvent(event);

                        if (!event.isCancelled()) {
                            entity.setOnFire(event.getDuration(), false);
                        }
                        // CraftBukkit end
        """);
        source.insert("tail EntityZombie/b(NBTTagCompound)", """
                nbttagcompound.setBoolean("Paper.ShouldBurnInDay", shouldBurnInDay); // Paper
        """);
        source.replace("after EntityZombie/a(NBTTagCompound)/if [2/2]", "tail EntityZombie/a(NBTTagCompound)", """
                // Paper start
                if (nbttagcompound.hasKey("Paper.ShouldBurnInDay")) {
                    shouldBurnInDay = nbttagcompound.getBoolean("Paper.ShouldBurnInDay");
                }
                // Paper end
        """);
        source.replace("after EntityZombie/b(EntityLiving)/entityvillager", "after EntityZombie/b(EntityLiving)/entityzombievillager", """
                    EntityZombieVillager entityzombievillager = EntityTypes.ZOMBIE_VILLAGER.create(world); // Paper
        """);
        source.replace("after EntityZombie/b(EntityLiving)/call u", "after EntityZombie/b(EntityLiving)/call kill", """
                    // this.world.kill(entityvillager); // CraftBukkit - moved down
        """);
        source.replace("before EntityZombie/b(EntityLiving)/call addEntity", "before EntityZombie/b(EntityLiving)/call a", """
                    // CraftBukkit start
                    if (CraftEventFactory.callEntityTransformEvent(this, entityzombievillager, EntityTransformEvent.TransformReason.INFECTION).isCancelled()) {
                        return;
                    }
                    if (!new com.destroystokyo.paper.event.entity.EntityTransformedEvent(this.getBukkitEntity(), entityvillager.getBukkitEntity(), com.destroystokyo.paper.event.entity.EntityTransformedEvent.TransformedReason.INFECTED).callEvent()) return; // Paper
                    this.world.kill(entityvillager); // CraftBukkit - from above
                    this.world.addEntity(entityzombievillager, CreatureSpawnEvent.SpawnReason.INFECTION); // CraftBukkit - add SpawnReason
                    // CraftBukkit end
        """);
        source.replace("EntityZombie/prepare(DifficultyDamageScaler, GroupDataEntity, NBTTagCompound)/entitychicken1", """
                            EntityChicken entitychicken1 = EntityTypes.CHICKEN.create(world); // Paper
        """);
        source.replace("EntityZombie/prepare(DifficultyDamageScaler, GroupDataEntity, NBTTagCompound)/call addEntity", """
                            this.world.addEntity(entitychicken1, CreatureSpawnEvent.SpawnReason.MOUNT); // CraftBukkit
        """);
        source.replace("head EntityZombie/die(DamageSource)", "after EntityZombie/die(DamageSource)/call die", """
                // super.die(damagesource); // CraftBukkit
        """);
        source.insert("after EntityZombie/die(DamageSource)/if [1/3]", """
                super.die(damagesource); // CraftBukkit - moved from above
        """);
    }
}
