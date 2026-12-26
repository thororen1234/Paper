package io.papermc.paper.transforms.net.minecraft.world.entity.monster;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Zombie implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before Zombie/DATA_BABY_ID",
        //? if >= 1.20.6 {
            """
            private final AttributeModifier babyModifier = new net.minecraft.world.entity.ai.attributes.AttributeModifier(SPEED_MODIFIER_BABY.id(), SPEED_MODIFIER_BABY.name(), this.level().paperConfig().entities.behavior.babyZombieMovementModifier, SPEED_MODIFIER_BABY.operation()); // Paper - Make baby speed configurable
        """);
        //?} else {
        /*    """
            private final AttributeModifier babyModifier = new net.minecraft.world.entity.ai.attributes.AttributeModifier(SPEED_MODIFIER_BABY.getId(), SPEED_MODIFIER_BABY.name, this.level().paperConfig().entities.behavior.babyZombieMovementModifier, SPEED_MODIFIER_BABY.getOperation()); // Paper - Make baby speed configurable
        """);
        *///?}
        source.insert("after Zombie/lastTick", """
            private boolean shouldBurnInDay = true; // Paper - Add more Zombie API
        """);
        source.replace("after Zombie/<init>(EntityType<? extends Zombie>, Level)/call super", "tail Zombie/<init>(EntityType<? extends Zombie>, Level)", """
                this.breakDoorGoal = new BreakDoorGoal(this, com.google.common.base.Predicates.in(world.paperConfig().entities.behavior.doorBreakingDifficulty.getOrDefault(type, world.paperConfig().entities.behavior.doorBreakingDifficulty.get(EntityType.ZOMBIE)))); // Paper - Configurable door breaking difficulty
        """);
        source.replace("head Zombie/registerGoals()/block", "after Zombie/registerGoals()/double_literal", """
                if (this.level().paperConfig().entities.behavior.zombiesTargetTurtleEggs) this.goalSelector.addGoal(4, new Zombie.ZombieAttackTurtleEggGoal(this, 1.0D, 3)); // Paper - Add zombie targets turtle egg config
        """);
        source.insert("before Zombie/getExperienceReward()/if", """
                final int previousReward = this.xpReward; // Paper - store previous value to reset after calculating XP reward
        """);
        source.replace("before Zombie/getExperienceReward()/return", "tail Zombie/getExperienceReward()", """
                // Paper start - store previous value to reset after calculating XP reward
                int reward = super.getExperienceReward();
                this.xpReward = previousReward;
                return reward;
                // Paper end - store previous value to reset after calculating XP reward
        """);
        //? if >= 1.20.6 {
        source.replace("Zombie/setBaby(boolean)/call id", """
                    attributemodifiable.removeModifier(this.babyModifier.id()); // Paper - Make baby speed configurable
        """);
        //?} else {
        /*source.replace("Zombie/setBaby(boolean)/call getId", """
                    attributemodifiable.removeModifier(this.babyModifier.getId()); // Paper - Make baby speed configurable
        """);
        *///?}
        source.replace("Zombie/setBaby(boolean)/call addTransientModifier", """
                        attributemodifiable.addTransientModifier(this.babyModifier); // Paper - Make baby speed configurable
        """);
        source.insert("before Zombie/startUnderWaterConversion(int)", """
            // Paper start - Add more Zombie API
            public void stopDrowning() {
                this.conversionTime = -1;
                this.getEntityData().set(Zombie.DATA_DROWNED_CONVERSION_ID, false);
            }
            // Paper end - Add more Zombie API
        """);
        source.replace("head Zombie/isSunSensitive()", "tail Zombie/isSunSensitive()", """
                return this.shouldBurnInDay; // Paper - Add more Zombie API
        """);
        source.insert("after Zombie/isSunSensitive()", """

            // Paper start - Add more Zombie API
            public void setShouldBurnInDay(boolean shouldBurnInDay) {
                this.shouldBurnInDay = shouldBurnInDay;
            }
            // Paper end - Add more Zombie API
        """);
        source.replace("after Zombie/hurt(DamageSource, float)/call setPos", "before Zombie/hurt(DamageSource, float)/call setTarget", """
                                if (!this.level().hasNearbyAlivePlayerThatAffectsSpawning((double) i1, (double) j1, (double) k1, 7.0D) && this.level().isUnobstructed(entityzombie) && this.level().noCollision((Entity) entityzombie) && !this.level().containsAnyLiquid(entityzombie.getBoundingBox())) { // Paper - Affects Spawning API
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
        source.replace("before Zombie/killedEntity(ServerLevel, LivingEntity)/instance_of", "after Zombie/killedEntity(ServerLevel, LivingEntity)/if [2/2]", """
                final double fallbackChance = world.getDifficulty() == Difficulty.HARD ? 100d : world.getDifficulty() == Difficulty.NORMAL ? 50d : 0d; // Paper - Configurable chance of villager zombie infection
                if (this.random.nextDouble() * 100 < world.paperConfig().entities.behavior.zombieVillagerInfectionChance.or(fallbackChance) && other instanceof Villager entityvillager) { // Paper - Configurable chance of villager zombie infection
        """);
        source.replace(
            //? if >= 1.20.6 {
            "Zombie/finalizeSpawn(ServerLevelAccessor, DifficultyInstance, MobSpawnType, SpawnGroupData)/call setCanPickUpLoot",
            //?} else {
            /*"Zombie/finalizeSpawn(ServerLevelAccessor, DifficultyInstance, MobSpawnType, SpawnGroupData, CompoundTag)/call setCanPickUpLoot",
            *///?}
            """
                this.setCanPickUpLoot(this.level().paperConfig().entities.behavior.mobsCanAlwaysPickUpLoot.zombies || randomsource.nextFloat() < 0.55F * f); // Paper - Add world settings for mobs picking up loot
        """);
    }
}
