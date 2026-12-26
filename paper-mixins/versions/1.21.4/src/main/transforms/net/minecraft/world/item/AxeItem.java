package io.papermc.paper.transforms.net.minecraft.world.item;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class AxeItem implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before AxeItem/useOn(UseOnContext)/instance_of", """
                        // Paper start - EntityChangeBlockEvent
                        if (!org.bukkit.craftbukkit.event.CraftEventFactory.callEntityChangeBlockEvent(player, clickedPos, optional.get())) {
                            return InteractionResult.PASS;
                        }
                        // Paper end
        """);
    }
}
