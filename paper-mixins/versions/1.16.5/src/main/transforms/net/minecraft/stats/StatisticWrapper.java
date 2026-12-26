package io.papermc.paper.transforms.net.minecraft.stats;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class StatisticWrapper implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before StatisticWrapper/b(T)", """
            public final Statistic<T> get(T t) { return this.b(t); }; // Paper - OBFHELPER
        """);
    }
}
