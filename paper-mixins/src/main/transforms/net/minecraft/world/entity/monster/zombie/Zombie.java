package io.papermc.paper.transforms.net.minecraft.world.entity.monster.zombie;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Zombie implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before Zombie/SPEED_MODIFIER_BABY", "after Zombie/double_literal", """
            // Paper start - Make baby speed configurable
            private final AttributeModifier SPEED_MODIFIER_BABY = new AttributeModifier(
                SPEED_MODIFIER_BABY_ID, this.level().paperConfig().entities.behavior.babyZombieMovementModifier, AttributeModifier.Operation.ADD_MULTIPLIED_BASE
            // Paper end
        """);
        source.replace("Zombie/breakDoorGoal", "    private final BreakDoorGoal breakDoorGoal; // Paper - move down\n");
        if (source.version().equals("26.3")) {
            source.replace("after Zombie/call handleAttributes", "after Zombie/drowningTracker", """
                ).setEventReasons(org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason.DROWNED, org.bukkit.event.entity.EntityTransformEvent.TransformReason.DROWNED); // Paper - Spawn reason for drownned
                private boolean shouldBurnInDay = true; // Paper - Add more Zombie API
            """);
        } else {
            source.insert("before Zombie/drowningTracker", "    private boolean shouldBurnInDay = true; // Paper - Add more Zombie API\n");
            source.replace("after Zombie/call handleAttributes [1/2]", "after Zombie/drowningTracker", """
                ).setEventReasons(org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason.DROWNED, org.bukkit.event.entity.EntityTransformEvent.TransformReason.DROWNED); // Paper - Spawn reason for drownned
            """);
            source.replace("after Zombie/call handleAttributes [2/2]", "after Zombie/freezingTracker", """
                ).setEventReasons(org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason.FROZEN, org.bukkit.event.entity.EntityTransformEvent.TransformReason.FROZEN); // Paper - Spawn reason for freezing - TODO - snapshot - maybe another reason?
            """);
        }
        source.insert("after Zombie/<init>(EntityType<? extends Zombie>, Level)/call super", """
                this.breakDoorGoal = new BreakDoorGoal(this, com.google.common.base.Predicates.in(level.paperConfig().entities.behavior.doorBreakingDifficulty.getOrDefault(type, level.paperConfig().entities.behavior.doorBreakingDifficulty.get(EntityTypes.ZOMBIE)))); // Paper - Configurable door breaking difficulty
        """);
        source.replace("Zombie/registerGoals()/double_literal", """
                if (this.level().paperConfig().entities.behavior.zombiesTargetTurtleEggs) this.goalSelector.addGoal(4, new Zombie.ZombieAttackTurtleEggGoal(this, 1.0, 3)); // Paper - Add zombie targets turtle egg config
        """);
        if (source.version().equals("26.3")) {
            source.replace("Zombie/addBehaviourGoals()/use AbstractVillager", """
                    if (this.level().spigotConfig.zombieAggressiveTowardsVillager) this.targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(this, AbstractVillager.class, false)); // Spigot
            """);
        } else {
            source.replace("Zombie/addBehaviourGoals()/use AbstractVillager", """
                    if (this.level().paperConfig().entities.behavior.zombieAggressiveTowardsVillager) this.targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(this, AbstractVillager.class, false)); // Spigot
            """);
        }
        source.insert("before Zombie/getBaseExperienceReward(ServerLevel)/call isBaby", """
                final int previousReward = this.xpReward; // Paper - store previous value to reset after calculating XP reward
        """);
        source.replace("Zombie/getBaseExperienceReward(ServerLevel)/call getBaseExperienceReward", """
                // Paper start - store previous value to reset after calculating XP reward
                int reward = super.getBaseExperienceReward(level);
                this.xpReward = previousReward;
                return reward;
                // Paper end - store previous value to reset after calculating XP reward
        """);
        source.insert("before Zombie/convertVillagerToZombieVillager(ServerLevel, Villager)/call convertTo", """
                // CraftBukkit start
                return convertVillagerToZombieVillager(level, villager, this.blockPosition(), this.isSilent(), org.bukkit.event.entity.EntityTransformEvent.TransformReason.INFECTION, org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason.INFECTION) != null;
            }

            public static @Nullable ZombieVillager convertVillagerToZombieVillager(final ServerLevel level, final Villager villager, final net.minecraft.core.BlockPos blockPosition, boolean silent, org.bukkit.event.entity.EntityTransformEvent.TransformReason transformReason, org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason creatureSpawnReason) {
                // CraftBukkit end
                // Paper start - Clear display items before conversion
                for (net.minecraft.world.entity.ai.behavior.BehaviorControl<? super Villager> behavior : villager.getBrain().getRunningBehaviors()) {
                    if (behavior instanceof net.minecraft.world.entity.ai.behavior.ShowTradesToPlayer) {
                        behavior.doStop(level, villager, level.getGameTime());
                    }
                }
                // Paper end - Clear display items before conversion
        """);
        source.replace("before Zombie/convertVillagerToZombieVillager(ServerLevel, Villager)/call isSilent", "after Zombie/convertVillagerToZombieVillager(ServerLevel, Villager)/call levelEvent", """
                        // CraftBukkit start
                        if (!silent) {
                            level.levelEvent(null, LevelEvent.SOUND_ZOMBIE_INFECTED, blockPosition, 0);
        """);
        source.replace("after Zombie/convertVillagerToZombieVillager(ServerLevel, Villager)/if", "after Zombie/convertVillagerToZombieVillager(ServerLevel, Villager)/not_equal_to", """
                    }, transformReason, creatureSpawnReason);
                return zombieVillager;
                // CraftBukkit end
        """);
        source.replace("Zombie/isSunSensitive()/return", "        return this.shouldBurnInDay; // Paper - Add more Zombie API\n");
        source.insert("before Zombie/hurtServer(ServerLevel, DamageSource, float)", """
            // Paper start - Add more Zombie API
            public void setShouldBurnInDay(boolean shouldBurnInDay) {
                this.shouldBurnInDay = shouldBurnInDay;
            }
            // Paper end - Add more Zombie API

        """);
        source.replace("Zombie/hurtServer(ServerLevel, DamageSource, float)/call hasNearbyAlivePlayer", """
                            if (!level.hasNearbyAlivePlayerThatAffectsSpawning(xt, yt, zt, 7.0) // Paper - affects spawning api
        """);
        source.replace("Zombie/hurtServer(ServerLevel, DamageSource, float)/call setTarget", """
                                reinforcement.setTarget(target, org.bukkit.event.entity.EntityTargetEvent.TargetReason.REINFORCEMENT_TARGET); // CraftBukkit
        """);
        source.replace("Zombie/hurtServer(ServerLevel, DamageSource, float)/call addFreshEntityWithPassengers", """
                                level.addFreshEntityWithPassengers(reinforcement, org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason.REINFORCEMENTS); // CraftBukkit
        """);
        source.replace("Zombie/doHurtTarget(ServerLevel, Entity)/call igniteForSeconds", """
                        // CraftBukkit start
                        org.bukkit.event.entity.EntityCombustByEntityEvent event = new org.bukkit.event.entity.EntityCombustByEntityEvent(this.getBukkitEntity(), target.getBukkitEntity(), (float) (2 * (int)difficulty));
                        if (event.callEvent()) {
                            target.igniteForSeconds(event.getDuration(), false);
                        }
                        // CraftBukkit end
        """);
        if (source.version().equals("26.3")) {
            source.insert("after Zombie/addAdditionalSaveData(ValueOutput)/access drowningTracker", """
                    output.putBoolean("Paper.ShouldBurnInDay", this.shouldBurnInDay); // Paper - Add more Zombie API
            """);
            source.insert("after Zombie/readAdditionalSaveData(ValueInput)/access drowningTracker", """
                    this.shouldBurnInDay = input.getBooleanOr("Paper.ShouldBurnInDay", true); // Paper - Add more Zombie API
            """);
        } else {
            source.insert("before Zombie/addAdditionalSaveData(ValueOutput)/call convertsInWater", """
                    output.putBoolean("Paper.ShouldBurnInDay", this.shouldBurnInDay); // Paper - Add more Zombie API
            """);
            source.insert("before Zombie/readAdditionalSaveData(ValueInput)/call convertsInWater", """
                    this.shouldBurnInDay = input.getBooleanOr("Paper.ShouldBurnInDay", true); // Paper - Add more Zombie API
            """);
        }
        source.replace("before Zombie/killedEntity(ServerLevel, LivingEntity, DamageSource)/equal_to", "after Zombie/killedEntity(ServerLevel, LivingEntity, DamageSource)/call nextBoolean", """
                final double fallbackChance = level.getDifficulty() == Difficulty.HARD ? 100 : level.getDifficulty() == Difficulty.NORMAL ? 50 : 0; // Paper - Configurable chance of villager zombie infection - moved up from belows if
                if (this.random.nextDouble() * 100 < level.paperConfig().entities.behavior.zombieVillagerInfectionChance.or(fallbackChance) && entity instanceof Villager villager) { // Paper - Configurable chance of villager zombie infection
                    if (false && level.getDifficulty() != Difficulty.HARD && this.random.nextBoolean()) { // Paper - Configurable chance of villager zombie infection - moved to "fallbackChance"
        """);
        source.replace("Zombie/finalizeSpawn(ServerLevelAccessor, DifficultyInstance, EntitySpawnReason, SpawnGroupData)/call setCanPickUpLoot", """
                    this.setCanPickUpLoot(level.getLevel().paperConfig().entities.behavior.mobsCanAlwaysPickUpLoot.zombies || random.nextFloat() < 0.55F * difficultyModifier); // Paper - Add world settings for mobs picking up loot
        """);
        source.replace("Zombie/finalizeSpawn(ServerLevelAccessor, DifficultyInstance, EntitySpawnReason, SpawnGroupData)/call addFreshEntity", """
                                    level.addFreshEntity(chicken, org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason.MOUNT); // CraftBukkit
        """);
        source.replace("Zombie/onOffspringSpawnedFromEgg(Player, Mob)/call nextFloat", """
                    offspring.setCanPickUpLoot(serverLevel.paperConfig().entities.behavior.mobsCanAlwaysPickUpLoot.zombies || this.random.nextFloat() < 0.55F * difficultyModifier); // Paper - Add world settings for mobs picking up loot
        """);
    }
}
