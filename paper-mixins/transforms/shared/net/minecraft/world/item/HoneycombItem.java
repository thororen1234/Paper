package io.papermc.paper.transforms.net.minecraft.world.item;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class HoneycombItem implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before HoneycombItem/useOn(UseOnContext)/serverPlayer", """
                    // Paper start - EntityChangeBlockEvent
                    if (!org.bukkit.craftbukkit.event.CraftEventFactory.callEntityChangeBlockEvent(player, pos, waxedState)) {
                        if (!player.isCreative()) {
                            player.containerMenu.forceHeldSlot(context.getHand());
                        }
                        return InteractionResult.PASS;
                    }
                    // Paper end
        """);
    }
}
