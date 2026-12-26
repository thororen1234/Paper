package io.papermc.paper.transforms.net.minecraft.stats;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ServerStatisticManager implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before package", """
        // mc-dev import
        """);
        source.insert("before ServerStatisticManager/<init>(MinecraftServer, File)/if", """
                // Spigot start
                for ( Map.Entry<MinecraftKey, Integer> entry : org.spigotmc.SpigotConfig.forcedStats.entrySet() )
                {
                    Statistic<MinecraftKey> wrapper = StatisticList.CUSTOM.b( entry.getKey() );
                    this.a.put( wrapper, entry.getValue().intValue() );
                }
                // Spigot end
        """);
        source.insert("head ServerStatisticManager/save()", """
                if ( org.spigotmc.SpigotConfig.disableStatSaving ) return; // Spigot
        """);
        source.insert("after ServerStatisticManager/setStatistic(EntityHuman, Statistic<?>, int)/i", """
                if ( org.spigotmc.SpigotConfig.disableStatSaving ) return; // Spigot
        """);
        source.replace("head ServerStatisticManager/a(StatisticWrapper<T>, String)", "after ServerStatisticManager/a(StatisticWrapper<T>, String)/iregistry", """
                // CraftBukkit - decompile error start
                Optional<MinecraftKey> optional = Optional.ofNullable(MinecraftKey.a(s));
                IRegistry<T> iregistry = statisticwrapper.getRegistry();
        """);
        source.replace("before ServerStatisticManager/a(StatisticWrapper<T>, String)/call getClass [1/2]", "tail ServerStatisticManager/a(StatisticWrapper<T>, String)", """
                return optional.flatMap(iregistry::getOptional).map(statisticwrapper::b);
                // CraftBukkit - decompile error end
        """);
        source.replace("before ServerStatisticManager/b()/it_unimi_dsi_fastutil_objects_object2intmap_entry", "before ServerStatisticManager/b()/statistic", """
                    Object2IntMap.Entry<Statistic<?>> it_unimi_dsi_fastutil_objects_object2intmap_entry = (Object2IntMap.Entry) objectiterator.next(); // Paper - decompile fix
        """);
    }
}
