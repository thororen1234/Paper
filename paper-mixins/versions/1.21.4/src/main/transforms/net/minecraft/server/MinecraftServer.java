package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class MinecraftServer implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before MinecraftServer", "after MinecraftServer/use TickTask", """
        public abstract class MinecraftServer extends ReentrantBlockableEventLoop<TickTask> implements ServerInfo, ChunkIOErrorReporter, CommandSource, ca.spottedleaf.moonrise.patches.chunk_system.server.ChunkSystemMinecraftServer { // Paper - rewrite chunk system
            private static MinecraftServer SERVER; // Paper
        """);
        source.insert("before MinecraftServer/VANILLA_BRAND", """
            public static final net.kyori.adventure.text.logger.slf4j.ComponentLogger COMPONENT_LOGGER = net.kyori.adventure.text.logger.slf4j.ComponentLogger.logger(LOGGER.getName()); // Paper
        """);
        source.replace("MinecraftServer/divide", """
            private static final long OVERLOADED_THRESHOLD_NANOS = 30L * TimeUtil.NANOSECONDS_PER_SECOND / 20L; // CraftBukkit
        """);
        source.insert("before MinecraftServer/stopped", """
            private volatile boolean isRestarting = false; // Paper - flag to signify we're attempting to restart
        """);
        source.replace("MinecraftServer/motd", """
            private net.kyori.adventure.text.Component motd; // Paper - Adventure
        """);
        source.insert("before MinecraftServer/keyPair", """
            // Paper start - Add tick times API and /mspt command
            public final TickTimes tickTimes5s = new TickTimes(100);
            public final TickTimes tickTimes10s = new TickTimes(200);
            public final TickTimes tickTimes60s = new TickTimes(1200);
            // Paper end - Add tick times API and /mspt command
        """);
        source.insert("before MinecraftServer/spin(Function<Thread, S>)", """
            // CraftBukkit start
            public final WorldLoader.DataLoadContext worldLoader;
            public org.bukkit.craftbukkit.CraftServer server;
            public joptsimple.OptionSet options;
            public org.bukkit.command.ConsoleCommandSender console;
            public static int currentTick; // Paper - improve tick loop
            public java.util.Queue<Runnable> processQueue = new java.util.concurrent.ConcurrentLinkedQueue<Runnable>();
            public int autosavePeriod;
            // Paper - don't store the vanilla dispatcher
            public boolean forceTicks;
            // CraftBukkit end
            // Spigot start
            public static final int TPS = 20;
            public static final int TICK_TIME = 1000000000 / MinecraftServer.TPS;
            private static final int SAMPLE_INTERVAL = 20; // Paper - improve server tick loop
            @Deprecated(forRemoval = true) // Paper
            public final double[] recentTps = new double[3];
            // Spigot end
            public volatile boolean hasFullyShutdown; // Paper - Improved watchdog support
            public volatile boolean abnormalExit; // Paper - Improved watchdog support
            public volatile Thread shutdownThread; // Paper - Improved watchdog support
            public final io.papermc.paper.configuration.PaperConfigurations paperConfigurations; // Paper - add paper configuration files
            public boolean isIteratingOverLevels = false; // Paper - Throw exception on world create while being ticked
            private final Set<String> pluginsBlockingSleep = new java.util.HashSet<>(); // Paper - API to allow/disallow tick sleeping
            public static final long SERVER_INIT = System.nanoTime(); // Paper - Lag compensation

        """);
        source.insert("head MinecraftServer/spin(Function<Thread, S>)", """
                ca.spottedleaf.dataconverter.minecraft.datatypes.MCTypeRegistry.init(); // Paper - rewrite data converter system
        """);
        source.replace("MinecraftServer/spin(Function<Thread, S>)/thread", """
                Thread thread = new ca.spottedleaf.moonrise.common.util.TickThread(() -> atomicReference.get().runServer(), "Server thread");
        """);
        source.insert("before MinecraftServer/spin(Function<Thread, S>)/if", """
                thread.setPriority(Thread.NORM_PRIORITY+2); // Paper - Perf: Boost priority
        """);
        source.insert("before MinecraftServer/<init>(Thread, LevelStorageSource.LevelStorageAccess, PackRepository, WorldStem, Proxy, DataFixer, Services, ChunkProgressListenerFactory)", """
            // Paper start - rewrite chunk system
            private volatile Throwable chunkSystemCrash;

            @Override
            public final void moonrise$setChunkSystemCrash(final Throwable throwable) {
                this.chunkSystemCrash = throwable;
            }

            private static final long CHUNK_TASK_QUEUE_BACKOFF_MIN_TIME = 25L * 1000L; // 25us
            private static final long MAX_CHUNK_EXEC_TIME = 1000L; // 1us
            private static final long TASK_EXECUTION_FAILURE_BACKOFF = 5L * 1000L; // 5us

            private long lastMidTickExecute;
            private long lastMidTickExecuteFailure;

            private boolean tickMidTickTasks() {
                // give all worlds a fair chance at by targeting them all.
                // if we execute too many tasks, that's fine - we have logic to correctly handle overuse of allocated time.
                boolean executed = false;
                for (final ServerLevel world : this.getAllLevels()) {
                    long currTime = System.nanoTime();
                    if (currTime - ((ca.spottedleaf.moonrise.patches.chunk_system.level.ChunkSystemServerLevel)world).moonrise$getLastMidTickFailure() <= TASK_EXECUTION_FAILURE_BACKOFF) {
                        continue;
                    }
                    if (!world.getChunkSource().pollTask()) {
                        // we need to back off if this fails
                        ((ca.spottedleaf.moonrise.patches.chunk_system.level.ChunkSystemServerLevel)world).moonrise$setLastMidTickFailure(currTime);
                    } else {
                        executed = true;
                    }
                }

                return executed;
            }

            @Override
            public final void moonrise$executeMidTickTasks() {
                final long startTime = System.nanoTime();
                if ((startTime - this.lastMidTickExecute) <= CHUNK_TASK_QUEUE_BACKOFF_MIN_TIME || (startTime - this.lastMidTickExecuteFailure) <= TASK_EXECUTION_FAILURE_BACKOFF) {
                    // it's shown to be bad to constantly hit the queue (chunk loads slow to a crawl), even if no tasks are executed.
                    // so, backoff to prevent this
                    return;
                }

                for (;;) {
                    final boolean moreTasks = this.tickMidTickTasks();
                    final long currTime = System.nanoTime();
                    final long diff = currTime - startTime;

                    if (!moreTasks || diff >= MAX_CHUNK_EXEC_TIME) {
                        if (!moreTasks) {
                            this.lastMidTickExecuteFailure = currTime;
                        }

                        // note: negative values reduce the time
                        long overuse = diff - MAX_CHUNK_EXEC_TIME;
                        if (overuse >= (10L * 1000L * 1000L)) { // 10ms
                            // make sure something like a GC or dumb plugin doesn't screw us over...
                            overuse = 10L * 1000L * 1000L; // 10ms
                        }

                        final double overuseCount = (double)overuse/(double)MAX_CHUNK_EXEC_TIME;
                        final long extraSleep = (long)Math.round(overuseCount*CHUNK_TASK_QUEUE_BACKOFF_MIN_TIME);

                        this.lastMidTickExecute = currTime + extraSleep;
                        return;
                    }
                }
            }
            // Paper end - rewrite chunk system

        """);
        source.insert("head MinecraftServer/<init>(Thread, LevelStorageSource.LevelStorageAccess, PackRepository, WorldStem, Proxy, DataFixer, Services, ChunkProgressListenerFactory)", """
                // CraftBukkit start
                joptsimple.OptionSet options,
                WorldLoader.DataLoadContext worldLoader,
                // CraftBukkit end
        """);
        source.insert("before MinecraftServer/<init>(Thread, LevelStorageSource.LevelStorageAccess, PackRepository, WorldStem, Proxy, DataFixer, Services, ChunkProgressListenerFactory)/call registries", """
                SERVER = this; // Paper - better singleton
        """);
        source.replace("MinecraftServer/<init>(Thread, LevelStorageSource.LevelStorageAccess, PackRepository, WorldStem, Proxy, DataFixer, Services, ChunkProgressListenerFactory)/use LevelStem", """
                if (false && !this.registries.compositeAccess().lookupOrThrow(Registries.LEVEL_STEM).containsKey(LevelStem.OVERWORLD)) { // CraftBukkit - initialised later
        """);
        source.replace("MinecraftServer/<init>(Thread, LevelStorageSource.LevelStorageAccess, PackRepository, WorldStem, Proxy, DataFixer, Services, ChunkProgressListenerFactory)/access connection", """
                    // this.connection = new ServerConnectionListener(this); // Spigot
        """);
        source.insert("tail MinecraftServer/<init>(Thread, LevelStorageSource.LevelStorageAccess, PackRepository, WorldStem, Proxy, DataFixer, Services, ChunkProgressListenerFactory)", """
                // CraftBukkit start
                this.options = options;
                this.worldLoader = worldLoader;
                // Paper start - Handled by TerminalConsoleAppender
                // Try to see if we're actually running in a terminal, disable jline if not
                /*
                if (System.console() == null && System.getProperty("jline.terminal") == null) {
                    System.setProperty("jline.terminal", "jline.UnsupportedTerminal");
                    Main.useJline = false;
                }

                try {
                    this.reader = new ConsoleReader(System.in, System.out);
                    this.reader.setExpandEvents(false); // Avoid parsing exceptions for uncommonly used event designators
                } catch (Throwable e) {
                    try {
                        // Try again with jline disabled for Windows users without C++ 2008 Redistributable
                        System.setProperty("jline.terminal", "jline.UnsupportedTerminal");
                        System.setProperty("user.language", "en");
                        Main.useJline = false;
                        this.reader = new ConsoleReader(System.in, System.out);
                        this.reader.setExpandEvents(false);
                    } catch (IOException ex) {
                        MinecraftServer.LOGGER.warn((String) null, ex);
                    }
                }
                */
                // Paper end
                io.papermc.paper.util.LogManagerShutdownThread.unhook(); // Paper - Improved watchdog support
                Runtime.getRuntime().addShutdownHook(new org.bukkit.craftbukkit.util.ServerShutdownThread(this));
                // CraftBukkit end
                this.paperConfigurations = services.paperConfigurations(); // Paper - add paper configuration files
        """);
        source.replace("before MinecraftServer/loadLevel()", "after MinecraftServer/loadLevel()/modifiers", """
            protected void loadLevel(String levelId) { // CraftBukkit
        """);
        source.replace("before MinecraftServer/loadLevel()/call setModdedInfo", "after MinecraftServer/loadLevel()/call prepareLevels", """
                this.loadWorld0(levelId); // CraftBukkit
        """);
        source.replace("before MinecraftServer/createLevels(ChunkProgressListener)", "after MinecraftServer/createLevels(ChunkProgressListener)/worldBorder", """
            // CraftBukkit start
            private void loadWorld0(String levelId) {
                // Mostly modelled off of net.minecraft.server.Main
                LevelStorageSource.LevelStorageAccess levelStorageAccess = this.storageSource;
                RegistryAccess.Frozen registryAccess = this.registries.compositeAccess();
                Registry<LevelStem> levelStemRegistry = registryAccess.lookupOrThrow(Registries.LEVEL_STEM);
                for (LevelStem levelStem : levelStemRegistry) {
                    ResourceKey<LevelStem> levelStemKey = levelStemRegistry.getResourceKey(levelStem).get();
                    ServerLevel serverLevel;
                    int dimension = 0;

                    if (levelStemKey == LevelStem.NETHER) {
                        if (this.server.getAllowNether()) {
                            dimension = -1;
                        } else {
                            continue;
                        }
                    } else if (levelStemKey == LevelStem.END) {
                        if (this.server.getAllowEnd()) {
                            dimension = 1;
                        } else {
                            continue;
                        }
                    } else if (levelStemKey != LevelStem.OVERWORLD) {
                        dimension = -999;
                    }

                    // Migration of old CB world folders...
                    String worldType = (dimension == -999) ? levelStemKey.location().getNamespace() + "_" + levelStemKey.location().getPath() : org.bukkit.World.Environment.getEnvironment(dimension).toString().toLowerCase(Locale.ROOT);
                    String name = (levelStemKey == LevelStem.OVERWORLD) ? levelId : levelId + "_" + worldType;
                    if (dimension != 0) {
                        java.io.File newWorld = LevelStorageSource.getStorageFolder(new java.io.File(name).toPath(), levelStemKey).toFile();
                        java.io.File oldWorld = LevelStorageSource.getStorageFolder(new java.io.File(levelId).toPath(), levelStemKey).toFile();
                        java.io.File oldLevelDat = new java.io.File(new java.io.File(levelId), "level.dat"); // The data folders exist on first run as they are created in the PersistentCollection constructor above, but the level.dat won't

                        if (!newWorld.isDirectory() && oldWorld.isDirectory() && oldLevelDat.isFile()) {
                            MinecraftServer.LOGGER.info("---- Migration of old " + worldType + " folder required ----");
                            MinecraftServer.LOGGER.info("Unfortunately due to the way that Minecraft implemented multiworld support in 1.6, Bukkit requires that you move your " + worldType + " folder to a new location in order to operate correctly.");
                            MinecraftServer.LOGGER.info("We will move this folder for you, but it will mean that you need to move it back should you wish to stop using Bukkit in the future.");
                            MinecraftServer.LOGGER.info("Attempting to move " + oldWorld + " to " + newWorld + "...");

                            if (newWorld.exists()) {
                                MinecraftServer.LOGGER.warn("A file or folder already exists at " + newWorld + "!");
                                MinecraftServer.LOGGER.info("---- Migration of old " + worldType + " folder failed ----");
                            } else if (newWorld.getParentFile().mkdirs()) {
                                if (oldWorld.renameTo(newWorld)) {
                                    MinecraftServer.LOGGER.info("Success! To restore " + worldType + " in the future, simply move " + newWorld + " to " + oldWorld);
                                    // Migrate world data too.
                                    try {
                                        com.google.common.io.Files.copy(oldLevelDat, new java.io.File(new java.io.File(name), "level.dat"));
                                        org.apache.commons.io.FileUtils.copyDirectory(new java.io.File(new java.io.File(levelId), "data"), new java.io.File(new java.io.File(name), "data"));
                                    } catch (IOException exception) {
                                        MinecraftServer.LOGGER.warn("Unable to migrate world data.");
                                    }
                                    MinecraftServer.LOGGER.info("---- Migration of old " + worldType + " folder complete ----");
                                } else {
                                    MinecraftServer.LOGGER.warn("Could not move folder " + oldWorld + " to " + newWorld + "!");
                                    MinecraftServer.LOGGER.info("---- Migration of old " + worldType + " folder failed ----");
                                }
                            } else {
                                MinecraftServer.LOGGER.warn("Could not create path for " + newWorld + "!");
                                MinecraftServer.LOGGER.info("---- Migration of old " + worldType + " folder failed ----");
                            }
                        }

                        try {
                            levelStorageAccess = LevelStorageSource.createDefault(this.server.getWorldContainer().toPath()).validateAndCreateAccess(name, levelStemKey);
                        } catch (IOException | net.minecraft.world.level.validation.ContentValidationException ex) {
                            throw new RuntimeException(ex);
                        }
                    }

                    com.mojang.serialization.Dynamic<?> dataTag;
                    if (levelStorageAccess.hasWorldData()) {
                        net.minecraft.world.level.storage.LevelSummary summary;
                        try {
                            dataTag = levelStorageAccess.getDataTag();
                            summary = levelStorageAccess.getSummary(dataTag);
                        } catch (net.minecraft.nbt.NbtException | net.minecraft.nbt.ReportedNbtException | IOException e) {
                            LevelStorageSource.LevelDirectory levelDirectory = levelStorageAccess.getLevelDirectory();
                            MinecraftServer.LOGGER.warn("Failed to load world data from {}", levelDirectory.dataFile(), e);
                            MinecraftServer.LOGGER.info("Attempting to use fallback");

                            try {
                                dataTag = levelStorageAccess.getDataTagFallback();
                                summary = levelStorageAccess.getSummary(dataTag);
                            } catch (net.minecraft.nbt.NbtException | net.minecraft.nbt.ReportedNbtException | IOException e1) {
                                MinecraftServer.LOGGER.error("Failed to load world data from {}", levelDirectory.oldDataFile(), e1);
                                MinecraftServer.LOGGER.error(
                                    "Failed to load world data from {} and {}. World files may be corrupted. Shutting down.",
                                    levelDirectory.dataFile(),
                                    levelDirectory.oldDataFile()
                                );
                                return;
                            }

                            levelStorageAccess.restoreLevelDataFromOld();
                        }

                        if (summary.requiresManualConversion()) {
                            MinecraftServer.LOGGER.info("This world must be opened in an older version (like 1.6.4) to be safely converted");
                            return;
                        }

                        if (!summary.isCompatible()) {
                            MinecraftServer.LOGGER.info("This world was created by an incompatible version.");
                            return;
                        }
                    } else {
                        dataTag = null;
                    }

                    org.bukkit.generator.ChunkGenerator chunkGenerator = this.server.getGenerator(name);
                    org.bukkit.generator.BiomeProvider biomeProvider = this.server.getBiomeProvider(name);

                    net.minecraft.world.level.storage.PrimaryLevelData primaryLevelData;
                    WorldLoader.DataLoadContext context = this.worldLoader;
                    Registry<LevelStem> contextLevelStemRegistry = context.datapackDimensions().lookupOrThrow(Registries.LEVEL_STEM);
                    if (dataTag != null) {
                        net.minecraft.world.level.storage.LevelDataAndDimensions levelDataAndDimensions = LevelStorageSource.getLevelDataAndDimensions(
                            dataTag, context.dataConfiguration(), contextLevelStemRegistry, context.datapackWorldgen()
                        );
                        primaryLevelData = (net.minecraft.world.level.storage.PrimaryLevelData) levelDataAndDimensions.worldData();
                    } else {
                        LevelSettings levelSettings;
                        WorldOptions worldOptions;
                        net.minecraft.world.level.levelgen.WorldDimensions worldDimensions;
                        if (this.isDemo()) {
                            levelSettings = MinecraftServer.DEMO_SETTINGS;
                            worldOptions = WorldOptions.DEMO_OPTIONS;
                            worldDimensions = net.minecraft.world.level.levelgen.presets.WorldPresets.createNormalWorldDimensions(context.datapackWorldgen());
                        } else {
                            net.minecraft.server.dedicated.DedicatedServerProperties properties = ((net.minecraft.server.dedicated.DedicatedServer) this).getProperties();
                            levelSettings = new LevelSettings(
                                properties.levelName,
                                properties.gamemode,
                                properties.hardcore,
                                properties.difficulty,
                                false,
                                new GameRules(context.dataConfiguration().enabledFeatures()),
                                context.dataConfiguration()
                            );
                            worldOptions = this.options.has("bonusChest") ? properties.worldOptions.withBonusChest(true) : properties.worldOptions; // CraftBukkit
                            worldDimensions = properties.createDimensions(context.datapackWorldgen());
                        }

                        net.minecraft.world.level.levelgen.WorldDimensions.Complete complete = worldDimensions.bake(contextLevelStemRegistry);
                        com.mojang.serialization.Lifecycle lifecycle = complete.lifecycle().add(context.datapackWorldgen().allRegistriesLifecycle());

                        primaryLevelData = new net.minecraft.world.level.storage.PrimaryLevelData(levelSettings, worldOptions, complete.specialWorldProperty(), lifecycle);
                    }

                    primaryLevelData.checkName(name); // CraftBukkit - Migration did not rewrite the level.dat; This forces 1.8 to take the last loaded world as respawn (in this case the end)
                    if (this.options.has("forceUpgrade")) {
                        net.minecraft.server.Main.forceUpgrade(levelStorageAccess, net.minecraft.util.datafix.DataFixers.getDataFixer(), this.options.has("eraseCache"), () -> true, registryAccess, this.options.has("recreateRegionFiles"));
                    }

                    // Now modelled off the createLevels method
                    net.minecraft.world.level.storage.PrimaryLevelData serverLevelData = primaryLevelData;
                    boolean isDebugWorld = primaryLevelData.isDebugWorld();
                    WorldOptions worldOptions = primaryLevelData.worldGenOptions();
                    long seed = worldOptions.seed();
                    long l = BiomeManager.obfuscateSeed(seed);
                    List<CustomSpawner> list = ImmutableList.of(
                        new PhantomSpawner(), new PatrolSpawner(), new CatSpawner(), new VillageSiege(), new WanderingTraderSpawner(serverLevelData)
                    );
                    LevelStem customStem = levelStemRegistry.getValue(levelStemKey);

                    org.bukkit.generator.WorldInfo worldInfo = new org.bukkit.craftbukkit.generator.CraftWorldInfo(serverLevelData, levelStorageAccess, org.bukkit.World.Environment.getEnvironment(dimension), customStem.type().value(), customStem.generator(), this.registryAccess()); // Paper - Expose vanilla BiomeProvider from WorldInfo
                    if (biomeProvider == null && chunkGenerator != null) {
                        biomeProvider = chunkGenerator.getDefaultBiomeProvider(worldInfo);
                    }

                    ResourceKey<Level> dimensionKey = ResourceKey.create(Registries.DIMENSION, levelStemKey.location());

                    if (levelStemKey == LevelStem.OVERWORLD) {
                        this.worldData = primaryLevelData;
                        this.worldData.setGameType(((net.minecraft.server.dedicated.DedicatedServer) this).getProperties().gamemode); // From DedicatedServer.init

                        ChunkProgressListener listener = this.progressListenerFactory.create(this.worldData.getGameRules().getInt(GameRules.RULE_SPAWN_CHUNK_RADIUS));

                        serverLevel = new ServerLevel(
                            this, this.executor, levelStorageAccess, serverLevelData, dimensionKey, customStem, listener, isDebugWorld, l, list, true, null,
                            org.bukkit.World.Environment.getEnvironment(dimension), chunkGenerator, biomeProvider
                        );
                        DimensionDataStorage dataStorage = serverLevel.getDataStorage();
                        this.readScoreboard(dataStorage);
                        this.commandStorage = new CommandStorage(dataStorage);
                        this.server.scoreboardManager = new org.bukkit.craftbukkit.scoreboard.CraftScoreboardManager(this, serverLevel.getScoreboard());
                    } else {
                        ChunkProgressListener listener = this.progressListenerFactory.create(this.worldData.getGameRules().getInt(GameRules.RULE_SPAWN_CHUNK_RADIUS));
                        // Paper start - option to use the dimension_type to check if spawners should be added. I imagine mojang will add some datapack-y way of managing this in the future.
                        final List<CustomSpawner> spawners;
                        if (io.papermc.paper.configuration.GlobalConfiguration.get().misc.useDimensionTypeForCustomSpawners && this.registryAccess().lookupOrThrow(Registries.DIMENSION_TYPE).getResourceKey(customStem.type().value()).orElseThrow() == net.minecraft.world.level.dimension.BuiltinDimensionTypes.OVERWORLD) {
                            spawners = list;
                        } else {
                            spawners = Collections.emptyList();
                        }
                        serverLevel = new ServerLevel(
                            this, this.executor, levelStorageAccess, serverLevelData, dimensionKey, customStem, listener, isDebugWorld, l, spawners, true, this.overworld().getRandomSequences(),
                            org.bukkit.World.Environment.getEnvironment(dimension), chunkGenerator, biomeProvider
                        );
                        // Paper end - option to use the dimension_type to check if spawners should be added
                    }

                    // Back to the createLevels method without crazy modifications
                    primaryLevelData.setModdedInfo(this.getServerModName(), this.getModdedStatus().shouldReportAsModified());
                    this.addLevel(serverLevel); // Paper - Put world into worldlist before initing the world; move up
                    this.initWorld(serverLevel, primaryLevelData, this.worldData, worldOptions);

                    // Paper - Put world into worldlist before initing the world; move up
                    this.getPlayerList().addWorldborderListener(serverLevel);

                    if (primaryLevelData.getCustomBossEvents() != null) {
                        this.getCustomBossEvents().load(primaryLevelData.getCustomBossEvents(), this.registryAccess());
                    }
                }
                this.forceDifficulty();
                for (ServerLevel serverLevel : this.getAllLevels()) {
                    this.prepareLevels(serverLevel.getChunkSource().chunkMap.progressListener, serverLevel);
                    // Paper - rewrite chunk system
                    this.server.getPluginManager().callEvent(new org.bukkit.event.world.WorldLoadEvent(serverLevel.getWorld()));
                }

                // Paper start - Configurable player collision; Handle collideRule team for player collision toggle
                final ServerScoreboard scoreboard = this.getScoreboard();
                final java.util.Collection<String> toRemove = scoreboard.getPlayerTeams().stream().filter(team -> team.getName().startsWith("collideRule_")).map(net.minecraft.world.scores.PlayerTeam::getName).collect(java.util.stream.Collectors.toList());
                for (String teamName : toRemove) {
                    scoreboard.removePlayerTeam(scoreboard.getPlayerTeam(teamName)); // Clean up after ourselves
                }

                if (!io.papermc.paper.configuration.GlobalConfiguration.get().collisions.enablePlayerCollisions) {
                    this.getPlayerList().collideRuleTeamName = org.apache.commons.lang3.StringUtils.left("collideRule_" + java.util.concurrent.ThreadLocalRandom.current().nextInt(), 16);
                    net.minecraft.world.scores.PlayerTeam collideTeam = scoreboard.addPlayerTeam(this.getPlayerList().collideRuleTeamName);
                    collideTeam.setSeeFriendlyInvisibles(false); // Because we want to mimic them not being on a team at all
                }
                // Paper end - Configurable player collision

                this.server.enablePlugins(org.bukkit.plugin.PluginLoadOrder.POSTWORLD);
                this.server.spark.registerCommandBeforePlugins(this.server); // Paper - spark
                this.server.spark.enableAfterPlugins(this.server); // Paper - spark
                if (io.papermc.paper.plugin.PluginInitializerManager.instance().pluginRemapper != null) io.papermc.paper.plugin.PluginInitializerManager.instance().pluginRemapper.pluginsEnabled(); // Paper - Remap plugins
                io.papermc.paper.command.brigadier.PaperCommands.INSTANCE.setValid(); // Paper - reset invalid state for event fire below
                io.papermc.paper.plugin.lifecycle.event.LifecycleEventRunner.INSTANCE.callReloadableRegistrarEvent(io.papermc.paper.plugin.lifecycle.event.types.LifecycleEvents.COMMANDS, io.papermc.paper.command.brigadier.PaperCommands.INSTANCE, org.bukkit.plugin.Plugin.class, io.papermc.paper.plugin.lifecycle.event.registrar.ReloadableRegistrarEvent.Cause.INITIAL); // Paper - call commands event for regular plugins
                ((org.bukkit.craftbukkit.help.SimpleHelpMap) this.server.getHelpMap()).initializeCommands();
                this.server.getPluginManager().callEvent(new org.bukkit.event.server.ServerLoadEvent(org.bukkit.event.server.ServerLoadEvent.LoadType.STARTUP));
                this.connection.acceptConnections();
            }

            public void initWorld(ServerLevel serverLevel, ServerLevelData serverLevelData, WorldData saveData, WorldOptions worldOptions) {
                boolean isDebugWorld = saveData.isDebugWorld();
                if (serverLevel.generator != null) {
                    serverLevel.getWorld().getPopulators().addAll(serverLevel.generator.getDefaultPopulators(serverLevel.getWorld()));
                }
                // CraftBukkit start
                WorldBorder worldborder = serverLevel.getWorldBorder();
                worldborder.applySettings(serverLevelData.getWorldBorder()); // CraftBukkit - move up so that WorldBorder is set during WorldInitEvent
                this.server.getPluginManager().callEvent(new org.bukkit.event.world.WorldInitEvent(serverLevel.getWorld())); // CraftBukkit - SPIGOT-5569: Call WorldInitEvent before any chunks are generated

        """);
        source.replace("after MinecraftServer/createLevels(ChunkProgressListener)/if [1/4]", "tail MinecraftServer/createLevels(ChunkProgressListener)", "");
        source.insert("after MinecraftServer/createLevels(ChunkProgressListener)", """
            // CraftBukkit end
        """);
        source.replace("MinecraftServer/setInitialSpawn(ServerLevel, ServerLevelData, boolean, boolean)/chunkPos", """
                    // CraftBukkit start
                    if (level.generator != null) {
                        java.util.Random rand = new java.util.Random(level.getSeed());
                        org.bukkit.Location spawn = level.generator.getFixedSpawnLocation(level.getWorld(), rand);

                        if (spawn != null) {
                            if (spawn.getWorld() != level.getWorld()) {
                                throw new IllegalStateException("Cannot set spawn point for " + levelData.getLevelName() + " to be in another world (" + spawn.getWorld().getName() + ")");
                            } else {
                                levelData.setSpawn(new BlockPos(spawn.getBlockX(), spawn.getBlockY(), spawn.getBlockZ()), spawn.getYaw());
                                return;
                            }
                        }
                    }
                    // CraftBukkit end
                    ChunkPos chunkPos = new ChunkPos(chunkSource.randomState().sampler().findSpawnPosition()); // Paper - Only attempt to find spawn position if there isn't a fixed spawn position set
        """);
        source.replace("before MinecraftServer/prepareLevels(ChunkProgressListener)", "after MinecraftServer/prepareLevels(ChunkProgressListener)/serverLevel", """
            // CraftBukkit start
            public void prepareLevels(ChunkProgressListener listener, ServerLevel serverLevel) {
                this.forceTicks = true;
                // CraftBukkit end
        """);
        source.replace("MinecraftServer/prepareLevels(ChunkProgressListener)/_int", """
                int _int = serverLevel.getGameRules().getInt(GameRules.RULE_SPAWN_CHUNK_RADIUS); // CraftBukkit - per-world
        """);
        source.replace("after MinecraftServer/prepareLevels(ChunkProgressListener)/use i", "tail MinecraftServer/prepareLevels(ChunkProgressListener)/block [2/5]", """
                    // CraftBukkit start
                    // this.nextTickTimeNanos = Util.getNanos() + PREPARE_LEVELS_DEFAULT_DELAY_NANOS;
                    this.executeModerately();
        """);
        source.replace("before MinecraftServer/prepareLevels(ChunkProgressListener)/plus [2/3]", "after MinecraftServer/prepareLevels(ChunkProgressListener)/use this [7/11]", """
                // this.nextTickTimeNanos = Util.getNanos() + PREPARE_LEVELS_DEFAULT_DELAY_NANOS;
                this.executeModerately();
        """);
        source.replace("MinecraftServer/prepareLevels(ChunkProgressListener)/call values", """
                if (true) {
                    ServerLevel serverLevel1 = serverLevel;
                    // CraftBukkit end
        """);
        source.replace("before MinecraftServer/prepareLevels(ChunkProgressListener)/plus [3/3]", "before MinecraftServer/prepareLevels(ChunkProgressListener)/call stop", """
                // CraftBukkit start
                // this.nextTickTimeNanos = SystemUtils.getNanos() + MinecraftServer.PREPARE_LEVELS_DEFAULT_DELAY_NANOS;
                this.executeModerately();
                // CraftBukkit end
        """);
        source.replace("before MinecraftServer/prepareLevels(ChunkProgressListener)/call updateMobSpawningFlags", "tail MinecraftServer/prepareLevels(ChunkProgressListener)", """
                // CraftBukkit start
                // this.updateMobSpawningFlags();
                serverLevel.setSpawnSettings(serverLevel.serverLevelData.getDifficulty() != Difficulty.PEACEFUL && ((net.minecraft.server.dedicated.DedicatedServer) this).settings.getProperties().spawnMonsters); // Paper - per level difficulty (from setDifficulty(ServerLevel, Difficulty, boolean))

                this.forceTicks = false;
                // CraftBukkit end
        """);
        source.insert("head MinecraftServer/saveAllChunks(boolean, boolean, boolean)", """
                // Paper start - add close param
                return this.saveAllChunks(suppressLog, flush, forced, false);
            }
            public boolean saveAllChunks(boolean suppressLog, boolean flush, boolean forced, boolean close) {
                // Paper end - add close param
        """);
        source.replace("MinecraftServer/saveAllChunks(boolean, boolean, boolean)/use forced", """
                    serverLevel.save(null, flush, serverLevel.noSave && !forced, close); // Paper - add close param
        """);
        source.insert("before MinecraftServer/saveAllChunks(boolean, boolean, boolean)/serverLevel1", """
                /* // CraftBukkit start - moved to WorldServer.save
        """);
        source.insert("after MinecraftServer/saveAllChunks(boolean, boolean, boolean)/call saveDataTag", """
                 */
                // CraftBukkit end
        """);
        source.replace("MinecraftServer/saveEverything(boolean, boolean, boolean)/call saveAll", """
                    this.getPlayerList().saveAll(); // Paper - Incremental chunk and player saving; diff on change
        """);
        source.insert("before MinecraftServer/stopServer()", """
            // CraftBukkit start
            private boolean hasStopped = false;
            private boolean hasLoggedStop = false; // Paper - Debugging
            private final Object stopLock = new Object();
            public final boolean hasStopped() {
                synchronized (this.stopLock) {
                    return this.hasStopped;
                }
            }
            // CraftBukkit end

        """);
        source.insert("head MinecraftServer/stopServer()", """
                // CraftBukkit start - prevent double stopping on multiple threads
                synchronized(this.stopLock) {
                    if (this.hasStopped) return;
                    this.hasStopped = true;
                }
                if (!hasLoggedStop && isDebugging()) io.papermc.paper.util.TraceUtil.dumpTraceForThread("Server stopped"); // Paper - Debugging
                shutdownThread = Thread.currentThread(); // Paper - Improved watchdog support
                org.spigotmc.WatchdogThread.doStop(); // Paper - Improved watchdog support
                // CraftBukkit end
        """);
        source.insert("before MinecraftServer/stopServer()/call stop", """
                Commands.COMMAND_SENDING_POOL.shutdownNow(); // Paper - Perf: Async command map building; Shutdown and don't bother finishing
                // CraftBukkit start
                if (this.server != null) {
                    this.server.spark.disable(); // Paper - spark
                    this.server.disablePlugins();
                    this.server.waitForAsyncTasksShutdown(); // Paper - Wait for Async Tasks during shutdown
                }
                // CraftBukkit end
                if (io.papermc.paper.plugin.PluginInitializerManager.instance().pluginRemapper != null) io.papermc.paper.plugin.PluginInitializerManager.instance().pluginRemapper.shutdown(); // Paper - Plugin remapping
        """);
        source.replace("MinecraftServer/stopServer()/call removeAll", """
                    this.playerList.removeAll(this.isRestarting); // Paper
                    try { Thread.sleep(100); } catch (InterruptedException ex) {} // CraftBukkit - SPIGOT-625 - give server at least a chance to send packets
        """);
        source.replace("MinecraftServer/stopServer()/level", """
                while (false && this.levels.values().stream().anyMatch(level -> level.getChunkSource().chunkMap.hasWork())) { // Paper - rewrite chunk system
        """);
        source.replace("before MinecraftServer/stopServer()/call saveAllChunks", "after MinecraftServer/stopServer()/block [8/13]", """
                this.saveAllChunks(false, true, false, true); // Paper - rewrite chunk system
        """);
        source.insert("tail MinecraftServer/stopServer()", """
                // Spigot start
                io.papermc.paper.util.MCUtil.ASYNC_EXECUTOR.shutdown(); // Paper
                try {
                    io.papermc.paper.util.MCUtil.ASYNC_EXECUTOR.awaitTermination(30, java.util.concurrent.TimeUnit.SECONDS); // Paper
                } catch (java.lang.InterruptedException ignored) {} // Paper
                if (org.spigotmc.SpigotConfig.saveUserCacheOnStopOnly) {
                    LOGGER.info("Saving usercache.json");
                    this.getProfileCache().save(false); // Paper - Perf: Async GameProfileCache saving
                }
                // Spigot end
                // Paper start - rewrite chunk system
                LOGGER.info("Waiting for I/O tasks to complete...");
                ca.spottedleaf.moonrise.patches.chunk_system.io.MoonriseRegionFileIO.flush((MinecraftServer)(Object)this);
                LOGGER.info("All I/O tasks to complete");
                if ((Object)this instanceof net.minecraft.server.dedicated.DedicatedServer) {
                    ca.spottedleaf.moonrise.common.util.MoonriseCommon.haltExecutors();
                }
                // Paper end - rewrite chunk system
                // Paper start - Improved watchdog support - move final shutdown items here
                Util.shutdownExecutors();
                try {
                    net.minecrell.terminalconsole.TerminalConsoleAppender.close(); // Paper - Use TerminalConsoleAppender
                } catch (final Exception ignored) {
                }
                io.papermc.paper.log.CustomLogManager.forceReset(); // Paper - Reset loggers after shutdown
                this.onServerExit();
                // Paper end - Improved watchdog support - move final shutdown items here
        """);
        source.insert("head MinecraftServer/halt(boolean)", """
                // Paper start - allow passing of the intent to restart
                this.safeShutdown(waitForServer, false);
            }
            public void safeShutdown(boolean waitForServer, boolean isRestarting) {
                this.isRestarting = isRestarting;
                this.hasLoggedStop = true; // Paper - Debugging
                if (isDebugging()) io.papermc.paper.util.TraceUtil.dumpTraceForThread("Server stopped"); // Paper - Debugging
                // Paper end
        """);
        source.insert("before MinecraftServer/runServer()", """
            // Paper start - Further improve server tick loop
            private static final long SEC_IN_NANO = 1000000000;
            private static final long MAX_CATCHUP_BUFFER = TICK_TIME * TPS * 60L;
            private long lastTick = 0;
            private long catchupTime = 0;
            public final RollingAverage tps1 = new RollingAverage(60);
            public final RollingAverage tps5 = new RollingAverage(60 * 5);
            public final RollingAverage tps15 = new RollingAverage(60 * 15);

            public static class RollingAverage {
                private final int size;
                private long time;
                private java.math.BigDecimal total;
                private int index = 0;
                private final java.math.BigDecimal[] samples;
                private final long[] times;

                RollingAverage(int size) {
                    this.size = size;
                    this.time = size * SEC_IN_NANO;
                    this.total = dec(TPS).multiply(dec(SEC_IN_NANO)).multiply(dec(size));
                    this.samples = new java.math.BigDecimal[size];
                    this.times = new long[size];
                    for (int i = 0; i < size; i++) {
                        this.samples[i] = dec(TPS);
                        this.times[i] = SEC_IN_NANO;
                    }
                }

                private static java.math.BigDecimal dec(long t) {
                    return new java.math.BigDecimal(t);
                }
                public void add(java.math.BigDecimal x, long t) {
                    time -= times[index];
                    total = total.subtract(samples[index].multiply(dec(times[index])));
                    samples[index] = x;
                    times[index] = t;
                    time += t;
                    total = total.add(x.multiply(dec(t)));
                    if (++index == size) {
                        index = 0;
                    }
                }

                public double getAverage() {
                    return total.divide(dec(time), 30, java.math.RoundingMode.HALF_UP).doubleValue();
                }
            }
            private static final java.math.BigDecimal TPS_BASE = new java.math.BigDecimal(1E9).multiply(new java.math.BigDecimal(SAMPLE_INTERVAL));
            // Paper end

        """);
        source.insert("before MinecraftServer/runServer()/while_loop", """
                    this.server.spark.enableBeforePlugins(); // Paper - spark
                    // Spigot start
                    // Paper start
                    LOGGER.info("Running delayed init tasks");
                    this.server.getScheduler().mainThreadHeartbeat(); // run all 1 tick delay tasks during init,
                    // this is going to be the first thing the tick process does anyways, so move done and run it after
                    // everything is init before watchdog tick.
                    // anything at 3+ won't be caught here but also will trip watchdog....
                    // tasks are default scheduled at -1 + delay, and first tick will tick at 1
                    final long actualDoneTimeMs = System.currentTimeMillis() - org.bukkit.craftbukkit.Main.BOOT_TIME.toEpochMilli(); // Paper - Improve startup message
                    LOGGER.info("Done ({})! For help, type \\"help\\"", String.format(java.util.Locale.ROOT, "%.3fs", actualDoneTimeMs / 1000.00D)); // Paper - Improve startup message
                    org.spigotmc.WatchdogThread.tick();
                    // Paper end
                    org.spigotmc.WatchdogThread.hasStarted = true; // Paper
                    Arrays.fill(this.recentTps, 20);
                    // Paper start - further improve server tick loop
                    long tickSection = Util.getNanos();
                    long currentTime;
                    // Paper end - further improve server tick loop
                    // Paper start - Add onboarding message for initial server start
                    if (io.papermc.paper.configuration.GlobalConfiguration.isFirstStart) {
                        LOGGER.info("*************************************************************************************");
                        LOGGER.info("This is the first time you're starting this server.");
                        LOGGER.info("It's recommended you read our 'Getting Started' documentation for guidance.");
                        LOGGER.info("View this and more helpful information here: https://docs.papermc.io/paper/next-steps");
                        LOGGER.info("*************************************************************************************");
                    }
                    // Paper end - Add onboarding message for initial server start

        """);
        source.insert("before MinecraftServer/runServer()/call warn", """
                                if (this.server.getWarnOnOverload()) // CraftBukkit
        """);
        source.insert("after MinecraftServer/runServer()/if [2/7]", """
                        // Spigot start
                        // Paper start - further improve server tick loop
                        currentTime = Util.getNanos();
                        if (++MinecraftServer.currentTick % MinecraftServer.SAMPLE_INTERVAL == 0) {
                            final long diff = currentTime - tickSection;
                            final java.math.BigDecimal currentTps = TPS_BASE.divide(new java.math.BigDecimal(diff), 30, java.math.RoundingMode.HALF_UP);
                            tps1.add(currentTps, diff);
                            tps5.add(currentTps, diff);
                            tps15.add(currentTps, diff);

                            // Backwards compat with bad plugins
                            this.recentTps[0] = tps1.getAverage();
                            this.recentTps[1] = tps5.getAverage();
                            this.recentTps[2] = tps15.getAverage();
                            tickSection = currentTime;
                        }
                        // Paper end - further improve server tick loop
                        // Spigot end
        """);
        source.insert("before MinecraftServer/runServer()/use l [8/9]", """
                        //MinecraftServer.currentTick = (int) (System.currentTimeMillis() / 50); // CraftBukkit // Paper - don't overwrite current tick time
                        lastTick = currentTime;
        """);
        source.insert("before MinecraftServer/runServer()/call end", """
                            // Paper start - rewrite chunk system
                            final Throwable crash = this.chunkSystemCrash;
                            if (crash != null) {
                                this.chunkSystemCrash = null;
                                throw new RuntimeException("Chunk system crash propagated to tick()", crash);
                            }
                            // Paper end - rewrite chunk system
        """);
        source.replace("MinecraftServer/runServer()/call onServerExit", """
                        //this.onServerExit(); // Paper - Improved watchdog support; moved into stop
        """);
        source.replace("head MinecraftServer/haveTime()", "tail MinecraftServer/haveTime()", """
                // CraftBukkit start
                return this.forceTicks || this.runningTask() || Util.getNanos() < (this.mayHaveDelayedTasks ? this.delayedTasksMaxNextTickTimeNanos : this.nextTickTimeNanos);
            }

            private void executeModerately() {
                this.runAllTasks();
                java.util.concurrent.locks.LockSupport.parkNanos("executing tasks", 1000L);
                // CraftBukkit end
        """);
        source.insert("head MinecraftServer/wrapRunnable(Runnable)/block", """
                // Paper start - anything that does try to post to main during watchdog crash, run on watchdog
                if (this.hasStopped && Thread.currentThread().equals(shutdownThread)) {
                    runnable.run();
                    runnable = () -> {};
                }
                // Paper end
        """);
        source.insert("after MinecraftServer/pollTaskInternal()/use super", """
                    this.moonrise$executeMidTickTasks(); // Paper - rewrite chunk system
        """);
        source.insert("before MinecraftServer/pollTaskInternal()/call haveTime", """
                    boolean ret = false; // Paper - force execution of all worlds, do not just bias the first
        """);
        source.replace("after MinecraftServer/pollTaskInternal()/use serverLevel", "tail MinecraftServer/pollTaskInternal()/block [6/6]", """
                                ret = true; // Paper - force execution of all worlds, do not just bias the first
        """);
        source.replace("before MinecraftServer/pollTaskInternal()/return [3/3]", "tail MinecraftServer/pollTaskInternal()/block [3/6]", """
                    return ret; // Paper - force execution of all worlds, do not just bias the first
        """);
        source.insert("head MinecraftServer/tickServer(BooleanSupplier)", """
                org.spigotmc.WatchdogThread.tick(); // Spigot
        """);
        source.insert("before MinecraftServer/tickServer(BooleanSupplier)/greater_than", """
                this.removeDisabledPluginsBlockingSleep(); // Paper - API to allow/disallow tick sleeping
        """);
        source.replace("MinecraftServer/tickServer(BooleanSupplier)/conditional_and", """
                    if (this.playerList.getPlayerCount() == 0 && !this.tickRateManager.isSprinting() && this.pluginsBlockingSleep.isEmpty()) { // Paper - API to allow/disallow tick sleeping
        """);
        source.insert("before MinecraftServer/tickServer(BooleanSupplier)/if [4/6]", """
                        this.server.spark.tickStart(); // Paper - spark
        """);
        source.insert("before MinecraftServer/tickServer(BooleanSupplier)/call tickConnection", """
                        this.server.getScheduler().mainThreadHeartbeat(); // CraftBukkit
                        // Paper start - avoid issues with certain tasks not processing during sleep
                        Runnable task;
                        while ((task = this.processQueue.poll()) != null) {
                            task.run();
                        }
                        for (final ServerLevel level : this.levels.values()) {
                            // process unloads
                            level.getChunkSource().tick(() -> true, false);
                        }
                        // Paper end - avoid issues with certain tasks not processing during sleep
                        this.server.spark.executeMainThreadTasks(); // Paper - spark
        """);
        source.insert("before MinecraftServer/tickServer(BooleanSupplier)/return", """
                        this.server.spark.tickEnd(((double)(System.nanoTime() - lastTick) / 1000000D)); // Paper - spark
        """);
        source.insert("before MinecraftServer/tickServer(BooleanSupplier)/use this [10/24]", """
                this.server.spark.tickStart(); // Paper - spark
                new com.destroystokyo.paper.event.server.ServerTickStartEvent(this.tickCount+1).callEvent(); // Paper - Server Tick Events
        """);
        source.replace("before MinecraftServer/tickServer(BooleanSupplier)/less_than_equal", "tail MinecraftServer/tickServer(BooleanSupplier)/block [8/8]", """
                // Paper start - Incremental chunk and player saving
                final ProfilerFiller profiler = Profiler.get();
                int playerSaveInterval = io.papermc.paper.configuration.GlobalConfiguration.get().playerAutoSave.rate;
                if (playerSaveInterval < 0) {
                    playerSaveInterval = autosavePeriod;
                }
                profiler.push("save");
                final boolean fullSave = autosavePeriod > 0 && this.tickCount % autosavePeriod == 0;
                try {
                    this.isSaving = true;
                    if (playerSaveInterval > 0) {
                        this.playerList.saveAll(playerSaveInterval);
                    }
                    for (final ServerLevel level : this.getAllLevels()) {
                        if (level.paperConfig().chunks.autoSaveInterval.value() > 0) {
                            level.saveIncrementally(fullSave);
                        }
                    }
                } finally {
                    this.isSaving = false;
        """);
        source.insert("after MinecraftServer/tickServer(BooleanSupplier)/if [6/6]", """
                profiler.pop();
                // Paper end - Incremental chunk and player saving
        """);
        source.insert("before MinecraftServer/tickServer(BooleanSupplier)/call push", """
                this.runAllTasks(); // Paper - move runAllTasks() into full server tick (previously for timings)
                this.server.spark.executeMainThreadTasks(); // Paper - spark
                // Paper start - Server Tick Events
                long endTime = System.nanoTime();
                long remaining = (TICK_TIME - (endTime - lastTick)) - catchupTime;
                new com.destroystokyo.paper.event.server.ServerTickEndEvent(this.tickCount, ((double)(endTime - lastTick) / 1000000D), remaining).callEvent();
                // Paper end - Server Tick Events
                this.server.spark.tickEnd(((double)(endTime - lastTick) / 1000000D)); // Paper - spark
        """);
        source.insert("before MinecraftServer/tickServer(BooleanSupplier)/call logTickMethodTime", """
                // Paper start - Add tick times API and /mspt command
                this.tickTimes5s.add(this.tickCount, l);
                this.tickTimes10s.add(this.tickCount, l);
                this.tickTimes60s.add(this.tickCount, l);
                // Paper end - Add tick times API and /mspt command
        """);
        source.replace("head MinecraftServer/autoSave()", "after MinecraftServer/autoSave()/assignment", """
                this.ticksUntilAutosave = this.autosavePeriod; // CraftBukkit
        """);
        source.replace("MinecraftServer/buildServerStatus()/access motd", """
                    io.papermc.paper.adventure.PaperAdventure.asVanilla(this.motd), // Paper - Adventure
        """);
        source.replace("MinecraftServer/buildPlayerStatus()/min", """
                    int min = Math.min(players.size(), org.spigotmc.SpigotConfig.playerSample); // Paper - PaperServerListPingEvent
        """);
        source.insert("after MinecraftServer/tickChildren(BooleanSupplier)/call forEach", """
                this.server.getScheduler().mainThreadHeartbeat(); // CraftBukkit
                // Paper start - Folia scheduler API
                ((io.papermc.paper.threadedregions.scheduler.FoliaGlobalRegionScheduler) org.bukkit.Bukkit.getGlobalRegionScheduler()).tick();
                getAllLevels().forEach(level -> {
                    for (final net.minecraft.world.entity.Entity entity : level.getEntities().getAll()) {
                        if (entity.isRemoved()) {
                            continue;
                        }
                        final org.bukkit.craftbukkit.entity.CraftEntity bukkit = entity.getBukkitEntityRaw();
                        if (bukkit != null) {
                            bukkit.taskScheduler.executeTick();
                        }
                    }
                });
                // Paper end - Folia scheduler API
                io.papermc.paper.adventure.providers.ClickCallbackProviderImpl.CALLBACK_MANAGER.handleQueue(this.tickCount); // Paper
        """);
        source.insert("before MinecraftServer/tickChildren(BooleanSupplier)/serverLevel", """
                // CraftBukkit start
                // Run tasks that are waiting on processing
                while (!this.processQueue.isEmpty()) {
                    this.processQueue.remove().run();
                }

                // Send time updates to everyone, it will get the right time from the world the player is in.
                // Paper start - Perf: Optimize time updates
                for (final ServerLevel level : this.getAllLevels()) {
                    final boolean doDaylight = level.getGameRules().getBoolean(GameRules.RULE_DAYLIGHT);
                    final long dayTime = level.getDayTime();
                    long worldTime = level.getGameTime();
                    final ClientboundSetTimePacket worldPacket = new ClientboundSetTimePacket(worldTime, dayTime, doDaylight);
                    for (Player entityhuman : level.players()) {
                        if (!(entityhuman instanceof ServerPlayer) || (tickCount + entityhuman.getId()) % 20 != 0) {
                            continue;
                        }
                        ServerPlayer entityplayer = (ServerPlayer) entityhuman;
                        long playerTime = entityplayer.getPlayerTime();
                        ClientboundSetTimePacket packet = (playerTime == dayTime) ? worldPacket :
                            new ClientboundSetTimePacket(worldTime, playerTime, doDaylight);
                        entityplayer.connection.send(packet); // Add support for per player time
                        // Paper end - Perf: Optimize time updates
                    }
                }

                this.isIteratingOverLevels = true; // Paper - Throw exception on world create while being ticked
        """);
        source.insert("before MinecraftServer/tickChildren(BooleanSupplier)/plus", """
                    serverLevel.hasPhysicsEvent = org.bukkit.event.block.BlockPhysicsEvent.getHandlerList().getRegisteredListeners().length > 0; // Paper - BlockPhysicsEvent
                    serverLevel.hasEntityMoveEvent = io.papermc.paper.event.entity.EntityMoveEvent.getHandlerList().getRegisteredListeners().length > 0; // Paper - Add EntityMoveEvent
                    serverLevel.updateLagCompensationTick(); // Paper - lag compensation
                    net.minecraft.world.level.block.entity.HopperBlockEntity.skipHopperEvents = serverLevel.paperConfig().hopper.disableMoveEvent || org.bukkit.event.inventory.InventoryMoveItemEvent.getHandlerList().getRegisteredListeners().length == 0; // Paper - Perf: Optimize Hoppers
        """);
        source.insert("before MinecraftServer/tickChildren(BooleanSupplier)/equal_to", """
                    /* Drop global time updates
        """);
        source.insert("after MinecraftServer/tickChildren(BooleanSupplier)/if [1/2]", """
                    // CraftBukkit end */
        """);
        source.insert("tail MinecraftServer/tickChildren(BooleanSupplier)/block [2/8]", """
                    serverLevel.explosionDensityCache.clear(); // Paper - Optimize explosions
        """);
        source.insert("after MinecraftServer/tickChildren(BooleanSupplier)/block [2/8]", """
                this.isIteratingOverLevels = false; // Paper - Throw exception on world create while being ticked
        """);
        source.insert("before MinecraftServer/levelKeys()", """
            // CraftBukkit start
            public void addLevel(ServerLevel level) {
                Map<ResourceKey<Level>, ServerLevel> oldLevels = this.levels;
                Map<ResourceKey<Level>, ServerLevel> newLevels = Maps.newLinkedHashMap(oldLevels);
                newLevels.put(level.dimension(), level);
                this.levels = Collections.unmodifiableMap(newLevels);
            }

            public void removeLevel(ServerLevel level) {
                Map<ResourceKey<Level>, ServerLevel> oldLevels = this.levels;
                Map<ResourceKey<Level>, ServerLevel> newLevels = Maps.newLinkedHashMap(oldLevels);
                newLevels.remove(level.dimension());
                this.levels = Collections.unmodifiableMap(newLevels);
            }
            // CraftBukkit end

        """);
        source.replace("head MinecraftServer/getServerModName()/block", "tail MinecraftServer/getServerModName()", """
                return io.papermc.paper.ServerBuildInfo.buildInfo().brandName(); // Paper
        """);
        source.replace("head MinecraftServer/sendSystemMessage(Component)/block", "tail MinecraftServer/sendSystemMessage(Component)", """
                LOGGER.info(io.papermc.paper.adventure.PaperAdventure.ANSI_SERIALIZER.serialize(io.papermc.paper.adventure.PaperAdventure.asAdventure(component))); // Paper - Log message with colors
        """);
        source.replace("before MinecraftServer/setDifficulty(Difficulty, boolean)", "after MinecraftServer/setDifficulty(Difficulty, boolean)/call forEach", """
            // Paper start - per level difficulty
            public void setDifficulty(ServerLevel level, Difficulty difficulty, boolean forceUpdate) {
                net.minecraft.world.level.storage.PrimaryLevelData worldData = (net.minecraft.world.level.storage.PrimaryLevelData) level.serverLevelData;
                if (forceUpdate || !worldData.isDifficultyLocked()) {
                    worldData.setDifficulty(worldData.isHardcore() ? Difficulty.HARD : difficulty);
                    level.setSpawnSettings(worldData.getDifficulty() != Difficulty.PEACEFUL && ((net.minecraft.server.dedicated.DedicatedServer) this).settings.getProperties().spawnMonsters);
                    // this.getPlayerList().getPlayers().forEach(this::sendDifficultyUpdate);
                    // Paper end - per level difficulty
        """);
        source.replace("MinecraftServer/updateMobSpawningFlags()/use serverLevel", """
                    serverLevel.setSpawnSettings(serverLevel.serverLevelData.getDifficulty() != Difficulty.PEACEFUL && ((net.minecraft.server.dedicated.DedicatedServer) this).settings.getProperties().spawnMonsters); // Paper - per level difficulty (from setDifficulty(ServerLevel, Difficulty, boolean))
        """);
        source.replace("head MinecraftServer/getMotd()/block", "tail MinecraftServer/getMotd()", """
                return net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer.legacySection().serialize(this.motd); // Paper - Adventure
        """);
        source.insert("head MinecraftServer/setMotd(String)", """
                // Paper start - Adventure
                this.motd = net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer.legacySection().deserializeOr(motd, net.kyori.adventure.text.Component.empty());
            }

            public net.kyori.adventure.text.Component motd() {
                return this.motd;
            }

            public void motd(net.kyori.adventure.text.Component motd) {
                // Paper end - Adventure
        """);
        source.replace("head MinecraftServer/getConnection()", "tail MinecraftServer/getConnection()", """
                return this.connection == null ? this.connection = new ServerConnectionListener(this) : this.connection; // Spigot
        """);
        source.replace("MinecraftServer/executeIfPossible(Runnable)/throw", """
                    throw new io.papermc.paper.util.ServerStopRejectedExecutionException("Server already shutting down"); // Paper - do not prematurely disconnect players on stop
        """);
        source.insert("before MinecraftServer/reloadResources(Collection<String>)", """
            // Paper start - Add ServerResourcesReloadedEvent
            @Deprecated @io.papermc.paper.annotation.DoNotUse
        """);
        source.insert("head MinecraftServer/reloadResources(Collection<String>)", """
                return this.reloadResources(selectedIds, io.papermc.paper.event.server.ServerResourcesReloadedEvent.Cause.PLUGIN);
            }
            public CompletableFuture<Void> reloadResources(Collection<String> selectedIds, io.papermc.paper.event.server.ServerResourcesReloadedEvent.Cause cause) {
                // Paper end - Add ServerResourcesReloadedEvent
        """);
        source.replace("MinecraftServer/reloadResources(Collection<String>)/list1", """
                            List<Registry.PendingTags<?>> list1 = TagLoader.loadTagsForExistingRegistries(closeableResourceManager, this.registries.compositeAccess(), io.papermc.paper.plugin.lifecycle.event.registrar.ReloadableRegistrarEvent.Cause.RELOAD); // Paper - tag lifecycle - add cause
        """);
        source.insert("after MinecraftServer/reloadResources(Collection<String>)/reloadableResources", """
                            io.papermc.paper.command.brigadier.PaperBrigadier.moveBukkitCommands(this.resources.managers().getCommands(), reloadableResources.managers().commands); // Paper
        """);
        source.replace("MinecraftServer/reloadResources(Collection<String>)/call saveAll", """
                            this.potionBrewing = this.potionBrewing.reload(this.worldData.enabledFeatures()); // Paper - Custom Potion Mixes
                            if (Thread.currentThread() != this.serverThread) return; // Paper
                            // Paper start - we don't need to save everything, just advancements
                            // this.getPlayerList().saveAll();
                            for (final ServerPlayer player : this.getPlayerList().getPlayers()) {
                                player.getAdvancements().save();
                            }
                            // Paper end - we don't need to save everything, just advancements
        """);
        source.insert("after MinecraftServer/reloadResources(Collection<String>)/use FuelValues", """
                            org.bukkit.craftbukkit.block.data.CraftBlockData.reloadCache(); // Paper - cache block data strings; they can be defined by datapacks so refresh it here
                            // Paper start - brigadier command API
                            io.papermc.paper.command.brigadier.PaperCommands.INSTANCE.setValid(); // reset invalid state for event fire below
                            io.papermc.paper.plugin.lifecycle.event.LifecycleEventRunner.INSTANCE.callReloadableRegistrarEvent(io.papermc.paper.plugin.lifecycle.event.types.LifecycleEvents.COMMANDS, io.papermc.paper.command.brigadier.PaperCommands.INSTANCE, org.bukkit.plugin.Plugin.class, io.papermc.paper.plugin.lifecycle.event.registrar.ReloadableRegistrarEvent.Cause.RELOAD); // call commands event for regular plugins
                            final org.bukkit.craftbukkit.help.SimpleHelpMap helpMap = (org.bukkit.craftbukkit.help.SimpleHelpMap) this.server.getHelpMap();
                            helpMap.clear();
                            helpMap.initializeGeneralTopics();
                            helpMap.initializeCommands();
                            this.server.syncCommands(); // Refresh commands after event
                            // Paper end
                            new io.papermc.paper.event.server.ServerResourcesReloadedEvent(cause).callEvent(); // Paper - Add ServerResourcesReloadedEvent; fire after everything has been reloaded
        """);
        source.insert("after MinecraftServer/kickUnlistedPlayers(CommandSourceStack)/whiteList", """
                    if (!((net.minecraft.server.dedicated.DedicatedServer) this).getProperties().whiteList.get()) return; // Paper - whitelist not enabled
        """);
        source.replace("before MinecraftServer/kickUnlistedPlayers(CommandSourceStack)/use whiteList", "after MinecraftServer/kickUnlistedPlayers(CommandSourceStack)/use Component", """
                        if (!whiteList.isWhiteListed(serverPlayer.getGameProfile()) && !this.getPlayerList().isOp(serverPlayer.getGameProfile())) { // Paper - Fix kicking ops when whitelist is reloaded (MC-171420)
                            serverPlayer.connection.disconnect(net.kyori.adventure.text.Component.text(org.spigotmc.SpigotConfig.whitelistMessage), org.bukkit.event.player.PlayerKickEvent.Cause.WHITELIST); // Paper - use configurable message & kick event cause
        """);
        source.insert("before MinecraftServer/createProfiler()", """
            // Paper start - rewrite chunk system
            @Override
            public boolean isSameThread() {
                return ca.spottedleaf.moonrise.common.util.TickThread.isTickThread();
            }
            // Paper end - rewrite chunk system

            // CraftBukkit start
            public boolean isDebugging() {
                return false;
            }

            public static MinecraftServer getServer() {
                return SERVER; // Paper
            }

            @Deprecated
            public static RegistryAccess getDefaultRegistryAccess() {
                return org.bukkit.craftbukkit.CraftRegistry.getMinecraftRegistry();
            }
            // CraftBukkit end

        """);
        source.replace("head MinecraftServer/logChatMessage(Component, ChatType.Bound, String)", "after MinecraftServer/logChatMessage(Component, ChatType.Bound, String)/string", """
                // Paper start
                net.kyori.adventure.text.Component string = io.papermc.paper.adventure.PaperAdventure.asAdventure(boundChatType.decorate(content));
        """);
        source.replace("after MinecraftServer/logChatMessage(Component, ChatType.Bound, String)/not_equal_to", "tail MinecraftServer/logChatMessage(Component, ChatType.Bound, String)/block [2/3]", """
                    COMPONENT_LOGGER.info("[{}] {}", header, string);
        """);
        source.replace("head MinecraftServer/logChatMessage(Component, ChatType.Bound, String)/block [3/3]", "tail MinecraftServer/logChatMessage(Component, ChatType.Bound, String)/block [3/3]", """
                    COMPONENT_LOGGER.info("{}", string);
                    // Paper end
        """);
        source.insert("before MinecraftServer/getChatDecorator()", """
            public final java.util.concurrent.ExecutorService chatExecutor = java.util.concurrent.Executors.newCachedThreadPool(
                new com.google.common.util.concurrent.ThreadFactoryBuilder().setDaemon(true).setNameFormat("Async Chat Thread - #%d").setUncaughtExceptionHandler(new net.minecraft.DefaultUncaughtExceptionHandlerWithName(net.minecraft.server.MinecraftServer.LOGGER)).build()); // Paper
            public final ChatDecorator improvedChatDecorator = new io.papermc.paper.adventure.ImprovedChatDecorator(this); // Paper - adventure

        """);
        source.replace("head MinecraftServer/getChatDecorator()", "tail MinecraftServer/getChatDecorator()", """
                return this.improvedChatDecorator; // Paper - support async chat decoration events
        """);
        source.insert("tail MinecraftServer", """

            // Paper start - Add tick times API and /mspt command
            public static class TickTimes {
                private final long[] times;

                public TickTimes(int length) {
                    times = new long[length];
                }

                void add(int index, long time) {
                    times[index % times.length] = time;
                }

                public long[] getTimes() {
                    return times.clone();
                }

                public double getAverage() {
                    long total = 0L;
                    for (long value : times) {
                        total += value;
                    }
                    return ((double) total / (double) times.length) * 1.0E-6D;
                }
            }
            // Paper end - Add tick times API and /mspt command

            // Paper start - API to check if the server is sleeping
            public boolean isTickPaused() {
                return this.emptyTicks > 0 && this.emptyTicks >= this.pauseWhileEmptySeconds() * 20;
            }

            public void addPluginAllowingSleep(final String pluginName, final boolean value) {
                if (!value) {
                    this.pluginsBlockingSleep.add(pluginName);
                } else {
                    this.pluginsBlockingSleep.remove(pluginName);
                }
            }

            private void removeDisabledPluginsBlockingSleep() {
                if (this.pluginsBlockingSleep.isEmpty()) {
                    return;
                }
                this.pluginsBlockingSleep.removeIf(plugin -> (
                    !io.papermc.paper.plugin.manager.PaperPluginManagerImpl.getInstance().isPluginEnabled(plugin)
                ));
            }
            // Paper end - API to check if the server is sleeping
        """);
    }
}
