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
            public float maxFishHookDistance = 32F; // Paper - Add max fishhook distance (default value was 1024.0/2 based in shouldStopFishing method check)
            // CraftBukkit end

        """);
        source.insert("after FishingHook/<init>(EntityType<? extends FishingHook>, Level, int, int)/use lureSpeed", """
                // Paper start - Configurable fishing time ranges
                this.minWaitTime = level.paperConfig().fishingTimeRange.minimum;
                this.maxWaitTime = level.paperConfig().fishingTimeRange.maximum;
                // Paper end - Configurable fishing time ranges
        """);
        source.replace("FishingHook/tick()/call discard [1/2]", """
                    this.discard(org.bukkit.event.entity.EntityRemoveEvent.Cause.DESPAWN); // CraftBukkit - add Bukkit remove cause
        """);
        source.replace("FishingHook/tick()/call discard [2/2]", """
                            this.discard(org.bukkit.event.entity.EntityRemoveEvent.Cause.DESPAWN); // CraftBukkit - add Bukkit remove cause
        """);
        if (source.version().equals("26.3")) {
            source.insert("before FishingHook/tick()/use this [16/48]", """
                                new io.papermc.paper.event.entity.FishHookStateChangeEvent((org.bukkit.entity.FishHook) getBukkitEntity(), org.bukkit.entity.FishHook.HookState.HOOKED_ENTITY).callEvent(); // Paper - Add FishHookStateChangeEvent. #HOOKED_ENTITY
            """);
        } else {
            source.insert("before FishingHook/tick()/use this [15/47]", """
                                new io.papermc.paper.event.entity.FishHookStateChangeEvent((org.bukkit.entity.FishHook) getBukkitEntity(), org.bukkit.entity.FishHook.HookState.HOOKED_ENTITY).callEvent(); // Paper - Add FishHookStateChangeEvent. #HOOKED_ENTITY
            """);
        }
        source.insert("after FishingHook/tick()/call multiply", """
                            new io.papermc.paper.event.entity.FishHookStateChangeEvent((org.bukkit.entity.FishHook) getBukkitEntity(), org.bukkit.entity.FishHook.HookState.BOBBING).callEvent(); // Paper - Add FishHookStateChangeEvent. #BOBBING
        """);
        source.insert("after FishingHook/tick()/call setHookedEntity", """
                                    new io.papermc.paper.event.entity.FishHookStateChangeEvent((org.bukkit.entity.FishHook) getBukkitEntity(), org.bukkit.entity.FishHook.HookState.UNHOOKED).callEvent(); // Paper - Add FishHookStateChangeEvent. #UNHOOKED
        """);
        source.replace("FishingHook/shouldStopFishing(Player)/call distanceToSqr", """
                    if ((mainHandIsFishing || offHandIsFishing) && this.distanceToSqr(owner) <= (this.maxFishHookDistance * this.maxFishHookDistance)) { // Paper - Add max fishhook distance
        """);
        source.replace("FishingHook/shouldStopFishing(Player)/call discard", """
                this.discard(org.bukkit.event.entity.EntityRemoveEvent.Cause.DESPAWN); // CraftBukkit - add Bukkit remove cause
        """);
        source.replace("FishingHook/checkCollision()/call hitTargetOrDeflectSelf", "        this.preHitTargetOrDeflectSelf(hitResult);\n");
        source.replace("FishingHook/catchingFish(BlockPos)/call isRainingAt", """
                if (this.rainInfluenced && this.random.nextFloat() < 0.25F && this.level().isRainingAt(above)) { // CraftBukkit
        """);
        source.replace("FishingHook/catchingFish(BlockPos)/call canSeeSky", """
                if (this.skyInfluenced && this.random.nextFloat() < 0.5F && !this.level().canSeeSky(above)) { // CraftBukkit
        """);
        source.insert("after FishingHook/catchingFish(BlockPos)/call set [1/2]", """
                        // CraftBukkit start
                        org.bukkit.event.player.PlayerFishEvent playerFishEvent = new org.bukkit.event.player.PlayerFishEvent((org.bukkit.entity.Player) this.getPlayerOwner().getBukkitEntity(), null, (org.bukkit.entity.FishHook) this.getBukkitEntity(), org.bukkit.event.player.PlayerFishEvent.State.FAILED_ATTEMPT);
                        playerFishEvent.callEvent();
                        // CraftBukkit end
        """);
        source.insert("before FishingHook/catchingFish(BlockPos)/call playSound", """
                        // CraftBukkit start
                        org.bukkit.event.player.PlayerFishEvent playerFishEvent = new org.bukkit.event.player.PlayerFishEvent((org.bukkit.entity.Player) this.getPlayerOwner().getBukkitEntity(), null, (org.bukkit.entity.FishHook) this.getBukkitEntity(), org.bukkit.event.player.PlayerFishEvent.State.BITE);
                        if (!playerFishEvent.callEvent()) {
                            return;
                        }
                        // CraftBukkit end
        """);
        source.replace("before FishingHook/catchingFish(BlockPos)/call nextFloat [8/8]", "after FishingHook/catchingFish(BlockPos)/call nextInt [3/4]", """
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
        source.replace("before FishingHook/catchingFish(BlockPos)/call nextInt [4/4]", "after FishingHook/catchingFish(BlockPos)/access lureSpeed", """
                    this.resetTimeUntilLured(); // Paper - more projectile api - extract time until lured reset logic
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
            @Deprecated @io.papermc.paper.annotation.DoNotUse
        """);
        source.insert("before FishingHook/retrieve(ItemStack)/call getPlayerOwner", """
                return this.retrieve(rod, net.minecraft.world.InteractionHand.MAIN_HAND);
            }

            public int retrieve(final ItemStack rod, final net.minecraft.world.InteractionHand hand) {
                // Paper end - Add hand parameter to PlayerFishEvent
        """);
        source.insert("before FishingHook/retrieve(ItemStack)/call pullEntity", """
                        // CraftBukkit start
                        org.bukkit.event.player.PlayerFishEvent playerFishEvent = new org.bukkit.event.player.PlayerFishEvent((org.bukkit.entity.Player) owner.getBukkitEntity(), this.hookedIn.getBukkitEntity(), (org.bukkit.entity.FishHook) this.getBukkitEntity(), org.bukkit.craftbukkit.CraftEquipmentSlot.getHand(hand), org.bukkit.event.player.PlayerFishEvent.State.CAUGHT_ENTITY); // Paper - Add hand parameter to PlayerFishEvent
                        if (!playerFishEvent.callEvent()) {
                            return 0;
                        }
                        if (this.hookedIn != null) { // Paper - re-check to see if there is a hooked entity
                        // CraftBukkit end
        """);
        source.insert("before FishingHook/retrieve(ItemStack)/greater_than", "                } // Paper - re-check to see if there is a hooked entity\n");
        source.insert("before FishingHook/retrieve(ItemStack)/xa", """
                            // CraftBukkit start
                            org.bukkit.event.player.PlayerFishEvent playerFishEvent = new org.bukkit.event.player.PlayerFishEvent((org.bukkit.entity.Player) owner.getBukkitEntity(), entity.getBukkitEntity(), (org.bukkit.entity.FishHook) this.getBukkitEntity(), org.bukkit.craftbukkit.CraftEquipmentSlot.getHand(hand), org.bukkit.event.player.PlayerFishEvent.State.CAUGHT_FISH); // Paper - itemEntity may be null // Paper - Add hand parameter to PlayerFishEvent
                            playerFishEvent.setExpToDrop(this.random.nextInt(6) + 1);
                            if (!playerFishEvent.callEvent()) {
                                return 0;
                            }
                            // CraftBukkit end
        """);
        source.replace("FishingHook/retrieve(ItemStack)/call addFreshEntity [2/2]", """
                            if (playerFishEvent.getExpToDrop() > 0) { // CraftBukkit - custom exp
                                owner.level()
                                    .addFreshEntity(
                                        new ExperienceOrb(
                                            owner.level(), new net.minecraft.world.phys.Vec3(owner.getX(), owner.getY() + 0.5, owner.getZ() + 0.5), net.minecraft.world.phys.Vec3.ZERO, playerFishEvent.getExpToDrop(), org.bukkit.entity.ExperienceOrb.SpawnReason.FISHING, this.getPlayerOwner(), this // Paper
                                        )
                                    );
                            }
        """);
        source.insert("after FishingHook/retrieve(ItemStack)/call onGround", """
                        // CraftBukkit start
                        org.bukkit.event.player.PlayerFishEvent playerFishEvent = new org.bukkit.event.player.PlayerFishEvent((org.bukkit.entity.Player) owner.getBukkitEntity(), null, (org.bukkit.entity.FishHook) this.getBukkitEntity(), org.bukkit.craftbukkit.CraftEquipmentSlot.getHand(hand), org.bukkit.event.player.PlayerFishEvent.State.IN_GROUND); // Paper - Add hand parameter to PlayerFishEvent
                        if (!playerFishEvent.callEvent()) {
                            return 0;
                        }
                        // CraftBukkit end
        """);
        source.insert("after FishingHook/retrieve(ItemStack)/if [4/4]", """
                    // CraftBukkit start
                    if (dmg == 0) {
                        org.bukkit.event.player.PlayerFishEvent playerFishEvent = new org.bukkit.event.player.PlayerFishEvent((org.bukkit.entity.Player) owner.getBukkitEntity(), null, (org.bukkit.entity.FishHook) this.getBukkitEntity(), org.bukkit.craftbukkit.CraftEquipmentSlot.getHand(hand), org.bukkit.event.player.PlayerFishEvent.State.REEL_IN); // Paper - Add hand parameter to PlayerFishEvent
                        if (!playerFishEvent.callEvent()) {
                            return 0;
                        }
                    }
                    // CraftBukkit end
        """);
        source.replace("FishingHook/retrieve(ItemStack)/call discard", """
                    this.discard(org.bukkit.event.entity.EntityRemoveEvent.Cause.DESPAWN); // CraftBukkit - add Bukkit remove cause
        """);
        source.replace("FishingHook/remove(Entity.RemovalReason)/reason", """
            public void remove(final Entity.RemovalReason reason, final org.bukkit.event.entity.EntityRemoveEvent.@Nullable Cause cause) { // CraftBukkit - add Bukkit remove cause
        """);
        source.replace("FishingHook/remove(Entity.RemovalReason)/call remove", "        super.remove(reason, cause); // CraftBukkit - add Bukkit remove cause\n");
        source.replace("FishingHook/recreateFromPacket(ClientboundAddEntityPacket)/call discard", """
                    this.discard(null); // CraftBukkit - add Bukkit remove cause
        """);
    }
}
