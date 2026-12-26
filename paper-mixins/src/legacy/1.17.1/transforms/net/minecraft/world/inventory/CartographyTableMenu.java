package io.papermc.paper.transforms.net.minecraft.world.inventory;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class CartographyTableMenu implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("tail CartographyTableMenu/slotsChanged(Container)",
        //? if >= 1.19.4 {
            """
                org.bukkit.craftbukkit.event.CraftEventFactory.callPrepareResultEvent(this, RESULT_SLOT); // Paper
        """);
        //?} else {
        /*    """
                org.bukkit.craftbukkit.event.CraftEventFactory.callPrepareResultEvent(this, 2); // Paper
        """);
        *///?}
    }
}
