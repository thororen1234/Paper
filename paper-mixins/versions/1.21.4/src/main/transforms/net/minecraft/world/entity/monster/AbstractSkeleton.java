package io.papermc.paper.transforms.net.minecraft.world.entity.monster;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class AbstractSkeleton implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after AbstractSkeleton/anonymous", """
            private boolean shouldBurnInDay = true; // Paper - shouldBurnInDay API
        """);
        source.insert("before AbstractSkeleton/playStepSound(BlockPos, BlockState)", """
            // Paper start - shouldBurnInDay API
            public boolean shouldBurnInDay() {
                return this.shouldBurnInDay;
            }

            public void setShouldBurnInDay(boolean shouldBurnInDay) {
                this.shouldBurnInDay = shouldBurnInDay;
            }
            // Paper end - shouldBurnInDay API

        """);
        source.replace("AbstractSkeleton/aiStep()/isSunBurnTick", """
                boolean isSunBurnTick = this.shouldBurnInDay && this.isSunBurnTick(); // Paper - shouldBurnInDay API
        """);
        source.replace("AbstractSkeleton/finalizeSpawn(ServerLevelAccessor, DifficultyInstance, EntitySpawnReason, SpawnGroupData)/multiply", """
                this.setCanPickUpLoot(this.level().paperConfig().entities.behavior.mobsCanAlwaysPickUpLoot.skeletons || random.nextFloat() < 0.55F * difficulty.getSpecialMultiplier()); // Paper - Add world settings for mobs picking up loot
        """);
        source.insert("before AbstractSkeleton/performRangedAttack(LivingEntity, float)/use Projectile", """
                    // CraftBukkit start
                    org.bukkit.event.entity.EntityShootBowEvent event = org.bukkit.craftbukkit.event.CraftEventFactory.callEntityShootBowEvent(this, this.getMainHandItem(), arrow.getPickupItem(), arrow, net.minecraft.world.InteractionHand.MAIN_HAND, 0.8F, true); // Paper - improve entity shhot bow event - add arrow stack to event
                    if (event.isCancelled()) {
                        event.getProjectile().remove();
                        return;
                    }

                    if (event.getProjectile() == arrow.getBukkitEntity()) {
                    // CraftBukkit end
        """);
        source.insert("after AbstractSkeleton/performRangedAttack(LivingEntity, float)/call spawnProjectileUsingShoot", """
                    } // CraftBukkit
        """);
        source.insert("tail AbstractSkeleton/readAdditionalSaveData(CompoundTag)", """
                // Paper start - shouldBurnInDay API
                if (compound.contains("Paper.ShouldBurnInDay")) {
                    this.shouldBurnInDay = compound.getBoolean("Paper.ShouldBurnInDay");
                }
                // Paper end - shouldBurnInDay API
            }
            // Paper start - shouldBurnInDay API
            @Override
            public void addAdditionalSaveData(final net.minecraft.nbt.CompoundTag nbt) {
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
