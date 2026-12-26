package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class MinecraftServer implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after access base", """
        import co.aikar.timings.Timings;
        import com.destroystokyo.paper.event.server.PaperServerListPingEvent;
        import com.google.common.base.Stopwatch;
        """);
        source.insert("after access Logger", """
        // CraftBukkit start
        import joptsimple.OptionSet;
        import org.bukkit.Bukkit;
        import org.bukkit.craftbukkit.CraftServer;
        import org.bukkit.craftbukkit.Main;
        import org.bukkit.event.server.ServerLoadEvent;
        // CraftBukkit end
        import co.aikar.timings.MinecraftTimings; // Paper
        import org.spigotmc.SlackActivityAccountant; // Spigot
        """);
        source.insert("before MinecraftServer/LOGGER", """
            private static MinecraftServer SERVER; // Paper
        """);
        source.replace("after MinecraftServer/serverPort", "after MinecraftServer/worldServer", """
            public final Map<DimensionManager, WorldServer> worldServer = new com.destroystokyo.paper.PaperWorldMap(); // Paper;
        """);
        source.insert("after MinecraftServer/isRunning", """
            private volatile boolean isRestarting = false; // Paper - flag to signify we're attempting to restart
        """);
        source.replace("after MinecraftServer/H", "after MinecraftServer/f", """
            public final long[] f = new long[100]; public long[] getTickTimes() { return f; } // Paper - OBFHELPER
            // Paper start
            public final TickTimes tickTimes5s = new TickTimes(100);
            public final TickTimes tickTimes10s = new TickTimes(200);
            public final TickTimes tickTimes60s = new TickTimes(1200);
            // Paper end
        """);
        source.replace("after MinecraftServer/Z", "after MinecraftServer/thread", """
            public final Thread serverThread = (Thread) SystemUtils.a((new Thread(this, "Server thread")), (thread) -> { // CraftBukkit - decompile error
        """);
        source.replace("before MinecraftServer/ab", "after MinecraftServer/ac", """
            private long ab; final long getTickOversleepMaxTime() { return this.ab; } // Paper - OBFHELPER
            private boolean ac; final boolean hasExecutedTask() { return this.ac; } // Paper - OBFHELPER
        """);
        source.insert("after MinecraftServer/resourcePackFolder", """
            public volatile Thread shutdownThread; // Paper
        """);
        source.replace("before MinecraftServer/<init>(File, Proxy, DataFixer, CommandDispatcher, YggdrasilAuthenticationService, MinecraftSessionService, GameProfileRepository, UserCache, WorldLoadListenerFactory, String)", "head MinecraftServer/<init>(File, Proxy, DataFixer, CommandDispatcher, YggdrasilAuthenticationService, MinecraftSessionService, GameProfileRepository, UserCache, WorldLoadListenerFactory, String)", """
            // CraftBukkit start
            public org.bukkit.craftbukkit.CraftServer server;
            public OptionSet options;
            public org.bukkit.command.ConsoleCommandSender console;
            public org.bukkit.command.RemoteConsoleCommandSender remoteConsole;
            //public ConsoleReader reader; // Paper
            public static int currentTick = 0; // Paper - Further improve tick loop
            public java.util.Queue<Runnable> processQueue = new java.util.concurrent.ConcurrentLinkedQueue<Runnable>();
            public int autosavePeriod;
            public boolean serverAutoSave = false; // Paper
            public File bukkitDataPackFolder;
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

            public MinecraftServer(OptionSet options, Proxy proxy, DataFixer datafixer, CommandDispatcher commanddispatcher, YggdrasilAuthenticationService yggdrasilauthenticationservice, MinecraftSessionService minecraftsessionservice, GameProfileRepository gameprofilerepository, UserCache usercache, WorldLoadListenerFactory worldloadlistenerfactory, String s) {
        """);
        source.insert("before MinecraftServer/<init>(File, Proxy, DataFixer, CommandDispatcher, YggdrasilAuthenticationService, MinecraftSessionService, GameProfileRepository, UserCache, WorldLoadListenerFactory, String)/member_reference", """
                SERVER = this; // Paper - better singleton
        """);
        source.replace("after MinecraftServer/<init>(File, Proxy, DataFixer, CommandDispatcher, YggdrasilAuthenticationService, MinecraftSessionService, GameProfileRepository, UserCache, WorldLoadListenerFactory, String)/use proxy", "after MinecraftServer/<init>(File, Proxy, DataFixer, CommandDispatcher, YggdrasilAuthenticationService, MinecraftSessionService, GameProfileRepository, UserCache, WorldLoadListenerFactory, String)/use commanddispatcher", """
                this.commandDispatcher = this.vanillaCommandDispatcher = commanddispatcher; // CraftBukkit
        """);
        source.replace("after MinecraftServer/<init>(File, Proxy, DataFixer, CommandDispatcher, YggdrasilAuthenticationService, MinecraftSessionService, GameProfileRepository, UserCache, WorldLoadListenerFactory, String)/use usercache", "after MinecraftServer/<init>(File, Proxy, DataFixer, CommandDispatcher, YggdrasilAuthenticationService, MinecraftSessionService, GameProfileRepository, UserCache, WorldLoadListenerFactory, String)/new ServerConnection", """
                // this.universe = file; // CraftBukkit
                // this.serverConnection = new ServerConnection(this); // CraftBukkit // Spigot
        """);
        source.replace("MinecraftServer/<init>(File, Proxy, DataFixer, CommandDispatcher, YggdrasilAuthenticationService, MinecraftSessionService, GameProfileRepository, UserCache, WorldLoadListenerFactory, String)/call toPath", """
                // this.convertable = new Convertable(file.toPath(), file.toPath().resolve("../backups"), datafixer); // CraftBukkit - moved to DedicatedServer.init
        """);
        source.insert("tail MinecraftServer/<init>(File, Proxy, DataFixer, CommandDispatcher, YggdrasilAuthenticationService, MinecraftSessionService, GameProfileRepository, UserCache, WorldLoadListenerFactory, String)", """
                // CraftBukkit start
                this.options = options;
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
        source.insert("after MinecraftServer/<init>(File, Proxy, DataFixer, CommandDispatcher, YggdrasilAuthenticationService, MinecraftSessionService, GameProfileRepository, UserCache, WorldLoadListenerFactory, String)", """
            // CraftBukkit end
        """);
        source.replace("after MinecraftServer/convertWorld(String)/access forceUpgrade", "after MinecraftServer/convertWorld(String)/worlddata", """
                    MinecraftServer.LOGGER.info("Forcing world upgrade! {}", s); // CraftBukkit
                    WorldData worlddata = this.getConvertable().b(s); // CraftBukkit
        """);
        source.replace("MinecraftServer/convertWorld(String)/worldupgrader", """
                        WorldUpgrader worldupgrader = new WorldUpgrader(s, this.getConvertable(), worlddata, this.eraseCache); // CraftBukkit
        """);
        source.replace("head MinecraftServer/a(String, String, long, WorldType, JsonElement)", "before MinecraftServer/a(String, String, long, WorldType, JsonElement)/call b", """
                // this.convertWorld(s); // CraftBukkit - moved down
        """);
        source.insert("after MinecraftServer/a(String, String, long, WorldType, JsonElement)/call b", """
                /* CraftBukkit start - Remove ticktime arrays and worldsettings
        """);
        source.replace("MinecraftServer/a(String, String, long, WorldType, JsonElement)/call create", """
                */
                int worldCount = 3;
        """);
        source.replace("before MinecraftServer/a(String, String, long, WorldType, JsonElement)/call a [6/7]", "before MinecraftServer/a(String, String, long, WorldType, JsonElement)/boolean_literal", """
                for (int j = 0; j < worldCount; ++j) {
                    WorldServer world;
                    WorldData worlddata;
                    byte dimension = 0;

                    if (j == 1) {
                        if (getAllowNether()) {
                            dimension = -1;
                        } else {
                            continue;
                        }
                    }

                    if (j == 2) {
                        if (server.getAllowEnd()) {
                            dimension = 1;
                        } else {
                            continue;
                        }
                    }

                    String worldType = org.bukkit.World.Environment.getEnvironment(dimension).toString().toLowerCase();
                    String name = (dimension == 0) ? s : s + "_" + worldType;
                    this.convertWorld(name); // Run conversion now

                    org.bukkit.generator.ChunkGenerator gen = this.server.getGenerator(name);
                    WorldSettings worldsettings = new WorldSettings(com.destroystokyo.paper.PaperConfig.seedOverride.getOrDefault(name, i), this.getGamemode(), this.getGenerateStructures(), this.isHardcore(), worldtype); // Paper
                    worldsettings.setGeneratorSettings(jsonelement);

                    if (j == 0) {
                        WorldNBTStorage worldnbtstorage = new WorldNBTStorage(server.getWorldContainer(), s1, this, this.dataConverterManager);
                        worlddata = worldnbtstorage.getWorldData();
                        if (worlddata == null) {
                            worlddata = new WorldData(worldsettings, s1);
                        }
                        worlddata.checkName(s1); // CraftBukkit - Migration did not rewrite the level.dat; This forces 1.8 to take the last loaded world as respawn (in this case the end)
                        this.a(worldnbtstorage.getDirectory(), worlddata);
                        WorldLoadListener worldloadlistener = this.worldLoadListenerFactory.create(11);

                        if (this.isDemoMode()) {
                            worlddata.a(MinecraftServer.c);
                        }
                        world = new WorldServer(this, this.executorService, worldnbtstorage, worlddata, DimensionManager.OVERWORLD, this.methodProfiler, worldloadlistener, org.bukkit.World.Environment.getEnvironment(dimension), gen);

                        WorldPersistentData worldpersistentdata = world.getWorldPersistentData();
                        this.initializeScoreboards(worldpersistentdata);
                        this.server.scoreboardManager = new org.bukkit.craftbukkit.scoreboard.CraftScoreboardManager(this, world.getScoreboard());
                        this.persistentCommandStorage = new PersistentCommandStorage(worldpersistentdata);
                    } else {
                        String dim = "DIM" + dimension;

                        File newWorld = new File(new File(name), dim);
                        File oldWorld = new File(new File(s), dim);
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

                        WorldNBTStorage worldnbtstorage = new WorldNBTStorage(server.getWorldContainer(), name, this, this.dataConverterManager);
                        // world =, b0 to dimension, s1 to name, added Environment and gen
                        worlddata = worldnbtstorage.getWorldData();
                        if (worlddata == null) {
                            worlddata = new WorldData(worldsettings, name);
                        }
                        worlddata.checkName(name); // CraftBukkit - Migration did not rewrite the level.dat; This forces 1.8 to take the last loaded world as respawn (in this case the end)
                        WorldLoadListener worldloadlistener = this.worldLoadListenerFactory.create(11);
                        world = new SecondaryWorldServer(this.getWorldServer(DimensionManager.OVERWORLD), this, this.executorService, worldnbtstorage, DimensionManager.a(dimension), this.methodProfiler, worldloadlistener, worlddata, org.bukkit.World.Environment.getEnvironment(dimension), gen);
                    }

                    this.initWorld(world, worlddata, worldsettings);
                    this.server.getPluginManager().callEvent(new org.bukkit.event.world.WorldInitEvent(world.getWorld()));

                    this.worldServer.put(world.getWorldProvider().getDimensionManager(), world);
                    this.getPlayerList().setPlayerFileData(world);

                    if (worlddata.getCustomBossEvents() != null) {
                        this.getBossBattleCustomData().load(worlddata.getCustomBossEvents());
                    }
                }
        """);
        source.replace("after MinecraftServer/a(String, String, long, WorldType, JsonElement)/boolean_literal", "tail MinecraftServer/a(String, String, long, WorldType, JsonElement)", """
                for (WorldServer worldserver : com.google.common.collect.Lists.newArrayList(this.getWorlds())) { // Paper - avoid como if 1 world triggers another world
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
        source.replace("before MinecraftServer/a(WorldNBTStorage, WorldData, WorldSettings, WorldLoadListener)", "after MinecraftServer/a(WorldNBTStorage, WorldData, WorldSettings, WorldLoadListener)/access c", """
            // CraftBukkit start
            public void initWorld(WorldServer worldserver1, WorldData worlddata, WorldSettings worldsettings) {
                worldserver1.getWorldBorder().b(worlddata);

                // CraftBukkit start
                if (worldserver1.generator != null) {
                    worldserver1.getWorld().getPopulators().addAll(worldserver1.generator.getDefaultPopulators(worldserver1.getWorld()));
        """);
        source.replace("after MinecraftServer/a(WorldNBTStorage, WorldData, WorldSettings, WorldLoadListener)/if [1/5]", "after MinecraftServer/a(WorldNBTStorage, WorldData, WorldSettings, WorldLoadListener)/worldserver1", """
                // CraftBukkit end
        """);
        source.replace("after MinecraftServer/a(WorldNBTStorage, WorldData, WorldSettings, WorldLoadListener)/if [2/5]", "tail MinecraftServer/a(WorldNBTStorage, WorldData, WorldSettings, WorldLoadListener)", "");
        source.insert("after MinecraftServer/a(WorldNBTStorage, WorldData, WorldSettings, WorldLoadListener)", """
            // CraftBukkit end
        """);
        source.insert("after MinecraftServer/a(File, WorldData)/new File", """
                // CraftBukkit start
                bukkitDataPackFolder = new File(new File(file, "datapacks"), "bukkit");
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
                } catch (IOException ex) {
                    throw new RuntimeException("Could not initialize Bukkit datapack", ex);
                }
                // CraftBukkit end
        """);
        source.replace("before MinecraftServer/loadSpawn(WorldLoadListener)", "head MinecraftServer/loadSpawn(WorldLoadListener)", """
            // CraftBukkit start
            public void loadSpawn(WorldLoadListener worldloadlistener, WorldServer worldserver) {
                if (!worldserver.getWorld().getKeepSpawnInMemory()) {
                    return;
                }

        """);
        source.replace("after MinecraftServer/loadSpawn(WorldLoadListener)/new_array", "after MinecraftServer/loadSpawn(WorldLoadListener)/worldserver", """
                // WorldServer worldserver = this.getWorldServer(DimensionManager.OVERWORLD);
                this.forceTicks = true;
                // CraftBukkit end
        """);
        source.replace("MinecraftServer/loadSpawn(WorldLoadListener)/call info", """
                // Paper start - configurable spawn reason
                int radiusBlocks = worldserver.paperConfig.keepLoadedRange;
                int radiusChunks = radiusBlocks / 16 + ((radiusBlocks & 15) != 0 ? 1 : 0);
                int totalChunks = ((radiusChunks) * 2 + 1);
                totalChunks *= totalChunks;
                worldloadlistener.setChunkRadius(radiusBlocks / 16);
                // Paper end

                MinecraftServer.LOGGER.info("Preparing start region for dimension '{}'/{}", worldserver.getWorldData().getName(), DimensionManager.a(worldserver.worldProvider.getDimensionManager().getType())); // CraftBukkit
        """);
        source.replace("MinecraftServer/loadSpawn(WorldLoadListener)/call addTicket", """
                // Paper start - Configurable spawn radius
                if (worldserver.keepSpawnInMemory) {
                    worldserver.addTicketsForSpawn(radiusBlocks, blockposition);
                }
                // Paper end
                LOGGER.info("Loaded " + chunkproviderserver.b() + " spawn chunks for world " + worldserver.getWorldData().getName()); // Paper
        """);
        source.replace("before MinecraftServer/loadSpawn(WorldLoadListener)/block [2/5]", "after MinecraftServer/loadSpawn(WorldLoadListener)/forcedchunk", """
                // CraftBukkit start
                // this.nextTick = SystemUtils.getMonotonicMillis() + 10L;
                this.executeModerately();
                // Iterator iterator = DimensionManager.a().iterator();
                if (true) {
                    DimensionManager dimensionmanager = worldserver.worldProvider.getDimensionManager();
                    ForcedChunk forcedchunk = (ForcedChunk) worldserver.getWorldPersistentData().b(ForcedChunk::new, "chunks");
                    // CraftBukkit end
        """);
        source.replace("before MinecraftServer/loadSpawn(WorldLoadListener)/plus [4/4]", "before MinecraftServer/loadSpawn(WorldLoadListener)/call b [4/4]", """
                // CraftBukkit start
                // this.nextTick = SystemUtils.getMonotonicMillis() + 10L;
                this.executeModerately();
                // CraftBukkit end
        """);
        source.replace("after MinecraftServer/loadSpawn(WorldLoadListener)/call b [4/4]", "tail MinecraftServer/loadSpawn(WorldLoadListener)", """
                chunkproviderserver.getLightEngine().a(worldserver.paperConfig.lightQueueSize); // Paper - increase light queue size

                // CraftBukkit start
                this.forceTicks = false;
                // CraftBukkit end
        """);
        source.insert("before MinecraftServer/saveChunks(boolean, boolean, boolean)/worldserver1", """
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
        source.insert("tail MinecraftServer/stop()", """
                // Spigot start
                MCUtil.asyncExecutor.shutdown(); // Paper
                try { MCUtil.asyncExecutor.awaitTermination(30, java.util.concurrent.TimeUnit.SECONDS); // Paper
                } catch (java.lang.InterruptedException ignored) {} // Paper
                if (org.spigotmc.SpigotConfig.saveUserCacheOnStopOnly) {
                    LOGGER.info("Saving usercache.json");
                    this.getUserCache().c(false); // Paper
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
        source.insert("before MinecraftServer/run()/call init", """
                    long serverStartTime = SystemUtils.getMonotonicNanos(); // Paper
        """);
        source.insert("before MinecraftServer/run()/while_loop", """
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

                        org.spigotmc.WatchdogThread.tick(); // Paper
                        org.spigotmc.WatchdogThread.hasStarted = true; // Paper
                        Arrays.fill( recentTps, 20 );
                        long start = System.nanoTime(), curTime, tickSection = start; // Paper - Further improve server tick loop
                        lastTick = start - TICK_TIME; // Paper
        """);
        source.replace("MinecraftServer/run()/i", """
                            long i = ((curTime = System.nanoTime()) / (1000L * 1000L)) - this.nextTick; // Paper
        """);
        source.replace("before MinecraftServer/run()/greater_than", "before MinecraftServer/run()/j", """
                            if (i > 5000L && this.nextTick - this.lastOverloadTime >= 30000L) { // CraftBukkit
        """);
        source.replace("MinecraftServer/run()/call warn", """
                                if (server.getWarnOnOverload()) // CraftBukkit
                                    MinecraftServer.LOGGER.warn("Can't keep up! Is the server overloaded? Running {}ms or {} ticks behind", i, j);
        """);
        source.insert("before MinecraftServer/run()/long_literal [4/5]", """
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
        source.insert("after MinecraftServer/run()/throwable", """
                    // Paper start
                    if (throwable instanceof ThreadDeath) {
                        MinecraftServer.LOGGER.error("Main thread terminated by WatchDog due to hard crash", throwable);
                        return;
                    }
                    // Paper end
        """);
        source.insert("before MinecraftServer/run()/crashreport", """
                    // Spigot Start
                    if ( throwable.getCause() != null )
                    {
                        MinecraftServer.LOGGER.error( "\\tCause of unexpected exception was", throwable.getCause() );
                    }
                    // Spigot End
        """);
        source.replace("after MinecraftServer/run()/catch [2/2]", "tail MinecraftServer/run()/block [16/16]", """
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
                return this.forceTicks || this.isEntered() || SystemUtils.getMonotonicMillis() < (this.ac ? this.ab : this.nextTick);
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
        """);
        source.insert("before MinecraftServer/a(BooleanSupplier)/call savePlayers", """
                    if (autosavePeriod > 0 && this.ticks % autosavePeriod == 0) { // Paper
        """);
        source.replace("after MinecraftServer/a(BooleanSupplier)/call savePlayers", "after MinecraftServer/a(BooleanSupplier)/call saveChunks", """
                    }// Paper
                    // Paper start
                    for (WorldServer world : getWorlds()) {
                        if (world.paperConfig.autoSavePeriod > 0) {
                            try {
                                world.saveIncrementally(serverAutoSave);
                            } catch (ExceptionWorldConflict exceptionWorldConflict) {
                                MinecraftServer.LOGGER.warn(exceptionWorldConflict.getMessage());
                            }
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
        source.insert("after MinecraftServer/b(BooleanSupplier)/iterator", """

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
        source.replace("MinecraftServer/b(BooleanSupplier)/conditional_or", """
                    worldserver.hasPhysicsEvent =  org.bukkit.event.block.BlockPhysicsEvent.getHandlerList().getRegisteredListeners().length > 0; // Paper
                    TileEntityHopper.skipHopperEvents = worldserver.paperConfig.disableHopperMoveEvents || org.bukkit.event.inventory.InventoryMoveItemEvent.getHandlerList().getRegisteredListeners().length == 0; // Paper
                    if (true || worldserver.worldProvider.getDimensionManager() == DimensionManager.OVERWORLD || this.getAllowNether()) { // CraftBukkit
        """);
        source.insert("before MinecraftServer/b(BooleanSupplier)/remainder", """
                        /* Drop global time updates
        """);
        source.insert("after MinecraftServer/b(BooleanSupplier)/if [2/3]", """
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
                            if (throwable instanceof ThreadDeath) { throw throwable; } // Paper
                            CrashReport crashreport;
                            try {
                                crashreport = CrashReport.a(throwable, "Exception ticking world");
                            } catch (Throwable t) {
                                throw new RuntimeException("Error generating crash report", t);
                            }
                            // Spigot End
        """);
        source.insert("tail MinecraftServer/b(BooleanSupplier)/block [3/9]", """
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
        source.insert("before MinecraftServer/b(BooleanSupplier)/use SharedConstants", """
                MinecraftTimings.playerListTimer.stopTiming(); // Spigot // Paper
        """);
        source.insert("before MinecraftServer/b(BooleanSupplier)/i", """
                MinecraftTimings.tickablesTimer.startTiming(); // Spigot // Paper
        """);
        source.insert("after MinecraftServer/b(BooleanSupplier)/for_loop", """
                MinecraftTimings.tickablesTimer.stopTiming(); // Spigot // Paper
        """);
        source.replace("before MinecraftServer/main(String[])", "head MinecraftServer/main(String[])", """
            public static void main(final OptionSet optionset) { // CraftBukkit - replaces main(String[] astring)
                /* CraftBukkit start - Replace everything
        """);
        source.insert("after MinecraftServer/main(String[])/if [1/4]", """
                    */ // CraftBukkit end
        """);
        source.insert("before MinecraftServer/main(String[])/java_nio_file_path", """
                try {
        """);
        source.replace("after MinecraftServer/main(String[])/java_nio_file_path", "after MinecraftServer/main(String[])/dedicatedserversettings", """
                    DedicatedServerSettings dedicatedserversettings = new DedicatedServerSettings(optionset); // CraftBukkit - CLI argument support
        """);
        source.replace("before MinecraftServer/main(String[])/use optionspec1", "before MinecraftServer/main(String[])/plus", """
                    if (optionset.has("initSettings")) { // CraftBukkit
        """);
        source.replace("MinecraftServer/main(String[])/use eula", """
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
        source.replace("before MinecraftServer/main(String[])/s", "after MinecraftServer/main(String[])/call randomUUID", """
                    File s = (File) optionset.valueOf("universe"); // CraftBukkit
                    YggdrasilAuthenticationService yggdrasilauthenticationservice = new com.destroystokyo.paper.profile.PaperAuthenticationService(Proxy.NO_PROXY, UUID.randomUUID().toString()); // Paper
        """);
        source.replace("before MinecraftServer/main(String[])/s1", "after MinecraftServer/main(String[])/dedicatedserver", """
                    // CraftBukkit start
                    String s1 = (String) Optional.ofNullable(optionset.valueOf("world")).orElse(dedicatedserversettings.getProperties().levelName);
                    final DedicatedServer dedicatedserver = new DedicatedServer(optionset, dedicatedserversettings, DataConverterRegistry.a(), yggdrasilauthenticationservice, minecraftsessionservice, gameprofilerepository, usercache, WorldLoadListenerLogger::new, s1);
        """);
        source.insert("before MinecraftServer/main(String[])/call i", """
                    /*
        """);
        source.replace("MinecraftServer/main(String[])/flag", """
                    */
                    boolean flag = !optionset.has("nogui") && !optionset.nonOptionArguments().contains("nogui");
        """);
        source.insert("before MinecraftServer/main(String[])/call startServerThread", """
                    /*
        """);
        source.insert("before MinecraftServer/main(String[])/catch", """
                    */

                    if (optionset.has("port")) {
                        int port = (Integer) optionset.valueOf("port");
                        if (port > 0) {
                            dedicatedserver.setPort(port);
                        }
                    }

                    if (optionset.has("universe")) {
                        dedicatedserver.universe = (File) optionset.valueOf("universe");
                    }

                    if (optionset.has("forceUpgrade")) {
                        dedicatedserver.setForceUpgrade(true);
                    }

                    if (optionset.has("eraseCache")) {
                        dedicatedserver.setEraseCache(true);
                    }

                    Class.forName("net.minecraft.server.VillagerTrades");// Paper - load this sync so it won't fail later async
                    dedicatedserver.serverThread.setPriority(Thread.NORM_PRIORITY+2); // Paper - boost priority
                    dedicatedserver.serverThread.start();
                    // CraftBukkit end
        """);
        source.insert("head MinecraftServer/startServerThread()", """
                /* CraftBukkit start - prevent abuse
        """);
        source.insert("tail MinecraftServer/startServerThread()", """
                // CraftBukkit end */
        """);
        source.replace("head MinecraftServer/K()", "tail MinecraftServer/K()", """
                return true; // CraftBukkit
        """);
        source.replace("head MinecraftServer/sendMessage(IChatBaseComponent)/block", "tail MinecraftServer/sendMessage(IChatBaseComponent)", """
                MinecraftServer.LOGGER.info(org.bukkit.craftbukkit.util.CraftChatMessage.fromComponent(ichatbasecomponent));// Paper - Log message with colors
        """);
        source.replace("head MinecraftServer/getServerConnection()/block", "tail MinecraftServer/getServerConnection()", """
                return this.serverConnection == null ? this.serverConnection = new ServerConnection(this) : this.serverConnection; // Spigot
        """);
        source.insert("before MinecraftServer/getMinecraftSessionService()", """
            public final MinecraftSessionService getSessionService() { return this.getMinecraftSessionService(); } // Paper - OBFHELPER
        """);
        source.insert("tail MinecraftServer", """

            // CraftBukkit start
            @Override
            public boolean isMainThread() {
                return super.isMainThread() /*|| this.isStopped()*/; // CraftBukkit - MC-142590 // Paper - causes issues elsewhere
            }

            @Deprecated
            public static MinecraftServer getServer() {
                return SERVER; // Paper
            }
            // CraftBukkit end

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
