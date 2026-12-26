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
                    com.destroystokyo.paper.event.player.PlayerLaunchProjectileEvent event = new com.destroystokyo.paper.event.player.PlayerLaunchProjectileEvent((org.bukkit.entity.Player) user.getBukkitEntity(), org.bukkit.craftbukkit.inventory.CraftItemStack.asCraftMirror(itemStack), (org.bukkit.entity.Projectile) windCharge.projectile().getBukkitEntity());
                    if (!event.callEvent() || !windCharge.attemptSpawn()) {
                        user.containerMenu.sendAllDataToRemote();
                        if (user instanceof net.minecraft.server.level.ServerPlayer player) {
                            player.connection.send(new net.minecraft.network.protocol.game.ClientboundCooldownPacket(user.getCooldowns().getCooldownGroup(itemStack), 0)); // prevent visual desync of cooldown on the slot
                        }
                        return InteractionResult.FAIL;
                    }

                    user.awardStat(Stats.ITEM_USED.get(this));
                    if (event.shouldConsume()) itemStack.consume(1, user);
                    else if (!user.hasInfiniteMaterials()) {
                        user.containerMenu.sendAllDataToRemote();
                    }
                    // Paper end - PlayerLaunchProjectileEvent
        """);
        source.replace("before WindChargeItem/use(Level, Player, InteractionHand)/call get", "after WindChargeItem/use(Level, Player, InteractionHand)/int_literal", "");
    }
}
