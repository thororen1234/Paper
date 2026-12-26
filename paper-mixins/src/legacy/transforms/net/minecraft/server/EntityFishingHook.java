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
        source.insert("before EntityFishingHook/m()/if [16/38]", """
                        // Paper start - Allow fishing hooks to fly through vanished players the shooter can't see
                        if (movingobjectposition != null && movingobjectposition.entity instanceof EntityPlayer && owner != null && owner instanceof EntityPlayer) {
                            if (!((EntityPlayer) owner).getBukkitEntity().canSee(((EntityPlayer) movingobjectposition.entity).getBukkitEntity())) {
                                movingobjectposition = null;
                            }
                        }
                        // Paper end

        """);
        source.insert("before EntityFishingHook/m()/if [17/38]",
        //? if >= 1.10.2 {
            """
                            org.bukkit.craftbukkit.event.CraftEventFactory.callProjectileHitEvent(this, movingobjectposition.entity); // Craftbukkit - Call event // Paper - Include entity in movingobjectposition
        """);
        //?} else {
        /*    """
                            org.bukkit.craftbukkit.event.CraftEventFactory.callProjectileHitEvent(this); // Craftbukkit - Call event
        """);
        *///?}
        source.insert("tail EntityFishingHook/m()/block [36/52]", """
                                    // CraftBukkit start
                                    PlayerFishEvent playerFishEvent = new PlayerFishEvent((Player) this.owner.getBukkitEntity(), null, (Fish) this.getBukkitEntity(), PlayerFishEvent.State.FAILED_ATTEMPT);
                                    this.world.getServer().getPluginManager().callEvent(playerFishEvent);
                                    // CraftBukkit end
        """);
        source.insert("head EntityFishingHook/m()/block [39/52]", """
                                        // CraftBukkit start
                                        PlayerFishEvent playerFishEvent = new PlayerFishEvent((Player) this.owner.getBukkitEntity(), null, (Fish) this.getBukkitEntity(), PlayerFishEvent.State.BITE);
                                        this.world.getServer().getPluginManager().callEvent(playerFishEvent);
                                        if (playerFishEvent.isCancelled()) {
                                            return;
                                        }
                                        // CraftBukkit end
        """);
        source.replace("head EntityFishingHook/m()/block [50/52]", "before EntityFishingHook/m()/use EnchantmentManager",
        //? if >= 1.10.2 {
            """
                                    this.av = MathHelper.nextInt(this.random, world.paperConfig.fishingMinTicks, world.paperConfig.fishingMaxTicks); // Paper - Configurable fishing time range
        """);
        //?} else {
        /*    """
                                    this.aw = MathHelper.nextInt(this.random, world.paperConfig.fishingMinTicks, world.paperConfig.fishingMaxTicks); // Paper - Configurable fishing time range
        """);
        *///?}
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
        source.replace("EntityFishingHook/j()/call nextInt", """
                            // CraftBukkit start - this.random.nextInt(6) + 1 -> playerFishEvent.getExpToDrop()
                            if (playerFishEvent.getExpToDrop() > 0) {
                                this.owner.world.addEntity(new EntityExperienceOrb(this.owner.world, this.owner.locX, this.owner.locY + 0.5D, this.owner.locZ + 0.5D, playerFishEvent.getExpToDrop()));
                            }
                            // CraftBukkit end\s\s\s\s\s\s\s\s\s\s\s\s\s\s\s\s
        """);
        source.insert("after EntityFishingHook/j()/access isInGround", """
                        // CraftBukkit start
                        PlayerFishEvent playerFishEvent = new PlayerFishEvent((Player) this.owner.getBukkitEntity(), null, (Fish) this.getBukkitEntity(), PlayerFishEvent.State.IN_GROUND);
                        this.world.getServer().getPluginManager().callEvent(playerFishEvent);

                        if (playerFishEvent.isCancelled()) {
                            return 0;
                        }
                        // CraftBukkit end
        """);
        source.insert("after EntityFishingHook/j()/if [3/3]", """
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
