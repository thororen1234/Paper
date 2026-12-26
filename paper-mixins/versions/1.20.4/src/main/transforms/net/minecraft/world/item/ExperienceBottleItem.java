package io.papermc.paper.transforms.net.minecraft.world.item;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ExperienceBottleItem implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("after ExperienceBottleItem/use(Level, Player, InteractionHand)/itemStack", "after ExperienceBottleItem/use(Level, Player, InteractionHand)/call playSound", """
                // Paper - PlayerLaunchProjectileEvent; moved down
        """);
        source.replace("after ExperienceBottleItem/use(Level, Player, InteractionHand)/unary_minus", "after ExperienceBottleItem/use(Level, Player, InteractionHand)/call addFreshEntity", """
                    // Paper start - PlayerLaunchProjectileEvent
                    com.destroystokyo.paper.event.player.PlayerLaunchProjectileEvent event = new com.destroystokyo.paper.event.player.PlayerLaunchProjectileEvent((org.bukkit.entity.Player) user.getBukkitEntity(), org.bukkit.craftbukkit.inventory.CraftItemStack.asCraftMirror(itemStack), (org.bukkit.entity.Projectile) thrownExperienceBottle.getBukkitEntity());
                    if (event.callEvent() && world.addFreshEntity(thrownExperienceBottle)) {
                        if (event.shouldConsume() && !user.getAbilities().instabuild) {
                            itemStack.shrink(1);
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
                        user.awardStat(Stats.ITEM_USED.get(this));
                    } else {
                        if (user instanceof net.minecraft.server.level.ServerPlayer) {
                            ((net.minecraft.server.level.ServerPlayer) user).getBukkitEntity().updateInventory();
                        }
                        return InteractionResultHolder.fail(itemStack);
                    }
                    // Paper end - PlayerLaunchProjectileEvent
        """);
        source.insert("before ExperienceBottleItem/use(Level, Player, InteractionHand)/call get", """
                /* // Paper start - PlayerLaunchProjectileEvent; moved up
        """);
        source.insert("after ExperienceBottleItem/use(Level, Player, InteractionHand)/if [2/2]", """
                */ // Paper end - PlayerLaunchProjectileEvent
        """);
    }
}
