package io.papermc.paper.transforms.net.minecraft.world.item;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ItemChorusFruit implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before ItemChorusFruit/a(ItemStack, World, EntityLiving)/boolean_literal", "before ItemChorusFruit/a(ItemStack, World, EntityLiving)/soundeffect", """
                        // CraftBukkit start - handle canceled status of teleport event
                        java.util.Optional<Boolean> status = entityliving.safeTeleport(d3, d4, d5, true, org.bukkit.event.player.PlayerTeleportEvent.TeleportCause.CHORUS_FRUIT);

                        if (!status.isPresent()) {
                            // teleport event was canceled, no more tries
                            break;
                        }

                        if (status.get()) {
                            // CraftBukkit end
        """);
    }
}
