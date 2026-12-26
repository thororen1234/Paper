package io.papermc.paper.transforms.net.minecraft.stats;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ServerStatsCounter implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("tail ServerStatsCounter/<init>(MinecraftServer, File)", """
                // Paper start - Moved after stat fetching for player state file
                // Moves the loading after vanilla loading, so it overrides the values.
                // Disables saving any forced stats, so it stays at the same value (without enabling disableStatSaving)
                // Fixes stat initialization to not cause a NullPointerException
                // Spigot start
                for (Map.Entry<ResourceLocation, Integer> entry : org.spigotmc.SpigotConfig.forcedStats.entrySet()) {
                    Stat<ResourceLocation> wrapper = Stats.CUSTOM.get(java.util.Objects.requireNonNull(BuiltInRegistries.CUSTOM_STAT.getValue(entry.getKey()))); // Paper - ensured by SpigotConfig#stats
                    this.stats.put(wrapper, entry.getValue().intValue());
                }
                // Spigot end
                // Paper end - Moved after stat fetching for player state file
        """);
        source.insert("head ServerStatsCounter/save()", """
                if (org.spigotmc.SpigotConfig.disableStatSaving) return; // Spigot
        """);
        source.insert("head ServerStatsCounter/setValue(Player, Stat<?>, int)/block", """
                if (org.spigotmc.SpigotConfig.disableStatSaving) return; // Spigot
                if (stat.getType() == Stats.CUSTOM && stat.getValue() instanceof final ResourceLocation resourceLocation && org.spigotmc.SpigotConfig.forcedStats.get(resourceLocation) != null) return; // Paper - disable saving forced stats
        """);
    }
}
