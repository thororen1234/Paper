package io.papermc.paper.transforms.net.minecraft.world.item;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class HoneycombItem implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before HoneycombItem/useOn(UseOnContext)/if", """
                    // Paper start - EntityChangeBlockEvent
                    if (org.bukkit.craftbukkit.event.CraftEventFactory.callEntityChangeBlockEvent(player, blockPos, state).isCancelled()) {
                        if (!player.isCreative()) {
                            player.containerMenu.sendAllDataToRemote();
                        }
                        return InteractionResult.PASS;
                    }
                    // Paper end
        """);
    }
}
