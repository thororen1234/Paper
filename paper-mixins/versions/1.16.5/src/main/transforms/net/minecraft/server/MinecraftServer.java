package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class MinecraftServer implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before use it", """
        import io.papermc.paper.adventure.PaperAdventure; // Paper
        import io.papermc.paper.event.entity.EntityMoveEvent;
        import io.papermc.paper.util.TraceUtil;
        """);
        source.insert("after access Block", """
        import net.minecraft.world.level.block.entity.TileEntityHopper;
        """);
        source.insert("before access lang3", """
        import net.minecraft.world.scores.ScoreboardTeam;
        """);
        source.insert("before MinecraftServer", """
        // CraftBukkit start
        import com.mojang.serialization.DynamicOps;
        import com.mojang.serialization.Lifecycle;
        import com.google.common.collect.ImmutableSet;
        // import jline.console.ConsoleReader; // Paper
        import joptsimple.OptionSet;
        import net.minecraft.nbt.DynamicOpsNBT;
        import net.minecraft.nbt.NBTBase;
        import net.minecraft.resources.RegistryReadOps;
        import net.minecraft.server.dedicated.DedicatedServer;
        import net.minecraft.server.dedicated.DedicatedServerProperties;
        import net.minecraft.util.datafix.DataConverterRegistry;
        import net.minecraft.world.level.storage.WorldDataServer;
        import org.bukkit.Bukkit;
        import org.bukkit.craftbukkit.CraftServer;
        import org.bukkit.craftbukkit.Main;
        import org.bukkit.event.server.ServerLoadEvent;
        // CraftBukkit end

        import co.aikar.timings.MinecraftTimings; // Paper
        import org.spigotmc.SlackActivityAccountant; // Spigot
        import io.papermc.paper.util.PaperJvmChecker; // Paper
        import io.papermc.paper.event.server.ServerResourcesReloadedEvent; // Paper

        """);
        source.insert("before MinecraftServer/LOGGER", """
            private static MinecraftServer SERVER; // Paper
        """);
        source.insert("after MinecraftServer/isRunning", """
            private volatile boolean isRestarting = false; // Paper - flag to signify we're attempting to restart
        """);
        source.replace("after MinecraftServer/G", "after MinecraftServer/h", """
            public final long[] h; public long[] getTickTimes() { return h; } // Paper - OBFHELPER
            // Paper start
            public final TickTimes tickTimes5s = new TickTimes(100);
            public final TickTimes tickTimes10s = new TickTimes(200);
            public final TickTimes tickTimes60s = new TickTimes(1200);
            // Paper end
        """);
        source.replace("before MinecraftServer/W", "after MinecraftServer/X", """
            private long W; final long getTickOversleepMaxTime() { return this.W; } // Paper - OBFHELPER
            private boolean X; final boolean hasExecutedTask() { return this.X; } // Paper - OBFHELPER
        """);
        source.insert("before MinecraftServer/a(Function<Thread, S>)", """
            // CraftBukkit start
            public DataPackConfiguration datapackconfiguration;
            public org.bukkit.craftbukkit.CraftServer server;
            public OptionSet options;
            public org.bukkit.command.ConsoleCommandSender console;
            public org.bukkit.command.RemoteConsoleCommandSender remoteConsole;
            //public ConsoleReader reader; // Paper
            public static int currentTick = 0; // Paper - Further improve tick loop
            public java.util.Queue<Runnable> processQueue = new java.util.concurrent.ConcurrentLinkedQueue<Runnable>();
            public int autosavePeriod;
            public boolean serverAutoSave = false; // Paper
            public CommandDispatcher vanillaCommandDispatcher;
            public boolean forceTicks; // Paper
            // CraftBukkit end
            // Spigot start
            public static final int TPS = 20;
            public static final int TICK_TIME = 1000000000 / TPS;
            private static final int SAMPLE_INTERVAL = 20; // Paper
            public final double[] recentTps = new double[ 3 ];
            public final SlackActivityAccountant slackActivityAccountant = new SlackActivityAccountant();
            // Spigot end

            public volatile Thread shutdownThread; // Paper
            public volatile boolean abnormalExit = false; // Paper

        """);
        source.replace("MinecraftServer/a(Function<Thread, S>)/s0", """
                S s0 = function.apply(thread); // CraftBukkit - decompile error
        """);
        source.insert("after MinecraftServer/a(Function<Thread, S>)/call set", """
                thread.setPriority(Thread.NORM_PRIORITY+2); // Paper - boost priority
        """);
        source.replace("before MinecraftServer/<init>(Thread, IRegistryCustom.Dimension, Convertable.ConversionSession, SaveData, ResourcePackRepository, Proxy, DataFixer, DataPackResources, MinecraftSessionService, GameProfileRepository, UserCache, WorldLoadListenerFactory)", "head MinecraftServer/<init>(Thread, IRegistryCustom.Dimension, Convertable.ConversionSession, SaveData, ResourcePackRepository, Proxy, DataFixer, DataPackResources, MinecraftSessionService, GameProfileRepository, UserCache, WorldLoadListenerFactory)", """
            public MinecraftServer(OptionSet options, DataPackConfiguration datapackconfiguration, Thread thread, IRegistryCustom.Dimension iregistrycustom_dimension, Convertable.ConversionSession convertable_conversionsession, SaveData savedata, ResourcePackRepository resourcepackrepository, Proxy proxy, DataFixer datafixer, DataPackResources datapackresources, MinecraftSessionService minecraftsessionservice, GameProfileRepository gameprofilerepository, UserCache usercache, WorldLoadListenerFactory worldloadlistenerfactory) {
        """);
        source.insert("after MinecraftServer/<init>(Thread, IRegistryCustom.Dimension, Convertable.ConversionSession, SaveData, ResourcePackRepository, Proxy, DataFixer, DataPackResources, MinecraftSessionService, GameProfileRepository, UserCache, WorldLoadListenerFactory)/call super", """
                SERVER = this; // Paper - better singleton
        """);
        source.replace("before MinecraftServer/<init>(Thread, IRegistryCustom.Dimension, Convertable.ConversionSession, SaveData, ResourcePackRepository, Proxy, DataFixer, DataPackResources, MinecraftSessionService, GameProfileRepository, UserCache, WorldLoadListenerFactory)/call newLinkedHashMap", "before MinecraftServer/<init>(Thread, IRegistryCustom.Dimension, Convertable.ConversionSession, SaveData, ResourcePackRepository, Proxy, DataFixer, DataPackResources, MinecraftSessionService, GameProfileRepository, UserCache, WorldLoadListenerFactory)/boolean_literal", """
                this.worldServer = Maps.newLinkedHashMap(); // CraftBukkit - keep order, k+v already use identity methods
        """);
        source.replace("MinecraftServer/<init>(Thread, IRegistryCustom.Dimension, Convertable.ConversionSession, SaveData, ResourcePackRepository, Proxy, DataFixer, DataPackResources, MinecraftSessionService, GameProfileRepository, UserCache, WorldLoadListenerFactory)/new ServerConnection", """
                // this.serverConnection = new ServerConnection(this); // Spigot
        """);
        source.insert("tail MinecraftServer/<init>(Thread, IRegistryCustom.Dimension, Convertable.ConversionSession, SaveData, ResourcePackRepository, Proxy, DataFixer, DataPackResources, MinecraftSessionService, GameProfileRepository, UserCache, WorldLoadListenerFactory)", """
                // CraftBukkit start
                this.options = options;
                this.datapackconfiguration = datapackconfiguration;
                this.vanillaCommandDispatcher = datapackresources.commandDispatcher; // CraftBukkit
                // Paper start - Handled by TerminalConsoleAppender
                // Try to see if we're actually running in a terminal, disable jline if not
                /*
                if (System.console() == null && System.getProperty("jline.terminal") == null) {
                    System.setProperty("jline.terminal", "jline.UnsupportedTerminal");
                    Main.useJline = false;
                }

                try {
                    reader = new ConsoleReader(System.in, System.out);
                    reader.setExpandEvents(false); // Avoid parsing exceptions for uncommonly used event designators
                } catch (Throwable e) {
                    try {
                        // Try again with jline disabled for Windows users without C++ 2008 Redistributable
                        System.setProperty("jline.terminal", "jline.UnsupportedTerminal");
                        System.setProperty("user.language", "en");
                        Main.useJline = false;
                        reader = new ConsoleReader(System.in, System.out);
                        reader.setExpandEvents(false);
                    } catch (IOException ex) {
                        LOGGER.warn((String) null, ex);
                    }
                }
                */
                // Paper end
                Runtime.getRuntime().addShutdownHook(new org.bukkit.craftbukkit.util.ServerShutdownThread(this));
        """);
        source.insert("after MinecraftServer/<init>(Thread, IRegistryCustom.Dimension, Convertable.ConversionSession, SaveData, ResourcePackRepository, Proxy, DataFixer, DataPackResources, MinecraftSessionService, GameProfileRepository, UserCache, WorldLoadListenerFactory)", """
            // CraftBukkit end
        """);
        source.replace("MinecraftServer/convertWorld(Convertable.ConversionSession)/call info", """
                    MinecraftServer.LOGGER.info("Converting map! {}", convertable_conversionsession.getLevelName()); // CraftBukkit
        """);
        source.replace("before MinecraftServer/loadWorld()", "after MinecraftServer/loadWorld()/call create", """
            protected void loadWorld(String s) {
                // CraftBukkit start
                Convertable.ConversionSession worldSession = this.convertable;
                IRegistryCustom.Dimension iregistrycustom_dimension = this.customRegistry;
                RegistryReadOps<NBTBase> registryreadops = RegistryReadOps.a((DynamicOps) DynamicOpsNBT.a, this.dataPackResources.h(), iregistrycustom_dimension);
                WorldDataServer overworldData = (WorldDataServer) worldSession.a((DynamicOps) registryreadops, datapackconfiguration);
                if (overworldData == null) {
                    WorldSettings worldsettings;
                    GeneratorSettings generatorsettings;
        """);
        source.replace("before MinecraftServer/loadWorld()/call a [2/2]", "before MinecraftServer/loadWorld()/call updateWorldSettings", """
                    if (this.isDemoMode()) {
                        worldsettings = MinecraftServer.c;
                        generatorsettings = GeneratorSettings.a((IRegistryCustom) iregistrycustom_dimension);
                    } else {
                        DedicatedServerProperties dedicatedserverproperties = ((DedicatedServer) this).getDedicatedServerProperties();

                        worldsettings = new WorldSettings(dedicatedserverproperties.levelName, dedicatedserverproperties.gamemode, dedicatedserverproperties.hardcore, dedicatedserverproperties.difficulty, false, new GameRules(), datapackconfiguration);
                        generatorsettings = options.has("bonusChest") ? dedicatedserverproperties.generatorSettings.j() : dedicatedserverproperties.generatorSettings;
                    }

                    overworldData = new WorldDataServer(worldsettings, generatorsettings, Lifecycle.stable());
                }

                GeneratorSettings overworldSettings = overworldData.getGeneratorSettings();
                RegistryMaterials<WorldDimension> registrymaterials = overworldSettings.d();
                for (Entry<ResourceKey<WorldDimension>, WorldDimension> entry : registrymaterials.d()) {
                    ResourceKey<WorldDimension> dimensionKey = entry.getKey();

                    WorldServer world;
                    int dimension = 0;

                    if (dimensionKey == WorldDimension.THE_NETHER) {
                        if (getAllowNether()) {
                            dimension = -1;
                        } else {
                            continue;
                        }
                    } else if (dimensionKey == WorldDimension.THE_END) {
                        if (server.getAllowEnd()) {
                            dimension = 1;
                        } else {
                            continue;
                        }
                    } else if (dimensionKey != WorldDimension.OVERWORLD) {
                        dimension = -999;
                    }

                    String worldType = (dimension == -999) ? dimensionKey.a().getNamespace() + "_" + dimensionKey.a().getKey() : org.bukkit.World.Environment.getEnvironment(dimension).toString().toLowerCase();
                    String name = (dimensionKey == WorldDimension.OVERWORLD) ? s : s + "_" + worldType;
                    if (dimension != 0) {
                        File newWorld = Convertable.getFolder(new File(name), dimensionKey);
                        File oldWorld = Convertable.getFolder(new File(s), dimensionKey);
                        File oldLevelDat = new File(new File(s), "level.dat"); // The data folders exist on first run as they are created in the PersistentCollection constructor above, but the level.dat won't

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
                                        com.google.common.io.Files.copy(oldLevelDat, new File(new File(name), "level.dat"));
                                        org.apache.commons.io.FileUtils.copyDirectory(new File(new File(s), "data"), new File(new File(name), "data"));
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
                            worldSession = Convertable.a(server.getWorldContainer().toPath()).c(name, dimensionKey);
                        } catch (IOException ex) {
                            throw new RuntimeException(ex);
                        }
                        MinecraftServer.convertWorld(worldSession); // Run conversion now
                    }

                    org.bukkit.generator.ChunkGenerator gen = this.server.getGenerator(name);

                    WorldDataServer worlddata = (WorldDataServer) worldSession.a((DynamicOps) registryreadops, datapackconfiguration);
                    if (worlddata == null) {
                        WorldSettings worldsettings;
                        GeneratorSettings generatorsettings;

                        if (this.isDemoMode()) {
                            worldsettings = MinecraftServer.c;
                            generatorsettings = GeneratorSettings.a((IRegistryCustom) iregistrycustom_dimension);
                        } else {
                            DedicatedServerProperties dedicatedserverproperties = ((DedicatedServer) this).getDedicatedServerProperties();

                            worldsettings = new WorldSettings(dedicatedserverproperties.levelName, dedicatedserverproperties.gamemode, dedicatedserverproperties.hardcore, dedicatedserverproperties.difficulty, false, new GameRules(), datapackconfiguration);
                            generatorsettings = options.has("bonusChest") ? dedicatedserverproperties.generatorSettings.j() : dedicatedserverproperties.generatorSettings;
                        }

                        worlddata = new WorldDataServer(worldsettings, generatorsettings, Lifecycle.stable());
                    }
                    worlddata.checkName(name); // CraftBukkit - Migration did not rewrite the level.dat; This forces 1.8 to take the last loaded world as respawn (in this case the end)
                    // Paper - move down

                    IWorldDataServer iworlddataserver = worlddata;
                    GeneratorSettings generatorsettings = worlddata.getGeneratorSettings();
                    boolean flag = generatorsettings.isDebugWorld();
                    long i = generatorsettings.getSeed();
                    long j = BiomeManager.a(i);
                    List<MobSpawner> list = ImmutableList.of(new MobSpawnerPhantom(), new MobSpawnerPatrol(), new MobSpawnerCat(), new VillageSiege(), new MobSpawnerTrader(iworlddataserver));
                    // Paper start - Use correct WorldDimension registry
                    WorldDimension worlddimension = generatorsettings.dimensions().get(dimensionKey);
                    if (worlddimension == null) {
                        worlddimension = registrymaterials.get(dimensionKey);
                    }
                    // Paper end
                    DimensionManager dimensionmanager;
                    ChunkGenerator chunkgenerator;

                    if (worlddimension == null) {
                        dimensionmanager = (DimensionManager) this.customRegistry.a().d(DimensionManager.OVERWORLD);
                        chunkgenerator = GeneratorSettings.a(customRegistry.b(IRegistry.ay), customRegistry.b(IRegistry.ar), (new Random()).nextLong());
                    } else {
                        dimensionmanager = worlddimension.b();
                        chunkgenerator = worlddimension.c();
                    }

                    // Paper start - fix and optimise world upgrading
                    if (options.has("forceUpgrade")) {
                        net.minecraft.server.Main.convertWorldButItWorks(
                                dimensionKey, World.getDimensionKey(dimensionmanager), worldSession.getLevelName(), DataConverterRegistry.getDataFixer(), options.has("eraseCache")
                        );
                    }
                    // Paper end - fix and optimise world upgrading

                    ResourceKey<World> worldKey = ResourceKey.a(IRegistry.L, dimensionKey.a());

                    if (dimensionKey == WorldDimension.OVERWORLD) {
                        this.saveData = worlddata;
                        this.saveData.setGameType(((DedicatedServer) this).getDedicatedServerProperties().gamemode); // From DedicatedServer.init

                        WorldLoadListener worldloadlistener = this.worldLoadListenerFactory.create(11);

                        world = new WorldServer(this, this.executorService, worldSession, iworlddataserver, worldKey, dimensionmanager, worldloadlistener, chunkgenerator, flag, j, list, true, org.bukkit.World.Environment.getEnvironment(dimension), gen);
                        WorldPersistentData worldpersistentdata = world.getWorldPersistentData();
                        this.initializeScoreboards(worldpersistentdata);
                        this.server.scoreboardManager = new org.bukkit.craftbukkit.scoreboard.CraftScoreboardManager(this, world.getScoreboard());
                        this.persistentCommandStorage = new PersistentCommandStorage(worldpersistentdata);
                    } else {
                        WorldLoadListener worldloadlistener = this.worldLoadListenerFactory.create(11);
                        world = new WorldServer(this, this.executorService, worldSession, iworlddataserver, worldKey, dimensionmanager, worldloadlistener, chunkgenerator, flag, j, ImmutableList.of(), true, org.bukkit.World.Environment.getEnvironment(dimension), gen);
                    }

                    worlddata.a(this.getServerModName(), this.getModded().isPresent());
                    this.initWorld(world, worlddata, saveData, worlddata.getGeneratorSettings());

                    this.worldServer.put(world.getDimensionKey(), world);
                    this.getPlayerList().setPlayerFileData(world);

                    if (worlddata.getCustomBossEvents() != null) {
                        this.getBossBattleCustomData().load(worlddata.getCustomBossEvents());
                    }
                }
        """);
        source.replace("before MinecraftServer/loadWorld()/call loadSpawn", "tail MinecraftServer/loadWorld()", """
                for (WorldServer worldserver : this.getWorlds()) {
                    this.loadSpawn(worldserver.getChunkProvider().playerChunkMap.worldLoadListener, worldserver);
                    this.server.getPluginManager().callEvent(new org.bukkit.event.world.WorldLoadEvent(worldserver.getWorld()));
                }

                // Paper start - Handle collideRule team for player collision toggle
                final Scoreboard scoreboard = this.getScoreboard();
                final java.util.Collection<String> toRemove = scoreboard.getTeams().stream().filter(team -> team.getName().startsWith("collideRule_")).map(ScoreboardTeam::getName).collect(java.util.stream.Collectors.toList());
                for (String teamName : toRemove) {
                    scoreboard.removeTeam(scoreboard.getTeam(teamName)); // Clean up after ourselves
                }

                if (!com.destroystokyo.paper.PaperConfig.enablePlayerCollisions) {
                    this.getPlayerList().collideRuleTeamName = org.apache.commons.lang3.StringUtils.left("collideRule_" + java.util.concurrent.ThreadLocalRandom.current().nextInt(), 16);
                    ScoreboardTeam collideTeam = scoreboard.createTeam(this.getPlayerList().collideRuleTeamName);
                    collideTeam.setCanSeeFriendlyInvisibles(false); // Because we want to mimic them not being on a team at all
                }
                // Paper end

                this.server.enablePlugins(org.bukkit.plugin.PluginLoadOrder.POSTWORLD);
                this.server.getPluginManager().callEvent(new ServerLoadEvent(ServerLoadEvent.LoadType.STARTUP));
                this.serverConnection.acceptConnections();
                // CraftBukkit end
        """);
        source.replace("before MinecraftServer/a(WorldLoadListener)", "before MinecraftServer/a(WorldLoadListener)/flag", """
            // CraftBukkit start
            public void initWorld(WorldServer worldserver, IWorldDataServer iworlddataserver, SaveData saveData, GeneratorSettings generatorsettings) {
        """);
        source.replace("before MinecraftServer/a(WorldLoadListener)/i", "tail MinecraftServer/a(WorldLoadListener)/block [3/12]", """
                // CraftBukkit start
                if (worldserver.generator != null) {
                    worldserver.getWorld().getPopulators().addAll(worldserver.generator.getDefaultPopulators(worldserver.getWorld()));
        """);
        source.replace("after MinecraftServer/a(WorldLoadListener)/if [1/5]", "before MinecraftServer/a(WorldLoadListener)/worldborder", "");
        source.insert("after MinecraftServer/a(WorldLoadListener)/call r", """
                this.server.getPluginManager().callEvent(new org.bukkit.event.world.WorldInitEvent(worldserver.getWorld())); // CraftBukkit - SPIGOT-5569
        """);
        source.replace("after MinecraftServer/a(WorldLoadListener)/if [2/5]", "tail MinecraftServer/a(WorldLoadListener)", "");
        source.insert("after MinecraftServer/a(WorldLoadListener)", """
            // CraftBukkit end
        """);
        source.insert("before MinecraftServer/a(WorldServer, IWorldDataServer, boolean, boolean, boolean)/worldchunkmanager", """
                    // Paper start - moved down
                    // CraftBukkit start
                    if (worldserver.generator != null) {
                        Random rand = new Random(worldserver.getSeed());
                        org.bukkit.Location spawn = worldserver.generator.getFixedSpawnLocation(worldserver.getWorld(), rand);

                        if (spawn != null) {
                            if (spawn.getWorld() != worldserver.getWorld()) {
                                throw new IllegalStateException("Cannot set spawn point for " + iworlddataserver.getName() + " to be in another world (" + spawn.getWorld().getName() + ")");
                            } else {
                                iworlddataserver.setSpawn(new BlockPosition(spawn.getBlockX(), spawn.getBlockY(), spawn.getBlockZ()), spawn.getYaw());
                                return;
                            }
                        }
                    }
                    // CraftBukkit end
                    // Paper start - if the generator created a spawn for us, then there is no need for us to also create a spawn -
                    // only do it if the generator did not
        """);
        source.insert("after MinecraftServer/a(WorldServer, IWorldDataServer, boolean, boolean, boolean)/chunkcoordintpair", """
                    // Paper end
        """);
        source.replace("before MinecraftServer/loadSpawn(WorldLoadListener)", "after MinecraftServer/loadSpawn(WorldLoadListener)/call E", """
            // CraftBukkit start
            public void loadSpawn(WorldLoadListener worldloadlistener, WorldServer worldserver) {
                ChunkProviderServer chunkproviderserver = worldserver.getChunkProvider(); // Paper

                // WorldServer worldserver = this.E();
                this.forceTicks = true;
                // CraftBukkit end
                if (worldserver.getWorld().getKeepSpawnInMemory()) { // Paper
        """);
        source.replace("MinecraftServer/loadSpawn(WorldLoadListener)/chunkproviderserver", """
                //ChunkProviderServer chunkproviderserver = worldserver.getChunkProvider(); // Paper - move up
        """);
        source.replace("MinecraftServer/loadSpawn(WorldLoadListener)/call addTicket", """
                // Paper start - configurable spawn reason
                int radiusBlocks = worldserver.paperConfig.keepLoadedRange;
                int radiusChunks = radiusBlocks / 16 + ((radiusBlocks & 15) != 0 ? 1 : 0);
                int totalChunks = ((radiusChunks) * 2 + 1);
                totalChunks *= totalChunks;
                worldloadlistener.setChunkRadius(radiusBlocks / 16);
        """);
        source.replace("before MinecraftServer/loadSpawn(WorldLoadListener)/block [2/5]", "tail MinecraftServer/loadSpawn(WorldLoadListener)/block [2/5]", """
                worldserver.addTicketsForSpawn(radiusBlocks, blockposition);
                //LOGGER.info("Loaded " + chunkproviderserver.b() + " spawn chunks for world " + worldserver.getWorld().getName()); // Paper
                // Paper end
                // CraftBukkit start
                // this.nextTick = SystemUtils.getMonotonicMillis() + 10L;
                this.executeModerately();
                // Iterator iterator = this.worldServer.values().iterator();
        """);
        source.replace("before MinecraftServer/loadSpawn(WorldLoadListener)/plus [2/3]", "after MinecraftServer/loadSpawn(WorldLoadListener)/forcedchunk", """
                if (true) {
                    WorldServer worldserver1 = worldserver;
                    ForcedChunk forcedchunk = (ForcedChunk) worldserver.getWorldPersistentData().b(ForcedChunk::new, "chunks");
                    // CraftBukkit end
        """);
        source.replace("before MinecraftServer/loadSpawn(WorldLoadListener)/plus [3/3]", "tail MinecraftServer/loadSpawn(WorldLoadListener)", """
                // CraftBukkit start
                // this.nextTick = SystemUtils.getMonotonicMillis() + 10L;
                this.executeModerately();
                // CraftBukkit end
                if (worldserver.getWorld().getKeepSpawnInMemory()) worldloadlistener.b(); // Paper
                chunkproviderserver.getLightEngine().a(worldserver.paperConfig.lightQueueSize); // Paper - increase light queue size
                // CraftBukkit start
                // this.updateSpawnFlags();
                worldserver.setSpawnFlags(this.getSpawnMonsters(), this.getSpawnAnimals());

                this.forceTicks = false;
                // CraftBukkit end
        """);
        source.insert("before MinecraftServer/saveChunks(boolean, boolean, boolean)/call E", """
                // CraftBukkit start - moved to WorldServer.save
                /*
        """);
        source.insert("before MinecraftServer/saveChunks(boolean, boolean, boolean)/return", """
                */
                // CraftBukkit end
        """);
        source.insert("before MinecraftServer/stop()", """
            // CraftBukkit start
            private boolean hasStopped = false;
            public volatile boolean hasFullyShutdown = false; // Paper
            private boolean hasLoggedStop = false; // Paper
            private final Object stopLock = new Object();
            public final boolean hasStopped() {
                synchronized (stopLock) {
                    return hasStopped;
                }
            }
            // CraftBukkit end

        """);
        source.insert("head MinecraftServer/stop()", """
                // CraftBukkit start - prevent double stopping on multiple threads
                synchronized(stopLock) {
                    if (hasStopped) return;
                    hasStopped = true;
                }
                if (!hasLoggedStop && isDebugging()) TraceUtil.dumpTraceForThread("Server stopped"); // Paper
                // Paper start - kill main thread, and kill it hard
                shutdownThread = Thread.currentThread();
                org.spigotmc.WatchdogThread.doStop(); // Paper
                if (!isMainThread()) {
                    MinecraftServer.LOGGER.info("Stopping main thread (Ignore any thread death message you see! - DO NOT REPORT THREAD DEATH TO PAPER)");
                    while (this.getThread().isAlive()) {
                        this.getThread().stop();
                        try {
                            Thread.sleep(1);
                        } catch (InterruptedException e) {}
                    }
                    // We've just obliterated the main thread, this will prevent stop from dying when removing players
                    MinecraftServer.getServer().getWorlds().forEach(world -> {
                        world.tickingEntities = false;
                    });
                }
                // Paper end
                // CraftBukkit end
        """);
        source.insert("before MinecraftServer/stop()/if [1/5]", """
                MinecraftTimings.stopServer(); // Paper
                // CraftBukkit start
                if (this.server != null) {
                    this.server.disablePlugins();
                    this.server.waitForAsyncTasksShutdown(); // Paper
                }
                // CraftBukkit end
        """);
        source.replace("MinecraftServer/stop()/call shutdown", """
                    this.playerList.shutdown(this.isRestarting); // Paper
                    try { Thread.sleep(100); } catch (InterruptedException ex) {} // CraftBukkit - SPIGOT-625 - give server at least a chance to send packets
        """);
        source.replace("after MinecraftServer/stop()/try [2/2]", "tail MinecraftServer/stop()", """
                // Spigot start
                MCUtil.asyncExecutor.shutdown(); // Paper
                try { MCUtil.asyncExecutor.awaitTermination(30, java.util.concurrent.TimeUnit.SECONDS); // Paper
                } catch (java.lang.InterruptedException ignored) {} // Paper
                if (org.spigotmc.SpigotConfig.saveUserCacheOnStopOnly) {
                    LOGGER.info("Saving usercache.json");
                    this.getUserCache().b(false); // Paper
                }
                // Spigot end
                // Paper start - move final shutdown items here
                LOGGER.info("Flushing Chunk IO");
                com.destroystokyo.paper.io.PaperFileIOThread.Holder.INSTANCE.close(true, true); // Paper
                LOGGER.info("Closing Thread Pool");
                SystemUtils.shutdownServerThreadPool(); // Paper
                LOGGER.info("Closing Server");
                try {
                    net.minecrell.terminalconsole.TerminalConsoleAppender.close(); // Paper - Use TerminalConsoleAppender
                } catch (Exception e) {
                }
                this.exit();
                // Paper end
        """);
        source.insert("before MinecraftServer/safeShutdown(boolean)", """
            // Paper start - allow passing of the intent to restart
        """);
        source.insert("head MinecraftServer/safeShutdown(boolean)", """
                this.safeShutdown(flag, false);
            }
            public void safeShutdown(boolean flag, boolean isRestarting) {
        """);
        source.insert("before MinecraftServer/safeShutdown(boolean)/if", """
                this.isRestarting = isRestarting;
                this.hasLoggedStop = true; // Paper
                if (isDebugging()) TraceUtil.dumpTraceForThread("Server stopped"); // Paper
        """);
        source.insert("after MinecraftServer/safeShutdown(boolean)", """
            // Paper end

            // Spigot Start
            private static double calcTps(double avg, double exp, double tps)
            {
                return ( avg * exp ) + ( tps * ( 1 - exp ) );
            }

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
            // Paper End
            // Spigot End
        """);
        source.insert("before MinecraftServer/w()/call init", """
                    long serverStartTime = SystemUtils.getMonotonicNanos(); // Paper
        """);
        source.insert("before MinecraftServer/w()/while_loop", """
                        // Spigot start
                        // Paper start - move done tracking
                        LOGGER.info("Running delayed init tasks");
                        this.server.getScheduler().mainThreadHeartbeat(this.ticks); // run all 1 tick delay tasks during init,
                        // this is going to be the first thing the tick process does anyways, so move done and run it after
                        // everything is init before watchdog tick.
                        // anything at 3+ won't be caught here but also will trip watchdog....
                        // tasks are default scheduled at -1 + delay, and first tick will tick at 1
                        String doneTime = String.format(java.util.Locale.ROOT, "%.3fs", (double) (SystemUtils.getMonotonicNanos() - serverStartTime) / 1.0E9D);
                        LOGGER.info("Done ({})! For help, type \\"help\\"", doneTime);
                        // Paper end

                        PaperJvmChecker.checkJvm(); // Paper jvm version nag
                        org.spigotmc.WatchdogThread.tick(); // Paper
                        org.spigotmc.WatchdogThread.hasStarted = true; // Paper
                        Arrays.fill( recentTps, 20 );
                        long start = System.nanoTime(), curTime, tickSection = start; // Paper - Further improve server tick loop
                        lastTick = start - TICK_TIME; // Paper
        """);
        source.replace("MinecraftServer/w()/i", """
                            long i = ((curTime = System.nanoTime()) / (1000L * 1000L)) - this.nextTick; // Paper
        """);
        source.replace("before MinecraftServer/w()/greater_than", "before MinecraftServer/w()/j", """
                            if (i > 5000L && this.nextTick - this.lastOverloadTime >= 30000L) { // CraftBukkit
        """);
        source.replace("MinecraftServer/w()/call warn", """
                                if (server.getWarnOnOverload()) // CraftBukkit
                                    MinecraftServer.LOGGER.warn("Can't keep up! Is the server overloaded? Running {}ms or {} ticks behind", i, j);
        """);
        source.insert("before MinecraftServer/w()/long_literal [4/5]", """
                            if ( ++MinecraftServer.currentTick % SAMPLE_INTERVAL == 0 )
                            {
                                final long diff = curTime - tickSection;
                                java.math.BigDecimal currentTps = TPS_BASE.divide(new java.math.BigDecimal(diff), 30, java.math.RoundingMode.HALF_UP);
                                tps1.add(currentTps, diff);
                                tps5.add(currentTps, diff);
                                tps15.add(currentTps, diff);
                                // Backwards compat with bad plugins
                                recentTps[0] = tps1.getAverage();
                                recentTps[1] = tps5.getAverage();
                                recentTps[2] = tps15.getAverage();
                                // Paper end
                                tickSection = curTime;
                            }
                            midTickChunksTasksRan = 0; // Paper
                            // Spigot end

                            //MinecraftServer.currentTick = (int) (System.currentTimeMillis() / 50); // CraftBukkit // Paper - don't overwrite current tick time
                            lastTick = curTime;
        """);
        source.insert("after MinecraftServer/w()/throwable", """
                    // Paper start
                    if (throwable instanceof ThreadDeath) {
                        MinecraftServer.LOGGER.error("Main thread terminated by WatchDog due to hard crash", throwable);
                        return;
                    }
                    // Paper end
        """);
        source.insert("before MinecraftServer/w()/crashreport", """
                    // Spigot Start
                    if ( throwable.getCause() != null )
                    {
                        MinecraftServer.LOGGER.error( "\\tCause of unexpected exception was", throwable.getCause() );
                    }
                    // Spigot End
        """);
        source.replace("after MinecraftServer/w()/catch [2/2]", "tail MinecraftServer/w()/block [15/15]", """
                        //org.spigotmc.WatchdogThread.doStop(); // Spigot // Paper - move into stop
                        // CraftBukkit start - Restore terminal to original settings
                        try {
                            //net.minecrell.terminalconsole.TerminalConsoleAppender.close(); // Paper - Move into stop
                        } catch (Exception ignored) {
                        }
                        // CraftBukkit end
                        //this.exit(); // Paper - moved into stop
        """);
        source.replace("before MinecraftServer/canSleepForTick()", "tail MinecraftServer/canSleepForTick()", """
            public boolean canSleepForTick() { // Paper
                // CraftBukkit start
                if (isOversleep) return canOversleep();// Paper - because of our changes, this logic is broken
                return this.forceTicks || this.isEntered() || SystemUtils.getMonotonicMillis() < (this.X ? this.W : this.nextTick);
        """);
        source.insert("before MinecraftServer/sleepForTick()", """
            // Paper start
            boolean isOversleep = false;
            private boolean canOversleep() {
                return this.hasExecutedTask() && SystemUtils.getMonotonicMillis() < this.getTickOversleepMaxTime();
            }

            private boolean canSleepForTickNoOversleep() {
                return this.forceTicks || this.isEntered() || SystemUtils.getMonotonicMillis() < this.nextTick;
            }
            // Paper end

            private void executeModerately() {
                this.executeAll();
                java.util.concurrent.locks.LockSupport.parkNanos("executing tasks", 1000L);
            }
            // CraftBukkit end

        """);
        source.replace("head MinecraftServer/sleepForTick()", "after MinecraftServer/sleepForTick()/call executeAll", """
                //this.executeAll(); // Paper - move this into the tick method for timings
        """);
        source.replace("MinecraftServer/sleepForTick()/return", """
                    return !this.canSleepForTickNoOversleep(); // Paper - move oversleep into full server tick
        """);
        source.insert("before MinecraftServer/postToMainThread(Runnable)", """
            // Paper start
            public int midTickChunksTasksRan = 0;
            private long midTickLastRan = 0;
            public void midTickLoadChunks() {
                if (!isMainThread() || System.nanoTime() - midTickLastRan < 1000000) {
                    // only check once per 0.25ms incase this code is called in a hot method
                    return;
                }
                try (co.aikar.timings.Timing ignored = co.aikar.timings.MinecraftTimings.midTickChunkTasks.startTiming()) {
                    for (WorldServer value : this.getWorlds()) {
                        value.getChunkProvider().serverThreadQueue.midTickLoadChunks();
                    }
                    midTickLastRan = System.nanoTime();
                }
            }
            // Paper end

        """);
        source.insert("head MinecraftServer/postToMainThread(Runnable)/block", """
                // Paper start - anything that does try to post to main during watchdog crash, run on watchdog
                if (this.hasStopped && Thread.currentThread().equals(shutdownThread)) {
                    runnable.run();
                    runnable = () -> {};
                }
                // Paper end
        """);
        source.insert("head MinecraftServer/a(BooleanSupplier)", """
                co.aikar.timings.TimingsManager.FULL_SERVER_TICK.startTiming(); // Paper
                this.slackActivityAccountant.tickStarted(); // Spigot
        """);
        source.insert("after MinecraftServer/a(BooleanSupplier)/i", """

                // Paper start - move oversleep into full server tick
                isOversleep = true;MinecraftTimings.serverOversleep.startTiming();
                this.awaitTasks(() -> {
                    midTickLoadChunks(); // will only do loads since we are still considered !canSleepForTick
                    return !this.canOversleep();
                });
                isOversleep = false;MinecraftTimings.serverOversleep.stopTiming();
                // Paper end
                new com.destroystokyo.paper.event.server.ServerTickStartEvent(this.ticks+1).callEvent(); // Paper
        """);
        source.replace("before MinecraftServer/a(BooleanSupplier)/call min", "before MinecraftServer/a(BooleanSupplier)/j", """
                    GameProfile[] agameprofile = new GameProfile[Math.min(this.getPlayerCount(), org.spigotmc.SpigotConfig.playerSample)]; // Paper
        """);
        source.replace("before MinecraftServer/a(BooleanSupplier)/if [2/4]", "after MinecraftServer/a(BooleanSupplier)/call debug [1/2]", """
                //if (autosavePeriod > 0 && this.ticks % autosavePeriod == 0) { // CraftBukkit // Paper - move down
                    //MinecraftServer.LOGGER.debug("Autosave started"); // Paper
                    serverAutoSave = (autosavePeriod > 0 && this.ticks % autosavePeriod == 0); // Paper
                    // Paper start
                    int playerSaveInterval = com.destroystokyo.paper.PaperConfig.playerAutoSaveRate;
                    if (playerSaveInterval < 0) {
                        playerSaveInterval = autosavePeriod;
                    }
                    // Paper end
        """);
        source.replace("before MinecraftServer/a(BooleanSupplier)/call savePlayers", "after MinecraftServer/a(BooleanSupplier)/call saveChunks", """
                    if (playerSaveInterval > 0) { // Paper
                    this.playerList.savePlayers(playerSaveInterval); // Paper
                    }// Paper
                    // Paper start
                    for (WorldServer world : getWorlds()) {
                        if (world.paperConfig.autoSavePeriod > 0) {
                            world.saveIncrementally(serverAutoSave);
                        }
                    }
                    // Paper end

        """);
        source.replace("after MinecraftServer/a(BooleanSupplier)/call exit [1/3]", "after MinecraftServer/a(BooleanSupplier)/if [2/4]", """
                    //MinecraftServer.LOGGER.debug("Autosave finished"); // Paper
                //} // Paper
        """);
        source.replace("MinecraftServer/a(BooleanSupplier)/call d", """
                if (((DedicatedServer) this).getDedicatedServerProperties().snooperEnabled && !this.snooper.d() && this.ticks > 100) { // Spigot
        """);
        source.replace("before MinecraftServer/a(BooleanSupplier)/if [4/4]", "head MinecraftServer/a(BooleanSupplier)/block [6/6]", """
                if (((DedicatedServer) this).getDedicatedServerProperties().snooperEnabled && this.ticks % 6000 == 0) { // Spigot
        """);
        source.insert("after MinecraftServer/a(BooleanSupplier)/call exit [2/3]", """

                // Paper start - move executeAll() into full server tick timing
                try (co.aikar.timings.Timing ignored = MinecraftTimings.processTasksTimer.startTiming()) {
                    this.executeAll();
                }
                // Paper end

                // Paper start
                long endTime = System.nanoTime();
                long remaining = (TICK_TIME - (endTime - lastTick)) - catchupTime;
                new com.destroystokyo.paper.event.server.ServerTickEndEvent(this.ticks, ((double)(endTime - lastTick) / 1000000D), remaining).callEvent();
                // Paper end

        """);
        source.insert("before MinecraftServer/a(BooleanSupplier)/use i1", """
                // Paper start
                tickTimes5s.add(this.ticks, l);
                tickTimes10s.add(this.ticks, l);
                tickTimes60s.add(this.ticks, l);
                // Paper end

        """);
        source.insert("tail MinecraftServer/a(BooleanSupplier)", """
                org.spigotmc.WatchdogThread.tick(); // Spigot
                this.slackActivityAccountant.tickEnded(l); // Spigot
                co.aikar.timings.TimingsManager.FULL_SERVER_TICK.stopTiming(); // Paper
        """);
        source.insert("head MinecraftServer/b(BooleanSupplier)", """
                midTickLoadChunks(); // Paper
                MinecraftTimings.bukkitSchedulerTimer.startTiming(); // Spigot // Paper
                this.server.getScheduler().mainThreadHeartbeat(this.ticks); // CraftBukkit
                MinecraftTimings.bukkitSchedulerTimer.stopTiming(); // Spigot // Paper
                midTickLoadChunks(); // Paper
        """);
        source.insert("before MinecraftServer/b(BooleanSupplier)/call getFunctionData", """
                MinecraftTimings.commandFunctionsTimer.startTiming(); // Spigot // Paper
        """);
        source.insert("after MinecraftServer/b(BooleanSupplier)/call getFunctionData", """
                MinecraftTimings.commandFunctionsTimer.stopTiming(); // Spigot // Paper
                midTickLoadChunks(); // Paper
        """);
        source.insert("before MinecraftServer/b(BooleanSupplier)/while_loop", """
                // CraftBukkit start
                // Run tasks that are waiting on processing
                MinecraftTimings.processQueueTimer.startTiming(); // Spigot
                while (!processQueue.isEmpty()) {
                    processQueue.remove().run();
                }
                MinecraftTimings.processQueueTimer.stopTiming(); // Spigot
                midTickLoadChunks(); // Paper
                MinecraftTimings.timeUpdateTimer.startTiming(); // Spigot // Paper
                // Send time updates to everyone, it will get the right time from the world the player is in.
                // Paper start - optimize time updates
                for (final WorldServer world : this.getWorlds()) {
                    final boolean doDaylight = world.getGameRules().getBoolean(GameRules.DO_DAYLIGHT_CYCLE);
                    final long dayTime = world.getDayTime();
                    long worldTime = world.getTime();
                    final PacketPlayOutUpdateTime worldPacket = new PacketPlayOutUpdateTime(worldTime, dayTime, doDaylight);
                    for (EntityHuman entityhuman : world.getPlayers()) {
                        if (!(entityhuman instanceof EntityPlayer) || (ticks + entityhuman.getId()) % 20 != 0) {
                            continue;
                        }
                        EntityPlayer entityplayer = (EntityPlayer) entityhuman;
                        long playerTime = entityplayer.getPlayerTime();
                        PacketPlayOutUpdateTime packet = (playerTime == dayTime) ? worldPacket :
                            new PacketPlayOutUpdateTime(worldTime, playerTime, doDaylight);
                        entityplayer.playerConnection.sendPacket(packet); // Add support for per player time
                    }
                }
                // Paper end
                MinecraftTimings.timeUpdateTimer.stopTiming(); // Spigot // Paper

        """);
        source.insert("after MinecraftServer/b(BooleanSupplier)/call next", """
                    worldserver.hasPhysicsEvent =  org.bukkit.event.block.BlockPhysicsEvent.getHandlerList().getRegisteredListeners().length > 0; // Paper
                    worldserver.hasEntityMoveEvent =  EntityMoveEvent.getHandlerList().getRegisteredListeners().length > 0; // Paper
                    TileEntityHopper.skipHopperEvents = worldserver.paperConfig.disableHopperMoveEvents || org.bukkit.event.inventory.InventoryMoveItemEvent.getHandlerList().getRegisteredListeners().length == 0; // Paper
        """);
        source.insert("before MinecraftServer/b(BooleanSupplier)/equal_to", """
                    /* Drop global time updates
        """);
        source.insert("after MinecraftServer/b(BooleanSupplier)/if [1/2]", """
                    // CraftBukkit end */
        """);
        source.insert("before MinecraftServer/b(BooleanSupplier)/call doTick", """
                        midTickLoadChunks(); // Paper
                        worldserver.timings.doTick.startTiming(); // Spigot
        """);
        source.insert("before MinecraftServer/b(BooleanSupplier)/catch", """
                        worldserver.timings.doTick.stopTiming(); // Spigot
                        midTickLoadChunks(); // Paper
        """);
        source.replace("after MinecraftServer/b(BooleanSupplier)/throwable", "after MinecraftServer/b(BooleanSupplier)/crashreport", """
                        // Spigot Start
                        CrashReport crashreport;
                        try {
                            crashreport = CrashReport.a(throwable, "Exception ticking world");
                        } catch (Throwable t) {
                            if (throwable instanceof ThreadDeath) { throw (ThreadDeath)throwable; } // Paper
                            throw new RuntimeException("Error generating crash report", t);
                        }
                        // Spigot End
        """);
        source.insert("tail MinecraftServer/b(BooleanSupplier)/block [2/8]", """
                    worldserver.explosionDensityCache.clear(); // Paper - Optimize explosions
        """);
        source.insert("before MinecraftServer/b(BooleanSupplier)/call c", """
                MinecraftTimings.connectionTimer.startTiming(); // Spigot
        """);
        source.insert("after MinecraftServer/b(BooleanSupplier)/call c", """
                MinecraftTimings.connectionTimer.stopTiming(); // Spigot
        """);
        source.insert("before MinecraftServer/b(BooleanSupplier)/call tick [2/2]", """
                MinecraftTimings.playerListTimer.startTiming(); // Spigot // Paper
        """);
        source.insert("before MinecraftServer/b(BooleanSupplier)/access d", """
                MinecraftTimings.playerListTimer.stopTiming(); // Spigot // Paper
        """);
        source.insert("before MinecraftServer/b(BooleanSupplier)/i", """
                MinecraftTimings.tickablesTimer.startTiming(); // Spigot // Paper
        """);
        source.insert("after MinecraftServer/b(BooleanSupplier)/for_loop", """
                MinecraftTimings.tickablesTimer.stopTiming(); // Spigot // Paper
        """);
        source.replace("after MinecraftServer/sendMessage(IChatBaseComponent, UUID)/uuid", "tail MinecraftServer/sendMessage(IChatBaseComponent, UUID)", """
                MinecraftServer.LOGGER.info(PaperAdventure.LEGACY_SECTION_UXRC.serialize(PaperAdventure.asAdventure(ichatbasecomponent))); // Paper - Log message with colors
        """);
        source.replace("before MinecraftServer/a(EnumDifficulty, boolean)", "after MinecraftServer/a(EnumDifficulty, boolean)/call forEach", """
            // Paper start - fix per world difficulty
            public void setWorldDifficulty(WorldServer world, EnumDifficulty enumdifficulty, boolean forcefullySet) { this.a(world, enumdifficulty, forcefullySet); }
            public void a(WorldServer world, EnumDifficulty enumdifficulty, boolean flag) {
                WorldDataServer worldData = world.worldDataServer;
                if (flag || !worldData.isDifficultyLocked()) {
                    worldData.setDifficulty(worldData.isHardcore() ? EnumDifficulty.HARD : enumdifficulty);
                    world.setSpawnFlags(worldData.getDifficulty() != EnumDifficulty.PEACEFUL && ((DedicatedServer) this).propertyManager.getProperties().spawnMonsters, this.getSpawnAnimals());
                    //this.getPlayerList().getPlayers().forEach(this::b); // Commented: WorldDataServer#setDifficulty handles updating players' difficulties
                    // Paper end
        """);
        source.insert("before MinecraftServer/b(int)", """
            public final int applyTrackingRangeScale(int value) { return this.b(value); } // Paper - OBFHELPER
        """);
        source.replace("head MinecraftServer/getServerConnection()/block", "tail MinecraftServer/getServerConnection()", """
                return this.serverConnection == null ? this.serverConnection = new ServerConnection(this) : this.serverConnection; // Spigot
        """);
        source.insert("before MinecraftServer/a(Collection<String>)", """
            // Paper start - add cause
            @Deprecated
        """);
        source.insert("head MinecraftServer/a(Collection<String>)", """
                return this.reloadServerResources(collection, ServerResourcesReloadedEvent.Cause.PLUGIN);
            }
            public CompletableFuture<Void> reloadServerResources(Collection<String> collection, ServerResourcesReloadedEvent.Cause cause) {
                // Paper end
        """);
        source.replace("MinecraftServer/a(Collection<String>)/stream", """
                    Stream<String> stream = collection.stream(); // CraftBukkit - decompile error
        """);
        source.replace("MinecraftServer/a(Collection<String>)/call map", """
                    return stream.<ResourcePackLoader>map(resourcepackrepository::a).filter(Objects::nonNull).map(ResourcePackLoader::d).collect(ImmutableList.toImmutableList()); // CraftBukkit - decompile error // Paper - decompile error
        """);
        source.replace("MinecraftServer/a(Collection<String>)/call j", """
                    return DataPackResources.a(immutablelist, this.j() ? CommandDispatcher.ServerType.DEDICATED : CommandDispatcher.ServerType.INTEGRATED, this.h(), this.executorService, this); // Paper - decompile error
        """);
        source.insert("after MinecraftServer/a(Collection<String>)/assignment", """
                    this.server.syncCommands(); // SPIGOT-5884: Lost on reload
        """);
        source.replace("after MinecraftServer/a(Collection<String>)/call i", "before MinecraftServer/a(Collection<String>)/call reload", """
                    new ServerResourcesReloadedEvent(cause).callEvent(); // Paper
                    if (Thread.currentThread() != this.serverThread) return; // Paper
                    //this.getPlayerList().savePlayers(); // Paper - we don't need to do this
        """);
        source.insert("after MinecraftServer/a(Collection<String>)/access ak", """
                    org.bukkit.craftbukkit.block.data.CraftBlockData.reloadCache(); // Paper - cache block data strings, they can be defined by datapacks so refresh it here
        """);
        source.insert("before MinecraftServer/a(CommandListenerWrapper)/list", """
                    if (!((DedicatedServer)getServer()).getDedicatedServerProperties().whiteList.get()) return; // Paper - white list not enabled
        """);
        source.replace("after MinecraftServer/a(CommandListenerWrapper)/call getProfile", "after MinecraftServer/a(CommandListenerWrapper)/string_literal", """
                            entityplayer.playerConnection.disconnect(org.spigotmc.SpigotConfig.whitelistMessage, org.bukkit.event.player.PlayerKickEvent.Cause.WHITELIST); // Paper - use configurable message
        """);
        source.insert("before MinecraftServer/a(GameProfilerTick)", """
            // CraftBukkit start
            @Override
            public boolean isMainThread() {
                return super.isMainThread() /*|| this.isStopped()*/; // CraftBukkit - MC-142590 // Paper - causes issues elsewhere
            }

            public boolean isDebugging() {
                return false;
            }

            @Deprecated
            public static MinecraftServer getServer() {
                return SERVER; // Paper
            }
            // CraftBukkit end

        """);
        source.insert("tail MinecraftServer", """

            // Paper start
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
            // Paper end
        """);
    }
}
