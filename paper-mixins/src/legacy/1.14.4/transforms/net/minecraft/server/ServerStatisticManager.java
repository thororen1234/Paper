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
        source.insert("after ServerStatisticManager/setStatistic(EntityHuman, Statistic<?>, int)/i", """
                if ( org.spigotmc.SpigotConfig.disableStatSaving ) return; // Spigot
        """);
        source.replace("head ServerStatisticManager/a(StatisticWrapper<T>, String)", "after ServerStatisticManager/a(StatisticWrapper<T>, String)/iregistry", """
                Optional<MinecraftKey> optional = Optional.ofNullable(MinecraftKey.a(s));
                IRegistry<T> iregistry = statisticwrapper.getRegistry();
        """);
        source.replace("ServerStatisticManager/a(StatisticWrapper<T>, String)/assignment", """
                Optional<T> optional2 = optional.flatMap(iregistry::getOptional);
        """);
        source.replace("before ServerStatisticManager/a(StatisticWrapper<T>, String)/return", "tail ServerStatisticManager/a(StatisticWrapper<T>, String)", """
                return optional2.map(statisticwrapper::b);
        """);
    }
}
