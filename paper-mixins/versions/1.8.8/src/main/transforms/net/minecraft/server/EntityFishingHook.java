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
        source.insert("before EntityFishingHook/t_()/if [15/38]", """
                    // PaperSpigot start - Allow fishing hooks to fly through vanished players the shooter can't see
                    if (movingobjectposition != null && movingobjectposition.entity instanceof EntityPlayer && owner != null && owner instanceof EntityPlayer) {
                        if (!((EntityPlayer) owner).getBukkitEntity().canSee(((EntityPlayer) movingobjectposition.entity).getBukkitEntity())) {
                            movingobjectposition = null;
                        }
                    }
                    // PaperSpigot end

        """);
        source.insert("before EntityFishingHook/t_()/if [16/38]", """
                        org.bukkit.craftbukkit.event.CraftEventFactory.callProjectileHitEvent(this); // Craftbukkit - Call event
        """);
        source.replace("head EntityFishingHook/t_()/block [49/51]", "before EntityFishingHook/t_()/use EnchantmentManager", """
                                    this.aw = MathHelper.nextInt(this.random, this.world.paperSpigotConfig.fishingMinTicks, this.world.paperSpigotConfig.fishingMaxTicks); // PaperSpigot - Configurable fishing tick range
        """);
        source.insert("before EntityFishingHook/l()/d0", """
                        // CraftBukkit start
                        PlayerFishEvent playerFishEvent = new PlayerFishEvent((Player) this.owner.getBukkitEntity(), this.hooked.getBukkitEntity(), (Fish) this.getBukkitEntity(), PlayerFishEvent.State.CAUGHT_ENTITY);
                        this.world.getServer().getPluginManager().callEvent(playerFishEvent);

                        if (playerFishEvent.isCancelled()) {
                            return 0;
                        }
                        // CraftBukkit end
        \s\s\s\s\s\s\s\s\s\s\s\s\s\s\s\s
        """);
        source.insert("before EntityFishingHook/l()/d5", """
                        // CraftBukkit start
                        PlayerFishEvent playerFishEvent = new PlayerFishEvent((Player) this.owner.getBukkitEntity(), entityitem.getBukkitEntity(), (Fish) this.getBukkitEntity(), PlayerFishEvent.State.CAUGHT_FISH);
                        playerFishEvent.setExpToDrop(this.random.nextInt(6) + 1);
                        this.world.getServer().getPluginManager().callEvent(playerFishEvent);

                        if (playerFishEvent.isCancelled()) {
                            return 0;
                        }
                        // CraftBukkit end
        """);
        source.replace("EntityFishingHook/l()/call nextInt", """
                        // CraftBukkit start - this.random.nextInt(6) + 1 -> playerFishEvent.getExpToDrop()
                        if (playerFishEvent.getExpToDrop() > 0) {
                        this.owner.world.addEntity(new EntityExperienceOrb(this.owner.world, this.owner.locX, this.owner.locY + 0.5D, this.owner.locZ + 0.5D, playerFishEvent.getExpToDrop()));
                        } // CraftBukkit end
        """);
        source.insert("after EntityFishingHook/l()/access as", """
                        // CraftBukkit start
                        PlayerFishEvent playerFishEvent = new PlayerFishEvent((Player) this.owner.getBukkitEntity(), null, (Fish) this.getBukkitEntity(), PlayerFishEvent.State.IN_GROUND);
                        this.world.getServer().getPluginManager().callEvent(playerFishEvent);

                        if (playerFishEvent.isCancelled()) {
                            return 0;
                        }
                        // CraftBukkit end
        """);
        source.insert("after EntityFishingHook/l()/if [3/3]", """

                    // CraftBukkit start
                    if (b0 == 0) {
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
