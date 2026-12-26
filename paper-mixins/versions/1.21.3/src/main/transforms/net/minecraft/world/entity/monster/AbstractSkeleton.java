package io.papermc.paper.transforms.net.minecraft.world.entity.monster;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class AbstractSkeleton implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before AbstractSkeleton/aiStep()", """
            // Paper start - shouldBurnInDay API
            private boolean shouldBurnInDay = true;
            public boolean shouldBurnInDay() { return shouldBurnInDay; }
            public void setShouldBurnInDay(boolean shouldBurnInDay) { this.shouldBurnInDay = shouldBurnInDay; }
            // Paper end - shouldBurnInDay API

        """);
        source.replace("AbstractSkeleton/aiStep()/flag", """
                boolean flag = shouldBurnInDay && this.isSunBurnTick(); // Paper - shouldBurnInDay API
        """);
        source.replace("AbstractSkeleton/finalizeSpawn(ServerLevelAccessor, DifficultyInstance, EntitySpawnReason, SpawnGroupData)/multiply", """
                this.setCanPickUpLoot(this.level().paperConfig().entities.behavior.mobsCanAlwaysPickUpLoot.skeletons || randomsource.nextFloat() < 0.55F * difficulty.getSpecialMultiplier()); // Paper - Add world settings for mobs picking up loot
        """);
        source.replace("AbstractSkeleton/performRangedAttack(LivingEntity, float)/event", """
                    org.bukkit.event.entity.EntityShootBowEvent event = org.bukkit.craftbukkit.event.CraftEventFactory.callEntityShootBowEvent(this, this.getMainHandItem(), entityarrow.getPickupItem(), entityarrow, net.minecraft.world.InteractionHand.MAIN_HAND, 0.8F, true); // Paper - improve entity shhot bow event - add arrow stack to event
        """);
        source.insert("tail AbstractSkeleton/readAdditionalSaveData(CompoundTag)", """
                // Paper start - shouldBurnInDay API
                if (nbt.contains("Paper.ShouldBurnInDay")) {
                    this.shouldBurnInDay = nbt.getBoolean("Paper.ShouldBurnInDay");
                }
                // Paper end - shouldBurnInDay API
            }

            // Paper start - shouldBurnInDay API
            @Override
            public void addAdditionalSaveData(CompoundTag nbt) {
                super.addAdditionalSaveData(nbt);
                nbt.putBoolean("Paper.ShouldBurnInDay", this.shouldBurnInDay);
        """);
        source.insert("after AbstractSkeleton/readAdditionalSaveData(CompoundTag)", """
            // Paper end - shouldBurnInDay API
        """);
        source.replace("head AbstractSkeleton/setItemSlot(EquipmentSlot, ItemStack)", "after AbstractSkeleton/setItemSlot(EquipmentSlot, ItemStack)/use slot", """
            public void setItemSlot(EquipmentSlot slot, ItemStack stack, boolean silent) { // Paper - Fix silent equipment change
                super.setItemSlot(slot, stack, silent); // Paper - Fix silent equipment change
        """);
    }
}
