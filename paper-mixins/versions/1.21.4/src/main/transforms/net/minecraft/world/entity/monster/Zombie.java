package io.papermc.paper.transforms.net.minecraft.world.entity.monster;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Zombie implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("Zombie/SPEED_MODIFIER_BABY", """
            private final AttributeModifier babyModifier = new AttributeModifier(Zombie.SPEED_MODIFIER_BABY_ID, this.level().paperConfig().entities.behavior.babyZombieMovementModifier, AttributeModifier.Operation.ADD_MULTIPLIED_BASE); // Paper - Make baby speed configurable
        """);
        source.replace("Zombie/use this", """
            private final BreakDoorGoal breakDoorGoal; // Paper - move down
        """);
        source.insert("after Zombie/conversionTime", """
            private boolean shouldBurnInDay = true; // Paper - Add more Zombie API
        """);
        source.insert("tail Zombie/<init>(EntityType<? extends Zombie>, Level)", """
                this.breakDoorGoal = new BreakDoorGoal(this, com.google.common.base.Predicates.in(level.paperConfig().entities.behavior.doorBreakingDifficulty.getOrDefault(entityType, level.paperConfig().entities.behavior.doorBreakingDifficulty.get(EntityType.ZOMBIE)))); // Paper - Configurable door breaking difficulty
        """);
        source.replace("head Zombie/registerGoals()/block", "after Zombie/registerGoals()/use Zombie", """
                if (this.level().paperConfig().entities.behavior.zombiesTargetTurtleEggs) this.goalSelector.addGoal(4, new Zombie.ZombieAttackTurtleEggGoal(this, 1.0, 3)); // Paper - Add zombie targets turtle egg config
        """);
        source.replace("Zombie/addBehaviourGoals()/use AbstractVillager", """
                if (this.level().spigotConfig.zombieAggressiveTowardsVillager) this.targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(this, AbstractVillager.class, false)); // Spigot
        """);
        source.insert("before Zombie/getBaseExperienceReward(ServerLevel)/if", """
                final int previousReward = this.xpReward; // Paper - store previous value to reset after calculating XP reward
        """);
        source.replace("before Zombie/getBaseExperienceReward(ServerLevel)/return", "tail Zombie/getBaseExperienceReward(ServerLevel)", """
                // Paper start - store previous value to reset after calculating XP reward
                int reward = super.getBaseExperienceReward(level);
                this.xpReward = previousReward;
                return reward;
                // Paper end - store previous value to reset after calculating XP reward
        """);
        source.replace("Zombie/setBaby(boolean)/call removeModifier", """
                    attribute.removeModifier(this.babyModifier.id()); // Paper - Make baby speed configurable
        """);
        source.replace("Zombie/setBaby(boolean)/use SPEED_MODIFIER_BABY", """
                        attribute.addTransientModifier(this.babyModifier); // Paper - Make baby speed configurable
        """);
        source.insert("before Zombie/startUnderWaterConversion(int)", """
            // Paper start - Add more Zombie API
            public void stopDrowning() {
                this.conversionTime = -1;
                this.getEntityData().set(Zombie.DATA_DROWNED_CONVERSION_ID, false);
            }
            // Paper end - Add more Zombie API
        """);
        source.insert("head Zombie/startUnderWaterConversion(int)", """
                // this.lastTick = MinecraftServer.currentTick; // CraftBukkit // Paper - remove anti tick skipping measures / wall tim
        """);
        source.replace("head Zombie/convertToZombieType(EntityType<? extends Zombie>)", "after Zombie/convertToZombieType(EntityType<? extends Zombie>)/access convertTo", """
                Zombie converted = this.convertTo( // CraftBukkit
        """);
        source.replace("before Zombie/convertToZombieType(EntityType<? extends Zombie>)/zombie", "tail Zombie/convertToZombieType(EntityType<? extends Zombie>)", """
                    // CraftBukkit start
                    zombie -> { zombie.handleAttributes(zombie.level().getCurrentDifficultyAt(zombie.blockPosition()).getSpecialMultiplier()); },
                    org.bukkit.event.entity.EntityTransformEvent.TransformReason.DROWNED, org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason.DROWNED);
                if (converted == null) {
                    ((org.bukkit.entity.Zombie) this.getBukkitEntity()).setConversionTime(-1); // CraftBukkit - SPIGOT-5208: End conversion to stop event spam
                }
                // CraftBukkit end
        """);
        source.insert("before Zombie/convertVillagerToZombieVillager(ServerLevel, Villager)/mob", """
                // CraftBukkit start
                return Zombie.convertVillagerToZombieVillager(level, villager, this.blockPosition(), this.isSilent(), org.bukkit.event.entity.EntityTransformEvent.TransformReason.INFECTION, org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason.INFECTION) != null;
            }

            public static ZombieVillager convertVillagerToZombieVillager(ServerLevel level, Villager villager, net.minecraft.core.BlockPos blockPosition, boolean silent, org.bukkit.event.entity.EntityTransformEvent.TransformReason transformReason, org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason creatureSpawnReason) {
                // CraftBukkit end
        """);
        source.replace("before Zombie/convertVillagerToZombieVillager(ServerLevel, Villager)/if", "after Zombie/convertVillagerToZombieVillager(ServerLevel, Villager)/int_literal", """
                    // CraftBukkit start
                    if (!silent) {
                        level.levelEvent(null, 1026, blockPosition, 0);
        """);
        source.replace("after Zombie/convertVillagerToZombieVillager(ServerLevel, Villager)/if", "tail Zombie/convertVillagerToZombieVillager(ServerLevel, Villager)", """
                }, transformReason, creatureSpawnReason);
                return zombieVillager;
                // CraftBukkit end
        """);
        source.replace("head Zombie/isSunSensitive()", "tail Zombie/isSunSensitive()", """
                return this.shouldBurnInDay; // Paper - Add more Zombie API
            }
            // Paper start - Add more Zombie API
            public void setShouldBurnInDay(boolean shouldBurnInDay) {
                this.shouldBurnInDay = shouldBurnInDay;
        """);
        source.insert("after Zombie/isSunSensitive()", """
            // Paper end - Add more Zombie API
        """);
        source.replace("Zombie/hurtServer(ServerLevel, DamageSource, float)/call hasNearbyAlivePlayer", """
                                if (!level.hasNearbyAlivePlayerThatAffectsSpawning(i1, i2, i3, 7.0) // Paper - affects spawning api
        """);
        source.replace("Zombie/hurtServer(ServerLevel, DamageSource, float)/call setTarget", """
                                    zombie.setTarget(target, org.bukkit.event.entity.EntityTargetEvent.TargetReason.REINFORCEMENT_TARGET, true); // CraftBukkit
        """);
        source.replace("Zombie/hurtServer(ServerLevel, DamageSource, float)/call addFreshEntityWithPassengers", """
                                    level.addFreshEntityWithPassengers(zombie, org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason.REINFORCEMENTS); // CraftBukkit
        """);
        source.replace("Zombie/doHurtTarget(ServerLevel, Entity)/type_cast", """
                        // CraftBukkit start
                        org.bukkit.event.entity.EntityCombustByEntityEvent event = new org.bukkit.event.entity.EntityCombustByEntityEvent(this.getBukkitEntity(), source.getBukkitEntity(), (float) (2 * (int)effectiveDifficulty));
                        this.level().getCraftServer().getPluginManager().callEvent(event);

                        if (!event.isCancelled()) {
                            source.igniteForSeconds(event.getDuration(), false);
                        }
                        // CraftBukkit end
        """);
        source.insert("tail Zombie/addAdditionalSaveData(CompoundTag)", """
                compound.putBoolean("Paper.ShouldBurnInDay", this.shouldBurnInDay); // Paper - Add more Zombie API
        """);
        source.insert("tail Zombie/readAdditionalSaveData(CompoundTag)", """
                // Paper start - Add more Zombie API
                if (compound.contains("Paper.ShouldBurnInDay")) {
                    this.shouldBurnInDay = compound.getBoolean("Paper.ShouldBurnInDay");
                }
                // Paper end - Add more Zombie API
        """);
        source.replace("Zombie/killedEntity(ServerLevel, LivingEntity)/equal_to", """
                final double fallbackChance = level.getDifficulty() == Difficulty.HARD ? 100 : level.getDifficulty() == Difficulty.NORMAL ? 50 : 0; // Paper - Configurable chance of villager zombie infection
                if (this.random.nextDouble() * 100 < level.paperConfig().entities.behavior.zombieVillagerInfectionChance.or(fallbackChance) && entity instanceof Villager villager) { // Paper - Configurable chance of villager zombie infection
        """);
        source.replace("Zombie/finalizeSpawn(ServerLevelAccessor, DifficultyInstance, EntitySpawnReason, SpawnGroupData)/call setCanPickUpLoot", """
                    this.setCanPickUpLoot(this.level().paperConfig().entities.behavior.mobsCanAlwaysPickUpLoot.zombies || random.nextFloat() < 0.55F * specialMultiplier); // Paper - Add world settings for mobs picking up loot
        """);
        source.replace("Zombie/finalizeSpawn(ServerLevelAccessor, DifficultyInstance, EntitySpawnReason, SpawnGroupData)/call addFreshEntity", """
                                    level.addFreshEntity(chicken1, org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason.MOUNT); // CraftBukkit
        """);
    }
}
