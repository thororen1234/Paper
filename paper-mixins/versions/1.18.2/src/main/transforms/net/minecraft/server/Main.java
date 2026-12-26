package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Main implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after access function", """
        import io.papermc.paper.world.ThreadedWorldUpgrader;
        """);
        source.insert("before Main/main(OptionSet)/path1", """
                    // Paper start - load config files for access below if needed
                    org.bukkit.configuration.file.YamlConfiguration bukkitConfiguration = loadConfigFile((File) optionset.valueOf("bukkit-settings"));
                    org.bukkit.configuration.file.YamlConfiguration spigotConfiguration = loadConfigFile((File) optionset.valueOf("spigot-settings"));
                    org.bukkit.configuration.file.YamlConfiguration paperConfiguration = loadConfigFile((File) optionset.valueOf("paper-settings"));
                    // Paper end

        """);
        source.replace("before Main/main(OptionSet)/file", "before Main/main(OptionSet)/minecraftsessionservice", """
                    org.spigotmc.SpigotConfig.disabledAdvancements = spigotConfiguration.getStringList("advancements.disabled"); // Paper - fix SPIGOT-5885, must be set early in init
                    // Paper start - fix SPIGOT-5824
                    File file;
                    File userCacheFile = new File("usercache.json");
                    if (optionset.has("universe")) {
                        file = (File) optionset.valueOf("universe"); // CraftBukkit
                        userCacheFile = new File(file, "usercache.json");
                    } else {
                        file = new File(bukkitConfiguration.getString("settings.world-container", "."));
                    }
                    // Paper end - fix SPIGOT-5824
                    YggdrasilAuthenticationService yggdrasilauthenticationservice = new com.destroystokyo.paper.profile.PaperAuthenticationService(Proxy.NO_PROXY); // Paper
        """);
        source.replace("Main/main(OptionSet)/usercache", """
                    GameProfileCache usercache = new GameProfileCache(gameprofilerepository, userCacheFile); // Paper - only move usercache.json into folder if --universe is used, not world-container
        """);
        source.insert("before Main/main(OptionSet)/thread", """
                    Class.forName(net.minecraft.world.entity.npc.VillagerTrades.class.getName());// Paper - load this sync so it won't fail later async
        """);
        source.insert("before Main/main(OptionSet)/call isHeadless", """
                        if(!Boolean.parseBoolean(System.getenv().getOrDefault("PAPER_DISABLE_SERVER_GUI", String.valueOf(false)))) // Paper
        """);
        source.insert("after Main/main(OptionSet)", """

            // Paper start - load config files
            private static org.bukkit.configuration.file.YamlConfiguration loadConfigFile(File configFile) throws Exception {
                org.bukkit.configuration.file.YamlConfiguration config = new org.bukkit.configuration.file.YamlConfiguration();
                if (configFile.exists()) {
                    try {
                        config.load(configFile);
                    } catch (Exception ex) {
                        throw new Exception("Failed to load configuration file: " + configFile.getName(), ex);
                    }
                }
                return config;
            }
            // Paper end

            // Paper start - fix and optimise world upgrading
            public static void convertWorldButItWorks(net.minecraft.resources.ResourceKey<net.minecraft.world.level.dimension.LevelStem> dimensionType, net.minecraft.world.level.storage.LevelStorageSource.LevelStorageAccess worldSession,
                                                      DataFixer dataFixer, Optional<net.minecraft.resources.ResourceKey<com.mojang.serialization.Codec<? extends net.minecraft.world.level.chunk.ChunkGenerator>>> generatorKey, boolean removeCaches) {
                int threads = Runtime.getRuntime().availableProcessors() * 3 / 8;
                final ThreadedWorldUpgrader worldUpgrader = new ThreadedWorldUpgrader(dimensionType, worldSession.getLevelId(), worldSession.levelPath.toFile(), threads, dataFixer, generatorKey, removeCaches);
                worldUpgrader.convert();
            }
            // Paper end - fix and optimise world upgrading
        """);
    }
}
