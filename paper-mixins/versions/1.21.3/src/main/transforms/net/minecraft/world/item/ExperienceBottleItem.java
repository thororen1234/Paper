package io.papermc.paper.transforms.net.minecraft.world.item;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ExperienceBottleItem implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("ExperienceBottleItem/use(Level, Player, InteractionHand)/call playSound", """
                // Paper - PlayerLaunchProjectileEvent - moved down
        """);
        source.replace("ExperienceBottleItem/use(Level, Player, InteractionHand)/unary_minus", """
                    // Paper start - PlayerLaunchProjectileEvent
                    final Projectile.Delayed<ThrownExperienceBottle> thrownExperienceBottle = Projectile.spawnProjectileFromRotationDelayed(ThrownExperienceBottle::new, serverLevel, itemStack, user, -20.0F, 0.7F, 1.0F);
                    com.destroystokyo.paper.event.player.PlayerLaunchProjectileEvent event = new com.destroystokyo.paper.event.player.PlayerLaunchProjectileEvent((org.bukkit.entity.Player) user.getBukkitEntity(), org.bukkit.craftbukkit.inventory.CraftItemStack.asCraftMirror(itemStack), (org.bukkit.entity.Projectile) thrownExperienceBottle.projectile().getBukkitEntity());
                    if (event.callEvent() && thrownExperienceBottle.attemptSpawn()) {
                        if (event.shouldConsume()) {
                            itemStack.consume(1, user);
                        } else if (user instanceof net.minecraft.server.level.ServerPlayer) {
                            ((net.minecraft.server.level.ServerPlayer) user).getBukkitEntity().updateInventory();
                        }

                        world.playSound(
                            null,
                            user.getX(),
                            user.getY(),
                            user.getZ(),
                            SoundEvents.EXPERIENCE_BOTTLE_THROW,
                            SoundSource.NEUTRAL,
                            0.5F,
                            0.4F / (world.getRandom().nextFloat() * 0.4F + 0.8F)
                        );
                    } else {
                        if (user instanceof net.minecraft.server.level.ServerPlayer) {
                            ((net.minecraft.server.level.ServerPlayer) user).getBukkitEntity().updateInventory();
                        }
                        return InteractionResult.FAIL;
                    }
                    // Paper end - PlayerLaunchProjectileEvent
        """);
        source.replace("before ExperienceBottleItem/use(Level, Player, InteractionHand)/call get", "after ExperienceBottleItem/use(Level, Player, InteractionHand)/int_literal", """
                // Paper - PlayerLaunchProjectileEvent - moved up
        """);
    }
}
