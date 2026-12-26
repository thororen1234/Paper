package io.papermc.paper.transforms.net.minecraft.world.entity.monster;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Zombie implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("Zombie/SPEED_MODIFIER_BABY", """
            private final AttributeModifier babyModifier = new AttributeModifier(Zombie.SPEED_MODIFIER_BABY_ID, this.level().paperConfig().entities.behavior.babyZombieMovementModifier, AttributeModifier.Operation.ADD_MULTIPLIED_BASE); // Paper - Make baby speed configurable
        """);
        source.replace("Zombie/lastTick", """
            // private int lastTick = MinecraftServer.currentTick; // CraftBukkit - add field // Paper - remove anti tick skipping measures / wall time
            private boolean shouldBurnInDay = true; // Paper - Add more Zombie API
        """);
        source.replace("before Zombie/<init>(EntityType<? extends Zombie>, Level)/use this", "tail Zombie/<init>(EntityType<? extends Zombie>, Level)", """
                this.breakDoorGoal = new BreakDoorGoal(this, com.google.common.base.Predicates.in(world.paperConfig().entities.behavior.doorBreakingDifficulty.getOrDefault(type, world.paperConfig().entities.behavior.doorBreakingDifficulty.get(EntityType.ZOMBIE)))); // Paper - Configurable door breaking difficulty
        """);
        source.replace("head Zombie/registerGoals()/block", "after Zombie/registerGoals()/use Zombie", """
                if (this.level().paperConfig().entities.behavior.zombiesTargetTurtleEggs) this.goalSelector.addGoal(4, new Zombie.ZombieAttackTurtleEggGoal(this, 1.0D, 3)); // Paper - Add zombie targets turtle egg config
        """);
        source.insert("before Zombie/getBaseExperienceReward(ServerLevel)/if", """
                final int previousReward = this.xpReward; // Paper - store previous value to reset after calculating XP reward
        """);
        source.replace("before Zombie/getBaseExperienceReward(ServerLevel)/return", "tail Zombie/getBaseExperienceReward(ServerLevel)", """
                // Paper start - store previous value to reset after calculating XP reward
                int reward = super.getBaseExperienceReward(world);
                this.xpReward = previousReward;
                return reward;
                // Paper end - store previous value to reset after calculating XP reward
        """);
        source.replace("Zombie/setBaby(boolean)/call removeModifier", """
                    attributemodifiable.removeModifier(this.babyModifier.id()); // Paper - Make baby speed configurable
        """);
        source.replace("Zombie/setBaby(boolean)/call addTransientModifier", """
                        attributemodifiable.addTransientModifier(this.babyModifier); // Paper - Make baby speed configurable
        """);
        source.replace("after Zombie/tick()/call isUnderWaterConverting", "before Zombie/tick()/less_than", """
                        --this.conversionTime; // Paper - remove anti tick skipping measures / wall time
        """);
        source.replace("after Zombie/tick()/call tick", "tail Zombie/tick()", """
                // this.lastTick = MinecraftServer.currentTick; // CraftBukkit // Paper - remove anti tick skipping measures / wall time
        """);
        source.insert("before Zombie/startUnderWaterConversion(int)", """
            // Paper start - Add more Zombie API
            public void stopDrowning() {
                this.conversionTime = -1;
                this.getEntityData().set(Zombie.DATA_DROWNED_CONVERSION_ID, false);
            }
            // Paper end - Add more Zombie API
        """);
        source.replace("head Zombie/startUnderWaterConversion(int)", "after Zombie/startUnderWaterConversion(int)/access lastTick", """
                // this.lastTick = MinecraftServer.currentTick; // CraftBukkit // Paper - remove anti tick skipping measures / wall time
        """);
        source.replace("head Zombie/isSunSensitive()", "tail Zombie/isSunSensitive()", """
                return this.shouldBurnInDay; // Paper - Add more Zombie API
        """);
        source.insert("before Zombie/hurtServer(ServerLevel, DamageSource, float)", """
            // Paper start - Add more Zombie API
            public void setShouldBurnInDay(boolean shouldBurnInDay) {
                this.shouldBurnInDay = shouldBurnInDay;
            }
            // Paper end - Add more Zombie API

        """);
        source.replace("Zombie/hurtServer(ServerLevel, DamageSource, float)/use Entity", """
                                if (!world.hasNearbyAlivePlayerThatAffectsSpawning((double) i1, (double) j1, (double) k1, 7.0D) && world.isUnobstructed(entityzombie) && world.noCollision((Entity) entityzombie) && (entityzombie.canSpawnInLiquids() || !world.containsAnyLiquid(entityzombie.getBoundingBox()))) { // Paper - affects spawning api
        """);
        source.insert("tail Zombie/addAdditionalSaveData(CompoundTag)", """
                nbt.putBoolean("Paper.ShouldBurnInDay", this.shouldBurnInDay); // Paper - Add more Zombie API
        """);
        source.insert("after Zombie/readAdditionalSaveData(CompoundTag)/if", """
                // Paper start - Add more Zombie API
                if (nbt.contains("Paper.ShouldBurnInDay")) {
                    this.shouldBurnInDay = nbt.getBoolean("Paper.ShouldBurnInDay");
                }
                // Paper end - Add more Zombie API
        """);
        source.replace("before Zombie/killedEntity(ServerLevel, LivingEntity)/equal_to", "after Zombie/killedEntity(ServerLevel, LivingEntity)/if [2/3]", """
                final double fallbackChance = world.getDifficulty() == Difficulty.HARD ? 100d : world.getDifficulty() == Difficulty.NORMAL ? 50d : 0d; // Paper - Configurable chance of villager zombie infection
                if (this.random.nextDouble() * 100 < world.paperConfig().entities.behavior.zombieVillagerInfectionChance.or(fallbackChance) && other instanceof Villager entityvillager) { // Paper - Configurable chance of villager zombie infection
        """);
        source.replace("Zombie/finalizeSpawn(ServerLevelAccessor, DifficultyInstance, EntitySpawnReason, SpawnGroupData)/call setCanPickUpLoot", """
                    this.setCanPickUpLoot(this.level().paperConfig().entities.behavior.mobsCanAlwaysPickUpLoot.zombies || randomsource.nextFloat() < 0.55F * f); // Paper - Add world settings for mobs picking up loot
        """);
    }
}
