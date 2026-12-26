package io.papermc.paper.transforms.net.minecraft.world.inventory;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ItemCombinerMenu implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after ItemCombinerMenu/slotsChanged(Container)/call createResult",
        //? if >= 1.19.4 {
            """
                    org.bukkit.craftbukkit.event.CraftEventFactory.callPrepareResultEvent(this, this instanceof SmithingMenu ? 3 : 2); // Paper
        """);
        //?} else {
        /*    """
                    org.bukkit.craftbukkit.event.CraftEventFactory.callPrepareResultEvent(this, 2); // Paper
        """);
        *///?}
    }
}
