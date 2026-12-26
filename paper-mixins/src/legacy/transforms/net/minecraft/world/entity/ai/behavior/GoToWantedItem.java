package io.papermc.paper.transforms.net.minecraft.world.entity.ai.behavior;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class GoToWantedItem implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace(
            //? if >= 1.21.3 {
            "GoToWantedItem/create(Predicate<E>, float, boolean, int)/logical_complement",
            //?} else {
            /*"before GoToWantedItem/create(Predicate<E>, float, boolean, int)/logical_complement", "before GoToWantedItem/create(Predicate<E>, float, boolean, int)/call erase",
            *///?}
            """
                                    if (!(event.getTarget() instanceof org.bukkit.craftbukkit.entity.CraftItem)) { // Paper - only erase allay memory on non-item targets
        """);
        source.insert("after GoToWantedItem/create(Predicate<E>, float, boolean, int)/call erase", """
                                        return false; // Paper - only erase allay memory on non-item targets
        """);
    }
}
