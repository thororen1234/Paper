package io.papermc.paper.transforms.net.minecraft.world.item;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ThrowablePotionItem implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("ThrowablePotionItem/use(Level, Player, InteractionHand)/call spawnProjectileFromRotation", """
                    // Paper start - PlayerLaunchProjectileEvent
                    final Projectile.Delayed<AbstractThrownPotion> thrownPotion = Projectile.spawnProjectileFromRotationDelayed(this::createPotion, serverLevel, itemStack, player, -20.0F, 0.5F, 1.0F);
                    com.destroystokyo.paper.event.player.PlayerLaunchProjectileEvent event = new com.destroystokyo.paper.event.player.PlayerLaunchProjectileEvent((org.bukkit.entity.Player) player.getBukkitEntity(), org.bukkit.craftbukkit.inventory.CraftItemStack.asBukkitMirror(itemStack), (org.bukkit.entity.Projectile) thrownPotion.projectile().getBukkitEntity());
                    if (event.callEvent() && thrownPotion.attemptSpawn()) {
                        if (event.shouldConsume()) {
                            itemStack.consume(1, player);
                        } else {
                            player.containerMenu.forceHeldSlot(hand);
                        }
                    } else {
                        player.containerMenu.forceHeldSlot(hand);
                        return InteractionResult.FAIL;
                    }
                    // Paper end - PlayerLaunchProjectileEvent
        """);
        source.replace("ThrowablePotionItem/use(Level, Player, InteractionHand)/call consume", "        // Paper - PlayerLaunchProjectileEvent - move up\n");
    }
}
