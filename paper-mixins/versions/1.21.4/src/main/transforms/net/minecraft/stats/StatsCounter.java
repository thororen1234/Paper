package io.papermc.paper.transforms.net.minecraft.stats;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class StatsCounter implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before StatsCounter/increment(Player, Stat<?>, int)/use i", """
                // CraftBukkit start - fire Statistic events
                org.bukkit.event.Cancellable cancellable = org.bukkit.craftbukkit.event.CraftEventFactory.handleStatisticsIncrease(player, stat, this.getValue(stat), i);
                if (cancellable != null && cancellable.isCancelled()) {
                    return;
                }
                // CraftBukkit end
        """);
    }
}
