package io.papermc.paper.transforms.net.minecraft.world.item;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class SnowballItem implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before SnowballItem/use(Level, Player, InteractionHand)/call isAlive", "after SnowballItem/use(Level, Player, InteractionHand)/int_literal", """
                    // Paper start - PlayerLaunchProjectileEvent
                    final Projectile.Delayed<Snowball> snowball = Projectile.spawnProjectileFromRotationDelayed(Snowball::new, worldserver, itemstack, user, 0.0F, 1.5F, 1.0F);
                    com.destroystokyo.paper.event.player.PlayerLaunchProjectileEvent event = new com.destroystokyo.paper.event.player.PlayerLaunchProjectileEvent((org.bukkit.entity.Player) user.getBukkitEntity(), org.bukkit.craftbukkit.inventory.CraftItemStack.asCraftMirror(itemstack), (org.bukkit.entity.Projectile) snowball.projectile().getBukkitEntity());
                    if (event.callEvent() && snowball.attemptSpawn()) {
                        user.awardStat(Stats.ITEM_USED.get(this));
                        if (event.shouldConsume()) {
                            itemstack.consume(1, user);
                        } else if (user instanceof net.minecraft.server.level.ServerPlayer) {
                            ((net.minecraft.server.level.ServerPlayer) user).getBukkitEntity().updateInventory();
                        }
                    // Paper end - PlayerLaunchProjectileEvent
        """);
        source.replace("after SnowballItem/use(Level, Player, InteractionHand)/plus", "before SnowballItem/use(Level, Player, InteractionHand)/call getBukkitEntity", """
                    } else { if (user instanceof net.minecraft.server.level.ServerPlayer) { // Paper - PlayerLaunchProjectileEvent - return fail
        """);
        source.replace("after SnowballItem/use(Level, Player, InteractionHand)/call getBukkitEntity", "after SnowballItem/use(Level, Player, InteractionHand)/if [2/2]", """
                    } return InteractionResult.FAIL; } // Paper - PlayerLaunchProjectileEvent - return fail
        """);
        source.replace("SnowballItem/use(Level, Player, InteractionHand)/call get", """
                // Paper - PlayerLaunchProjectileEvent - moved up
        """);
    }
}
