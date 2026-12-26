package io.papermc.paper.transforms.net.minecraft.world.entity.projectile;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntityFishingHook implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before EntityFishingHook", """
        // CraftBukkit start
        import org.bukkit.entity.Player;
        import org.bukkit.entity.FishHook;
        import org.bukkit.event.player.PlayerFishEvent;
        // CraftBukkit end

        """);
        source.insert("before EntityFishingHook/<init>(World, EntityHuman, int, int)", """
            // CraftBukkit start - Extra variables to enable modification of fishing wait time, values are minecraft defaults
            public int minWaitTime = 100;
            public int maxWaitTime = 600;
            public boolean applyLure = true;
            // CraftBukkit end

        """);
        source.insert("tail EntityFishingHook/<init>(World, EntityHuman, int, int)", """
                // Paper start
                minWaitTime = world.paperConfig.fishingMinTicks;
                maxWaitTime = world.paperConfig.fishingMaxTicks;
                // paper end
        """);
        source.insert("after EntityFishingHook/tick()/call af", """
                    // Paper start - These shouldn't be going through portals
                    if (this.inPortal) {
                        this.die();
                    }
                    // Paper end
        """);
        source.replace("before EntityFishingHook/m()/expression_statement", "tail EntityFishingHook/m()", """
                this.preOnHit(movingobjectposition); // CraftBukkit - projectile hit event
        """);
        source.insert("tail EntityFishingHook/a(BlockPosition)/block [5/19]", """
                        // CraftBukkit start
                        PlayerFishEvent playerFishEvent = new PlayerFishEvent((Player) this.getOwner().getBukkitEntity(), null, (FishHook) this.getBukkitEntity(), PlayerFishEvent.State.FAILED_ATTEMPT);
                        this.world.getServer().getPluginManager().callEvent(playerFishEvent);
                        // CraftBukkit end
        """);
        source.insert("before EntityFishingHook/a(BlockPosition)/call playSound", """
                            // CraftBukkit start
                            PlayerFishEvent playerFishEvent = new PlayerFishEvent((Player) this.getOwner().getBukkitEntity(), null, (FishHook) this.getBukkitEntity(), PlayerFishEvent.State.BITE);
                            this.world.getServer().getPluginManager().callEvent(playerFishEvent);
                            if (playerFishEvent.isCancelled()) {
                                return;
                            }
                            // CraftBukkit end
        """);
        source.replace("head EntityFishingHook/a(BlockPosition)/block [19/19]", "after EntityFishingHook/a(BlockPosition)/access lureLevel", """
                        // CraftBukkit start - logic to modify fishing wait time
                        this.waitTime = MathHelper.nextInt(this.random, this.minWaitTime, this.maxWaitTime);
                        this.waitTime -= (this.applyLure) ? this.lureLevel * 20 * 5 : 0;
                        // CraftBukkit end
        """);
        source.insert("before EntityFishingHook/b(ItemStack)/call reel", """
                        // CraftBukkit start
                        PlayerFishEvent playerFishEvent = new PlayerFishEvent((Player) entityhuman.getBukkitEntity(), this.hooked.getBukkitEntity(), (FishHook) this.getBukkitEntity(), PlayerFishEvent.State.CAUGHT_ENTITY);
                        this.world.getServer().getPluginManager().callEvent(playerFishEvent);

                        if (playerFishEvent.isCancelled()) {
                            return 0;
                        }
                        // CraftBukkit end
        """);
        source.replace("after EntityFishingHook/b(ItemStack)/call next", "before EntityFishingHook/b(ItemStack)/d0", """
                            // Paper start, new EntityItem would throw if for whatever reason (mostly shitty datapacks) the itemstack1 turns out to be empty
                            // if the item stack is empty we instead just have our entityitem as null
                            EntityItem entityitem = null;
                            if (!itemstack1.isEmpty()) {
                                entityitem = new EntityItem(this.world, this.locX(), this.locY(), this.locZ(), itemstack1);
                            }
                            // Paper end
                            // CraftBukkit start
                            PlayerFishEvent playerFishEvent = new PlayerFishEvent((Player) entityhuman.getBukkitEntity(), entityitem != null ? entityitem.getBukkitEntity() : null, (FishHook) this.getBukkitEntity(), PlayerFishEvent.State.CAUGHT_FISH); // Paper - entityitem may be null
                            playerFishEvent.setExpToDrop(this.random.nextInt(6) + 1);
                            this.world.getServer().getPluginManager().callEvent(playerFishEvent);

                            if (playerFishEvent.isCancelled()) {
                                return 0;
                            }
                            // CraftBukkit end
        """);
        source.replace("before EntityFishingHook/b(ItemStack)/multiply", "after EntityFishingHook/b(ItemStack)/call nextInt", """
                            // Paper start, entity item can be null, so we need to check against this
                            if (entityitem != null) {
                                entityitem.setMot(d0 * 0.1D, d1 * 0.1D + Math.sqrt(Math.sqrt(d0 * d0 + d1 * d1 + d2 * d2)) * 0.08D, d2 * 0.1D);
                                this.world.addEntity(entityitem);
                            }
                            // Paper end
                            // CraftBukkit start - this.random.nextInt(6) + 1 -> playerFishEvent.getExpToDrop()
                            if (playerFishEvent.getExpToDrop() > 0) {
                                entityhuman.world.addEntity(new EntityExperienceOrb(entityhuman.world, entityhuman.locX(), entityhuman.locY() + 0.5D, entityhuman.locZ() + 0.5D, playerFishEvent.getExpToDrop(), org.bukkit.entity.ExperienceOrb.SpawnReason.FISHING, this.getOwner(), this)); // Paper
                            }
                            // CraftBukkit end
        """);
        source.insert("after EntityFishingHook/b(ItemStack)/access onGround", """
                        // CraftBukkit start
                        PlayerFishEvent playerFishEvent = new PlayerFishEvent((Player) entityhuman.getBukkitEntity(), null, (FishHook) this.getBukkitEntity(), PlayerFishEvent.State.IN_GROUND);
                        this.world.getServer().getPluginManager().callEvent(playerFishEvent);

                        if (playerFishEvent.isCancelled()) {
                            return 0;
                        }
                        // CraftBukkit end
        """);
        source.insert("after EntityFishingHook/b(ItemStack)/if [4/4]", """
                    // CraftBukkit start
                    if (i == 0) {
                        PlayerFishEvent playerFishEvent = new PlayerFishEvent((Player) entityhuman.getBukkitEntity(), null, (FishHook) this.getBukkitEntity(), PlayerFishEvent.State.REEL_IN);
                        this.world.getServer().getPluginManager().callEvent(playerFishEvent);
                        if (playerFishEvent.isCancelled()) {
                            return 0;
                        }
                    }
                    // CraftBukkit end
        """);
    }
}
