package io.papermc.paper.transforms.net.minecraft.world.entity;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Mob implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after Mob/goalSelector", """
            @Nullable public net.minecraft.world.entity.ai.goal.FloatGoal goalFloat; // Paper
        """);
        source.insert("before Mob/getMoveControl()", """
            // Paper start
            @Override
            public void inactiveTick() {
                super.inactiveTick();
                if (this.goalSelector.inactiveTick()) {
                    this.goalSelector.tick();
                }
                if (this.targetSelector.inactiveTick()) {
                    this.targetSelector.tick();
                }
            }
            // Paper end

        """);
        source.insert("before Mob/setTarget(LivingEntity)", """
            public org.bukkit.craftbukkit.entity.CraftMob getBukkitMob() { return (org.bukkit.craftbukkit.entity.CraftMob) super.getBukkitEntity(); } // Paper
        """);
        source.insert("after Mob/aiStep()/call isEmpty", """
                            // Paper Start
                            if (!entityitem.canMobPickup) {
                                continue;
                            }
                            // Paper End
        """);
        source.replace("Mob/checkDespawn()/entityhuman", """
                    // Paper start - optimise checkDespawn
                    Player entityhuman = this.level.findNearbyPlayer(this, level.paperConfig.hardDespawnDistances.getInt(this.getType().getCategory()) + 1, EntitySelector.affectsSpawning); // Paper
                    if (entityhuman == null) {
                        entityhuman = ((ServerLevel)this.level).playersAffectingSpawning.isEmpty() ? null : ((ServerLevel)this.level).playersAffectingSpawning.get(0);
                    }
                    // Paper end - optimise checkDespawn
        """);
        source.replace("after Mob/checkDespawn()/d0", "after Mob/checkDespawn()/i", """
                        int i = this.level.paperConfig.hardDespawnDistances.getInt(this.getType().getCategory()); // Paper - custom despawn distances
        """);
        source.replace("Mob/checkDespawn()/k", """
                        int k = this.level.paperConfig.softDespawnDistances.getInt(this.getType().getCategory()); // Paper - custom despawn distances
        """);
        //? if >= 1.18.2 {
        source.replace("Mob/serverAiStep()/return", """
                if (!this.aware) { // Paper start - Allow nerfed mobs to jump, float and take water damage
                    if (goalFloat != null) {
                        if (goalFloat.canUse()) goalFloat.tick();
                        this.getJumpControl().tick();
                    }
                    if (this.isSensitiveToWater() && isInWaterRainOrBubble()) {
                        hurt(DamageSource.DROWN, 1.0F);
                    }
                    return;
                }
                // Paper end
        """);
        //?} else {
        /*source.replace("Mob/serverAiStep()/if", """
                if (!this.aware) { // Paper start - Allow nerfed mobs to jump, float and take water damage
                    if (goalFloat != null) {
                        if (goalFloat.canUse()) goalFloat.tick();
                        this.getJumpControl().tick();
                    }
                    if ((this instanceof net.minecraft.world.entity.monster.Blaze || this instanceof net.minecraft.world.entity.monster.EnderMan) && isInWaterRainOrBubble()) {
                        hurt(DamageSource.DROWN, 1.0F);
                    }
                    return;
                }
                // Paper end
        """);
        *///?}
        source.insert("before Mob/dropCustomDeathLoot(DamageSource, int, boolean)/call setItemSlot", """
                        if (this.clearEquipmentSlots) { // Paper
        """);
        source.insert("after Mob/dropCustomDeathLoot(DamageSource, int, boolean)/call setItemSlot", """
                        // Paper start
                        } else {
                            this.clearedEquipmentSlots.add(enumitemslot);
                        }
                        // Paper end
        """);
        source.replace("before Mob/interact(Player, InteractionHand)/call isCancelled", "before Mob/interact(Player, InteractionHand)/call send", """
                    // Paper start - drop leash variable
                    org.bukkit.event.player.PlayerUnleashEntityEvent event = CraftEventFactory.callPlayerUnleashEntityEvent(this, player, !player.getAbilities().instabuild);
                    if (event.isCancelled()) {
                        // Paper end
        """);
        source.replace("Mob/interact(Player, InteractionHand)/call dropLeash", """
                    this.dropLeash(true, event.isDropLeash()); // Paper - drop leash variable
        """);
        source.replace("after Mob/tickLeash()/conditional_or", "after Mob/tickLeash()/call dropLeash", """
                        // Paper start - drop leash variable
                        EntityUnleashEvent event = new EntityUnleashEvent(this.getBukkitEntity(), (!this.isAlive()) ? UnleashReason.PLAYER_UNLEASH : UnleashReason.HOLDER_GONE, true);
                        this.level.getCraftServer().getPluginManager().callEvent(event); // CraftBukkit
                        this.dropLeash(true, event.isDropLeash());
                        // Paper end
        """);
        source.replace("after Mob/startRiding(Entity, boolean)/parenthesized", "after Mob/startRiding(Entity, boolean)/call dropLeash", """
                    // Paper start - drop leash variable
                    EntityUnleashEvent event = new EntityUnleashEvent(this.getBukkitEntity(), UnleashReason.UNKNOWN, true);
                    if (!event.callEvent()) { return flag1; }
                    this.dropLeash(true, event.isDropLeash());
                    // Paper end
        """);
        //? if < 1.18.2 {
        /*source.insert("after Mob/restoreLeashFromSave()/greater_than", """
                        this.forceDrops = true; // Paper
        """);
        source.insert("before Mob/restoreLeashFromSave()/assignment", """
                        this.forceDrops = false; // Paper
        """);
        *///?}
        source.replace("Mob/doHurtTarget(Entity)/call sin", """
                        ((LivingEntity) target).knockback((double) (f1 * 0.5F), (double) Mth.sin(this.getYRot() * 0.017453292F), (double) (-Mth.cos(this.getYRot() * 0.017453292F)), this); // Paper
        """);
        source.replace("before Mob/removeAfterChangingDimensions()/call callEvent", "before Mob/removeAfterChangingDimensions()/itemstack", """
                // Paper start - drop leash variable
                EntityUnleashEvent event = new EntityUnleashEvent(this.getBukkitEntity(), UnleashReason.UNKNOWN, false);
                this.level.getCraftServer().getPluginManager().callEvent(event); // CraftBukkit
                this.dropLeash(true, event.isDropLeash());
                // Paper end
        """);
    }
}
