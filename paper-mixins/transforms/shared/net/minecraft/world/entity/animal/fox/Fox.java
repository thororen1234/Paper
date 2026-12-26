package io.papermc.paper.transforms.net.minecraft.world.entity.animal.fox;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Fox implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("Fox/readAdditionalSaveData(ValueInput)/call setSitting", """
                this.setSitting(input.getBooleanOr("Sitting", false), false); // Paper - Add EntityToggleSitEvent
        """);
        source.insert("before Fox/setSitting(boolean)/call setFlag", """
                // Paper start - Add EntityToggleSitEvent
                this.setSitting(value, true);
            }
            public void setSitting(final boolean value, final boolean fireEvent) {
                if (fireEvent && !new io.papermc.paper.event.entity.EntityToggleSitEvent(this.getBukkitEntity(), value).callEvent()) return;
                // Paper end - Add EntityToggleSitEvent
        """);
        source.replace("Fox/spitOutItem(ItemStack)/call addFreshEntity", """
                    this.spawnAtLocation((ServerLevel) this.level(), thrownItem); // Paper - Call EntityDropItemEvent
        """);
        source.replace("Fox/dropItemStack(ItemStack)/call addFreshEntity", """
                this.spawnAtLocation((ServerLevel) this.level(), itemEntity); // Paper - Call EntityDropItemEvent
        """);
        source.replace("Fox/pickUpItem(ServerLevel, ItemEntity)/call canHoldItem", """
                if (!org.bukkit.craftbukkit.event.CraftEventFactory.callEntityPickupItemEvent(this, entity, itemStack.getCount() - 1, !this.canHoldItem(itemStack)).isCancelled()) { // CraftBukkit - call EntityPickupItemEvent
                    itemStack = entity.getItem(); // CraftBukkit - update item after event
        """);
        source.replace("Fox/pickUpItem(ServerLevel, ItemEntity)/call discard", """
                    entity.discard(org.bukkit.event.entity.EntityRemoveEvent.Cause.PICKUP); // CraftBukkit - add Bukkit remove cause
        """);
        source.replace("Fox/setTarget(LivingEntity)/target", """
            public boolean setTarget(final @Nullable LivingEntity target, org.bukkit.event.entity.EntityTargetEvent.@Nullable TargetReason reason) { // CraftBukkit
        """);
        source.replace("Fox/setTarget(LivingEntity)/call setTarget", "        return super.setTarget(target, reason); // CraftBukkit\n");
        source.replace("Fox/dropAllDeathLoot(ServerLevel, DamageSource)/level", """
            // Paper start - Fix MC-153010 (dropCustomDeathLoot is only called when shouldDropLoot = true)
            protected boolean guaranteedToDropUndamaged(final net.minecraft.world.entity.EquipmentSlot slot) {
                return slot == EquipmentSlot.MAINHAND;
            }

            protected void dropAllDeathLootDisabled(final ServerLevel level, final DamageSource source) {
                // Paper end
        """);
        if (source.version().equals("26.3")) {
            source.insert("before Fox/FoxBreedGoal/breed()/not_equal_to [4/4]", """
                            // CraftBukkit start - call EntityBreedEvent
                            offspring.setAge(-24000);
                            offspring.snapTo(this.animal.getX(), this.animal.getY(), this.animal.getZ(), 0.0F, 0.0F);
                            int experience = this.animal.getRandom().nextInt(7) + 1;
                            org.bukkit.event.entity.EntityBreedEvent entityBreedEvent = org.bukkit.craftbukkit.event.CraftEventFactory.callEntityBreedEvent(offspring, this.animal, this.partner, loveCause, this.animal.breedItem, experience);
                            if (entityBreedEvent.isCancelled()) {
                                this.animal.resetLove();
                                this.partner.resetLove();
                                return;
                            }
                            experience = entityBreedEvent.getExperience();
                            // CraftBukkit end - call EntityBreedEvent

            """);
            source.replace("before Fox/FoxBreedGoal/breed()/call setAge [3/3]", "after Fox/FoxBreedGoal/breed()/call addFreshEntityWithPassengers", """
                            this.level.addFreshEntityWithPassengers(offspring, org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason.BREEDING); // CraftBukkit - added SpawnReason
            """);
        } else {
            source.insert("before Fox/FoxBreedGoal/breed()/not_equal_to [4/4]", """
                            // CraftBukkit start - call EntityBreedEvent
                            offspring.setAge(AgeableMob.BABY_START_AGE);
                            offspring.snapTo(this.animal.getX(), this.animal.getY(), this.animal.getZ(), 0.0F, 0.0F);
                            int experience = this.animal.getRandom().nextInt(7) + 1;
                            org.bukkit.event.entity.EntityBreedEvent entityBreedEvent = org.bukkit.craftbukkit.event.CraftEventFactory.callEntityBreedEvent(offspring, this.animal, this.partner, loveCause, this.animal.breedItem, experience);
                            if (entityBreedEvent.isCancelled()) {
                                this.animal.resetLove();
                                this.partner.resetLove();
                                return;
                            }
                            experience = entityBreedEvent.getExperience();
                            // CraftBukkit end - call EntityBreedEvent

            """);
            source.replace("before Fox/FoxBreedGoal/breed()/use AgeableMob", "after Fox/FoxBreedGoal/breed()/call addFreshEntityWithPassengers", """
                            this.level.addFreshEntityWithPassengers(offspring, org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason.BREEDING); // CraftBukkit - added SpawnReason
            """);
        }
        source.replace("Fox/FoxBreedGoal/breed()/call get", """
                        if (experience > 0 && this.level.getGameRules().get(GameRules.MOB_DROPS)) { // Paper - call EntityBreedEvent
        """);
        source.replace("Fox/FoxBreedGoal/breed()/call nextInt", """
                                    new ExperienceOrb(this.level, this.animal.position(), net.minecraft.world.phys.Vec3.ZERO, experience, org.bukkit.entity.ExperienceOrb.SpawnReason.BREED, loveCause, offspring) // Paper - call EntityBreedEvent, add spawn context
        """);
        source.insert("before Fox/FoxEatBerriesGoal/pickSweetBerries(BlockState)/call nextInt", """
                    if (!org.bukkit.craftbukkit.event.CraftEventFactory.callEntityChangeBlockEvent(Fox.this, this.blockPos, state.setValue(SweetBerryBushBlock.AGE, 1))) return; // CraftBukkit - call EntityChangeBlockEvent
        """);
    }
}
