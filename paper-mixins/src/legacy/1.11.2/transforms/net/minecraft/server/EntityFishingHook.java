package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntityFishingHook implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after access List", """
        // CraftBukkit start
        import org.bukkit.entity.Player;
        import org.bukkit.entity.Fish;
        import org.bukkit.event.player.PlayerFishEvent;
        // CraftBukkit end
        """);
        source.insert(
            //? if >= 1.12.2 {
            "tail EntityFishingHook/B_()/block [3/21]",
            //?} else {
            /*"tail EntityFishingHook/A_()/block [3/21]",
            *///?}
            """

                    // Paper start - These shouldn't be going through portals
                    if (this.inPortal()) {
                        this.die();
                    }
                    // Paper end
        """);
        source.insert("before EntityFishingHook/r()/if [1/7]", """

                // Paper start - Call ProjectileCollideEvent
                if (movingobjectposition != null && movingobjectposition.entity != null) {
                    com.destroystokyo.paper.event.entity.ProjectileCollideEvent event = org.bukkit.craftbukkit.event.CraftEventFactory.callProjectileCollideEvent(this, movingobjectposition);
                    if (event.isCancelled()) {
                        movingobjectposition = null;
                    }
                }
                // Paper end

        """);
        source.insert("after EntityFishingHook/r()/access MISS", """
                    org.bukkit.craftbukkit.event.CraftEventFactory.callProjectileHitEvent(this, movingobjectposition); // Craftbukkit - Call event
        """);
        source.insert("tail EntityFishingHook/a(BlockPosition)/block [5/20]", """
                        // CraftBukkit start
                        PlayerFishEvent playerFishEvent = new PlayerFishEvent((Player) this.owner.getBukkitEntity(), null, (Fish) this.getBukkitEntity(), PlayerFishEvent.State.FAILED_ATTEMPT);
                        this.world.getServer().getPluginManager().callEvent(playerFishEvent);
                        // CraftBukkit end
        """);
        source.insert("head EntityFishingHook/a(BlockPosition)/block [12/20]", """
                            // CraftBukkit start
                            PlayerFishEvent playerFishEvent = new PlayerFishEvent((Player) this.owner.getBukkitEntity(), null, (Fish) this.getBukkitEntity(), PlayerFishEvent.State.BITE);
                            this.world.getServer().getPluginManager().callEvent(playerFishEvent);
                            if (playerFishEvent.isCancelled()) {
                                return;
                            }
                            // CraftBukkit end
        """);
        source.replace("head EntityFishingHook/a(BlockPosition)/block [20/20]", "before EntityFishingHook/a(BlockPosition)/access ax", """
                        this.h = MathHelper.nextInt(this.random, world.paperConfig.fishingMinTicks, world.paperConfig.fishingMaxTicks); // Paper
        """);
        source.insert("before EntityFishingHook/j()/call k", """
                        // CraftBukkit start
                        PlayerFishEvent playerFishEvent = new PlayerFishEvent((Player) this.owner.getBukkitEntity(), this.hooked.getBukkitEntity(), (Fish) this.getBukkitEntity(), PlayerFishEvent.State.CAUGHT_ENTITY);
                        this.world.getServer().getPluginManager().callEvent(playerFishEvent);

                        if (playerFishEvent.isCancelled()) {
                            return 0;
                        }
                        // CraftBukkit end
        """);
        source.insert("before EntityFishingHook/j()/d0", """
                            // CraftBukkit start
                            PlayerFishEvent playerFishEvent = new PlayerFishEvent((Player) this.owner.getBukkitEntity(), entityitem.getBukkitEntity(), (Fish) this.getBukkitEntity(), PlayerFishEvent.State.CAUGHT_FISH);
                            playerFishEvent.setExpToDrop(this.random.nextInt(6) + 1);
                            this.world.getServer().getPluginManager().callEvent(playerFishEvent);

                            if (playerFishEvent.isCancelled()) {
                                return 0;
                            }
                            // CraftBukkit end
        """);
        source.replace("before EntityFishingHook/j()/call nextInt", "before EntityFishingHook/j()/item",
        //? if >= 1.12.2 {
            """
                            // CraftBukkit start - this.random.nextInt(6) + 1 -> playerFishEvent.getExpToDrop()
                            if (playerFishEvent.getExpToDrop() > 0) {
                                this.owner.world.addEntity(new EntityExperienceOrb(this.owner.world, this.owner.locX, this.owner.locY + 0.5D, this.owner.locZ + 0.5D, playerFishEvent.getExpToDrop(), org.bukkit.entity.ExperienceOrb.SpawnReason.FISHING, this.owner, this)); // Paper
                            }
                            // CraftBukkit end
        """);
        //?} else {
        /*    """
                            // CraftBukkit start - this.random.nextInt(6) + 1 -> playerFishEvent.getExpToDrop()
                            if (playerFishEvent.getExpToDrop() > 0) {
                                this.owner.world.addEntity(new EntityExperienceOrb(this.owner.world, this.owner.locX, this.owner.locY + 0.5D, this.owner.locZ + 0.5D, playerFishEvent.getExpToDrop()));
                            }
                            // CraftBukkit end
        """);
        *///?}
        source.insert("after EntityFishingHook/j()/access isInGround", """
                        // CraftBukkit start
                        PlayerFishEvent playerFishEvent = new PlayerFishEvent((Player) this.owner.getBukkitEntity(), null, (Fish) this.getBukkitEntity(), PlayerFishEvent.State.IN_GROUND);
                        this.world.getServer().getPluginManager().callEvent(playerFishEvent);

                        if (playerFishEvent.isCancelled()) {
                            return 0;
                        }
                        // CraftBukkit end
        """);
        source.insert("after EntityFishingHook/j()/if [4/4]", """
                    // CraftBukkit start
                    if (i == 0) {
                        PlayerFishEvent playerFishEvent = new PlayerFishEvent((Player) this.owner.getBukkitEntity(), null, (Fish) this.getBukkitEntity(), PlayerFishEvent.State.FAILED_ATTEMPT);
                        this.world.getServer().getPluginManager().callEvent(playerFishEvent);
                        if (playerFishEvent.isCancelled()) {
                            return 0;
                        }
                    }
                    // CraftBukkit end
        """);
    }
}
