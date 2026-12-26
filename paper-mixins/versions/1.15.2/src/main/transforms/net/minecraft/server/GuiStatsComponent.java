package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class GuiStatsComponent implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before GuiStatsComponent/a", "head GuiStatsComponent/block", """
            private static final DecimalFormat a = (DecimalFormat) SystemUtils.a(new DecimalFormat("########0.000"), (decimalformat) -> { // Paper - decompile error
        """);
    }
}
