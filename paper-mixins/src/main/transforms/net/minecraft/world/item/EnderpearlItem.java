package io.papermc.paper.transforms.net.minecraft.world.item;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EnderpearlItem implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("EnderpearlItem/use(Level, Player, InteractionHand)/call playSound", "");
        source.replace("EnderpearlItem/use(Level, Player, InteractionHand)/call spawnProjectileFromRotation", """
                    // CraftBukkit start
                    // Paper start - PlayerLaunchProjectileEvent
                    final Projectile.Delayed<ThrownEnderpearl> thrownEnderpearl = Projectile.spawnProjectileFromRotationDelayed(ThrownEnderpearl::new, serverLevel, itemStack, player, 0.0F, EnderpearlItem.PROJECTILE_SHOOT_POWER, 1.0F);
                    com.destroystokyo.paper.event.player.PlayerLaunchProjectileEvent event = new com.destroystokyo.paper.event.player.PlayerLaunchProjectileEvent((org.bukkit.entity.Player) player.getBukkitEntity(), org.bukkit.craftbukkit.inventory.CraftItemStack.asBukkitMirror(itemStack), (org.bukkit.entity.Projectile) thrownEnderpearl.projectile().getBukkitEntity());
                    if (event.callEvent() && thrownEnderpearl.attemptSpawn()) {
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
                            SoundEvents.ENDER_PEARL_THROW,
                            SoundSource.NEUTRAL,
                            0.5F,
                            0.4F / (level.getRandom().nextFloat() * 0.4F + 0.8F)
                        );
                        player.awardStat(Stats.ITEM_USED.get(this));
                    } else {
                        if (player instanceof net.minecraft.server.level.ServerPlayer serverPlayer) {
                            serverPlayer.deregisterEnderPearl(thrownEnderpearl.projectile());
                            serverPlayer.connection.send(new net.minecraft.network.protocol.game.ClientboundCooldownPacket(player.getCooldowns().getCooldownGroup(itemStack), 0)); // prevent visual desync of cooldown on the slot
                        }
                        // Paper end - PlayerLaunchProjectileEvent
                        player.containerMenu.forceHeldSlot(hand);
                        return InteractionResult.FAIL;
                    }
        """);
        source.insert("after EnderpearlItem/use(Level, Player, InteractionHand)/if", "        // CraftBukkit end\n");
        source.replace("before EnderpearlItem/use(Level, Player, InteractionHand)/call get", "after EnderpearlItem/use(Level, Player, InteractionHand)/call consume", """
                // Paper - PlayerLaunchProjectileEvent - moved up
        """);
    }
}
