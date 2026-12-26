package io.papermc.paper.transforms.net.minecraft.world.item.consume_effects;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class TeleportRandomlyConsumeEffect implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("TeleportRandomlyConsumeEffect/apply(Level, ItemStack, LivingEntity)/use d", """
                    // CraftBukkit start - handle canceled status of teleport event
                    java.util.Optional<Boolean> status = entity.randomTeleport(d, d1, d2, true, org.bukkit.event.player.PlayerTeleportEvent.TeleportCause.CHORUS_FRUIT);

                    // teleport event was canceled, no more tries
                    if (status.isEmpty()) break;
                    if (status.get()) {
                        // CraftBukkit end
        """);
    }
}
