package io.papermc.paper.transforms.net.minecraft.world;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Container implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace(
            //? if >= 1.21.3 {
            "tail Container/getOwner()", "after Container/getOwner()",
            //?} else {
            /*"tail Container/getOwner()", "head Container/getOwner()",
            *///?}
            """
            org.bukkit.inventory.@org.jetbrains.annotations.Nullable InventoryHolder getOwner(); // Paper - annotation
        """);
    }
}
