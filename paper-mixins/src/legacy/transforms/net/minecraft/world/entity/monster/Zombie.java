package io.papermc.paper.transforms.net.minecraft.world.entity.monster;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Zombie implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("after Zombie/call fromString", "before Zombie/DATA_BABY_ID", """
            private final AttributeModifier SPEED_MODIFIER_BABY = new AttributeModifier(Zombie.SPEED_MODIFIER_BABY_UUID, "Baby speed boost", 0.5D, AttributeModifier.Operation.MULTIPLY_BASE); private final AttributeModifier babyModifier = this.SPEED_MODIFIER_BABY; // Paper - remove static - Make baby speed configurable
        """);
        source.insert("after Zombie/lastTick", """
            private boolean shouldBurnInDay = true; // Paper
        """);
        source.replace("after Zombie/<init>(EntityType<? extends Zombie>, Level)/call super", "tail Zombie/<init>(EntityType<? extends Zombie>, Level)",
        //? if >= 1.18.2 {
            """
                this.breakDoorGoal = new BreakDoorGoal(this, com.google.common.base.Predicates.in(world.paperConfig.entitiesDifficultyBreakDoors.getOrDefault(type, world.paperConfig.entitiesDifficultyBreakDoors.get(EntityType.ZOMBIE)))); // Paper
        """);
        //?} else {
        /*    """
                this.breakDoorGoal = new BreakDoorGoal(this, com.google.common.base.Predicates.in(world.paperConfig.zombieBreakDoors)); // Paper
        """);
        *///?}
        source.replace("head Zombie/registerGoals()/block", "after Zombie/registerGoals()/double_literal", """
                if (level.paperConfig.zombiesTargetTurtleEggs) this.goalSelector.addGoal(4, new Zombie.ZombieAttackTurtleEggGoal(this, 1.0D, 3)); // Paper
        """);
        //? if >= 1.18.2 {
        source.insert("before Zombie/getExperienceReward(Player)/if", """
                final int previousReward = this.xpReward; // Paper - store previous value to reset after calculating XP reward
        """);
        source.replace("before Zombie/getExperienceReward(Player)/return", "tail Zombie/getExperienceReward(Player)", """
                // Paper start - only change the XP reward for the calculations in the super method
                int reward = super.getExperienceReward(player);
                this.xpReward = previousReward;
                return reward;
                // Paper end
        """);
        //?}
        source.replace("Zombie/setBaby(boolean)/call removeModifier", """
                    attributemodifiable.removeModifier(this.babyModifier); // Paper
        """);
        source.replace("Zombie/setBaby(boolean)/call addTransientModifier", """
                        attributemodifiable.addTransientModifier(this.babyModifier); // Paper
        """);
        source.insert("after Zombie/tick()/call startUnderWaterConversion", """
                                this.lastTick = MinecraftServer.currentTick; // Paper - Make sure this is set at start of process - GH-1887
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
        source.replace(
            //? if >= 1.18.2 {
            "before Zombie/killed(ServerLevel, LivingEntity)/equal_to", "before Zombie/killed(ServerLevel, LivingEntity)/return",
            //?} else {
            /*"after Zombie/killed(ServerLevel, LivingEntity)/call killed", "after Zombie/killed(ServerLevel, LivingEntity)/not_equal_to",
            *///?}
            """
                if (level.paperConfig.zombieVillagerInfectionChance != 0.0 && (level.paperConfig.zombieVillagerInfectionChance != -1.0 || world.getDifficulty() == Difficulty.NORMAL || world.getDifficulty() == Difficulty.HARD) && other instanceof Villager) {
                    if (level.paperConfig.zombieVillagerInfectionChance == -1.0 && world.getDifficulty() != Difficulty.HARD && this.random.nextBoolean()) {
        """);
        source.insert(
            //? if >= 1.18.2 {
            "after Zombie/killed(ServerLevel, LivingEntity)/if [2/2]",
            //?} else {
            /*"after Zombie/killed(ServerLevel, LivingEntity)/if [2/4]",
            *///?}
            """
                    if (level.paperConfig.zombieVillagerInfectionChance != -1.0 && (this.random.nextDouble() * 100.0) > level.paperConfig.zombieVillagerInfectionChance) {
                        return;
                    } // Paper end
        """);
        source.replace("Zombie/finalizeSpawn(ServerLevelAccessor, DifficultyInstance, MobSpawnType, SpawnGroupData, CompoundTag)/call setCanPickUpLoot", """
                this.setCanPickUpLoot(this.level.paperConfig.zombiesAlwaysCanPickUpLoot || this.random.nextFloat() < 0.55F * f); // Paper
        """);
    }
}
