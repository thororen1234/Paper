package io.papermc.paper.transforms.net.minecraft.stats;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ServerStatsCounter implements SourceMixin {

    @Override
    public void apply(final Source source) {
        if (source.version().equals("26.3")) {
            source.insert("after ServerStatsCounter/<init>(MinecraftServer, Path)/if", """
                    // Paper start - Moved after stat fetching for player state file
                    // Moves the loading after vanilla loading, so it overrides the values.
                    // Disables saving any forced stats, so it stays at the same value (without enabling disableStatSaving)
                    // Fixes stat initialization to not cause a NullPointerException
                    // Spigot start
                    for (Map.Entry<net.minecraft.resources.Identifier, Integer> entry : org.spigotmc.SpigotConfig.forcedStats.entrySet()) {
                        Stat<net.minecraft.resources.Identifier> wrapper = Stats.CUSTOM.get(java.util.Objects.requireNonNull(BuiltInRegistries.CUSTOM_STAT.getValue(entry.getKey()))); // Paper - ensured by SpigotConfig#stats
                        this.stats.put(wrapper, entry.getValue().intValue());
                    }
                    // Spigot end
                    // Paper end - Moved after stat fetching for player state file
            """);
            source.insert("after ServerStatsCounter/save()/modifiers", "        if (org.spigotmc.SpigotConfig.disableStatSaving) return; // Spigot\n");
            source.insert("before ServerStatsCounter/setValue(Player, Stat<?>, int)/call setValue", """
                    if (org.spigotmc.SpigotConfig.disableStatSaving) return; // Spigot
                    if (stat.getType() == Stats.CUSTOM && stat.getValue() instanceof final net.minecraft.resources.Identifier key && org.spigotmc.SpigotConfig.forcedStats.get(key) != null) return; // Paper - disable saving forced stats
            """);
        } else {
            source.insert("after ServerStatsCounter/<init>(MinecraftServer, Path)/if", """
                    // Paper start - Moved after stat fetching for player state file
                    // Moves the loading after vanilla loading, so it overrides the values.
                    // Disables saving any forced stats, so it stays at the same value (without enabling disableStatSaving)
                    // Fixes stat initialization to not cause a NullPointerException
                    // Spigot start
                    for (final it.unimi.dsi.fastutil.objects.Object2IntMap.Entry<net.minecraft.core.Holder<net.minecraft.resources.Identifier>> entry : io.papermc.paper.configuration.GlobalConfiguration.get().stats.forcedCustomStatValues.object2IntEntrySet()) {
                        this.stats.put(Stats.CUSTOM.get(entry.getKey().value()), entry.getIntValue());
                    }
                    // Spigot end
                    // Paper end - Moved after stat fetching for player state file
            """);
            source.insert("after ServerStatsCounter/save()/modifiers", """
                    if (io.papermc.paper.configuration.GlobalConfiguration.get().stats.disableSaving) return; // Spigot
            """);
            source.insert("before ServerStatsCounter/setValue(Player, Stat<?>, int)/call setValue", """
                    if (io.papermc.paper.configuration.GlobalConfiguration.get().stats.disableSaving) return; // Spigot
                    if (stat.getType() == Stats.CUSTOM && stat.getValue() instanceof final net.minecraft.resources.Identifier key && io.papermc.paper.configuration.GlobalConfiguration.get().stats.forcedCustomStatValues.containsKey(BuiltInRegistries.CUSTOM_STAT.wrapAsHolder(key))) return; // Paper - disable saving forced stats
            """);
        }
    }
}
