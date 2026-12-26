package io.papermc.paper.transforms.net.minecraft.world.item;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ExperienceBottleItem implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("ExperienceBottleItem/use(Level, Player, InteractionHand)/call playSound", "        // Paper - PlayerLaunchProjectileEvent - moved down\n");
        source.replace("ExperienceBottleItem/use(Level, Player, InteractionHand)/call spawnProjectileFromRotation", """
                    // Paper start - PlayerLaunchProjectileEvent
                    final Projectile.Delayed<ThrownExperienceBottle> thrownExperienceBottle = Projectile.spawnProjectileFromRotationDelayed(ThrownExperienceBottle::new, serverLevel, itemStack, player, -20.0F, 0.7F, 1.0F);
                    com.destroystokyo.paper.event.player.PlayerLaunchProjectileEvent event = new com.destroystokyo.paper.event.player.PlayerLaunchProjectileEvent((org.bukkit.entity.Player) player.getBukkitEntity(), org.bukkit.craftbukkit.inventory.CraftItemStack.asBukkitMirror(itemStack), (org.bukkit.entity.Projectile) thrownExperienceBottle.projectile().getBukkitEntity());
                    if (event.callEvent() && thrownExperienceBottle.attemptSpawn()) {
                        if (event.shouldConsume()) {
                            itemStack.consume(1, player);
                        } else {
                            player.containerMenu.forceHeldSlot(hand);
                        }

                        level.playSound(
                            null,
                            player.getX(),
                            player.getY(),
                            player.getZ(),
                            SoundEvents.EXPERIENCE_BOTTLE_THROW,
                            SoundSource.NEUTRAL,
                            0.5F,
                            0.4F / (level.getRandom().nextFloat() * 0.4F + 0.8F)
                        );
                        player.awardStat(Stats.ITEM_USED.get(this));
                    } else {
                        player.containerMenu.forceHeldSlot(hand);
                        return InteractionResult.FAIL;
                    }
                    // Paper end - PlayerLaunchProjectileEvent
        """);
        source.replace("before ExperienceBottleItem/use(Level, Player, InteractionHand)/call get", "after ExperienceBottleItem/use(Level, Player, InteractionHand)/call consume", """
                // Paper - PlayerLaunchProjectileEvent - moved up
        """);
    }
}
