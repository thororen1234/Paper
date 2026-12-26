package io.papermc.paper.transforms.net.minecraft.world.item;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EggItem implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before EggItem/use(Level, Player, InteractionHand)/call playSound", "after EggItem/use(Level, Player, InteractionHand)/if", """
                // Paper start
                final Projectile.Delayed<ThrownEgg> thrownEgg = Projectile.spawnProjectileFromRotationDelayed(ThrownEgg::new, (ServerLevel) level, itemStack, player, 0.0F, EggItem.PROJECTILE_SHOOT_POWER, 1.0F);
                com.destroystokyo.paper.event.player.PlayerLaunchProjectileEvent event = new com.destroystokyo.paper.event.player.PlayerLaunchProjectileEvent((org.bukkit.entity.Player) player.getBukkitEntity(), org.bukkit.craftbukkit.inventory.CraftItemStack.asBukkitMirror(itemStack), (org.bukkit.entity.Projectile) thrownEgg.projectile().getBukkitEntity());
                if (event.callEvent() && thrownEgg.attemptSpawn()) {
                    if (event.shouldConsume()) {
                        itemStack.consume(1, player);
                    } else {
                        player.containerMenu.forceHeldSlot(hand);
                    }
                    level.playSound(
                            // Paper end
                            null,
                            player.getX(),
                            player.getY(),
                            player.getZ(),
                            SoundEvents.EGG_THROW,
                            SoundSource.PLAYERS,
                            0.5F,
                            0.4F / (level.getRandom().nextFloat() * 0.4F + 0.8F)
                    );
                    // Paper - move up
        """);
        source.replace("before EggItem/use(Level, Player, InteractionHand)/call get", "after EggItem/use(Level, Player, InteractionHand)/call consume", """
                    player.awardStat(Stats.ITEM_USED.get(this));
                    // Paper start
                } else {
                    player.containerMenu.forceHeldSlot(hand);
                    return InteractionResult.FAIL;
                }
                // CraftBukkit end
        """);
    }
}
