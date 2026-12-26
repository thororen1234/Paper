package io.papermc.paper.transforms.net.minecraft.world.item;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class SnowballItem implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("after SnowballItem/use(Level, Player, InteractionHand)/call getXRot", "before SnowballItem/use(Level, Player, InteractionHand)/call shrink", """
                    // Paper start - PlayerLaunchProjectileEvent
                    com.destroystokyo.paper.event.player.PlayerLaunchProjectileEvent event = new com.destroystokyo.paper.event.player.PlayerLaunchProjectileEvent((org.bukkit.entity.Player) user.getBukkitEntity(), org.bukkit.craftbukkit.inventory.CraftItemStack.asCraftMirror(itemstack), (org.bukkit.entity.Projectile) entitysnowball.getBukkitEntity());
                    if (event.callEvent() && world.addFreshEntity(entitysnowball)) {
                        user.awardStat(Stats.ITEM_USED.get(this));
                        if (event.shouldConsume() && !user.getAbilities().instabuild) {
                            // Paper end - PlayerLaunchProjectileEvent
        """);
        source.insert("after SnowballItem/use(Level, Player, InteractionHand)/call shrink", """
                        } else if (user instanceof net.minecraft.server.level.ServerPlayer) {  // Paper - PlayerLaunchProjectileEvent
                            ((net.minecraft.server.level.ServerPlayer) user).getBukkitEntity().updateInventory();  // Paper - PlayerLaunchProjectileEvent
        """);
        source.replace("after SnowballItem/use(Level, Player, InteractionHand)/plus", "after SnowballItem/use(Level, Player, InteractionHand)/call updateInventory", """
                    } else { // Paper - PlayerLaunchProjectileEvent
                        if (user instanceof net.minecraft.server.level.ServerPlayer) ((net.minecraft.server.level.ServerPlayer) user).getBukkitEntity().updateInventory(); // Paper - PlayerLaunchProjectileEvent
                        return InteractionResultHolder.fail(itemstack); // Paper - PlayerLaunchProjectileEvent
        """);
        source.insert("before SnowballItem/use(Level, Player, InteractionHand)/call get", """
                /* // Paper start - PlayerLaunchProjectileEvent; moved up
        """);
        source.replace("after SnowballItem/use(Level, Player, InteractionHand)/call get", "before SnowballItem/use(Level, Player, InteractionHand)/return", """
                // CraftBukkit start - moved up
                /*
                if (!entityhuman.getAbilities().instabuild) {
                    itemstack.shrink(1);
                }
                */
                // Paper end - PlayerLaunchProjectileEvent

        """);
    }
}
