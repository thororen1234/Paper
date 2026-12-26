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
    }
}
