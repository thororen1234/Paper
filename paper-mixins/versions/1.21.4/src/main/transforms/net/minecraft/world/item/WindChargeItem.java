package io.papermc.paper.transforms.net.minecraft.world.item;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class WindChargeItem implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("WindChargeItem/use(Level, Player, InteractionHand)/use Projectile", """
                    final Projectile.Delayed<WindCharge> windCharge = Projectile.spawnProjectileFromRotationDelayed( // Paper - PlayerLaunchProjectileEvent
        """);
        source.insert("after WindChargeItem/use(Level, Player, InteractionHand)/call spawnProjectileFromRotation", """
                    // Paper start - PlayerLaunchProjectileEvent
                    com.destroystokyo.paper.event.player.PlayerLaunchProjectileEvent event = new com.destroystokyo.paper.event.player.PlayerLaunchProjectileEvent((org.bukkit.entity.Player) player.getBukkitEntity(), org.bukkit.craftbukkit.inventory.CraftItemStack.asCraftMirror(itemInHand), (org.bukkit.entity.Projectile) windCharge.projectile().getBukkitEntity());
                    if (!event.callEvent() || !windCharge.attemptSpawn()) {
                        player.containerMenu.sendAllDataToRemote();
                        if (player instanceof net.minecraft.server.level.ServerPlayer serverPlayer) {
                            serverPlayer.connection.send(new net.minecraft.network.protocol.game.ClientboundCooldownPacket(player.getCooldowns().getCooldownGroup(itemInHand), 0)); // prevent visual desync of cooldown on the slot
                        }
                        return InteractionResult.FAIL;
                    }

                    player.awardStat(Stats.ITEM_USED.get(this));
                    if (event.shouldConsume()) itemInHand.consume(1, player);
                    else if (!player.hasInfiniteMaterials()) {
                        player.containerMenu.sendAllDataToRemote();
                    }
                    // Paper end - PlayerLaunchProjectileEvent
        """);
        source.replace("before WindChargeItem/use(Level, Player, InteractionHand)/call get", "after WindChargeItem/use(Level, Player, InteractionHand)/int_literal", """
                // Paper - PlayerLaunchProjectileEvent; moved up
        """);
    }
}
