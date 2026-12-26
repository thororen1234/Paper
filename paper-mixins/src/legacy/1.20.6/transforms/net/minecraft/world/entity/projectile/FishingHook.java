package io.papermc.paper.transforms.net.minecraft.world.entity.projectile;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class FishingHook implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("tail FishingHook/<init>(EntityType<? extends FishingHook>, Level, int, int)", """
                // Paper start - Configurable fishing time ranges
                minWaitTime = world.paperConfig().fishingTimeRange.minimum;
                maxWaitTime = world.paperConfig().fishingTimeRange.maximum;
                // Paper end - Configurable fishing time ranges
        """);
        source.insert("tail FishingHook/catchingFish(BlockPos)/block [19/20]", """
                            // Paper start - Add missing fishing event state
                            if (this.getPlayerOwner() != null) {
                                PlayerFishEvent playerFishEvent = new PlayerFishEvent((Player) this.getPlayerOwner().getBukkitEntity(), null, (FishHook) this.getBukkitEntity(), PlayerFishEvent.State.LURED);
                                if (!playerFishEvent.callEvent()) {
                                    this.timeUntilHooked = 0;
                                    return;
                                }
                            }
                            // Paper end - Add missing fishing event state
        """);
        source.replace("before FishingHook/catchingFish(BlockPos)/access minWaitTime", "after FishingHook/catchingFish(BlockPos)/conditional_expression",
        //? if >= 1.21.1 {
            """
                        this.resetTimeUntilLured(); // Paper - more projectile api - extract time until lured reset logic
        """);
        //?} else {
        /*    """
                        resetTimeUntilLured(); // Paper - more projectile api - extract time until lured reset logic
        """);
        *///?}
        source.insert("after FishingHook/catchingFish(BlockPos)",
        //? if >= 1.21.1 {
            """
            // Paper start - more projectile api - extract time until lured reset logic
            public void resetTimeUntilLured() {
                this.timeUntilLured = Mth.nextInt(this.random, this.minWaitTime, this.maxWaitTime);
                this.timeUntilLured -= (this.applyLure) ? (this.lureSpeed >= this.maxWaitTime ? this.timeUntilLured - 1 : this.lureSpeed ) : 0; // Paper - Fix Lure infinite loop
            }
            // Paper end - more projectile api - extract time until lured reset logic
        """);
        //?} else {
        /*    """
            // Paper start - more projectile api - extract time until lured reset logic
            public void resetTimeUntilLured() {
                this.timeUntilLured = Mth.nextInt(this.random, this.minWaitTime, this.maxWaitTime);
                this.timeUntilLured -= (this.applyLure) ? (this.lureSpeed * 20 * 5 >= this.maxWaitTime ? this.timeUntilLured - 1 : this.lureSpeed * 20 * 5) : 0; // Paper - Fix Lure infinite loop
            }
            // Paper end - more projectile api - extract time until lured reset logic
        """);
        *///?}
        source.insert("before FishingHook/retrieve(ItemStack)", """
            // Paper start - Add hand parameter to PlayerFishEvent
            @Deprecated
            @io.papermc.paper.annotation.DoNotUse
        """);
        source.insert("head FishingHook/retrieve(ItemStack)", """
                return this.retrieve(net.minecraft.world.InteractionHand.MAIN_HAND, usedItem);
            }

            public int retrieve(net.minecraft.world.InteractionHand hand, ItemStack usedItem) {
                // Paper end - Add hand parameter to PlayerFishEvent
        """);
        source.replace("FishingHook/retrieve(ItemStack)/access CAUGHT_ENTITY", """
                        PlayerFishEvent playerFishEvent = new PlayerFishEvent((Player) entityhuman.getBukkitEntity(), this.hookedIn.getBukkitEntity(), (FishHook) this.getBukkitEntity(), org.bukkit.craftbukkit.CraftEquipmentSlot.getHand(hand), PlayerFishEvent.State.CAUGHT_ENTITY); // Paper - Add hand parameter to PlayerFishEvent
        """);
        source.insert("after FishingHook/retrieve(ItemStack)/if [3/11]", """
                        if (this.hookedIn != null) { // Paper - re-check to see if there is a hooked entity
        """);
        source.insert("after FishingHook/retrieve(ItemStack)/instance_of", """
                        } // Paper - re-check to see if there is a hooked entity
        """);
        source.replace("after FishingHook/retrieve(ItemStack)/call next", "after FishingHook/retrieve(ItemStack)/entityitem", """
                            // Paper start - new ItemEntity would throw if for whatever reason (mostly shitty datapacks) the itemstack1 turns out to be empty
                            // if the item stack is empty we instead just have our entityitem as null
                            ItemEntity entityitem = null;
                            if (!itemstack1.isEmpty()) {
                                entityitem = new ItemEntity(this.level(), this.getX(), this.getY(), this.getZ(), itemstack1);
                            }
                            // Paper end
        """);
        source.replace("before FishingHook/retrieve(ItemStack)/access CAUGHT_FISH", "before FishingHook/retrieve(ItemStack)/call nextInt", """
                            PlayerFishEvent playerFishEvent = new PlayerFishEvent((Player) entityhuman.getBukkitEntity(), entityitem != null ? entityitem.getBukkitEntity() : null, (FishHook) this.getBukkitEntity(), org.bukkit.craftbukkit.CraftEquipmentSlot.getHand(hand), PlayerFishEvent.State.CAUGHT_FISH); // Paper - entityitem may be null // Paper - Add hand parameter to PlayerFishEvent
        """);
        source.replace("before FishingHook/retrieve(ItemStack)/multiply", "after FishingHook/retrieve(ItemStack)/call level [8/11]", """
                            // Paper start - entity item can be null, so we need to check against this
                            if (entityitem != null) {
                                entityitem.setDeltaMovement(d0 * 0.1D, d1 * 0.1D + Math.sqrt(Math.sqrt(d0 * d0 + d1 * d1 + d2 * d2)) * 0.08D, d2 * 0.1D);
                                this.level().addFreshEntity(entityitem);
                            }
                            // Paper end
        """);
        source.replace("FishingHook/retrieve(ItemStack)/new ExperienceOrb", """
                                entityhuman.level().addFreshEntity(new ExperienceOrb(entityhuman.level(), entityhuman.getX(), entityhuman.getY() + 0.5D, entityhuman.getZ() + 0.5D, playerFishEvent.getExpToDrop(), org.bukkit.entity.ExperienceOrb.SpawnReason.FISHING, this.getPlayerOwner(), this)); // Paper
        """);
        source.replace("FishingHook/retrieve(ItemStack)/access IN_GROUND", """
                        PlayerFishEvent playerFishEvent = new PlayerFishEvent((Player) entityhuman.getBukkitEntity(), null, (FishHook) this.getBukkitEntity(), org.bukkit.craftbukkit.CraftEquipmentSlot.getHand(hand), PlayerFishEvent.State.IN_GROUND); // Paper - Add hand parameter to PlayerFishEvent
        """);
        source.replace("after FishingHook/retrieve(ItemStack)/equal_to", "after FishingHook/retrieve(ItemStack)/access REEL_IN", """
                        PlayerFishEvent playerFishEvent = new PlayerFishEvent((Player) entityhuman.getBukkitEntity(), null, (FishHook) this.getBukkitEntity(), org.bukkit.craftbukkit.CraftEquipmentSlot.getHand(hand), PlayerFishEvent.State.REEL_IN); // Paper - Add hand parameter to PlayerFishEvent
        """);
    }
}
