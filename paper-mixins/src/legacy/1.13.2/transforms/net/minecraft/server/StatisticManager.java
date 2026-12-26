package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class StatisticManager implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert(
            //? if >= 1.13.2 {
            "head StatisticManager/b(EntityHuman, Statistic<?>, int)",
            //?} else {
            /*"head StatisticManager/b(EntityHuman, Statistic, int)",
            *///?}
            """
                // CraftBukkit start - fire Statistic events
                org.bukkit.event.Cancellable cancellable = org.bukkit.craftbukkit.event.CraftEventFactory.handleStatisticsIncrease(entityhuman, statistic, this.getStatisticValue(statistic), i);
                if (cancellable != null && cancellable.isCancelled()) {
                    return;
                }
                // CraftBukkit end
        """);
    }
}
