package io.papermc.paper.transforms.net.minecraft.world.entity.animal;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Fox implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("Fox/readAdditionalSaveData(CompoundTag)/call setSitting", """
                this.setSitting(compound.getBoolean("Sitting"), false); // Paper - Add EntityToggleSitEvent
        """);
        source.insert("head Fox/setSitting(boolean)", """
                // Paper start - Add EntityToggleSitEvent
                this.setSitting(sitting, true);
            }
            public void setSitting(boolean sitting, boolean fireEvent) {
                if (fireEvent && !new io.papermc.paper.event.entity.EntityToggleSitEvent(this.getBukkitEntity(), sitting).callEvent()) return;
                // Paper end - Add EntityToggleSitEvent
        """);
        source.replace("Fox/spitOutItem(ItemStack)/call addFreshEntity", """
                    this.spawnAtLocation((net.minecraft.server.level.ServerLevel) this.level(), itemEntity); // Paper - Call EntityDropItemEvent
        """);
        source.replace("before Fox/dropItemStack(ItemStack)/use itemEntity", "tail Fox/dropItemStack(ItemStack)", """
                this.spawnAtLocation((net.minecraft.server.level.ServerLevel) this.level(), itemEntity); // Paper - Call EntityDropItemEvent
        """);
        source.replace("Fox/pickUpItem(ServerLevel, ItemEntity)/call canHoldItem", """
                if (!org.bukkit.craftbukkit.event.CraftEventFactory.callEntityPickupItemEvent(this, entity, item.getCount() - 1, !this.canHoldItem(item)).isCancelled()) { // CraftBukkit - call EntityPickupItemEvent
                    item = entity.getItem(); // CraftBukkit - update item after event
        """);
        source.replace("Fox/pickUpItem(ServerLevel, ItemEntity)/call discard", """
                    entity.discard(org.bukkit.event.entity.EntityRemoveEvent.Cause.PICKUP); // CraftBukkit - add Bukkit remove cause
        """);
        source.insert("before Fox/dropAllDeathLoot(ServerLevel, DamageSource)", """
            // Paper start - handle the bitten item separately like vanilla
            @Override
            protected boolean shouldSkipLoot(EquipmentSlot slot) {
                return slot == EquipmentSlot.MAINHAND;
            }
            // Paper end

        """);
        source.replace("head Fox/dropAllDeathLoot(ServerLevel, DamageSource)", "after Fox/dropAllDeathLoot(ServerLevel, DamageSource)/level", """
            // Paper start - Cancellable death event
            protected org.bukkit.event.entity.EntityDeathEvent dropAllDeathLoot(ServerLevel level, DamageSource damageSource) {
        """);
        source.replace("before Fox/dropAllDeathLoot(ServerLevel, DamageSource)/if", "after Fox/dropAllDeathLoot(ServerLevel, DamageSource)/call isEmpty", """
                boolean releaseMouth = false;
                if (!itemBySlot.isEmpty() && level.getGameRules().getBoolean(GameRules.RULE_DOMOBLOOT)) { // Fix MC-153010
        """);
        source.insert("before Fox/dropAllDeathLoot(ServerLevel, DamageSource)/access EMPTY", """
                    releaseMouth = true;
                }

                org.bukkit.event.entity.EntityDeathEvent deathEvent = super.dropAllDeathLoot(level, damageSource);
                // Below is code to drop
                if (deathEvent == null || deathEvent.isCancelled()) return deathEvent;

                if (releaseMouth) {
                    // Paper end
        """);
        source.replace("before Fox/dropAllDeathLoot(ServerLevel, DamageSource)/use super", "tail Fox/dropAllDeathLoot(ServerLevel, DamageSource)", """
                return deathEvent; // Paper - Cancellable death event
        """);
        source.insert("after Fox/FoxBreedGoal/breed()/if [3/5]", """
                        // CraftBukkit start - call EntityBreedEvent
                        fox.setAge(-24000);
                        fox.moveTo(this.animal.getX(), this.animal.getY(), this.animal.getZ(), 0.0F, 0.0F);
                        int experience = this.animal.getRandom().nextInt(7) + 1;
                        org.bukkit.event.entity.EntityBreedEvent entityBreedEvent = org.bukkit.craftbukkit.event.CraftEventFactory.callEntityBreedEvent(fox, this.animal, this.partner, loveCause, this.animal.breedItem, experience);
                        if (entityBreedEvent.isCancelled()) return;
                        experience = entityBreedEvent.getExperience();
                        // CraftBukkit end
        """);
        source.replace("before Fox/FoxBreedGoal/breed()/use fox [5/7]", "after Fox/FoxBreedGoal/breed()/call addFreshEntityWithPassengers", """
                        serverLevel.addFreshEntityWithPassengers(fox, org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason.BREEDING); // CraftBukkit - added SpawnReason
        """);
        source.replace("Fox/FoxBreedGoal/breed()/call addFreshEntity", """
                            // CraftBukkit start - use event experience
                            if (experience > 0) {
                                this.level
                                    .addFreshEntity(
                                        new ExperienceOrb(this.level, this.animal.getX(), this.animal.getY(), this.animal.getZ(), experience, org.bukkit.entity.ExperienceOrb.SpawnReason.BREED, loveCause, fox) // Paper
                                    );
                            }
                            // CraftBukkit end
        """);
        source.insert("before Fox/FoxEatBerriesGoal/pickSweetBerries(BlockState)/i", """
                    if (!org.bukkit.craftbukkit.event.CraftEventFactory.callEntityChangeBlockEvent(Fox.this, this.blockPos, state.setValue(SweetBerryBushBlock.AGE, 1))) return; // CraftBukkit - call EntityChangeBlockEvent
        """);
    }
}
