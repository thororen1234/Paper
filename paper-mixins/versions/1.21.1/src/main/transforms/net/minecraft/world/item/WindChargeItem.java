package io.papermc.paper.transforms.net.minecraft.world.item;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class WindChargeItem implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before WindChargeItem/use(Level, Player, InteractionHand)/if", """
                ItemStack itemStack = user.getItemInHand(hand); // Paper - PlayerLaunchProjectileEvent; moved from below
                boolean shouldConsume = true; // Paper - PlayerLaunchProjectileEvent
        """);
        source.replace("after WindChargeItem/use(Level, Player, InteractionHand)/call getXRot", "after WindChargeItem/use(Level, Player, InteractionHand)/call addFreshEntity", """
                    // Paper start - PlayerLaunchProjectileEvent
                    com.destroystokyo.paper.event.player.PlayerLaunchProjectileEvent event = new com.destroystokyo.paper.event.player.PlayerLaunchProjectileEvent((org.bukkit.entity.Player) user.getBukkitEntity(), org.bukkit.craftbukkit.inventory.CraftItemStack.asCraftMirror(itemStack), (org.bukkit.entity.Projectile) windCharge.getBukkitEntity());
                    if (!event.callEvent() || !world.addFreshEntity(windCharge)) {
                        user.containerMenu.sendAllDataToRemote();
                        if (user instanceof net.minecraft.server.level.ServerPlayer player) {
                            player.connection.send(new net.minecraft.network.protocol.game.ClientboundCooldownPacket(this, 0)); // prevent visual desync of cooldown on the slot
                        }
                        return InteractionResultHolder.fail(itemStack);
                    }

                    shouldConsume = event.shouldConsume();
                    if (!shouldConsume && !user.hasInfiniteMaterials()) {
                        user.containerMenu.sendAllDataToRemote();
                    }
                    // Paper end - PlayerLaunchProjectileEvent
        """);
        source.replace("WindChargeItem/use(Level, Player, InteractionHand)/itemStack", "");
        source.replace("after WindChargeItem/use(Level, Player, InteractionHand)/call get", "before WindChargeItem/use(Level, Player, InteractionHand)/return", """
                if (shouldConsume) itemStack.consume(1, user); // Paper - PlayerLaunchProjectileEvent
        """);
    }
}
