package io.papermc.paper.transforms.net.minecraft.server.gui;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class StatsComponent implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after StatsComponent/tick()/l",
        //? if >= 1.21.4 {
            """
                // Paper start - Improve ServerGUI
                double[] tps = org.bukkit.Bukkit.getTPS();
                String[] tpsAvg = new String[tps.length];

                for (int g = 0; g < tps.length; g++) {
                    tpsAvg[g] = format(tps[g]);
                }
        """);
        //?} else {
        /*    """
                // Paper start - Improve ServerGUI
                double[] tps = org.bukkit.Bukkit.getTPS();
                String[] tpsAvg = new String[tps.length];

                for ( int g = 0; g < tps.length; g++) {
                    tpsAvg[g] = format( tps[g] );
                }
        """);
        *///?}
        source.insert("before StatsComponent/tick()/and", """
                this.msgs[2] = "TPS from last 1m, 5m, 15m: " + String.join(", ", tpsAvg);
                // Paper end - Improve ServerGUI
        """);
        source.insert("tail StatsComponent", """

            // Paper start - Improve ServerGUI
            private static String format(double tps) {
                return (( tps > 21.0 ) ? "*" : "") + Math.min(Math.round(tps * 100.0) / 100.0, 20.0); // only print * at 21, we commonly peak to 20.02 as the tick sleep is not accurate enough, stop the noise
            }
            // Paper end - Improve ServerGUI
        """);
    }
}
