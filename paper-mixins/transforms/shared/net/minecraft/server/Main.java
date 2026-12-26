package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Main implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("Main/main(String[])/args", """
            public static void main(final OptionSet options) { // CraftBukkit - replaces main(String[] args)
                io.papermc.paper.log.LogManagerShutdownThread.hook(); // Paper - Improved watchdog support
        """);
        source.insert("before Main/main(String[])/parser", "        /* CraftBukkit start - Replace everything\n");
        source.insert("after Main/main(String[])/if [1/12]", """
                    */ // CraftBukkit end
                try {
        """);
        source.replace("Main/main(String[])/pidFilePath", "            Path pidFilePath = (Path) options.valueOf(\"pidFile\"); // CraftBukkit\n");
        source.replace("before Main/main(String[])/call preload", "after Main/main(String[])/use jfrProfilingOption", """
                    // Paper start - Perf: Run CrashReport preload asynchronously
                    // The actual result is discarded/irrelevant, but hardware and software info is memoized
                    Thread.ofPlatform().daemon().name("CrashReport preload thread").start(CrashReport::preload);
                    // Paper end - Perf: Run CrashReport preload asynchronously
                    if (options.has("jfrProfile")) { // CraftBukkit
        """);
        if (source.version().equals("26.3")) {
            source.insert("before Main/main(String[])/call bootStrap", "            io.papermc.paper.plugin.PluginInitializerManager.load(options); // Paper\n");
        } else {
            source.insert("before Main/main(String[])/call bootStrap", """
                        io.papermc.paper.configuration.PaperConfigurationsInitializer.load(options); // Paper - load the early global config fields before anything that needs them
                        io.papermc.paper.plugin.PluginInitializerManager.load(options); // Paper
            """);
        }
        source.insert("before Main/main(String[])/call startTimerHackThread", """
                    // Paper start - Perf: Init DataConverter asynchronously
                    // Init for both of these are fairly expensive class-loading wise. Both are called again below/in MinecraftServer.spin,
                    // so failure during class init will become visible there.
                    Thread.ofPlatform().daemon().name("DataConverter MCTypeRegistry init thread").start(ca.spottedleaf.dataconverter.minecraft.datatypes.MCTypeRegistry::init);
                    Thread.ofPlatform().daemon().name("DataFixers init thread").start(DataFixers::getDataFixer);
                    // Paper end - Perf: Init DataConverter asynchronously
        """);
        source.replace("Main/main(String[])/settings", """
                    DedicatedServerSettings settings = new DedicatedServerSettings(options); // CraftBukkit - CLI argument support
        """);
        source.insert("before Main/main(String[])/call configure", """
                    // Paper start
                    if (options.has("forceUpgrade") || options.has("recreateRegionFiles")) {
                        LOGGER.error("World upgrade and region file recreation are not yet implemented in Paper 26.1.");
                        return;
                    }
                    // Paper end
        """);
        if (source.version().equals("26.3")) {
            source.replace("Main/main(String[])/use initSettings", """
                        // Paper start - load config files early for access below if needed
                        org.bukkit.configuration.file.YamlConfiguration bukkitConfiguration = io.papermc.paper.configuration.PaperConfigurations.loadLegacyConfigFile((File) options.valueOf("bukkit-settings"));
                        org.bukkit.configuration.file.YamlConfiguration spigotConfiguration = io.papermc.paper.configuration.PaperConfigurations.loadLegacyConfigFile((File) options.valueOf("spigot-settings"));
                        // Paper end - load config files early for access below if needed
                        if (options.has("initSettings")) { // CraftBukkit
                            // CraftBukkit start - SPIGOT-5761: Create bukkit.yml and commands.yml if not present
                            File configFile = (File) options.valueOf("bukkit-settings");
                            org.bukkit.configuration.file.YamlConfiguration configuration = org.bukkit.configuration.file.YamlConfiguration.loadConfiguration(configFile);
                            configuration.options().copyDefaults(true);
                            configuration.setDefaults(org.bukkit.configuration.file.YamlConfiguration.loadConfiguration(new java.io.InputStreamReader(Main.class.getClassLoader().getResourceAsStream("configurations/bukkit.yml"), java.nio.charset.StandardCharsets.UTF_8)));
                            configuration.save(configFile);

                            File commandFile = (File) options.valueOf("commands-settings");
                            org.bukkit.configuration.file.YamlConfiguration commandsConfiguration = org.bukkit.configuration.file.YamlConfiguration.loadConfiguration(commandFile);
                            commandsConfiguration.options().copyDefaults(true);
                            commandsConfiguration.setDefaults(org.bukkit.configuration.file.YamlConfiguration.loadConfiguration(new java.io.InputStreamReader(Main.class.getClassLoader().getResourceAsStream("configurations/commands.yml"), java.nio.charset.StandardCharsets.UTF_8)));
                            commandsConfiguration.save(commandFile);
                            // CraftBukkit end
            """);
            source.replace("Main/main(String[])/call hasAgreedToEULA", """
                        // Paper start - eula system property
                        boolean eulaAgreed = Boolean.getBoolean("com.mojang.eula.agree");
                        if (eulaAgreed) {
                            LOGGER.warn("You have used the Paper command line EULA agreement flag.");
                            LOGGER.warn("By using this setting you are indicating your agreement to Mojang's EULA (https://aka.ms/MinecraftEULA).");
                            LOGGER.warn("If you do not agree to the above EULA please stop your server and remove this flag immediately.");
                        } else if (!eula.hasAgreedToEULA()) {
                            // Paper end - eula system property
            """);
            source.replace("before Main/main(String[])/new File", "after Main/main(String[])/services", """
                        // Paper start - Detect headless JRE
                        String awtException = io.papermc.paper.util.ServerEnvironment.awtDependencyCheck();
                        if (awtException != null) {
                            LOGGER.error("You are using a headless JRE distribution.");
                            LOGGER.error("This distribution is missing certain graphic libraries that the Minecraft server needs to function.");
                            LOGGER.error("For instructions on how to install the non-headless JRE, see https://docs.papermc.io/misc/java-install");
                            LOGGER.error("");
                            LOGGER.error(awtException);
                            return;
                        }
                        // Paper end - Detect headless JRE

                        org.spigotmc.SpigotConfig.disabledAdvancements = spigotConfiguration.getStringList("advancements.disabled"); // Paper - fix SPIGOT-5885, must be set early in init

                        // Paper start - fix SPIGOT-5824
                        File universePath;
                        File userCacheFile = new File(Services.USERID_CACHE_FILE);
                        if (options.has("universe")) {
                            universePath = (File) options.valueOf("universe"); // CraftBukkit
                            userCacheFile = new File(universePath, Services.USERID_CACHE_FILE);
                        } else {
                            universePath = new File(bukkitConfiguration.getString("settings.world-container", "."));
                        }
                        // Paper end - fix SPIGOT-5824
                        Services services = Services.create(com.destroystokyo.paper.profile.PaperServicesDiscoveryService.create(Proxy.NO_PROXY), universePath, userCacheFile, options); // Paper - pass OptionSet to load paper config files; override authentication service; fix world-container
            """);
        } else {
            source.replace("before Main/main(String[])/use initSettings", "after Main/main(String[])/call toAbsolutePath", """
                        if (options.has("initSettings")) { // CraftBukkit
                            // Paper start - also create commands.yml and the Paper configuration files with the initSettings option
                            File commandFile = (File) options.valueOf("commands-settings");
                            org.bukkit.configuration.file.YamlConfiguration commandsConfiguration = org.bukkit.configuration.file.YamlConfiguration.loadConfiguration(commandFile);
                            commandsConfiguration.options().copyDefaults(true);
                            commandsConfiguration.setDefaults(org.bukkit.configuration.file.YamlConfiguration.loadConfiguration(new java.io.InputStreamReader(Main.class.getClassLoader().getResourceAsStream("configurations/commands.yml"), java.nio.charset.StandardCharsets.UTF_8)));
                            commandsConfiguration.save(commandFile);

                            final net.minecraft.core.RegistryAccess registries = io.papermc.paper.configuration.StandaloneRegistries.load();
                            final Path paperConfigDirectory = ((File) options.valueOf("paper-settings-directory")).toPath();
                            io.papermc.paper.configuration.PaperConfigurations.setup(paperConfigDirectory).generateMissingConfigurations(registries, io.papermc.paper.configuration.transformation.ServerPropertiesAccess.of(settings, registries, options));
                            LOGGER.info("Initialized '{}', '{}' and '{}'", settingsFile.toAbsolutePath(), eulaFile.toAbsolutePath(), paperConfigDirectory.toAbsolutePath());
                            // Paper end - also create commands.yml and the Paper configuration files with the initSettings option
            """);
            source.replace("Main/main(String[])/call hasAgreedToEULA", """
                        // Paper start - export-config-docs option
                        if (options.has("export-config-docs")) {
                            final Path exportDirectory = ((File) options.valueOf("export-config-docs")).toPath();
                            final Path configDirectory = ((File) options.valueOf("paper-settings-directory")).toPath();
                            io.papermc.paper.configuration.PaperConfigurations.setup(configDirectory).exportDocs(io.papermc.paper.configuration.StandaloneRegistries.load(), exportDirectory);
                            LOGGER.info("Exported configuration docs to '{}'", exportDirectory.toAbsolutePath());
                            return;
                        }
                        // Paper end - export-config-docs option

                        // Paper start - eula system property
                        boolean eulaAgreed = Boolean.getBoolean("com.mojang.eula.agree");
                        if (eulaAgreed) {
                            LOGGER.warn("You have used the Paper command line EULA agreement flag.");
                            LOGGER.warn("By using this setting you are indicating your agreement to Mojang's EULA (https://aka.ms/MinecraftEULA).");
                            LOGGER.warn("If you do not agree to the above EULA please stop your server and remove this flag immediately.");
                        } else if (!eula.hasAgreedToEULA()) {
                            // Paper end - eula system property
            """);
            source.replace("Main/main(String[])/new File", """
                        // Paper start - Detect headless JRE
                        String awtException = io.papermc.paper.util.ServerEnvironment.awtDependencyCheck();
                        if (awtException != null) {
                            LOGGER.error("You are using a headless JRE distribution.");
                            LOGGER.error("This distribution is missing certain graphic libraries that the Minecraft server needs to function.");
                            LOGGER.error("For instructions on how to install the non-headless JRE, see https://docs.papermc.io/misc/java-install");
                            LOGGER.error("");
                            LOGGER.error(awtException);
                            return;
                        }
                        // Paper end - Detect headless JRE

                        // Paper start - fix SPIGOT-5824
                        File universePath;
                        File userCacheFile = new File(Services.USERID_CACHE_FILE);
                        if (options.has("universe")) {
                            universePath = (File) options.valueOf("universe"); // CraftBukkit
                            userCacheFile = new File(universePath, Services.USERID_CACHE_FILE);
                        } else {
                            universePath = new File(io.papermc.paper.configuration.PaperConfigurationsInitializer.earlyGlobalConfig().misc.worldContainer); // Paper - world container from the early global config
                        }
                        // Paper end - fix SPIGOT-5824
            """);
            source.replace("Main/main(String[])/call id", """
                            com.destroystokyo.paper.profile.PaperServicesDiscoveryService.create(Proxy.NO_PROXY, SharedConstants.getCurrentVersion().id()), universePath, userCacheFile, options // Paper - pass OptionSet to load paper config files; override authentication service; fix world-container
            """);
        }
        source.replace("Main/main(String[])/call orElse", """
                    String levelName = Optional.ofNullable((String) options.valueOf("world")).orElse(settings.getProperties().levelName); // CraftBukkit
        """);
        source.insert("after Main/main(String[])/if [6/12]", "            io.papermc.paper.world.migration.WorldFolderMigration.didInitialLoad = true; // Paper\n");
        source.replace("Main/main(String[])/safeModeEnabled", "            boolean safeModeEnabled = options.has(\"safeMode\"); // CraftBukkit\n");
        source.insert("after Main/main(String[])/call createPackRepository", """
                    // Paper start
                    if (!safeModeEnabled) {
                        io.papermc.paper.datapack.DynamicBuiltinPacks.refreshAllMetadata(access);
                    }
                    // Paper end
                    java.util.concurrent.atomic.AtomicReference<WorldLoader.DataLoadContext> worldLoader = new java.util.concurrent.atomic.AtomicReference<>(); // CraftBukkit
        """);
        source.insert("before Main/main(String[])/call lookupOrThrow", "                                worldLoader.set(context); // CraftBukkit\n");
        source.insert("before Main/main(String[])/call getLevelDataAndDimensions", """
                                            // Paper start - migrate startup world
                                            try {
                                                io.papermc.paper.world.migration.WorldFolderMigration.migrateStartupWorld(
                                                    access,
                                                    context.datapackWorldRegistries(),
                                                    levelName,
                                                    LevelStem.OVERWORLD,
                                                    Registries.levelStemToLevel(LevelStem.OVERWORLD)
                                                );
                                            } catch (final IOException ex) {
                                                throw new UncheckedIOException("Failed to migrate world storage for " + LevelStem.OVERWORLD.identifier(), ex);
                                            }
                                            // Paper end - migrate startup world
        """);
        source.insert("after Main/main(String[])/call dataConfiguration", """
                                                // Paper start - pass dimension and regenerate missing world gen settings
                                                , net.minecraft.world.level.Level.OVERWORLD
                                                , () -> {
                                                    final DedicatedServerProperties properties = settings.getProperties();
                                                    return new WorldGenSettings(
                                                        properties.worldOptions, properties.createDimensions(context.datapackWorldRegistries())
                                                    );
                                                }
                                                // Paper end - pass dimension and regenerate missing world gen settings
        """);
        source.replace("Main/main(String[])/call createNewWorldData", """
                                            return createNewWorldData(settings, context, datapackDimensions, options.has("demo"), options.has("bonusChest")); // CraftBukkit
        """);
        source.insert("before Main/main(String[])/call registries", "            /*\n");
        source.insert("before Main/main(String[])/call spin", "            */\n");
        source.insert("before Main/main(String[])/use thread", """
                                options, // CraftBukkit
                                worldLoader.get(), // CraftBukkit
        """);
        source.insert("before Main/main(String[])/call setPort", "                    /*\n");
        source.replace("Main/main(String[])/call setDemo", """
                             */
                            // Paper start
                            if (options.has("serverId")) {
                                server.setId((String) options.valueOf("serverId"));
                            }
                            server.setDemo(options.has("demo"));
                            // Paper end
                            /*
        """);
        source.replace("Main/main(String[])/call contains", """
                             */
                            boolean gui = !options.has("nogui") && !options.nonOptionArguments().contains("nogui");
        """);
        source.insert("after Main/main(String[])/if [12/12]", """
                            // Paper start
                            if (options.has("port")) {
                                int port = (Integer) options.valueOf("port");
                                if (port > 0) {
                                    server.setPort(port);
                                }
                            }
                            // Paper end
        """);
        source.insert("before Main/main(String[])/anonymous", "            /* CraftBukkit start\n");
        source.insert("before Main/main(String[])/t", "            */ // CraftBukkit end\n");
        source.replace("Main/createNewWorldData(DedicatedServerSettings, WorldLoader.DataLoadContext, Registry<LevelStem>, boolean, boolean)/parameterized_type [1/3]", """
            public static WorldLoader.DataLoadOutput<LevelDataAndDimensions.WorldDataAndGenSettings> createNewWorldData( // Paper - public
        """);
        if (source.version().equals("26.3")) {
            source.replace("Main/forceUpgrade(LevelStorageSource.LevelStorageAccess, DataFixer, boolean, BooleanSupplier, RegistryAccess, boolean)/call info [1/3]", """
                    throw new UnsupportedOperationException(
                        "World upgrade and region file recreation are not yet implemented in Paper 26.1."
                    );
                    /*
                    LOGGER.info("Forcing world upgrade! {}", storageSource.getLevelId()); // CraftBukkit
            """);
            source.insert("tail Main/forceUpgrade(LevelStorageSource.LevelStorageAccess, DataFixer, boolean, BooleanSupplier, RegistryAccess, boolean)", "        */\n");
        } else {
            source.replace("Main/forceUpgrade(LevelStorageSource.LevelStorageAccess, DataFixer, boolean, BooleanSupplier, HolderLookup.Provider, boolean)/call info [1/3]", """
                    throw new UnsupportedOperationException(
                        "World upgrade and region file recreation are not yet implemented in Paper 26.1."
                    );
                    /*
                    LOGGER.info("Forcing world upgrade! {}", storageSource.getLevelId()); // CraftBukkit
            """);
            source.insert("tail Main/forceUpgrade(LevelStorageSource.LevelStorageAccess, DataFixer, boolean, BooleanSupplier, HolderLookup.Provider, boolean)", """
                    */
            """);
        }
    }
}
