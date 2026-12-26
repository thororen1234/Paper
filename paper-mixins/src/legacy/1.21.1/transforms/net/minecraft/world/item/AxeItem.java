package io.papermc.paper.transforms.net.minecraft.world.item;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class AxeItem implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert(
            //? if >= 1.21.3 {
            "before AxeItem/useOn(UseOnContext)/instance_of",
            //?} else {
            /*"after AxeItem/useOn(UseOnContext)/itemStack",
            *///?}
            """
                        // Paper start - EntityChangeBlockEvent
                        if (!org.bukkit.craftbukkit.event.CraftEventFactory.callEntityChangeBlockEvent(player, blockPos, optional.get())) {
                            return InteractionResult.PASS;
                        }
                        // Paper end
        """);
    }
}
