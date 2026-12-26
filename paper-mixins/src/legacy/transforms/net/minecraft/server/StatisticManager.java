package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class StatisticManager implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before StatisticManager/b(EntityHuman, Statistic, int)/plus", """
                    // CraftBukkit start - fire Statistic events
                    org.bukkit.event.Cancellable cancellable = org.bukkit.craftbukkit.event.CraftEventFactory.handleStatisticsIncrease(entityhuman, statistic, this.getStatisticValue(statistic), i);
                    if (cancellable != null && cancellable.isCancelled()) {
                        return;
                    }
                    // CraftBukkit end
        """);
        source.replace("before StatisticManager/b(Statistic)/return", "tail StatisticManager/b(Statistic)", """
                return statisticwrapper != null ? (T) statisticwrapper.b() : null; // CraftBukkit - fix decompile error
        """);
    }
}
