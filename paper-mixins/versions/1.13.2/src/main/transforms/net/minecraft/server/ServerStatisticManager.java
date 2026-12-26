package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ServerStatisticManager implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before ServerStatisticManager/<init>(MinecraftServer, File)/if", """
                // Spigot start
                for ( Map.Entry<MinecraftKey, Integer> entry : org.spigotmc.SpigotConfig.forcedStats.entrySet() )
                {
                    Statistic<MinecraftKey> wrapper = StatisticList.CUSTOM.b( entry.getKey() );
                    this.a.put( wrapper, entry.getValue().intValue() );
                }
                // Spigot end
        """);
        source.insert("head ServerStatisticManager/a()", """
                if ( org.spigotmc.SpigotConfig.disableStatSaving ) return; // Spigot
        """);
        source.insert("head ServerStatisticManager/setStatistic(EntityHuman, Statistic<?>, int)", """
                if ( org.spigotmc.SpigotConfig.disableStatSaving ) return; // Spigot
        """);
    }
}
