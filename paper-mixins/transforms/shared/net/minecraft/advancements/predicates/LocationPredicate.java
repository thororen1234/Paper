package io.papermc.paper.transforms.net.minecraft.advancements.predicates;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class LocationPredicate implements SourceMixin {

    @Override
    public void apply(final Source source) {
        if (source.version().equals("26.3")) {
            source.replace("LocationPredicate/matches(ServerLevel, double, double, double)/call dimension", """
                    if (this.dimension.isPresent() && this.dimension.get() != (io.papermc.paper.configuration.GlobalConfiguration.get().misc.strictAdvancementDimensionCheck ? level.dimension() : org.bukkit.craftbukkit.util.CraftDimensionUtil.getMainDimensionKey(level))) { // Paper - Add option for strict advancement dimension checks
            """);
        } else {
            source.replace("LocationPredicate/matches(ServerLevel, double, double, double)/call dimension", """
                    if (this.dimension.isPresent() && this.dimension.get() != (io.papermc.paper.configuration.GlobalConfiguration.get().advancements.strictDimensionCheck ? level.dimension() : org.bukkit.craftbukkit.util.CraftDimensionUtil.getMainDimensionKey(level))) { // Paper - Add option for strict advancement dimension checks
            """);
        }
    }
}
