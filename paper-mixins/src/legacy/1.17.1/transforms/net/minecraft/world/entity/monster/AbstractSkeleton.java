package io.papermc.paper.transforms.net.minecraft.world.entity.monster;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class AbstractSkeleton implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before AbstractSkeleton/aiStep()", """
            // Paper start
            private boolean shouldBurnInDay = true;
            public boolean shouldBurnInDay() { return shouldBurnInDay; }
            public void setShouldBurnInDay(boolean shouldBurnInDay) { this.shouldBurnInDay = shouldBurnInDay; }
            // Paper end

        """);
        source.replace("AbstractSkeleton/aiStep()/flag", """
                boolean flag = shouldBurnInDay && this.isSunBurnTick(); // Paper - Configurable Burning
        """);
        source.replace("AbstractSkeleton/finalizeSpawn(ServerLevelAccessor, DifficultyInstance, MobSpawnType, SpawnGroupData, CompoundTag)/multiply",
        //? if >= 1.19.4 {
            """
                this.setCanPickUpLoot(this.level.paperConfig().entities.behavior.mobsCanAlwaysPickUpLoot.skeletons || randomsource.nextFloat() < 0.55F * difficulty.getSpecialMultiplier()); // Paper
        """);
        //?} else {
        /*    """
                this.setCanPickUpLoot(this.level.paperConfig.skeletonsAlwaysCanPickUpLoot || this.random.nextFloat() < 0.55F * difficulty.getSpecialMultiplier()); // Paper
        """);
        *///?}
        source.replace("AbstractSkeleton/performRangedAttack(LivingEntity, float)/event", """
                org.bukkit.event.entity.EntityShootBowEvent event = org.bukkit.craftbukkit.event.CraftEventFactory.callEntityShootBowEvent(this, this.getMainHandItem(), entityarrow.getPickupItem(), entityarrow, net.minecraft.world.InteractionHand.MAIN_HAND, 0.8F, true); // Paper
        """);
        source.insert("tail AbstractSkeleton/readAdditionalSaveData(CompoundTag)", """
                // Paper start
                if (nbt.contains("Paper.ShouldBurnInDay")) {
                    this.shouldBurnInDay = nbt.getBoolean("Paper.ShouldBurnInDay");
                }
                // Paper end
        """);
        source.insert("after AbstractSkeleton/readAdditionalSaveData(CompoundTag)", """

            // Paper start
            @Override
            public void addAdditionalSaveData(CompoundTag nbt) {
                super.addAdditionalSaveData(nbt);
                nbt.putBoolean("Paper.ShouldBurnInDay", this.shouldBurnInDay);
            }
            // Paper end
        """);
    }
}
