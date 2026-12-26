package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntityFishingHook implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after use javax", """
        // CraftBukkit start
        import org.bukkit.entity.Player;
        import org.bukkit.entity.FishHook;
        import org.bukkit.event.player.PlayerFishEvent;
        // CraftBukkit end
        """);
        source.insert("after EntityFishingHook/tick()/call Z", """

                    // Paper start - These shouldn't be going through portals
                    if (this.inPortal()) {
                        this.die();
                    }
                    // Paper end
        """);
        source.replace("before EntityFishingHook/m()/access MISS", "before EntityFishingHook/m()/equal_to", """
                // Paper start - Call ProjectileCollideEvent
                if (movingobjectposition instanceof MovingObjectPositionEntity) {
                    com.destroystokyo.paper.event.entity.ProjectileCollideEvent event = org.bukkit.craftbukkit.event.CraftEventFactory.callProjectileCollideEvent(this, (MovingObjectPositionEntity)movingobjectposition);
                    if (event.isCancelled()) {
                        movingobjectposition = null;
                    }
                }
                // Paper end

                if (movingobjectposition != null && movingobjectposition.getType() != MovingObjectPosition.EnumMovingObjectType.MISS) { // Paper - add null check in case cancelled
                    org.bukkit.craftbukkit.event.CraftEventFactory.callProjectileHitEvent(this, movingobjectposition); // CraftBukkit - Call event
        """);
        source.insert("tail EntityFishingHook/a(BlockPosition)/block [5/20]", """
                        // CraftBukkit start
                        PlayerFishEvent playerFishEvent = new PlayerFishEvent((Player) this.owner.getBukkitEntity(), null, (FishHook) this.getBukkitEntity(), PlayerFishEvent.State.FAILED_ATTEMPT);
                        this.world.getServer().getPluginManager().callEvent(playerFishEvent);
                        // CraftBukkit end
        """);
        source.insert("before EntityFishingHook/a(BlockPosition)/vec3d", """
                            // CraftBukkit start
                            PlayerFishEvent playerFishEvent = new PlayerFishEvent((Player) this.owner.getBukkitEntity(), null, (FishHook) this.getBukkitEntity(), PlayerFishEvent.State.BITE);
                            this.world.getServer().getPluginManager().callEvent(playerFishEvent);
                            if (playerFishEvent.isCancelled()) {
                                return;
                            }
                            // CraftBukkit end
        """);
        source.replace("head EntityFishingHook/a(BlockPosition)/block [20/20]", "before EntityFishingHook/a(BlockPosition)/access au", """
                        this.ap = MathHelper.nextInt(this.random, world.paperConfig.fishingMinTicks, world.paperConfig.fishingMaxTicks); // Paper
        """);
        source.insert("after EntityFishingHook/a(BlockPosition)/access au", """
                        this.ap = Math.max(0, this.ap); // Paper - Don't allow negative values
        """);
        source.insert("before EntityFishingHook/b(ItemStack)/call reel", """
                        // CraftBukkit start
                        PlayerFishEvent playerFishEvent = new PlayerFishEvent((Player) this.owner.getBukkitEntity(), this.hooked.getBukkitEntity(), (FishHook) this.getBukkitEntity(), PlayerFishEvent.State.CAUGHT_ENTITY);
                        this.world.getServer().getPluginManager().callEvent(playerFishEvent);

                        if (playerFishEvent.isCancelled()) {
                            return 0;
                        }
                        // CraftBukkit end
        """);
        source.insert("before EntityFishingHook/b(ItemStack)/d0", """
                            // CraftBukkit start
                            PlayerFishEvent playerFishEvent = new PlayerFishEvent((Player) this.owner.getBukkitEntity(), entityitem.getBukkitEntity(), (FishHook) this.getBukkitEntity(), PlayerFishEvent.State.CAUGHT_FISH);
                            playerFishEvent.setExpToDrop(this.random.nextInt(6) + 1);
                            this.world.getServer().getPluginManager().callEvent(playerFishEvent);

                            if (playerFishEvent.isCancelled()) {
                                return 0;
                            }
                            // CraftBukkit end
        """);
        source.replace("EntityFishingHook/b(ItemStack)/call nextInt", """
                            // CraftBukkit start - this.random.nextInt(6) + 1 -> playerFishEvent.getExpToDrop()
                            if (playerFishEvent.getExpToDrop() > 0) {
                                this.owner.world.addEntity(new EntityExperienceOrb(this.owner.world, this.owner.locX(), this.owner.locY() + 0.5D, this.owner.locZ() + 0.5D, playerFishEvent.getExpToDrop(), org.bukkit.entity.ExperienceOrb.SpawnReason.FISHING, this.owner, this)); // Paper
                            }
                            // CraftBukkit end
        """);
        source.insert("after EntityFishingHook/b(ItemStack)/access isInGround", """
                        // CraftBukkit start
                        PlayerFishEvent playerFishEvent = new PlayerFishEvent((Player) this.owner.getBukkitEntity(), null, (FishHook) this.getBukkitEntity(), PlayerFishEvent.State.IN_GROUND);
                        this.world.getServer().getPluginManager().callEvent(playerFishEvent);

                        if (playerFishEvent.isCancelled()) {
                            return 0;
                        }
                        // CraftBukkit end
        """);
        source.insert("after EntityFishingHook/b(ItemStack)/if [4/4]", """
                    // CraftBukkit start
                    if (i == 0) {
                        PlayerFishEvent playerFishEvent = new PlayerFishEvent((Player) this.owner.getBukkitEntity(), null, (FishHook) this.getBukkitEntity(), PlayerFishEvent.State.REEL_IN);
                        this.world.getServer().getPluginManager().callEvent(playerFishEvent);
                        if (playerFishEvent.isCancelled()) {
                            return 0;
                        }
                    }
                    // CraftBukkit end
        """);
    }
}
