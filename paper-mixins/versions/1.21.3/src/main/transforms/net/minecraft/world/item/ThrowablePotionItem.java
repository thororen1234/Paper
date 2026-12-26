package io.papermc.paper.transforms.net.minecraft.world.item;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ThrowablePotionItem implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("ThrowablePotionItem/use(Level, Player, InteractionHand)/unary_minus", """
                    // Paper start - PlayerLaunchProjectileEvent
                    final Projectile.Delayed<ThrownPotion> thrownPotion = Projectile.spawnProjectileFromRotationDelayed(ThrownPotion::new, serverLevel, itemStack, user, -20.0F, 0.5F, 1.0F);
                    // Paper start - PlayerLaunchProjectileEvent
                    com.destroystokyo.paper.event.player.PlayerLaunchProjectileEvent event = new com.destroystokyo.paper.event.player.PlayerLaunchProjectileEvent((org.bukkit.entity.Player) user.getBukkitEntity(), org.bukkit.craftbukkit.inventory.CraftItemStack.asCraftMirror(itemStack), (org.bukkit.entity.Projectile) thrownPotion.projectile().getBukkitEntity());
                    if (event.callEvent() && thrownPotion.attemptSpawn()) {
                        if (event.shouldConsume()) {
                            itemStack.consume(1, user);
                        } else if (user instanceof net.minecraft.server.level.ServerPlayer) {
                            ((net.minecraft.server.level.ServerPlayer) user).getBukkitEntity().updateInventory();
                        }

                        user.awardStat(Stats.ITEM_USED.get(this));
                    } else {
                        if (user instanceof net.minecraft.server.level.ServerPlayer) {
                            ((net.minecraft.server.level.ServerPlayer) user).getBukkitEntity().updateInventory();
                        }
                        return InteractionResult.FAIL;
                    }
                    // Paper end - PlayerLaunchProjectileEvent
        """);
        source.replace("before ThrowablePotionItem/use(Level, Player, InteractionHand)/call get", "after ThrowablePotionItem/use(Level, Player, InteractionHand)/int_literal", """
                // Paper - PlayerLaunchProjectileEvent - move up
        """);
    }
}
