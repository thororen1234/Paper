package io.papermc.paper.transforms.net.minecraft.world.entity.animal;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Fox implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace(
            //? if >= 1.21.3 {
            "Fox/readAdditionalSaveData(CompoundTag)/call setSitting",
            //?} else {
            /*"after Fox/readAdditionalSaveData(CompoundTag)/call byName", "after Fox/readAdditionalSaveData(CompoundTag)/call setSitting",
            *///?}
            """
                this.setSitting(nbt.getBoolean("Sitting"), false); // Paper - Add EntityToggleSitEvent
        """);
        source.insert("head Fox/setSitting(boolean)", """
                // Paper start - Add EntityToggleSitEvent
                this.setSitting(sitting, true);
            }
            public void setSitting(boolean sitting, boolean fireEvent) {
                if (fireEvent && !new io.papermc.paper.event.entity.EntityToggleSitEvent(this.getBukkitEntity(), sitting).callEvent()) return;
                // Paper end - Add EntityToggleSitEvent
        """);
        //? if >= 1.21.3 {
        source.replace("Fox/spitOutItem(ItemStack)/call addFreshEntity", """
                    this.spawnAtLocation((net.minecraft.server.level.ServerLevel) this.level(), entityitem); // Paper - Call EntityDropItemEvent
        """);
        source.replace("before Fox/dropItemStack(ItemStack)/use entityitem", "tail Fox/dropItemStack(ItemStack)", """
                this.spawnAtLocation((net.minecraft.server.level.ServerLevel) this.level(), entityitem); // Paper - Call EntityDropItemEvent
        """);
        //?} else {
        /*source.replace("after Fox/spitOutItem(ItemStack)/float_literal", "after Fox/spitOutItem(ItemStack)/call addFreshEntity", """
                    this.spawnAtLocation(entityitem); // Paper - Call EntityDropItemEvent
        """);
        source.replace("before Fox/dropItemStack(ItemStack)/call addFreshEntity", "tail Fox/dropItemStack(ItemStack)", """
                this.spawnAtLocation(entityitem); // Paper - Call EntityDropItemEvent
        """);
        *///?}
        source.insert("before Fox/dropAllDeathLoot(ServerLevel, DamageSource)", """
            // Paper start - handle the bitten item separately like vanilla
        """);
        source.replace("head Fox/dropAllDeathLoot(ServerLevel, DamageSource)", "after Fox/dropAllDeathLoot(ServerLevel, DamageSource)/world", """
            protected boolean shouldSkipLoot(EquipmentSlot slot) {
                return slot == EquipmentSlot.MAINHAND;
            }
            // Paper end

            @Override
            // Paper start - Cancellable death event
            protected org.bukkit.event.entity.EntityDeathEvent dropAllDeathLoot(ServerLevel world, DamageSource damageSource) {
        """);
        source.replace("before Fox/dropAllDeathLoot(ServerLevel, DamageSource)/if", "after Fox/dropAllDeathLoot(ServerLevel, DamageSource)/call isEmpty",
        //? if >= 1.21.3 {
            """
                boolean releaseMouth = false;
                if (!itemstack.isEmpty() && world.getGameRules().getBoolean(GameRules.RULE_DOMOBLOOT)) { // Fix MC-153010
        """);
        source.insert("before Fox/dropAllDeathLoot(ServerLevel, DamageSource)/access EMPTY",
        //?} else {
        /*    """
                boolean releaseMouth = false;
                if (!itemstack.isEmpty() && this.level().getGameRules().getBoolean(GameRules.RULE_DOMOBLOOT)) { // Fix MC-153010
        """);
        source.insert("before Fox/dropAllDeathLoot(ServerLevel, DamageSource)/call setItemSlot",
        *///?}
            """
                    releaseMouth = true;
                }

                org.bukkit.event.entity.EntityDeathEvent deathEvent = super.dropAllDeathLoot(world, damageSource);

                // Below is code to drop

                if (deathEvent == null || deathEvent.isCancelled()) {
                    return deathEvent;
                }

                if (releaseMouth) {
                    // Paper end - Cancellable death event
        """);
        source.replace(
            //? if >= 1.21.3 {
            "before Fox/dropAllDeathLoot(ServerLevel, DamageSource)/use super", "tail Fox/dropAllDeathLoot(ServerLevel, DamageSource)",
            //?} else {
            /*"before Fox/dropAllDeathLoot(ServerLevel, DamageSource)/call dropAllDeathLoot", "tail Fox/dropAllDeathLoot(ServerLevel, DamageSource)",
            *///?}
            """
                return deathEvent; // Paper - Cancellable death event
        """);
        source.replace(
            //? if >= 1.21.3 {
            "Fox/FoxBreedGoal/breed()/new ExperienceOrb",
            //?} else {
            /*"after Fox/FoxBreedGoal/breed()/greater_than", "after Fox/FoxBreedGoal/breed()/new ExperienceOrb",
            *///?}
            """
                                this.level.addFreshEntity(new ExperienceOrb(this.level, this.animal.getX(), this.animal.getY(), this.animal.getZ(), experience, org.bukkit.entity.ExperienceOrb.SpawnReason.BREED, entityplayer, entityfox)); // Paper
        """);
    }
}
