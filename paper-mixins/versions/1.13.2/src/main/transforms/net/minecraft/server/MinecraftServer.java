package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class MinecraftServer implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before access base", """
        import co.aikar.timings.Timings;
        import com.destroystokyo.paper.event.server.PaperServerListPingEvent;
        """);
        source.insert("after access Logger", """
        // CraftBukkit start
        import joptsimple.OptionSet;
        import org.bukkit.Bukkit;
        import org.bukkit.craftbukkit.CraftServer;
        import org.bukkit.craftbukkit.Main;
        import org.bukkit.event.server.ServerLoadEvent;
        // CraftBukkit end
        import org.spigotmc.SlackActivityAccountant; // Spigot
        import co.aikar.timings.MinecraftTimings; // Paper
        """);
        source.insert("before MinecraftServer/LOGGER", """
            private static MinecraftServer SERVER; // Paper
        """);
        source.replace("after MinecraftServer/methodProfiler", "before MinecraftServer/m", """
            private ServerConnection serverConnection; // Spigot
        """);
        source.replace("after MinecraftServer/q", "after MinecraftServer/worldServer", """
            public final Map<DimensionManager, WorldServer> worldServer = new com.destroystokyo.paper.PaperWorldMap(); // Paper;
        """);
        source.insert("after MinecraftServer/isRunning", """
            private boolean isRestarting = false; // Paper - flag to signify we're attempting to restart
        """);
        source.replace("before MinecraftServer/<init>(File, Proxy, DataFixer, CommandDispatcher, YggdrasilAuthenticationService, MinecraftSessionService, GameProfileRepository, UserCache)", "head MinecraftServer/<init>(File, Proxy, DataFixer, CommandDispatcher, YggdrasilAuthenticationService, MinecraftSessionService, GameProfileRepository, UserCache)", """
            // CraftBukkit start
            public org.bukkit.craftbukkit.CraftServer server;
            public OptionSet options;
            public org.bukkit.command.ConsoleCommandSender console;
            public org.bukkit.command.RemoteConsoleCommandSender remoteConsole;
            //public ConsoleReader reader; // Paper
            public static int currentTick = 0; // Paper - Further improve tick loop
            public boolean serverAutoSave = false; // Paper
            public final Thread primaryThread;
            public java.util.Queue<Runnable> processQueue = new java.util.concurrent.ConcurrentLinkedQueue<Runnable>();
            public int autosavePeriod;
            public File bukkitDataPackFolder;
            public CommandDispatcher vanillaCommandDispatcher;
            public List<ExpiringMap> expiringMaps = java.util.Collections.synchronizedList(new java.util.ArrayList<>()); // Paper
            // CraftBukkit end
            // Spigot start
            public static final int TPS = 20;
            public static final int TICK_TIME = 1000000000 / TPS;
            private static final int SAMPLE_INTERVAL = 20; // Paper
            public final double[] recentTps = new double[ 3 ];
            public final SlackActivityAccountant slackActivityAccountant = new SlackActivityAccountant();
            // Spigot end

            public MinecraftServer(OptionSet options, Proxy proxy, DataFixer datafixer, CommandDispatcher commanddispatcher, YggdrasilAuthenticationService yggdrasilauthenticationservice, MinecraftSessionService minecraftsessionservice, GameProfileRepository gameprofilerepository, UserCache usercache) {
                SERVER = this; // Paper - better singleton
                this.commandDispatcher = commanddispatcher; // CraftBukkit
        """);
        source.replace("after MinecraftServer/<init>(File, Proxy, DataFixer, CommandDispatcher, YggdrasilAuthenticationService, MinecraftSessionService, GameProfileRepository, UserCache)/access c", "before MinecraftServer/<init>(File, Proxy, DataFixer, CommandDispatcher, YggdrasilAuthenticationService, MinecraftSessionService, GameProfileRepository, UserCache)/access U", """
                this.commandDispatcher = this.vanillaCommandDispatcher = commanddispatcher; // CraftBukkit
        """);
        source.replace("after MinecraftServer/<init>(File, Proxy, DataFixer, CommandDispatcher, YggdrasilAuthenticationService, MinecraftSessionService, GameProfileRepository, UserCache)/access X", "after MinecraftServer/<init>(File, Proxy, DataFixer, CommandDispatcher, YggdrasilAuthenticationService, MinecraftSessionService, GameProfileRepository, UserCache)/call toPath", """
                // this.universe = file; // CraftBukkit
                // this.serverConnection = new ServerConnection(this); // CraftBukkit // Spigot
                // this.convertable = file == null ? null : new WorldLoaderServer(file.toPath(), file.toPath().resolve("../backups"), datafixer); // CraftBukkit - moved to DedicatedServer.init
        """);
        source.insert("tail MinecraftServer/<init>(File, Proxy, DataFixer, CommandDispatcher, YggdrasilAuthenticationService, MinecraftSessionService, GameProfileRepository, UserCache)", """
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

                this.serverThread = primaryThread = new Thread(this, "Server thread"); // Moved from main
        """);
        source.insert("after MinecraftServer/<init>(File, Proxy, DataFixer, CommandDispatcher, YggdrasilAuthenticationService, MinecraftSessionService, GameProfileRepository, UserCache)", """

            public abstract PropertyManager getPropertyManager();
            // CraftBukkit end
        """);
        source.replace("after MinecraftServer/convertWorld(String)/access forceUpgrade", "after MinecraftServer/convertWorld(String)/call c", """
                    MinecraftServer.LOGGER.info("Forcing world upgrade! {}", s); // CraftBukkit
                    WorldData worlddata = this.getConvertable().c(s); // CraftBukkit
        """);
        source.replace("MinecraftServer/convertWorld(String)/worldupgrader", """
                        WorldUpgrader worldupgrader = new WorldUpgrader(s, this.getConvertable(), worlddata); // CraftBukkit
        """);
        source.replace("head MinecraftServer/a(String, String, long, WorldType, JsonElement)", "before MinecraftServer/a(String, String, long, WorldType, JsonElement)/call b", """
                // this.convertWorld(s); // CraftBukkit - moved down
        """);
        source.insert("after MinecraftServer/a(String, String, long, WorldType, JsonElement)/call b", """
                /* CraftBukkit start - Remove ticktime arrays and worldsettings
        """);
        source.replace("after MinecraftServer/a(String, String, long, WorldType, JsonElement)/call getDirectory", "after MinecraftServer/a(String, String, long, WorldType, JsonElement)/persistentcollection", """
                */
                int worldCount = 3;
        """);
        source.replace("before MinecraftServer/a(String, String, long, WorldType, JsonElement)/call a [6/8]", "before MinecraftServer/a(String, String, long, WorldType, JsonElement)/call getDifficulty", """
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
                        IDataManager idatamanager = new ServerNBTManager(server.getWorldContainer(), s1, this, this.dataConverterManager);
                        worlddata = idatamanager.getWorldData();
                        if (worlddata == null) {
                            worlddata = new WorldData(worldsettings, s1);
                        }
                        worlddata.checkName(s1); // CraftBukkit - Migration did not rewrite the level.dat; This forces 1.8 to take the last loaded world as respawn (in this case the end)
                        this.a(idatamanager.getDirectory(), worlddata);
                        PersistentCollection persistentcollection = new PersistentCollection(idatamanager);

                        if (this.L()) {
                            world = (WorldServer) (new DemoWorldServer(this, idatamanager, persistentcollection, worlddata, DimensionManager.OVERWORLD, this.methodProfiler)).i_();
                        } else {
                            world = (WorldServer) (new WorldServer(this, idatamanager, persistentcollection, worlddata, DimensionManager.OVERWORLD, this.methodProfiler, org.bukkit.World.Environment.getEnvironment(dimension), gen)).i_();
                        }

                        world.a(worldsettings);
                        this.server.scoreboardManager = new org.bukkit.craftbukkit.scoreboard.CraftScoreboardManager(this, world.getScoreboard());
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

                        IDataManager idatamanager = new ServerNBTManager(server.getWorldContainer(), name, this, this.dataConverterManager);
                        // world =, b0 to dimension, s1 to name, added Environment and gen
                        worlddata = idatamanager.getWorldData();
                        if (worlddata == null) {
                            worlddata = new WorldData(worldsettings, name);
                        }
                        worlddata.checkName(name); // CraftBukkit - Migration did not rewrite the level.dat; This forces 1.8 to take the last loaded world as respawn (in this case the end)
                        world = (WorldServer) new SecondaryWorldServer(this, idatamanager, DimensionManager.a(dimension), this.getWorldServer(DimensionManager.OVERWORLD), this.methodProfiler, worlddata, org.bukkit.World.Environment.getEnvironment(dimension), gen).i_();
                    }

                    this.server.getPluginManager().callEvent(new org.bukkit.event.world.WorldInitEvent(world.getWorld()));

                    world.addIWorldAccess(new WorldManager(this, world));
                    if (!this.H()) {
                        world.getWorldData().setGameType(this.getGamemode());
                    }

                    this.worldServer.put(world.dimension, world);
                    this.getPlayerList().setPlayerFileData(world);

                    if (worlddata.P() != null) {
                        this.getBossBattleCustomData().a(worlddata.P());
                    }
                }
        """);
        source.replace("after MinecraftServer/a(String, String, long, WorldType, JsonElement)/call getDifficulty", "after MinecraftServer/a(String, String, long, WorldType, JsonElement)", """
                this.a(this.getWorldServer(DimensionManager.OVERWORLD).worldMaps);
                // CraftBukkit end
        """);
        source.replace("before MinecraftServer/a(IDataManager, PersistentCollection, WorldData, WorldSettings)", "after MinecraftServer/a(IDataManager, PersistentCollection, WorldData, WorldSettings)/new WorldServer", """
                // Paper start - Handle collideRule team for player collision toggle
                final Scoreboard scoreboard = this.getScoreboard();
                final java.util.Collection<String> toRemove = scoreboard.getTeams().stream().filter(team -> team.getName().startsWith("collideRule_")).map(ScoreboardTeam::getName).collect(java.util.stream.Collectors.toList());
                for (String teamName : toRemove) {
                    scoreboard.removeTeam(scoreboard.getTeam(teamName)); // Clean up after ourselves
        """);
        source.replace("before MinecraftServer/a(IDataManager, PersistentCollection, WorldData, WorldSettings)/worldserver", "tail MinecraftServer/a(IDataManager, PersistentCollection, WorldData, WorldSettings)/block [4/7]", """
                if (!com.destroystokyo.paper.PaperConfig.enablePlayerCollisions) {
                    this.getPlayerList().collideRuleTeamName = org.apache.commons.lang3.StringUtils.left("collideRule_" + java.util.concurrent.ThreadLocalRandom.current().nextInt(), 16);
                    ScoreboardTeam collideTeam = scoreboard.createTeam(this.getPlayerList().collideRuleTeamName);
                    collideTeam.setCanSeeFriendlyInvisibles(false); // Because we want to mimic them not being on a team at all
        """);
        source.replace("after MinecraftServer/a(IDataManager, PersistentCollection, WorldData, WorldSettings)/if [2/5]", "tail MinecraftServer/a(IDataManager, PersistentCollection, WorldData, WorldSettings)", """
                // Paper end
        """);
        source.insert("after MinecraftServer/a(File, WorldData)/new File", """
                // CraftBukkit start
                bukkitDataPackFolder = new File(new File(file, "datapacks"), "bukkit");
                if (!bukkitDataPackFolder.exists()) {
                    bukkitDataPackFolder.mkdirs();
                }
                File mcMeta = new File(bukkitDataPackFolder, "pack.mcmeta");
                if (!mcMeta.exists()) {
                    try {
                        com.google.common.io.Files.write("{\\n"
                                + "    \\"pack\\": {\\n"
                                + "        \\"description\\": \\"Data pack for resources provided by Bukkit plugins\\",\\n"
                                + "        \\"pack_format\\": 1\\n"
                                + "    }\\n"
                                + "}", mcMeta, com.google.common.base.Charsets.UTF_8);
                    } catch (IOException ex) {
                        throw new RuntimeException("Could not initialize Bukkit datapack", ex);
                    }
                }
                // CraftBukkit end
        """);
        source.replace("MinecraftServer/a(PersistentCollection)/worldserver", "");
        source.replace("before MinecraftServer/a(PersistentCollection)/call getDimensionManager", "after MinecraftServer/a(PersistentCollection)/set", """
                // CraftBukkit start - fire WorldLoadEvent and handle whether or not to keep the spawn in memory
        """);
        source.replace("after MinecraftServer/a(PersistentCollection)/stopwatch", "after MinecraftServer/a(PersistentCollection)/call getX", """
                boolean waitForChunks = Boolean.getBoolean("paper.waitforchunks"); // Paper
                for (WorldServer worldserver : this.getWorlds()) {
                    MinecraftServer.LOGGER.info("Preparing start region for level " + worldserver.dimension + " (Seed: " + worldserver.getSeed() + ")");
                    if (!worldserver.getWorld().getKeepSpawnInMemory()) {
                        continue;
        """);
        source.replace("before MinecraftServer/a(PersistentCollection)/chunk", "after MinecraftServer/a(PersistentCollection)/completablefuture", """
                    BlockPosition blockposition = worldserver.getSpawn();
                    List<ChunkCoordIntPair> list = worldserver.getChunkProvider().getSpiralOutChunks(blockposition,  worldserver.paperConfig.keepLoadedRange >> 4); // Paper
                    Set<ChunkCoordIntPair> set = Sets.newConcurrentHashSet();
        """);
        source.replace("before MinecraftServer/a(PersistentCollection)/call isDone", "tail MinecraftServer/a(PersistentCollection)/block [9/13]", """
                    // Paper - remove arraylist creation, call spiral above
                    if (this.isRunning()) { // Paper
                        int expected = list.size(); // Paper

                        CompletableFuture completablefuture = worldserver.getChunkProvider().loadAllChunks(list, (chunk) -> { // Paper
                            set.add(chunk.getPos());
                            if (waitForChunks && (set.size() == expected || (set.size() < expected && set.size() % (set.size() / 10) == 0))) {
                                this.a(new ChatMessage("menu.preparingSpawn", new Object[0]), set.size() * 100 / expected); // Paper
        """);
        source.insert("after MinecraftServer/a(PersistentCollection)/if [1/2]", """
                        });
        """);
        source.replace("before MinecraftServer/a(PersistentCollection)/throw [3/3]", "tail MinecraftServer/a(PersistentCollection)/block [10/13]", """
                        while (waitForChunks && !completablefuture.isDone() && isRunning()) { // Paper
                            try {
                                PaperAsyncChunkProvider.processMainThreadQueue(this); // Paper
                                completablefuture.get(50L, TimeUnit.MILLISECONDS); // Paper
                            } catch (InterruptedException interruptedexception) {
                                throw new RuntimeException(interruptedexception);
                            } catch (ExecutionException executionexception) {
                                if (executionexception.getCause() instanceof RuntimeException) {
                                    throw (RuntimeException) executionexception.getCause();
                                }

                                throw new RuntimeException(executionexception.getCause());
                            } catch (TimeoutException timeoutexception) {
                                //this.a(new ChatMessage("menu.preparingSpawn", new Object[0]), set.size() * 100 / expected); // Paper
                            }
        """);
        source.insert("after MinecraftServer/a(PersistentCollection)/try", """

                        if (waitForChunks) this.a(new ChatMessage("menu.preparingSpawn", new Object[0]), set.size() * 100 / expected); // Paper
        """);
        source.replace("after MinecraftServer/a(PersistentCollection)/block [5/13]", "tail MinecraftServer/a(PersistentCollection)/block [2/13]", "");
        source.insert("before MinecraftServer/a(PersistentCollection)/call elapsed", """
                for (WorldServer world : com.google.common.collect.Lists.newArrayList(this.getWorlds())) { // Paper - avoid como if 1 world triggers another world
                    this.server.getPluginManager().callEvent(new org.bukkit.event.world.WorldLoadEvent(world.getWorld()));
                }
                // CraftBukkit end
        """);
        source.insert("tail MinecraftServer/l()", """
                // CraftBukkit Start
                this.server.enablePlugins(org.bukkit.plugin.PluginLoadOrder.POSTWORLD);
                LoginListener.allowLogins(); // Paper - Allow logins once postworld
                this.server.getPluginManager().callEvent(new ServerLoadEvent(ServerLoadEvent.LoadType.STARTUP));
                // CraftBukkit end
        """);
        source.replace("before MinecraftServer/stop()", "head MinecraftServer/stop()", """
            // CraftBukkit start
            private boolean hasStopped = false;
            private final Object stopLock = new Object();
            // CraftBukkit end

            public void stop() throws ExceptionWorldConflict { // CraftBukkit - added throws
                // CraftBukkit start - prevent double stopping on multiple threads
                synchronized(stopLock) {
                    if (hasStopped) return;
                    hasStopped = true;
                }
                PaperAsyncChunkProvider.stop(this); // Paper
                // CraftBukkit end
        """);
        source.insert("before MinecraftServer/stop()/if [1/5]", """
                MinecraftTimings.stopServer(); // Paper
                // CraftBukkit start
                if (this.server != null) {
                    this.server.disablePlugins();
                }
                // CraftBukkit end
        """);
        source.replace("MinecraftServer/stop()/call u", """
                    this.playerList.u(isRestarting); // Paper
                    try { Thread.sleep(100); } catch (InterruptedException ex) {} // CraftBukkit - SPIGOT-625 - give server at least a chance to send packets
        """);
        source.insert("tail MinecraftServer/stop()", """
                // Spigot start
                if (org.spigotmc.SpigotConfig.saveUserCacheOnStopOnly) {
                    LOGGER.info("Saving usercache.json");
                    this.getUserCache().c(false); // Paper
                }
                // Spigot end
        """);
        source.insert("before MinecraftServer/safeShutdown()", """
            // Paper start - allow passing of the intent to restart
        """);
        source.replace("head MinecraftServer/safeShutdown()", "tail MinecraftServer/safeShutdown()", """
                safeShutdown(false);
        """);
        source.insert("before MinecraftServer/canSleepForTick()", """
            public void safeShutdown(boolean isRestarting) {
                this.isRunning = false;
                this.isRestarting = isRestarting;
            }
            // Paper end

        """);
        source.replace("head MinecraftServer/canSleepForTick()", "tail MinecraftServer/canSleepForTick()", """
                return System.nanoTime() - lastTick + catchupTime < TICK_TIME; // Paper - improved "are we lagging" check to match our own
        """);
        source.insert("after MinecraftServer/canSleepForTick()", """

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
        source.insert("before MinecraftServer/run()/access isRunning", """
                        // Spigot start
                        org.spigotmc.WatchdogThread.hasStarted = true; // Paper
                        Arrays.fill( recentTps, 20 );
                        long start = System.nanoTime(), curTime, wait, tickSection = start; // Paper - Further improve server tick loop
                        lastTick = start - TICK_TIME; // Paper
        """);
        source.replace("before MinecraftServer/run()/i", "tail MinecraftServer/run()/block [5/16]", """
                            curTime = System.nanoTime();
                            // Paper start - Further improve server tick loop
                            wait = TICK_TIME - (curTime - lastTick);
                            if (wait > 0) {
                                if (catchupTime < 2E6) {
                                    wait += Math.abs(catchupTime);
                                } else if (wait < catchupTime) {
                                    catchupTime -= wait;
                                    wait = 0;
                                } else {
                                    wait -= catchupTime;
                                    catchupTime = 0;
                                }
                            }
                            if (wait > 0) {
                                Thread.sleep(wait / 1000000);
                                curTime = System.nanoTime();
                                wait = TICK_TIME - (curTime - lastTick);
        """);
        source.insert("before MinecraftServer/run()/member_reference", """
                            catchupTime = Math.min(MAX_CATCHUP_BUFFER, catchupTime - wait);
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
                            lastTick = curTime;

                            //MinecraftServer.currentTick = (int) (System.currentTimeMillis() / 50); // CraftBukkit // Paper - don't overwrite current tick time
        """);
        source.replace("after MinecraftServer/run()/long_literal [4/5]", "before MinecraftServer/run()/access P", """
                            // Spigot end
        """);
        source.insert("before MinecraftServer/run()/crashreport", """
                    // Spigot Start
                    if ( throwable.getCause() != null )
                    {
                        MinecraftServer.LOGGER.error( "\\tCause of unexpected exception was", throwable.getCause() );
                    }
                    // Spigot End
        """);
        source.insert("before MinecraftServer/run()/access isStopped", """
                        org.spigotmc.WatchdogThread.doStop();
        """);
        source.insert("before MinecraftServer/run()/call t", """
                        // CraftBukkit start - Restore terminal to original settings
                        try {
                            net.minecrell.terminalconsole.TerminalConsoleAppender.close(); // Paper - Use TerminalConsoleAppender
                        } catch (Exception ignored) {
                        }
                        // CraftBukkit end
        """);
        source.replace("head MinecraftServer/a(BooleanSupplier)", "after MinecraftServer/a(BooleanSupplier)/i", """
                co.aikar.timings.TimingsManager.FULL_SERVER_TICK.startTiming(); // Paper
                this.slackActivityAccountant.tickStarted(); // Spigot
                long i = SystemUtils.getMonotonicNanos(); long startTime = i; // Paper
                new com.destroystokyo.paper.event.server.ServerTickStartEvent(this.ticks+1).callEvent(); // Paper
        """);
        source.replace("before MinecraftServer/a(BooleanSupplier)/call min", "before MinecraftServer/a(BooleanSupplier)/j", """
                    GameProfile[] agameprofile = new GameProfile[Math.min(this.getPlayerCount(), org.spigotmc.SpigotConfig.playerSample)]; // Paper
        """);
        source.replace("before MinecraftServer/a(BooleanSupplier)/if [3/5]", "head MinecraftServer/a(BooleanSupplier)/block [5/7]", "");
        source.replace("before MinecraftServer/a(BooleanSupplier)/call savePlayers", "after MinecraftServer/a(BooleanSupplier)/call saveChunks", """

                serverAutoSave = (autosavePeriod > 0 && this.ticks % autosavePeriod == 0); // Paper
                int playerSaveInterval = com.destroystokyo.paper.PaperConfig.playerAutoSaveRate;
                if (playerSaveInterval < 0) {
                    playerSaveInterval = autosavePeriod;
                }
                if (playerSaveInterval > 0) { // CraftBukkit // Paper
                    this.playerList.savePlayers(playerSaveInterval);
                    // Spigot Start
                } // Paper - Incremental Auto Saving

                    // We replace this with saving each individual world as this.saveChunks(...) is broken,
                    // and causes the main thread to sleep for random amounts of time depending on chunk activity
                    // Also pass flag to only save modified chunks
                    server.playerCommandState = true;
                    for (World world : getWorlds()) {
                        if (world.paperConfig.autoSavePeriod > 0) world.getWorld().save(false); // Paper - Incremental / Configurable Auto Saving
                    }
                    server.playerCommandState = false;
                    // this.saveChunks(true);
                    // Spigot End
        """);
        source.replace("tail MinecraftServer/a(BooleanSupplier)/block [5/7]", "after MinecraftServer/a(BooleanSupplier)/if [3/5]", """
                //} // Paper - Incremental Auto Saving
        """);
        source.replace("MinecraftServer/a(BooleanSupplier)/call d", """
                if (getSnooperEnabled() && !this.snooper.d() && this.ticks > 100) { // Spigot
        """);
        source.replace("before MinecraftServer/a(BooleanSupplier)/if [5/5]", "head MinecraftServer/a(BooleanSupplier)/block [7/7]", """
                if (getSnooperEnabled() && this.ticks % 6000 == 0) { // Spigot
        """);
        source.insert("tail MinecraftServer/a(BooleanSupplier)", """
                org.spigotmc.WatchdogThread.tick(); // Spigot
                PaperLightingQueue.processQueue(startTime); // Paper
                expiringMaps.removeIf(ExpiringMap::clean); // Paper
                this.slackActivityAccountant.tickEnded(l); // Spigot
                // Paper start
                long endTime = System.nanoTime();
                long remaining = (TICK_TIME - (endTime - lastTick)) - catchupTime;
                new com.destroystokyo.paper.event.server.ServerTickEndEvent(this.ticks, ((double)(endTime - lastTick) / 1000000D), remaining).callEvent();
                // Paper end
                co.aikar.timings.TimingsManager.FULL_SERVER_TICK.stopTiming(); // Paper
        """);
        source.insert("head MinecraftServer/b(BooleanSupplier)", """
                MinecraftTimings.bukkitSchedulerTimer.startTiming(); // Paper
                this.server.getScheduler().mainThreadHeartbeat(this.ticks); // CraftBukkit
                MinecraftTimings.bukkitSchedulerTimer.stopTiming(); // Paper
                MinecraftTimings.minecraftSchedulerTimer.startTiming(); // Paper
        """);
        source.insert("after MinecraftServer/b(BooleanSupplier)/while_loop", """
                PaperAsyncChunkProvider.processMainThreadQueue(this); // Paper
                MinecraftTimings.minecraftSchedulerTimer.stopTiming(); // Paper
        """);
        source.insert("before MinecraftServer/b(BooleanSupplier)/call getFunctionData", """
                MinecraftTimings.commandFunctionsTimer.startTiming(); // Spigot
        """);
        source.insert("after MinecraftServer/b(BooleanSupplier)/call getFunctionData", """
                MinecraftTimings.commandFunctionsTimer.stopTiming(); // Spigot
        """);
        source.replace("before MinecraftServer/b(BooleanSupplier)/worldserver", "before MinecraftServer/b(BooleanSupplier)/i", """
                // CraftBukkit start
                // Run tasks that are waiting on processing
                MinecraftTimings.processQueueTimer.startTiming(); // Spigot
                while (!processQueue.isEmpty()) {
                    processQueue.remove().run();
                }
                MinecraftTimings.processQueueTimer.stopTiming(); // Spigot

                MinecraftTimings.chunkIOTickTimer.startTiming(); // Spigot
                org.bukkit.craftbukkit.chunkio.ChunkIOExecutor.tick();
                MinecraftTimings.chunkIOTickTimer.stopTiming(); // Spigot

                MinecraftTimings.timeUpdateTimer.startTiming(); // Spigot
                // Send time updates to everyone, it will get the right time from the world the player is in.
                // Paper start - optimize time updates
                for (final WorldServer world : this.getWorlds()) {
                    final boolean doDaylight = world.getGameRules().getBoolean("doDaylightCycle");
                    final long dayTime = world.getDayTime();
                    long worldTime = world.getTime();
                    final PacketPlayOutUpdateTime worldPacket = new PacketPlayOutUpdateTime(worldTime, dayTime, doDaylight);
                    for (EntityHuman entityhuman : world.players) {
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
                MinecraftTimings.timeUpdateTimer.stopTiming(); // Spigot

                // WorldServer worldserver; // CraftBukkit - dropped down
        """);
        source.replace("before MinecraftServer/b(BooleanSupplier)/iterator", "after MinecraftServer/b(BooleanSupplier)/call next", """
                // CraftBukkit - dropTickTime
                for (Iterator iterator = this.getWorlds().iterator(); iterator.hasNext();) {
                     WorldServer worldserver = (WorldServer) iterator.next();
                    PaperAsyncChunkProvider.processMainThreadQueue(worldserver); // Paper
                    worldserver.hasPhysicsEvent =  org.bukkit.event.block.BlockPhysicsEvent.getHandlerList().getRegisteredListeners().length > 0; // Paper
                    TileEntityHopper.skipHopperEvents = worldserver.paperConfig.disableHopperMoveEvents || org.bukkit.event.inventory.InventoryMoveItemEvent.getHandlerList().getRegisteredListeners().length == 0; // Paper
        """);
        source.replace("MinecraftServer/b(BooleanSupplier)/conditional_or", """
                    if (true || worldserver.worldProvider.getDimensionManager() == DimensionManager.OVERWORLD || this.getAllowNether()) { // CraftBukkit
        """);
        source.insert("before MinecraftServer/b(BooleanSupplier)/if [2/2]", """
                        /* Drop global time updates
        """);
        source.insert("after MinecraftServer/b(BooleanSupplier)/if [2/2]", """
                        // CraftBukkit end */
        """);
        source.insert("before MinecraftServer/b(BooleanSupplier)/call doTick", """
                            worldserver.timings.doTick.startTiming(); // Spigot
        """);
        source.insert("before MinecraftServer/b(BooleanSupplier)/throwable", """
                            worldserver.timings.doTick.stopTiming(); // Spigot
        """);
        source.insert("after MinecraftServer/b(BooleanSupplier)/throwable", """
                            // Spigot Start
                            try {
        """);
        source.insert("after MinecraftServer/b(BooleanSupplier)/use throwable", """
                            } catch (Throwable t){
                                throw new RuntimeException("Error generating crash report", t);
                            }
                            // Spigot End
        """);
        source.insert("before MinecraftServer/b(BooleanSupplier)/call tickEntities", """
                            worldserver.timings.tickEntities.startTiming(); // Spigot
        """);
        source.insert("before MinecraftServer/b(BooleanSupplier)/throwable1", """
                            worldserver.timings.tickEntities.stopTiming(); // Spigot
        """);
        source.insert("after MinecraftServer/b(BooleanSupplier)/throwable1", """
                            // Spigot Start
                            try {
        """);
        source.insert("after MinecraftServer/b(BooleanSupplier)/use throwable1", """
                            } catch (Throwable t){
                                throw new RuntimeException("Error generating crash report", t);
                            }
                            // Spigot End
        """);
        source.replace("MinecraftServer/b(BooleanSupplier)/call getTracker", """
                        if (playerList.players.size() > 0) worldserver.getTracker().updatePlayers(); // Paper - No players, why spend time tracking them? (See patch)
        """);
        source.insert("tail MinecraftServer/b(BooleanSupplier)/block [5/12]", """
                        worldserver.explosionDensityCache.clear(); // Paper - Optimize explosions
        """);
        source.insert("before MinecraftServer/b(BooleanSupplier)/call c", """
                MinecraftTimings.connectionTimer.startTiming(); // Spigot
        """);
        source.insert("after MinecraftServer/b(BooleanSupplier)/call c", """
                MinecraftTimings.connectionTimer.stopTiming(); // Spigot
        """);
        source.insert("before MinecraftServer/b(BooleanSupplier)/call tick [2/3]", """
                MinecraftTimings.playerListTimer.startTiming(); // Spigot
        """);
        source.insert("after MinecraftServer/b(BooleanSupplier)/call tick [2/3]", """
                MinecraftTimings.playerListTimer.stopTiming(); // Spigot
        """);
        source.insert("before MinecraftServer/b(BooleanSupplier)/j", """
                MinecraftTimings.tickablesTimer.startTiming(); // Spigot
        """);
        source.insert("after MinecraftServer/b(BooleanSupplier)/block [12/12]", """
                MinecraftTimings.tickablesTimer.stopTiming(); // Spigot
        """);
        source.replace("before MinecraftServer/main(String[])", "head MinecraftServer/main(String[])", """
            public static void main(final OptionSet options) { // CraftBukkit - replaces main(String[] astring)
        """);
        source.insert("before MinecraftServer/main(String[])/flag", """
                    /* CraftBukkit start - Replace everything
        """);
        source.insert("after MinecraftServer/main(String[])/for_loop", """
                    */ // CraftBukkit end
        """);
        source.replace("MinecraftServer/main(String[])/call toString", """
                    String s1 = "."; // PAIL?
                    YggdrasilAuthenticationService yggdrasilauthenticationservice = new com.destroystokyo.paper.profile.PaperAuthenticationService(Proxy.NO_PROXY, UUID.randomUUID().toString()); // Paper
        """);
        source.replace("MinecraftServer/main(String[])/call a", """
                    final DedicatedServer dedicatedserver = new DedicatedServer(options, DataConverterRegistry.a(), yggdrasilauthenticationservice, minecraftsessionservice, gameprofilerepository, usercache);
        """);
        source.insert("before MinecraftServer/main(String[])/if [10/16]", """
                    /* CraftBukkit start
        """);
        source.insert("before MinecraftServer/main(String[])/exception", """
                    */

                    if (options.has("port")) {
                        int port = (Integer) options.valueOf("port");
                        if (port > 0) {
                            dedicatedserver.setPort(port);
                        }
                    }

                    if (options.has("universe")) {
                        dedicatedserver.universe = (File) options.valueOf("universe");
                    }

                    if (options.has("world")) {
                        dedicatedserver.setWorld((String) options.valueOf("world"));
                    }

                    if (options.has("forceUpgrade")) {
                        dedicatedserver.setForceUpgrade(true);
                    }

                    dedicatedserver.primaryThread.start();
                    // CraftBukkit end
        """);
        source.insert("head MinecraftServer/v()", """
                /* CraftBukkit start - prevent abuse
        """);
        source.insert("tail MinecraftServer/v()", """
                // CraftBukkit end */
        """);
        source.replace("head MinecraftServer/isDebugging()", "tail MinecraftServer/isDebugging()", """
                return this.getPropertyManager().getBoolean("debug", false); // CraftBukkit - don't hardcode
        """);
        source.replace("head MinecraftServer/D()", "tail MinecraftServer/D()", """
                return true; // CraftBukkit
        """);
        source.replace("head MinecraftServer/sendMessage(IChatBaseComponent)", "tail MinecraftServer/sendMessage(IChatBaseComponent)", """
                MinecraftServer.LOGGER.info(org.bukkit.craftbukkit.util.CraftChatMessage.fromComponent(ichatbasecomponent, net.minecraft.server.EnumChatFormat.WHITE));// Paper - Log message with colors
        """);
        source.replace("head MinecraftServer/getOnlineMode()", "tail MinecraftServer/getOnlineMode()", """
                return server.getOnlineMode(); // CraftBukkit
        """);
        source.replace("head MinecraftServer/getServerConnection()", "tail MinecraftServer/getServerConnection()", """
                return this.serverConnection == null ? this.serverConnection = new ServerConnection(this) : this.serverConnection; // Spigot
        """);
        source.insert("before MinecraftServer/ap()", """
            public MinecraftSessionService getSessionService() { return ap(); } // Paper - OBFHELPER
        """);
        source.replace("before MinecraftServer/a(Callable<V>)/if", "before MinecraftServer/a(Callable<V>)/call create", """
                if (!this.isMainThread()) { // CraftBukkit && !this.isStopped()) {
        """);
        source.insert("tail MinecraftServer", """

            // CraftBukkit start
            @Deprecated
            public static MinecraftServer getServer() {
                return SERVER;
            }
            // CraftBukkit end
        """);
    }
}
