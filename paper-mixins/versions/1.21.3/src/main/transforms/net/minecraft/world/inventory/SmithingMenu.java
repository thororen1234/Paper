package io.papermc.paper.transforms.net.minecraft.world.inventory;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class SmithingMenu implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("tail SmithingMenu/slotsChanged(Container)", """
                org.bukkit.craftbukkit.event.CraftEventFactory.callPrepareResultEvent(this, RESULT_SLOT); // Paper - Add PrepareResultEvent
        """);
    }
}
