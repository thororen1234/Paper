package io.papermc.paper.transforms.net.minecraft.stats;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class StatsCounter implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before StatsCounter/increment(Player, Stat<?>, int)/call setValue", """
                // CraftBukkit start - fire Statistic events
                org.bukkit.event.Cancellable cancellable = org.bukkit.craftbukkit.event.CraftEventFactory.handleStatisticsIncrease(player, stat, this.getValue(stat), result);
                if (cancellable != null && cancellable.isCancelled()) {
                    return;
                }
                // CraftBukkit end
        """);
    }
}
