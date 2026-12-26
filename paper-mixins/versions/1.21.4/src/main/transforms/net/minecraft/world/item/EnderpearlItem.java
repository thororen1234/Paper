package io.papermc.paper.transforms.net.minecraft.world.item;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EnderpearlItem implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("EnderpearlItem/use(Level, Player, InteractionHand)/call playSound", "");
        source.replace("EnderpearlItem/use(Level, Player, InteractionHand)/use Projectile", """
                    // CraftBukkit start
                    // Paper start - PlayerLaunchProjectileEvent
                    final Projectile.Delayed<ThrownEnderpearl> thrownEnderpearl = Projectile.spawnProjectileFromRotationDelayed(ThrownEnderpearl::new, serverLevel, itemInHand, player, 0.0F, EnderpearlItem.PROJECTILE_SHOOT_POWER, 1.0F);
                    com.destroystokyo.paper.event.player.PlayerLaunchProjectileEvent event = new com.destroystokyo.paper.event.player.PlayerLaunchProjectileEvent((org.bukkit.entity.Player) player.getBukkitEntity(), org.bukkit.craftbukkit.inventory.CraftItemStack.asCraftMirror(itemInHand), (org.bukkit.entity.Projectile) thrownEnderpearl.projectile().getBukkitEntity());
                    if (event.callEvent() && thrownEnderpearl.attemptSpawn()) {
                        if (event.shouldConsume()) {
                            itemInHand.consume(1, player);
                        } else {
                            player.containerMenu.sendAllDataToRemote();
                        }

                        level.playSound(
                            null,
                            player.getX(),
                            player.getY(),
                            player.getZ(),
                            SoundEvents.ENDER_PEARL_THROW,
                            SoundSource.NEUTRAL,
                            0.5F,
                            0.4F / (level.getRandom().nextFloat() * 0.4F + 0.8F)
                        );
                        player.awardStat(Stats.ITEM_USED.get(this));
                    } else {
                    // Paper end - PlayerLaunchProjectileEvent
                        player.containerMenu.sendAllDataToRemote();
                        return InteractionResult.FAIL;
                    }
        """);
        source.insert("after EnderpearlItem/use(Level, Player, InteractionHand)/if", """
                // CraftBukkit end
        """);
        source.replace("before EnderpearlItem/use(Level, Player, InteractionHand)/call get", "after EnderpearlItem/use(Level, Player, InteractionHand)/int_literal", """
                // Paper - PlayerLaunchProjectileEvent - moved up
        """);
    }
}
