package io.papermc.paper.transforms.net.minecraft.world.entity.monster;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Zombie implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before Zombie/DATA_BABY_ID", """
            private final AttributeModifier babyModifier = new net.minecraft.world.entity.ai.attributes.AttributeModifier(SPEED_MODIFIER_BABY.getId(), SPEED_MODIFIER_BABY.getName(), this.level.paperConfig().entities.behavior.babyZombieMovementModifier, SPEED_MODIFIER_BABY.getOperation()); // Paper - Make baby speed configurable
        """);
        source.insert("after Zombie/lastTick", """
            private boolean shouldBurnInDay = true; // Paper
        """);
        source.replace("after Zombie/<init>(EntityType<? extends Zombie>, Level)/call super", "tail Zombie/<init>(EntityType<? extends Zombie>, Level)", """
                this.breakDoorGoal = new BreakDoorGoal(this, com.google.common.base.Predicates.in(world.paperConfig().entities.behavior.doorBreakingDifficulty.getOrDefault(type, world.paperConfig().entities.behavior.doorBreakingDifficulty.get(EntityType.ZOMBIE)))); // Paper
        """);
        source.replace("head Zombie/registerGoals()/block", "after Zombie/registerGoals()/double_literal", """
                if (level.paperConfig().entities.behavior.zombiesTargetTurtleEggs) this.goalSelector.addGoal(4, new Zombie.ZombieAttackTurtleEggGoal(this, 1.0D, 3)); // Paper
        """);
        source.insert("before Zombie/getExperienceReward()/if", """
                final int previousReward = this.xpReward; // Paper - store previous value to reset after calculating XP reward
        """);
        source.replace("before Zombie/getExperienceReward()/return", "tail Zombie/getExperienceReward()", """
                // Paper start - only change the XP reward for the calculations in the super method
                int reward = super.getExperienceReward();
                this.xpReward = previousReward;
                return reward;
                // Paper end
        """);
        source.replace("Zombie/setBaby(boolean)/call removeModifier", """
                    attributemodifiable.removeModifier(this.babyModifier); // Paper
        """);
        source.replace("Zombie/setBaby(boolean)/call addTransientModifier", """
                        attributemodifiable.addTransientModifier(this.babyModifier); // Paper
        """);
        source.insert("before Zombie/startUnderWaterConversion(int)", """
            // Paper start
            public void stopDrowning() {
                this.conversionTime = -1;
                this.getEntityData().set(Zombie.DATA_DROWNED_CONVERSION_ID, false);
            }
            // Paper end
        """);
        source.replace("head Zombie/isSunSensitive()", "tail Zombie/isSunSensitive()", """
                return this.shouldBurnInDay; // Paper - use api value instead
        """);
        source.insert("after Zombie/isSunSensitive()", """

            // Paper start
            public void setShouldBurnInDay(boolean shouldBurnInDay) {
                this.shouldBurnInDay = shouldBurnInDay;
            }
            // Paper end
        """);
        source.replace("after Zombie/hurt(DamageSource, float)/call setPos", "before Zombie/hurt(DamageSource, float)/call setTarget", """
                                if (!this.level.hasNearbyAlivePlayerThatAffectsSpawning((double) i1, (double) j1, (double) k1, 7.0D) && this.level.isUnobstructed(entityzombie) && this.level.noCollision((Entity) entityzombie) && !this.level.containsAnyLiquid(entityzombie.getBoundingBox())) { // Paper - Affects Spawning API
        """);
        source.insert("tail Zombie/addAdditionalSaveData(CompoundTag)", """
                nbt.putBoolean("Paper.ShouldBurnInDay", this.shouldBurnInDay); // Paper
        """);
        source.insert("after Zombie/readAdditionalSaveData(CompoundTag)/if", """
                // Paper start
                if (nbt.contains("Paper.ShouldBurnInDay")) {
                    this.shouldBurnInDay = nbt.getBoolean("Paper.ShouldBurnInDay");
                }
                // Paper end
        """);
        source.replace("before Zombie/wasKilled(ServerLevel, LivingEntity)/instance_of", "after Zombie/wasKilled(ServerLevel, LivingEntity)/not_equal_to", """
                // Paper start
                if (level.paperConfig().entities.behavior.zombieVillagerInfectionChance != 0.0 && (level.paperConfig().entities.behavior.zombieVillagerInfectionChance != -1.0 || world.getDifficulty() == Difficulty.NORMAL || world.getDifficulty() == Difficulty.HARD) && other instanceof Villager) {
                    if (level.paperConfig().entities.behavior.zombieVillagerInfectionChance == -1.0 && world.getDifficulty() != Difficulty.HARD && this.random.nextBoolean()) {
        """);
        source.insert("after Zombie/wasKilled(ServerLevel, LivingEntity)/if [2/2]", """
                    if (level.paperConfig().entities.behavior.zombieVillagerInfectionChance != -1.0 && (this.random.nextDouble() * 100.0) > level.paperConfig().entities.behavior.zombieVillagerInfectionChance) {
                        return flag;
                    } // Paper end

                    Villager entityvillager = (Villager) other;
        """);
        source.replace("Zombie/finalizeSpawn(ServerLevelAccessor, DifficultyInstance, MobSpawnType, SpawnGroupData, CompoundTag)/call setCanPickUpLoot", """
                this.setCanPickUpLoot(this.level.paperConfig().entities.behavior.mobsCanAlwaysPickUpLoot.zombies || randomsource.nextFloat() < 0.55F * f); // Paper
        """);
    }
}
