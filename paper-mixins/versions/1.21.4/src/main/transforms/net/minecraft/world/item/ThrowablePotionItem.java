package io.papermc.paper.transforms.net.minecraft.world.item;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ThrowablePotionItem implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("ThrowablePotionItem/use(Level, Player, InteractionHand)/unary_minus", """
                    // Paper start - PlayerLaunchProjectileEvent
                    final Projectile.Delayed<ThrownPotion> thrownPotion = Projectile.spawnProjectileFromRotationDelayed(ThrownPotion::new, serverLevel, itemInHand, player, -20.0F, PROJECTILE_SHOOT_POWER, 1.0F);
                    com.destroystokyo.paper.event.player.PlayerLaunchProjectileEvent event = new com.destroystokyo.paper.event.player.PlayerLaunchProjectileEvent((org.bukkit.entity.Player) player.getBukkitEntity(), org.bukkit.craftbukkit.inventory.CraftItemStack.asCraftMirror(itemInHand), (org.bukkit.entity.Projectile) thrownPotion.projectile().getBukkitEntity());
                    if (event.callEvent() && thrownPotion.attemptSpawn()) {
                        if (event.shouldConsume()) {
                            itemInHand.consume(1, player);
                        } else {
                            player.containerMenu.sendAllDataToRemote();
                        }

                        player.awardStat(Stats.ITEM_USED.get(this));
                    } else {
                        player.containerMenu.sendAllDataToRemote();
                        return InteractionResult.FAIL;
                    }
                    // Paper end - PlayerLaunchProjectileEvent
        """);
        source.replace("before ThrowablePotionItem/use(Level, Player, InteractionHand)/call get", "after ThrowablePotionItem/use(Level, Player, InteractionHand)/int_literal", """
                // Paper - PlayerLaunchProjectileEvent - move up
        """);
    }
}
