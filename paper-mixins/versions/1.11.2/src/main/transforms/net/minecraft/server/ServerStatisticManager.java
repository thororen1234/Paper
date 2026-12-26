package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ServerStatisticManager implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("tail ServerStatisticManager/<init>(MinecraftServer, File)", """
                // Spigot start
                for ( String name : org.spigotmc.SpigotConfig.forcedStats.keySet() )
                {
                    StatisticWrapper wrapper = new StatisticWrapper();
                    wrapper.a( org.spigotmc.SpigotConfig.forcedStats.get( name ) );
                    a.put( StatisticList.getStatistic( name ), wrapper );
                }
                // Spigot end
        """);
        source.insert("head ServerStatisticManager/b()", """
                if ( org.spigotmc.SpigotConfig.disableStatSaving ) return; // Spigot
        """);
        source.insert("head ServerStatisticManager/setStatistic(EntityHuman, Statistic, int)", """
                if ( org.spigotmc.SpigotConfig.disableStatSaving ) return; // Spigot
        """);
        source.insert("after ServerStatisticManager/a(String)/iterator", """
                    java.util.List<String> invalidStats = com.google.common.collect.Lists.newArrayList(); // Paper
        """);
        source.insert("tail ServerStatisticManager/a(String)/block [12/12]", """
                            if (com.destroystokyo.paper.PaperConfig.removeInvalidStatistics) invalidStats.add((String) entry.getKey()); // Paper
        """);
        source.insert("after ServerStatisticManager/a(String)/while_loop", """

                    // Paper start - Remove invalid statistics
                    for (String invalid : invalidStats) {
                        jsonobject.remove(invalid);
                        ServerStatisticManager.b.info("Removing invalid statistic: " + invalid);
                    }
                    // Paper end
        """);
    }
}
