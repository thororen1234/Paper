package io.papermc.paper.transforms.net.minecraft.world.item;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class SnowballItem implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("SnowballItem/use(Level, Player, InteractionHand)/call playSound", """
                // CraftBukkit start - moved down
        """);
        source.replace("SnowballItem/use(Level, Player, InteractionHand)/use Snowball", """
                    // Paper start - PlayerLaunchProjectileEvent
                    final Projectile.Delayed<Snowball> snowball = Projectile.spawnProjectileFromRotationDelayed(Snowball::new, serverLevel, itemInHand, player, 0.0F, SnowballItem.PROJECTILE_SHOOT_POWER, 1.0F);
                    com.destroystokyo.paper.event.player.PlayerLaunchProjectileEvent event = new com.destroystokyo.paper.event.player.PlayerLaunchProjectileEvent((org.bukkit.entity.Player) player.getBukkitEntity(), org.bukkit.craftbukkit.inventory.CraftItemStack.asCraftMirror(itemInHand), (org.bukkit.entity.Projectile) snowball.projectile().getBukkitEntity());
                    if (event.callEvent() && snowball.attemptSpawn()) {
                        player.awardStat(Stats.ITEM_USED.get(this));
                        if (event.shouldConsume()) {
                            itemInHand.consume(1, player);
                        } else {
                            player.containerMenu.sendAllDataToRemote();
                        }
                        // Paper end - PlayerLaunchProjectileEvent

                        level.playSound(
                            null,
                            player.getX(),
                            player.getY(),
                            player.getZ(),
                            SoundEvents.SNOWBALL_THROW,
                            SoundSource.NEUTRAL,
                            0.5F,
                            0.4F / (level.getRandom().nextFloat() * 0.4F + 0.8F)
                        );
                        // Paper start - PlayerLaunchProjectileEvent - return fail
                    } else {
                        player.containerMenu.sendAllDataToRemote();
                        return InteractionResult.FAIL;
                    }
                    // Paper end- PlayerLaunchProjectileEvent - return fail
                    // CraftBukkit end
        """);
        source.replace("before SnowballItem/use(Level, Player, InteractionHand)/call get", "after SnowballItem/use(Level, Player, InteractionHand)/int_literal", """
                // Paper - PlayerLaunchProjectileEvent - moved up
                // itemInHand.consume(1, player); // CraftBukkit - moved up
        """);
    }
}
