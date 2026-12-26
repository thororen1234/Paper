package io.papermc.paper.transforms.net.minecraft.advancements.critereon;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class LocationPredicate implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("LocationPredicate/matches(ServerLevel, double, double, double)/not_equal_to",
        //? if >= 1.21.4 {
            """
                } else if (this.dimension.isPresent() && this.dimension.get() != (io.papermc.paper.configuration.GlobalConfiguration.get().misc.strictAdvancementDimensionCheck ? level.dimension() : org.bukkit.craftbukkit.util.CraftDimensionUtil.getMainDimensionKey(level))) { // Paper - Add option for strict advancement dimension checks
        """);
        //?} else {
        /*    """
                } else if (this.dimension.isPresent() && this.dimension.get() != (io.papermc.paper.configuration.GlobalConfiguration.get().misc.strictAdvancementDimensionCheck ? world.dimension() : org.bukkit.craftbukkit.util.CraftDimensionUtil.getMainDimensionKey(world))) { // Paper - Add option for strict advancement dimension checks
        """);
        *///?}
    }
}
