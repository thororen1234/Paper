package io.papermc.paper.transforms.net.minecraft.world.entity.monster.skeleton;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class AbstractSkeleton implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after AbstractSkeleton/meleeGoal", "    private boolean shouldBurnInDay = true; // Paper - shouldBurnInDay API\n");
        source.insert("before AbstractSkeleton/playStepSound(BlockPos, BlockState)", """
            // Paper start - shouldBurnInDay API
            public boolean shouldBurnInDay() {
                return this.shouldBurnInDay;
            }

            public void setShouldBurnInDay(boolean shouldBurnInDay) {
                this.shouldBurnInDay = shouldBurnInDay;
            }

            @Override
            public boolean isSunBurnTick() {
                return this.shouldBurnInDay && super.isSunBurnTick();
            }
            // Paper end - shouldBurnInDay API

        """);
        source.replace("AbstractSkeleton/finalizeSpawn(ServerLevelAccessor, DifficultyInstance, EntitySpawnReason, SpawnGroupData)/call setCanPickUpLoot", """
                this.setCanPickUpLoot(level.getLevel().paperConfig().entities.behavior.mobsCanAlwaysPickUpLoot.skeletons || random.nextFloat() < 0.55F * difficulty.getSpecialMultiplier()); // Paper - Add world settings for mobs picking up loot
        """);
        source.replace("AbstractSkeleton/performRangedAttack(LivingEntity, float)/call getItemInHand", """
                net.minecraft.world.InteractionHand hand = ProjectileUtil.getWeaponHoldingHand(this, Items.BOW); // Paper - call EntityShootBowEvent
                ItemStack bowItem = this.getItemInHand(hand); // Paper - call EntityShootBowEvent
        """);
        source.replace("AbstractSkeleton/performRangedAttack(LivingEntity, float)/use Projectile", """
                    Projectile.Delayed<AbstractArrow> delayedEntity = Projectile.spawnProjectileUsingShootDelayed( // Paper - delayed
        """);
        source.insert("after AbstractSkeleton/performRangedAttack(LivingEntity, float)/call spawnProjectileUsingShoot", """

                    // Paper start - call EntityShootBowEvent
                    org.bukkit.event.entity.EntityShootBowEvent event = org.bukkit.craftbukkit.event.CraftEventFactory.callEntityShootBowEvent(this, bowItem, arrow.getPickupItem(), arrow, hand, power, true);
                    if (event.isCancelled()) {
                        event.getProjectile().remove();
                        return;
                    }

                    if (event.getProjectile() == arrow.getBukkitEntity()) {
                        delayedEntity.spawn();
                    }
                    // Paper end - call EntityShootBowEvent
        """);
        source.insert("after AbstractSkeleton/readAdditionalSaveData(ValueInput)/call reassessWeaponGoal", """
                this.shouldBurnInDay = input.getBooleanOr("Paper.ShouldBurnInDay", true); // Paper - shouldBurnInDay API
        """);
        source.insert("before AbstractSkeleton/onEquipItem(EquipmentSlot, ItemStack, ItemStack)", "    // Paper start - silent equipping\n");
        source.replace("before AbstractSkeleton/onEquipItem(EquipmentSlot, ItemStack, ItemStack)/slot", "after AbstractSkeleton/onEquipItem(EquipmentSlot, ItemStack, ItemStack)/call onEquipItem", """
            public void onEquipItem(final EquipmentSlot slot, final ItemStack oldStack, final ItemStack stack, boolean silent) {
                super.onEquipItem(slot, oldStack, stack, silent);
                // Paper end - silent equipping
        """);
        source.insert("after AbstractSkeleton/wantsToPickUp(ServerLevel, ItemStack)", """

            // Paper start - shouldBurnInDay API
            @Override
            protected void addAdditionalSaveData(final net.minecraft.world.level.storage.ValueOutput output) {
                super.addAdditionalSaveData(output);
                output.putBoolean("Paper.ShouldBurnInDay", this.shouldBurnInDay);
            }
            // Paper end - shouldBurnInDay API
        """);
    }
}
