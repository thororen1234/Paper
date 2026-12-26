package io.papermc.paper.transforms.net.minecraft.server.gui;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class GuiStatsComponent implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before GuiStatsComponent/a", "head GuiStatsComponent/block", """
            private static final DecimalFormat a = (DecimalFormat) SystemUtils.a(new DecimalFormat("########0.000"), (decimalformat) -> { // Paper - decompile error
        """);
        source.replace("after GuiStatsComponent/c", "after GuiStatsComponent/d", """
            private final String[] d = new String[12]; public String[] getStatEntries() { return this.d; } // Paper - change size, OBFHELPER
        """);
        source.insert("before GuiStatsComponent/b()/plus [1/2]", """
                // Paper start - Add tps entry
                double[] tps = org.bukkit.Bukkit.getTPS();
                String[] tpsAvg = new String[tps.length];

                for ( int g = 0; g < tps.length; g++) {
                    tpsAvg[g] = format( tps[g] );
                }
        """);
        source.insert("before GuiStatsComponent/b()/and", """
                getStatEntries()[2] = "TPS from last 1m, 5m, 15m: " + String.join(", ", tpsAvg);
                // Paper end

        """);
        source.insert("tail GuiStatsComponent", """

            // Paper - start Add tps entry
            private static String format(double tps) {
                return ( ( tps > 21.0 ) ? "*" : "" ) + Math.min( Math.round( tps * 100.0 ) / 100.0, 20.0 ); // only print * at 21, we commonly peak to 20.02 as the tick sleep is not accurate enough, stop the noise
            }
            // Paper end
        """);
    }
}
