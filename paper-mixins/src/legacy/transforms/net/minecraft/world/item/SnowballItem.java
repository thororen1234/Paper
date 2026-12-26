package io.papermc.paper.transforms.net.minecraft.world.item;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class SnowballItem implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("after SnowballItem/use(Level, Player, InteractionHand)/call getXRot", "after SnowballItem/use(Level, Player, InteractionHand)/int_literal", """
                    // Paper start - PlayerLaunchProjectileEvent
                    com.destroystokyo.paper.event.player.PlayerLaunchProjectileEvent event = new com.destroystokyo.paper.event.player.PlayerLaunchProjectileEvent((org.bukkit.entity.Player) user.getBukkitEntity(), org.bukkit.craftbukkit.inventory.CraftItemStack.asCraftMirror(itemstack), (org.bukkit.entity.Projectile) entitysnowball.getBukkitEntity());
                    if (event.callEvent() && world.addFreshEntity(entitysnowball)) {
                        user.awardStat(Stats.ITEM_USED.get(this));
                        if (event.shouldConsume()) {
                            // Paper end - PlayerLaunchProjectileEvent
                            itemstack.consume(1, user);
                        } else if (user instanceof net.minecraft.server.level.ServerPlayer) {  // Paper - PlayerLaunchProjectileEvent
                            ((net.minecraft.server.level.ServerPlayer) user).getBukkitEntity().updateInventory();  // Paper - PlayerLaunchProjectileEvent
                        }
        """);
        source.replace("after SnowballItem/use(Level, Player, InteractionHand)/plus", "after SnowballItem/use(Level, Player, InteractionHand)/call updateInventory", """
                    } else { // Paper - PlayerLaunchProjectileEvent
                        if (user instanceof net.minecraft.server.level.ServerPlayer) ((net.minecraft.server.level.ServerPlayer) user).getBukkitEntity().updateInventory(); // Paper - PlayerLaunchProjectileEvent
                        return InteractionResultHolder.fail(itemstack); // Paper - PlayerLaunchProjectileEvent
        """);
        source.replace("SnowballItem/use(Level, Player, InteractionHand)/call get", """
                // user.awardStat(Stats.ITEM_USED.get(this)); // Paper - PlayerLaunchProjectileEvent; moved up
        """);
    }
}
