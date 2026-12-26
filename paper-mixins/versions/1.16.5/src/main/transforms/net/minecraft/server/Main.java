package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Main implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after access function", """
        import io.papermc.paper.world.ThreadedWorldUpgrader;
        """);
        source.insert("after access worldupdate", """
        import net.minecraft.world.entity.npc.VillagerTrades;
        """);
        source.insert("before Main", """
        // CraftBukkit start
        import net.minecraft.SharedConstants;
        import net.minecraft.world.level.dimension.DimensionManager;
        import net.minecraft.world.level.dimension.WorldDimension;
        // CraftBukkit end

        """);
        source.replace("before Main/main(String[])", "head Main/main(String[])", """
            public static void main(final OptionSet optionset) { // CraftBukkit - replaces main(String[] astring)
                /* CraftBukkit start - Replace everything
        """);
        source.insert("after Main/main(String[])/if [1/8]", """
                    */ // CraftBukkit end
        """);
        source.insert("before Main/main(String[])/use CrashReport", """
                try {
        """);
        source.replace("before Main/main(String[])/path", "after Main/main(String[])/dedicatedserversettings", """
                    java.nio.file.Path java_nio_file_path = Paths.get("server.properties");
                    DedicatedServerSettings dedicatedserversettings = new DedicatedServerSettings(iregistrycustom_dimension, optionset); // CraftBukkit - CLI argument support
        """);
        source.replace("before Main/main(String[])/path1", "after Main/main(String[])/eula", """
                    // Paper start - load config files for access below if needed
                    org.bukkit.configuration.file.YamlConfiguration bukkitConfiguration = loadConfigFile((File) optionset.valueOf("bukkit-settings"));
                    org.bukkit.configuration.file.YamlConfiguration spigotConfiguration = loadConfigFile((File) optionset.valueOf("spigot-settings"));
                    org.bukkit.configuration.file.YamlConfiguration paperConfiguration = loadConfigFile((File) optionset.valueOf("paper-settings"));
                    // Paper end
        """);
        source.replace("before Main/main(String[])/use optionspec1", "after Main/main(String[])/call toAbsolutePath", """
                    java.nio.file.Path java_nio_file_path1 = Paths.get("eula.txt");
                    EULA eula = new EULA(java_nio_file_path1);

                    if (optionset.has("initSettings")) { // CraftBukkit
                        Main.LOGGER.info("Initialized '{}' and '{}'", java_nio_file_path.toAbsolutePath(), java_nio_file_path1.toAbsolutePath());
        """);
        source.replace("Main/main(String[])/use eula", """
                    // Spigot Start
                    boolean eulaAgreed = Boolean.getBoolean( "com.mojang.eula.agree" );
                    if ( eulaAgreed )
                    {
                        System.err.println( "You have used the Spigot command line EULA agreement flag." );
                        System.err.println( "By using this setting you are indicating your agreement to Mojang's EULA (https://account.mojang.com/documents/minecraft_eula)." );
                        System.err.println( "If you do not agree to the above EULA please stop your server and remove this flag immediately." );
                    }
                    // Spigot End
                    if (!eula.a() && !eulaAgreed) { // Spigot
        """);
        source.replace("before Main/main(String[])/file", "before Main/main(String[])/minecraftsessionservice", """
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
        source.replace("before Main/main(String[])/usercache", "after Main/main(String[])/s", """
                    UserCache usercache = new UserCache(gameprofilerepository, userCacheFile); // Paper - only move usercache.json into folder if --universe is used, not world-container
                    // CraftBukkit start
                    String s = (String) Optional.ofNullable(optionset.valueOf("world")).orElse(dedicatedserversettings.getProperties().levelName);
        """);
        source.replace("after Main/main(String[])/convertable", "after Main/main(String[])/convertable_conversionsession", """
                    Convertable.ConversionSession convertable_conversionsession = convertable.c(s, WorldDimension.OVERWORLD);
        """);
        source.replace("Main/main(String[])/flag", """
                    boolean flag = optionset.has("safeMode");
        """);
        source.insert("after Main/main(String[])/call toFile", """
                    // CraftBukkit start
                    File bukkitDataPackFolder = new File(convertable_conversionsession.getWorldFolder(SavedFile.DATAPACKS).toFile(), "bukkit");
                    if (!bukkitDataPackFolder.exists()) {
                        bukkitDataPackFolder.mkdirs();
                    }
                    File mcMeta = new File(bukkitDataPackFolder, "pack.mcmeta");
                    try {
                        com.google.common.io.Files.write("{\\n"
                                + "    \\"pack\\": {\\n"
                                + "        \\"description\\": \\"Data pack for resources provided by Bukkit plugins\\",\\n"
                                + "        \\"pack_format\\": " + SharedConstants.getGameVersion().getPackVersion() + "\\n"
                                + "    }\\n"
                                + "}\\n", mcMeta, com.google.common.base.Charsets.UTF_8);
                    } catch (java.io.IOException ex) {
                        throw new RuntimeException("Could not initialize Bukkit datapack", ex);
                    }
                    // CraftBukkit end
        """);
        source.insert("after Main/main(String[])/call i", """
                    /*
        """);
        source.insert("before Main/main(String[])/dedicatedserver", """
                    */
                    Class.forName(VillagerTrades.class.getName());// Paper - load this sync so it won't fail later async
        """);
        source.replace("Main/main(String[])/dedicatedserver1", """
                        DedicatedServer dedicatedserver1 = new DedicatedServer(optionset, datapackconfiguration1, thread, iregistrycustom_dimension, convertable_conversionsession, resourcepackrepository, datapackresources, null, dedicatedserversettings, DataConverterRegistry.a(), minecraftsessionservice, gameprofilerepository, usercache, WorldLoadListenerLogger::new);
        """);
        source.insert("before Main/main(String[])/call d", """
                        /*
        """);
        source.replace("Main/main(String[])/flag1", """
                        */
                        boolean flag1 = !optionset.has("nogui") && !optionset.nonOptionArguments().contains("nogui");
        """);
        source.insert("before Main/main(String[])/call isHeadless", """
                        if(!Boolean.parseBoolean(System.getenv().getOrDefault("PAPER_DISABLE_SERVER_GUI", String.valueOf(false)))) // Paper
        """);
        source.insert("before Main/main(String[])/return [6/6]", """
                        if (optionset.has("port")) {
                            int port = (Integer) optionset.valueOf("port");
                            if (port > 0) {
                                dedicatedserver1.setPort(port);
                            }
                        }

        """);
        source.insert("before Main/main(String[])/anonymous", """
                    /* CraftBukkit start
        """);
        source.insert("before Main/main(String[])/exception1", """
                    */ // CraftBukkit end
        """);
        source.replace("before Main/convertWorld(Convertable.ConversionSession, DataFixer, boolean, BooleanSupplier, ImmutableSet<ResourceKey<World>>)", "before Main/convertWorld(Convertable.ConversionSession, DataFixer, boolean, BooleanSupplier, ImmutableSet<ResourceKey<World>>)/worldupgrader", """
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
            public static void convertWorldButItWorks(ResourceKey<WorldDimension> dimensionType, ResourceKey<DimensionManager> worldKey, String worldName,
                                                      DataFixer dataFixer, boolean removeCaches) {
                int threads = Runtime.getRuntime().availableProcessors() * 3 / 8;
                final ThreadedWorldUpgrader worldUpgrader = new ThreadedWorldUpgrader(dimensionType, worldKey, worldName, threads, dataFixer, removeCaches);
                worldUpgrader.convert();
            }
            // Paper end - fix and optimise world upgrading

            public static void convertWorld(Convertable.ConversionSession convertable_conversionsession, DataFixer datafixer, boolean flag, BooleanSupplier booleansupplier, ImmutableSet<ResourceKey<DimensionManager>> immutableset) { // CraftBukkit
                Main.LOGGER.info("Forcing world upgrade! {}", convertable_conversionsession.getLevelName()); // CraftBukkit
        """);
    }
}
