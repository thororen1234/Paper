package io.papermc.paper.transforms.net.minecraft.stats;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class StatisticManager implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before StatisticManager/b(EntityHuman, Statistic<?>, int)/call setStatistic", """
                // CraftBukkit start - fire Statistic events
                org.bukkit.event.Cancellable cancellable = org.bukkit.craftbukkit.event.CraftEventFactory.handleStatisticsIncrease(entityhuman, statistic, this.getStatisticValue(statistic), j);
                if (cancellable != null && cancellable.isCancelled()) {
                    return;
                }
                // CraftBukkit end
        """);
    }
}
