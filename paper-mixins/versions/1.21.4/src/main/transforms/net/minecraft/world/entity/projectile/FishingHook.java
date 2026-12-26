package io.papermc.paper.transforms.net.minecraft.world.entity.projectile;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class FishingHook implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before FishingHook/<init>(EntityType<? extends FishingHook>, Level, int, int)", """
            // CraftBukkit start - Extra variables to enable modification of fishing wait time, values are minecraft defaults
            public int minWaitTime = 100;
            public int maxWaitTime = 600;
            public int minLureTime = 20;
            public int maxLureTime = 80;
            public float minLureAngle = 0.0F;
            public float maxLureAngle = 360.0F;
            public boolean applyLure = true;
            public boolean rainInfluenced = true;
            public boolean skyInfluenced = true;
            // CraftBukkit end

        """);
        source.insert("tail FishingHook/<init>(EntityType<? extends FishingHook>, Level, int, int)", """
                // Paper start - Configurable fishing time ranges
                this.minWaitTime = level.paperConfig().fishingTimeRange.minimum;
                this.maxWaitTime = level.paperConfig().fishingTimeRange.maximum;
                // Paper end - Configurable fishing time ranges
        """);
        source.replace("head FishingHook/tick()/block [2/25]", "before FishingHook/tick()/call shouldStopFishing", """
                    this.discard(org.bukkit.event.entity.EntityRemoveEvent.Cause.DESPAWN); // CraftBukkit - add Bukkit remove cause
        """);
        source.replace("after FishingHook/tick()/greater_than_equal", "after FishingHook/tick()/use this [8/47]", """
                            this.discard(org.bukkit.event.entity.EntityRemoveEvent.Cause.DESPAWN); // CraftBukkit - add Bukkit remove cause
        """);
        source.replace("FishingHook/shouldStopFishing(Player)/call discard", """
                    this.discard(org.bukkit.event.entity.EntityRemoveEvent.Cause.DESPAWN); // CraftBukkit - add Bukkit remove cause
        """);
        source.replace("before FishingHook/checkCollision()/expression_statement", "tail FishingHook/checkCollision()", """
                this.preHitTargetOrDeflectSelf(hitResultOnMoveVector);
        """);
        source.replace("FishingHook/catchingFish(BlockPos)/call isRainingAt", """
                if (this.rainInfluenced && this.random.nextFloat() < 0.25F && this.level().isRainingAt(blockPos)) { // CraftBukkit
        """);
        source.replace("FishingHook/catchingFish(BlockPos)/call canSeeSky", """
                if (this.skyInfluenced && this.random.nextFloat() < 0.5F && !this.level().canSeeSky(blockPos)) { // CraftBukkit
        """);
        source.insert("tail FishingHook/catchingFish(BlockPos)/block [5/18]", """
                        // CraftBukkit start
                        org.bukkit.event.player.PlayerFishEvent playerFishEvent = new org.bukkit.event.player.PlayerFishEvent((org.bukkit.entity.Player) this.getPlayerOwner().getBukkitEntity(), null, (org.bukkit.entity.FishHook) this.getBukkitEntity(), org.bukkit.event.player.PlayerFishEvent.State.FAILED_ATTEMPT);
                        this.level().getCraftServer().getPluginManager().callEvent(playerFishEvent);
                        // CraftBukkit end
        """);
        source.insert("before FishingHook/catchingFish(BlockPos)/call playSound", """
                        // CraftBukkit start
                        org.bukkit.event.player.PlayerFishEvent playerFishEvent = new org.bukkit.event.player.PlayerFishEvent((org.bukkit.entity.Player) this.getPlayerOwner().getBukkitEntity(), null, (org.bukkit.entity.FishHook) this.getBukkitEntity(), org.bukkit.event.player.PlayerFishEvent.State.BITE);
                        this.level().getCraftServer().getPluginManager().callEvent(playerFishEvent);
                        if (playerFishEvent.isCancelled()) {
                            return;
                        }
                        // CraftBukkit end
        """);
        source.replace("head FishingHook/catchingFish(BlockPos)/block [17/18]", "tail FishingHook/catchingFish(BlockPos)/block [17/18]", """
                        // CraftBukkit start - logic to modify fishing wait time, lure time, and lure angle
                        this.fishAngle = Mth.nextFloat(this.random, this.minLureAngle, this.maxLureAngle);
                        this.timeUntilHooked = Mth.nextInt(this.random, this.minLureTime, this.maxLureTime);
                        // CraftBukkit end
                        // Paper start - Add missing fishing event state
                        if (this.getPlayerOwner() != null) {
                            org.bukkit.event.player.PlayerFishEvent playerFishEvent = new org.bukkit.event.player.PlayerFishEvent((org.bukkit.entity.Player) this.getPlayerOwner().getBukkitEntity(), null, (org.bukkit.entity.FishHook) this.getBukkitEntity(), org.bukkit.event.player.PlayerFishEvent.State.LURED);
                            if (!playerFishEvent.callEvent()) {
                                this.timeUntilHooked = 0;
                                return;
                            }
                        }
                        // Paper end - Add missing fishing event state
        """);
        source.replace("head FishingHook/catchingFish(BlockPos)/block [18/18]", "after FishingHook/catchingFish(BlockPos)/access lureSpeed", """
                    // CraftBukkit start - logic to modify fishing wait time
                    this.resetTimeUntilLured(); // Paper - more projectile api - extract time until lured reset logic
                    // CraftBukkit end
        """);
        source.insert("before FishingHook/calculateOpenWater(BlockPos)", """
            // Paper start - more projectile api - extract time until lured reset logic
            public void resetTimeUntilLured() {
                this.timeUntilLured = Mth.nextInt(this.random, this.minWaitTime, this.maxWaitTime);
                this.timeUntilLured -= (this.applyLure) ? (this.lureSpeed >= this.maxWaitTime ? this.timeUntilLured - 1 : this.lureSpeed ) : 0; // Paper - Fix Lure infinite loop
            }
            // Paper end - more projectile api - extract time until lured reset logic

        """);
        source.insert("before FishingHook/retrieve(ItemStack)", """

            // Paper start - Add hand parameter to PlayerFishEvent
            @Deprecated
            @io.papermc.paper.annotation.DoNotUse
        """);
        source.insert("head FishingHook/retrieve(ItemStack)", """
                return this.retrieve(net.minecraft.world.InteractionHand.MAIN_HAND, stack);
            }

            public int retrieve(net.minecraft.world.InteractionHand hand, ItemStack stack) {
                // Paper end - Add hand parameter to PlayerFishEvent
        """);
        source.insert("before FishingHook/retrieve(ItemStack)/call pullEntity", """
                        // CraftBukkit start
                        org.bukkit.event.player.PlayerFishEvent playerFishEvent = new org.bukkit.event.player.PlayerFishEvent((org.bukkit.entity.Player) playerOwner.getBukkitEntity(), this.hookedIn.getBukkitEntity(), (org.bukkit.entity.FishHook) this.getBukkitEntity(), org.bukkit.craftbukkit.CraftEquipmentSlot.getHand(hand), org.bukkit.event.player.PlayerFishEvent.State.CAUGHT_ENTITY); // Paper - Add hand parameter to PlayerFishEvent
                        this.level().getCraftServer().getPluginManager().callEvent(playerFishEvent);

                        if (playerFishEvent.isCancelled()) {
                            return 0;
                        }
                        if (this.hookedIn != null) { // Paper - re-check to see if there is a hooked entity
                        // CraftBukkit end
        """);
        source.insert("before FishingHook/retrieve(ItemStack)/greater_than", """
                        } // Paper - re-check to see if there is a hooked entity
        """);
        source.insert("before FishingHook/retrieve(ItemStack)/d", """
                            // CraftBukkit start
                            org.bukkit.event.player.PlayerFishEvent playerFishEvent = new org.bukkit.event.player.PlayerFishEvent((org.bukkit.entity.Player) playerOwner.getBukkitEntity(), itemEntity.getBukkitEntity(), (org.bukkit.entity.FishHook) this.getBukkitEntity(), org.bukkit.craftbukkit.CraftEquipmentSlot.getHand(hand), org.bukkit.event.player.PlayerFishEvent.State.CAUGHT_FISH); // Paper - itemEntity may be null // Paper - Add hand parameter to PlayerFishEvent
                            playerFishEvent.setExpToDrop(this.random.nextInt(6) + 1);
                            this.level().getCraftServer().getPluginManager().callEvent(playerFishEvent);

                            if (playerFishEvent.isCancelled()) {
                                return 0;
                            }
                            // CraftBukkit end
        """);
        source.replace("before FishingHook/retrieve(ItemStack)/call level [7/8]", "before FishingHook/retrieve(ItemStack)/call is", """
                            // CraftBukkit start - this.random.nextInt(6) + 1 -> playerFishEvent.getExpToDrop()
                            if (playerFishEvent.getExpToDrop() > 0) {
                                playerOwner.level()
                                    .addFreshEntity(
                                        new ExperienceOrb(
                                            playerOwner.level(), playerOwner.getX(), playerOwner.getY() + 0.5, playerOwner.getZ() + 0.5, playerFishEvent.getExpToDrop(), org.bukkit.entity.ExperienceOrb.SpawnReason.FISHING, this.getPlayerOwner(), this // Paper
                                        )
                                    );
                            }
                            // CraftBukkit end

        """);
        source.insert("after FishingHook/retrieve(ItemStack)/call onGround", """
                        // CraftBukkit start
                        org.bukkit.event.player.PlayerFishEvent playerFishEvent = new org.bukkit.event.player.PlayerFishEvent((org.bukkit.entity.Player) playerOwner.getBukkitEntity(), null, (org.bukkit.entity.FishHook) this.getBukkitEntity(), org.bukkit.craftbukkit.CraftEquipmentSlot.getHand(hand), org.bukkit.event.player.PlayerFishEvent.State.IN_GROUND); // Paper - Add hand parameter to PlayerFishEvent
                        this.level().getCraftServer().getPluginManager().callEvent(playerFishEvent);

                        if (playerFishEvent.isCancelled()) {
                            return 0;
                        }
                        // CraftBukkit end
        """);
        source.insert("after FishingHook/retrieve(ItemStack)/if [4/4]", """
                    // CraftBukkit start
                    if (i == 0) {
                        org.bukkit.event.player.PlayerFishEvent playerFishEvent = new org.bukkit.event.player.PlayerFishEvent((org.bukkit.entity.Player) playerOwner.getBukkitEntity(), null, (org.bukkit.entity.FishHook) this.getBukkitEntity(), org.bukkit.craftbukkit.CraftEquipmentSlot.getHand(hand), org.bukkit.event.player.PlayerFishEvent.State.REEL_IN); // Paper - Add hand parameter to PlayerFishEvent
                        this.level().getCraftServer().getPluginManager().callEvent(playerFishEvent);
                        if (playerFishEvent.isCancelled()) {
                            return 0;
                        }
                    }
                    // CraftBukkit end
        """);
        source.replace("FishingHook/retrieve(ItemStack)/call discard", """
                    this.discard(org.bukkit.event.entity.EntityRemoveEvent.Cause.DESPAWN); // CraftBukkit - add Bukkit remove cause
        """);
        source.insert("head FishingHook/remove(Entity.RemovalReason)/block", """
                // CraftBukkit start - add Bukkit remove cause
                this.remove(reason, null);
            }

            @Override
            public void remove(Entity.RemovalReason reason, org.bukkit.event.entity.EntityRemoveEvent.Cause cause) {
                // CraftBukkit end
        """);
        source.replace("before FishingHook/remove(Entity.RemovalReason)/use super", "tail FishingHook/remove(Entity.RemovalReason)", """
                super.remove(reason, cause); // CraftBukkit - add Bukkit remove cause
        """);
        source.replace("FishingHook/recreateFromPacket(ClientboundAddEntityPacket)/call discard", """
                    this.discard(null); // CraftBukkit - add Bukkit remove cause
        """);
    }
}
