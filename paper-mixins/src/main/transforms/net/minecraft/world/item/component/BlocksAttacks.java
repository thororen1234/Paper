package io.papermc.paper.transforms.net.minecraft.world.item.component;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BlocksAttacks implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("BlocksAttacks/disable(ServerLevel, LivingEntity, float, ItemStack)/user", """
            public void disable(final ServerLevel level, final LivingEntity user, final float baseSeconds, final ItemStack blockingWith, LivingEntity attacker) { // Paper
        """);
        source.replace("BlocksAttacks/disable(ServerLevel, LivingEntity, float, ItemStack)/call addCooldown", """
                        // Paper start
                        final io.papermc.paper.event.player.PlayerShieldDisableEvent shieldDisableEvent = new io.papermc.paper.event.player.PlayerShieldDisableEvent((org.bukkit.entity.Player) player.getBukkitEntity(), attacker.getBukkitEntity(), cooldownTicks);
                        if (!shieldDisableEvent.callEvent()) return;
                        player.getCooldowns().addCooldown(blockingWith, shieldDisableEvent.getCooldown());
                        // Paper end
        """);
    }
}
