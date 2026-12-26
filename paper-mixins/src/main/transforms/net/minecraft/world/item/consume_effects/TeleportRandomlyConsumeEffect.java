package io.papermc.paper.transforms.net.minecraft.world.item.consume_effects;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class TeleportRandomlyConsumeEffect implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("TeleportRandomlyConsumeEffect/apply(Level, ItemStack, LivingEntity)/call randomTeleport", """
                    // CraftBukkit start - handle canceled status of teleport event
                    LivingEntity.RandomTeleportResult result = user.randomTeleport(xx, yy, zz, true, BlockTags.CONSUMABLE_DOES_NOT_TELEPORT_TO, org.bukkit.event.player.PlayerTeleportEvent.TeleportCause.CONSUMABLE_EFFECT);

                    // teleport event was canceled, no more tries
                    if (result == LivingEntity.RandomTeleportResult.EVENT_CANCELLED) break;
                    if (result == LivingEntity.RandomTeleportResult.SUCCESS) {
                        // CraftBukkit end
        """);
    }
}
