package io.papermc.paper.transforms.net.minecraft.world.item;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class CushionItem implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before CushionItem/useOn(UseOnContext)/call addFreshEntity", """
                    // Paper start
                    if (org.bukkit.craftbukkit.event.CraftEventFactory.callEntityPlaceEvent(context, cushion).isCancelled()) {
                        return InteractionResult.FAIL;
                    }
                    // Paper end
        """);
    }
}
