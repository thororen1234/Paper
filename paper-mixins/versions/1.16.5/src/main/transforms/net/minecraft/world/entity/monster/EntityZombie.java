package io.papermc.paper.transforms.net.minecraft.world.entity.monster;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntityZombie implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before EntityZombie", """
        // CraftBukkit start
        import net.minecraft.server.MinecraftServer;
        import org.bukkit.entity.Zombie;
        import org.bukkit.event.entity.CreatureSpawnEvent;
        import org.bukkit.event.entity.EntityCombustByEntityEvent;
        import org.bukkit.event.entity.EntityTargetEvent;
        import org.bukkit.event.entity.EntityTransformEvent;
        // CraftBukkit end

        """);
        source.replace("after EntityZombie/b", "after EntityZombie/c", """
            private final AttributeModifier c = new AttributeModifier(EntityZombie.b, "Baby speed boost", 0.5D, AttributeModifier.Operation.MULTIPLY_BASE); private final AttributeModifier babyModifier = this.c; // Paper - remove static - Make baby speed configurable
        """);
        source.insert("before EntityZombie/bq", """
            public static final Predicate<EnumDifficulty> getDoorBreakingPredicate() { return bq; } // Paper - OBFHELPER
        """);
        source.insert("after EntityZombie/drownedConversionTime", """
            private int lastTick = MinecraftServer.currentTick; // CraftBukkit - add field
            private boolean shouldBurnInDay = true; // Paper
        """);
        source.replace("after EntityZombie/<init>(EntityTypes<? extends EntityZombie>, World)/call super", "tail EntityZombie/<init>(EntityTypes<? extends EntityZombie>, World)", """
                this.br = new PathfinderGoalBreakDoor(this, com.google.common.base.Predicates.in(world.paperConfig.zombieBreakDoors)); // Paper
        """);
        source.replace("head EntityZombie/initPathfinder()/block", "after EntityZombie/initPathfinder()/double_literal", """
                if (world.paperConfig.zombiesTargetTurtleEggs) this.goalSelector.a(4, new EntityZombie.a(this, 1.0D, 3)); // Paper
        """);
        source.replace("after EntityZombie/m()/use EntityHuman", "before EntityZombie/m()/use EntityIronGolem", """
                if ( world.spigotConfig.zombieAggressiveTowardsVillager ) this.targetSelector.a(3, new PathfinderGoalNearestAttackableTarget<>(this, EntityVillagerAbstract.class, false)); // Spigot
        """);
        source.insert("before EntityZombie/eU()", """
            public boolean canBreakDoors() { return this.eU(); } // Paper - OBFHELPER
        """);
        source.insert("before EntityZombie/u(boolean)", """
            public void setCanBreakDoors(boolean canBreakDoors) { this.u(canBreakDoors); } // Paper - OBFHELPER
        """);
        source.replace("EntityZombie/setBaby(boolean)/call removeModifier", """
                    attributemodifiable.removeModifier(this.babyModifier); // Paper
        """);
        source.replace("EntityZombie/setBaby(boolean)/call b", """
                        attributemodifiable.b(this.babyModifier); // Paper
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
        source.insert("before EntityZombie/startDrownedConversion(int)", """
            // Paper start
            public void stopDrowning() {
                this.drownedConversionTime = -1;
                this.getDataWatcher().set(EntityZombie.DROWN_CONVERTING, false);
            }
            // Paper end
        """);
        source.insert("head EntityZombie/startDrownedConversion(int)", """
                this.lastTick = MinecraftServer.currentTick; // CraftBukkit
        """);
        source.replace("head EntityZombie/b(EntityTypes<? extends EntityZombie>)", "after EntityZombie/b(EntityTypes<? extends EntityZombie>)/call a", """
                EntityZombie entityzombie = (EntityZombie) this.a(entitytypes, true, EntityTransformEvent.TransformReason.DROWNED, CreatureSpawnEvent.SpawnReason.DROWNED);
        """);
        source.insert("after EntityZombie/b(EntityTypes<? extends EntityZombie>)/call u", """
                    // CraftBukkit start - SPIGOT-5208: End conversion to stop event spam
                } else {
                    ((Zombie) getBukkitEntity()).setConversionTime(-1);
                    // CraftBukkit end
        """);
        source.insert("before EntityZombie/T_()", """
            public boolean shouldBurnInDay() { return T_(); } // Paper - OBFHELPER
        """);
        source.replace("head EntityZombie/T_()", "tail EntityZombie/T_()", """
                return this.shouldBurnInDay; // Paper - use api value instead
        """);
        source.insert("after EntityZombie/T_()", """

            // Paper start
            public void setShouldBurnInDay(boolean shouldBurnInDay) {
                this.shouldBurnInDay = shouldBurnInDay;
            }
            // Paper end
        """);
        source.replace("after EntityZombie/damageEntity(DamageSource, float)/call j", "before EntityZombie/damageEntity(DamageSource, float)/call prepare", """
                                    entityzombie.setGoalTarget(entityliving, EntityTargetEvent.TargetReason.REINFORCEMENT_TARGET, true); // CraftBukkit
        """);
        source.replace("after EntityZombie/damageEntity(DamageSource, float)/call prepare", "after EntityZombie/damageEntity(DamageSource, float)/call addAllEntities", """
                                    worldserver.addAllEntities(entityzombie, CreatureSpawnEvent.SpawnReason.REINFORCEMENTS); // CraftBukkit
        """);
        source.replace("after EntityZombie/attackEntity(Entity)/less_than", "after EntityZombie/attackEntity(Entity)/type_cast", """
                        // CraftBukkit start
                        EntityCombustByEntityEvent event = new EntityCombustByEntityEvent(this.getBukkitEntity(), entity.getBukkitEntity(), 2 * (int) f); // PAIL: fixme
                        this.world.getServer().getPluginManager().callEvent(event);

                        if (!event.isCancelled()) {
                            entity.setOnFire(event.getDuration(), false);
                        }
                        // CraftBukkit end
        """);
        source.insert("tail EntityZombie/saveData(NBTTagCompound)", """
                nbttagcompound.setBoolean("Paper.ShouldBurnInDay", shouldBurnInDay); // Paper
        """);
        source.replace("after EntityZombie/loadData(NBTTagCompound)/if", "tail EntityZombie/loadData(NBTTagCompound)", """
                // Paper start
                if (nbttagcompound.hasKey("Paper.ShouldBurnInDay")) {
                    shouldBurnInDay = nbttagcompound.getBoolean("Paper.ShouldBurnInDay");
                }
                // Paper end
        """);
        source.replace("before EntityZombie/a(WorldServer, EntityLiving)/equal_to", "before EntityZombie/a(WorldServer, EntityLiving)/return", """
                // Paper start
                if (world.paperConfig.zombieVillagerInfectionChance != 0.0 && (world.paperConfig.zombieVillagerInfectionChance != -1.0 || worldserver.getDifficulty() == EnumDifficulty.NORMAL || worldserver.getDifficulty() == EnumDifficulty.HARD) && entityliving instanceof EntityVillager) {
                    if (world.paperConfig.zombieVillagerInfectionChance == -1.0 && worldserver.getDifficulty() != EnumDifficulty.HARD && this.random.nextBoolean()) {
        """);
        source.insert("after EntityZombie/a(WorldServer, EntityLiving)/if [2/3]", """
                    if (world.paperConfig.zombieVillagerInfectionChance != -1.0 && (this.random.nextDouble() * 100.0) > world.paperConfig.zombieVillagerInfectionChance) {
                        return;
                    } // Paper end
        """);
        source.replace("after EntityZombie/a(WorldServer, EntityLiving)/entityvillager", "after EntityZombie/a(WorldServer, EntityLiving)/entityzombievillager", """
                    // CraftBukkit start
                    EntityZombieVillager entityzombievillager = (EntityZombieVillager) entityvillager.a(EntityTypes.ZOMBIE_VILLAGER, false, EntityTransformEvent.TransformReason.INFECTION, CreatureSpawnEvent.SpawnReason.INFECTION);
                    if (entityzombievillager == null) {
                        return;
                    }
                    // CraftBukkit end
        """);
        source.replace("EntityZombie/prepare(WorldAccess, DifficultyDamageScaler, EnumMobSpawn, GroupDataEntity, NBTTagCompound)/call setCanPickupLoot", """
                this.setCanPickupLoot(this.world.paperConfig.zombiesAlwaysCanPickUpLoot || this.random.nextFloat() < 0.55F * f); // Paper
        """);
        source.replace("EntityZombie/prepare(WorldAccess, DifficultyDamageScaler, EnumMobSpawn, GroupDataEntity, NBTTagCompound)/call addEntity", """
                                worldaccess.addEntity(entitychicken1, CreatureSpawnEvent.SpawnReason.MOUNT); // CraftBukkit
        """);
    }
}
