package io.papermc.paper.transforms.net.minecraft.world.item;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EnderpearlItem implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("EnderpearlItem/use(Level, Player, InteractionHand)/call isRemoved", """
                    // Paper start - PlayerLaunchProjectileEvent
                    final Projectile.Delayed<ThrownEnderpearl> thrownEnderpearl = Projectile.spawnProjectileFromRotationDelayed(ThrownEnderpearl::new, worldserver, itemstack, user, 0.0F, 1.5F, 1.0F);
                    com.destroystokyo.paper.event.player.PlayerLaunchProjectileEvent event = new com.destroystokyo.paper.event.player.PlayerLaunchProjectileEvent((org.bukkit.entity.Player) user.getBukkitEntity(), org.bukkit.craftbukkit.inventory.CraftItemStack.asCraftMirror(itemstack), (org.bukkit.entity.Projectile) thrownEnderpearl.projectile().getBukkitEntity());
                    if (event.callEvent() && thrownEnderpearl.attemptSpawn()) {
                        if (event.shouldConsume()) {
                            itemstack.consume(1, user);
                        } else if (user instanceof net.minecraft.server.level.ServerPlayer) {
                            ((net.minecraft.server.level.ServerPlayer) user).getBukkitEntity().updateInventory();
                        }

                        world.playSound((Player) null, user.getX(), user.getY(), user.getZ(), SoundEvents.ENDER_PEARL_THROW, SoundSource.NEUTRAL, 0.5F, 0.4F / (world.getRandom().nextFloat() * 0.4F + 0.8F));
                        user.awardStat(Stats.ITEM_USED.get(this));
                    } else {
                    // Paper end - PlayerLaunchProjectileEvent
        """);
        source.replace("before EnderpearlItem/use(Level, Player, InteractionHand)/call get", "after EnderpearlItem/use(Level, Player, InteractionHand)/int_literal", """
                // Paper - PlayerLaunchProjectileEvent - moved up
        """);
    }
}
