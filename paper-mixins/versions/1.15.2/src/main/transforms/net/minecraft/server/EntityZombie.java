package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntityZombie implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before EntityZombie", """
        // CraftBukkit start
        import org.bukkit.craftbukkit.event.CraftEventFactory;
        import org.bukkit.entity.Zombie;
        import org.bukkit.event.entity.CreatureSpawnEvent;
        import org.bukkit.event.entity.EntityCombustByEntityEvent;
        import org.bukkit.event.entity.EntityTargetEvent;
        import org.bukkit.event.entity.EntityTransformEvent;
        // CraftBukkit end

        """);
        source.replace("after EntityZombie/b", "after EntityZombie/c", """
            private final AttributeModifier c = new AttributeModifier(EntityZombie.b, "Baby speed boost", world.paperConfig.babyZombieMovementModifier, AttributeModifier.Operation.MULTIPLY_BASE); private final AttributeModifier babyModifier = this.c; // Paper - remove static - Make baby speed configurable
        """);
        source.insert("after EntityZombie/drownedConversionTime", """
            private int lastTick = MinecraftServer.currentTick; // CraftBukkit - add field
            private boolean shouldBurnInDay = true; // Paper
        """);
        source.replace("after EntityZombie/l()/use EntityHuman", "before EntityZombie/l()/use EntityIronGolem", """
                if ( world.spigotConfig.zombieAggressiveTowardsVillager ) this.targetSelector.a(3, new PathfinderGoalNearestAttackableTarget<>(this, EntityVillagerAbstract.class, false)); // Spigot
        """);
        source.insert("before EntityZombie/isDrownConverting()", """
            public boolean isDrowning() { return isDrownConverting(); } // Paper - OBFHELPER
        """);
        source.replace("EntityZombie/setBaby(boolean)/call removeModifier", """
                    attributeinstance.removeModifier(this.babyModifier); // Paper
        """);
        source.replace("EntityZombie/setBaby(boolean)/call addModifier", """
                        attributeinstance.addModifier(this.babyModifier); // Paper
        """);
        source.replace("before EntityZombie/tick()/prefix_decrement", "before EntityZombie/tick()/less_than", """
                        // CraftBukkit start - Use wall time instead of ticks for conversion
                        int elapsedTicks = MinecraftServer.currentTick - this.lastTick;
                        this.drownedConversionTime -= elapsedTicks;
                        // CraftBukkit end
        """);
        source.insert("after EntityZombie/tick()/call startDrownedConversion", """
                                this.lastTick = MinecraftServer.currentTick; // Paper - Make sure this is set at start of process - GH-1887
        """);
        source.insert("tail EntityZombie/tick()", """
                this.lastTick = MinecraftServer.currentTick; // CraftBukkit
        """);
        source.insert("head EntityZombie/startDrownedConversion(int)", """
                this.lastTick = MinecraftServer.currentTick; // CraftBukkit
        """);
        source.insert("after EntityZombie/startDrownedConversion(int)", """

            // Paper start
            public void stopDrowning() {
                this.drownedConversionTime = -1;
                this.getDataWatcher().set(EntityZombie.DROWN_CONVERTING, false);
            }
            // Paper end
        """);
        source.replace("before EntityZombie/b(EntityTypes<? extends EntityZombie>)/call addEntity", "before EntityZombie/b(EntityTypes<? extends EntityZombie>)/call die", """
                    // CraftBukkit start
                    if (CraftEventFactory.callEntityTransformEvent(this, entityzombie, EntityTransformEvent.TransformReason.DROWNED).isCancelled()) {
                        ((Zombie) getBukkitEntity()).setConversionTime(-1); // SPIGOT-5208: End conversion to stop event spam
                        return;
                    }
                    // CraftBukkit end
                    if (!new com.destroystokyo.paper.event.entity.EntityTransformedEvent(this.getBukkitEntity(), entityzombie.getBukkitEntity(), com.destroystokyo.paper.event.entity.EntityTransformedEvent.TransformedReason.DROWNED).callEvent()) return; // Paper
                    this.world.addEntity(entityzombie, CreatureSpawnEvent.SpawnReason.DROWNED); // CraftBukkit - added spawn reason
        """);
        source.insert("before EntityZombie/K_()", """
            public boolean shouldBurnInDay() { return K_(); } // Paper - OBFHELPER
        """);
        source.replace("head EntityZombie/K_()", "tail EntityZombie/K_()", """
                return shouldBurnInDay;
        """);
        source.insert("after EntityZombie/K_()", """

            // Paper start
            public void setShouldBurnInDay(boolean shouldBurnInDay) {
                this.shouldBurnInDay = shouldBurnInDay;
            }
            // Paper end
        """);
        source.replace("after EntityZombie/damageEntity(DamageSource, float)/call i", "before EntityZombie/damageEntity(DamageSource, float)/call prepare", """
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
        source.replace("after EntityZombie/b(EntityLiving)/call b", "before EntityZombie/b(EntityLiving)/return", """
                // Paper start
                if (world.paperConfig.zombieVillagerInfectionChance != 0.0 && (world.paperConfig.zombieVillagerInfectionChance != -1.0 || this.world.getDifficulty() == EnumDifficulty.NORMAL || this.world.getDifficulty() == EnumDifficulty.HARD) && entityliving instanceof EntityVillager) {
                    if (world.paperConfig.zombieVillagerInfectionChance == -1.0 && this.world.getDifficulty() != EnumDifficulty.HARD && this.random.nextBoolean()) {
                         return;
                     }
                    if (world.paperConfig.zombieVillagerInfectionChance != -1.0 && (this.random.nextDouble() * 100.0) > world.paperConfig.zombieVillagerInfectionChance) {
        """);
        source.replace("after EntityZombie/b(EntityLiving)/return", "after EntityZombie/b(EntityLiving)/if [2/4]", """
                    } // Paper end
        """);
        source.replace("after EntityZombie/b(EntityLiving)/call u", "after EntityZombie/b(EntityLiving)/call die", """
                    // entityvillager.die(); // CraftBukkit - moved down
        """);
        source.replace("before EntityZombie/b(EntityLiving)/call addEntity", "before EntityZombie/b(EntityLiving)/int_literal", """
                    // CraftBukkit start
                    if (CraftEventFactory.callEntityTransformEvent(this, entityzombievillager, EntityTransformEvent.TransformReason.INFECTION).isCancelled()) {
                        return;
                    }
                    if (!new com.destroystokyo.paper.event.entity.EntityTransformedEvent(this.getBukkitEntity(), entityvillager.getBukkitEntity(), com.destroystokyo.paper.event.entity.EntityTransformedEvent.TransformedReason.INFECTED).callEvent()) return; // Paper
                    entityvillager.die(); // CraftBukkit - from above
                    this.world.addEntity(entityzombievillager, CreatureSpawnEvent.SpawnReason.INFECTION); // CraftBukkit - add SpawnReason
                    // CraftBukkit end
        """);
        source.replace("EntityZombie/prepare(GeneratorAccess, DifficultyDamageScaler, EnumMobSpawn, GroupDataEntity, NBTTagCompound)/call addEntity", """
                            generatoraccess.addEntity(entitychicken1, CreatureSpawnEvent.SpawnReason.MOUNT); // CraftBukkit
        """);
    }
}
