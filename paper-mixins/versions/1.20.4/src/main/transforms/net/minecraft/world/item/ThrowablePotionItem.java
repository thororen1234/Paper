package io.papermc.paper.transforms.net.minecraft.world.item;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ThrowablePotionItem implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("after ThrowablePotionItem/use(Level, Player, InteractionHand)/unary_minus", "after ThrowablePotionItem/use(Level, Player, InteractionHand)/call addFreshEntity", """
                    // Paper start - PlayerLaunchProjectileEvent
                    com.destroystokyo.paper.event.player.PlayerLaunchProjectileEvent event = new com.destroystokyo.paper.event.player.PlayerLaunchProjectileEvent((org.bukkit.entity.Player) user.getBukkitEntity(), org.bukkit.craftbukkit.inventory.CraftItemStack.asCraftMirror(itemStack), (org.bukkit.entity.Projectile) thrownPotion.getBukkitEntity());
                    if (event.callEvent() && world.addFreshEntity(thrownPotion)) {
                        if (event.shouldConsume() && !user.getAbilities().instabuild) {
                            itemStack.shrink(1);
                        } else if (user instanceof net.minecraft.server.level.ServerPlayer) {
                            ((net.minecraft.server.level.ServerPlayer) user).getBukkitEntity().updateInventory();
                        }

                        user.awardStat(Stats.ITEM_USED.get(this));
                    } else {
                        if (user instanceof net.minecraft.server.level.ServerPlayer) {
                            ((net.minecraft.server.level.ServerPlayer) user).getBukkitEntity().updateInventory();
                        }
                        return InteractionResultHolder.fail(itemStack);
                    }
                    // Paper end - PlayerLaunchProjectileEvent
        """);
        source.insert("before ThrowablePotionItem/use(Level, Player, InteractionHand)/call get", """
                /* // Paper start - PlayerLaunchProjectileEvent; moved up
        """);
        source.insert("after ThrowablePotionItem/use(Level, Player, InteractionHand)/if [2/2]", """
                */ // Paper end
        """);
    }
}
