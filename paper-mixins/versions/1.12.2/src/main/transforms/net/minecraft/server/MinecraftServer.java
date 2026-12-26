package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class MinecraftServer implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after access Logger", """
        // CraftBukkit start
        import joptsimple.OptionSet;
        import org.bukkit.Bukkit;
        import org.bukkit.craftbukkit.CraftServer;
        import org.bukkit.craftbukkit.Main;
        // CraftBukkit end
        import org.spigotmc.SlackActivityAccountant; // Spigot
        import co.aikar.timings.MinecraftTimings; // Paper
        """);
        source.insert("before MinecraftServer/LOGGER", """
            private static MinecraftServer SERVER; // Paper
        """);
        source.replace("MinecraftServer/p", """
            private ServerConnection p; // Spigot
        """);
        source.insert("after MinecraftServer/isRunning", """
            private boolean isRestarting = false; // Paper - flag to signify we're attempting to restart
        """);
        source.replace("after MinecraftServer/Z", "after MinecraftServer/j", """
            protected final Queue<FutureTask<?>> j = new com.destroystokyo.paper.utils.CachedSizeConcurrentLinkedQueue<>(); // Spigot, PAIL: Rename // Paper - Make size() constant-time
        """);
        source.replace("before MinecraftServer/<init>(File, Proxy, DataConverterManager, YggdrasilAuthenticationService, MinecraftSessionService, GameProfileRepository, UserCache)", "head MinecraftServer/<init>(File, Proxy, DataConverterManager, YggdrasilAuthenticationService, MinecraftSessionService, GameProfileRepository, UserCache)", """
            // CraftBukkit start
            public List<WorldServer> worlds = new ArrayList<WorldServer>();
            public org.bukkit.craftbukkit.CraftServer server;
            public OptionSet options;
            public org.bukkit.command.ConsoleCommandSender console;
            public org.bukkit.command.RemoteConsoleCommandSender remoteConsole;
            //public ConsoleReader reader; // Paper
            public static int currentTick = 0; // Paper - Further improve tick loop
            public final Thread primaryThread;
            public java.util.Queue<Runnable> processQueue = new java.util.concurrent.ConcurrentLinkedQueue<Runnable>();
            public int autosavePeriod;
            public boolean serverAutoSave = false; // Paper
            // CraftBukkit end
            // Spigot start
            public final SlackActivityAccountant slackActivityAccountant = new SlackActivityAccountant();
            // Spigot end

            public MinecraftServer(OptionSet options, Proxy proxy, DataConverterManager dataconvertermanager, YggdrasilAuthenticationService yggdrasilauthenticationservice, MinecraftSessionService minecraftsessionservice, GameProfileRepository gameprofilerepository, UserCache usercache) {
                SERVER = this; // Paper - better singleton
                io.netty.util.ResourceLeakDetector.setEnabled( false ); // Spigot - disable
        """);
        source.replace("after MinecraftServer/<init>(File, Proxy, DataConverterManager, YggdrasilAuthenticationService, MinecraftSessionService, GameProfileRepository, UserCache)/access Y", "before MinecraftServer/<init>(File, Proxy, DataConverterManager, YggdrasilAuthenticationService, MinecraftSessionService, GameProfileRepository, UserCache)/call i", """
                // this.universe = file; // CraftBukkit
                // this.p = new ServerConnection(this); // Spigot
        """);
        source.replace("after MinecraftServer/<init>(File, Proxy, DataConverterManager, YggdrasilAuthenticationService, MinecraftSessionService, GameProfileRepository, UserCache)/call i", "after MinecraftServer/<init>(File, Proxy, DataConverterManager, YggdrasilAuthenticationService, MinecraftSessionService, GameProfileRepository, UserCache)/new WorldLoaderServer", """
                // this.convertable = new WorldLoaderServer(file); // CraftBukkit - moved to DedicatedServer.init
        """);
        source.insert("tail MinecraftServer/<init>(File, Proxy, DataConverterManager, YggdrasilAuthenticationService, MinecraftSessionService, GameProfileRepository, UserCache)", """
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
        source.insert("after MinecraftServer/<init>(File, Proxy, DataConverterManager, YggdrasilAuthenticationService, MinecraftSessionService, GameProfileRepository, UserCache)", """

            public abstract PropertyManager getPropertyManager();
            // CraftBukkit end
        """);
        source.insert("before MinecraftServer/a(String, String, long, WorldType, String)/access i", """
                /* CraftBukkit start - Remove ticktime arrays and worldsettings
        """);
        source.insert("after MinecraftServer/a(String, String, long, WorldType, String)/if [1/8]", """
                */
                int worldCount = 3;
        """);
        source.replace("before MinecraftServer/a(String, String, long, WorldType, String)/j", "after MinecraftServer/a(String, String, long, WorldType, String)/b0", """
                for (int j = 0; j < worldCount; ++j) {
                    WorldServer world;
                    byte dimension = 0;
        """);
        source.replace("head MinecraftServer/a(String, String, long, WorldType, String)/block [8/14]", "tail MinecraftServer/a(String, String, long, WorldType, String)/block [8/14]", """
                        if (getAllowNether()) {
                            dimension = -1;
                        } else {
                            continue;
                        }
        """);
        source.replace("head MinecraftServer/a(String, String, long, WorldType, String)/block [9/14]", "tail MinecraftServer/a(String, String, long, WorldType, String)/block [9/14]", """
                        if (server.getAllowEnd()) {
                            dimension = 1;
                        } else {
                            continue;
                        }
        """);
        source.insert("before MinecraftServer/a(String, String, long, WorldType, String)/if [6/8]", """
                    String worldType = org.bukkit.World.Environment.getEnvironment(dimension).toString().toLowerCase();
                    String name = (dimension == 0) ? s : s + "_" + worldType;

                    org.bukkit.generator.ChunkGenerator gen = this.server.getGenerator(name);
                    WorldSettings worldsettings = new WorldSettings(i, this.getGamemode(), this.getGenerateStructures(), this.isHardcore(), worldtype);
                    worldsettings.setGeneratorSettings(s2);

        """);
        source.insert("before MinecraftServer/a(String, String, long, WorldType, String)/if [7/8]", """
                        IDataManager idatamanager = new ServerNBTManager(server.getWorldContainer(), s1, true, this.dataConverterManager);
                        WorldData worlddata = idatamanager.getWorldData();
                        if (worlddata == null) {
                            worlddata = new WorldData(worldsettings, s1);
                        }
                        worlddata.checkName(s1); // CraftBukkit - Migration did not rewrite the level.dat; This forces 1.8 to take the last loaded world as respawn (in this case the end)
        """);
        source.replace("MinecraftServer/a(String, String, long, WorldType, String)/new DemoWorldServer", """
                            world = (WorldServer) (new DemoWorldServer(this, idatamanager, worlddata, dimension, this.methodProfiler)).b();
        """);
        source.replace("MinecraftServer/a(String, String, long, WorldType, String)/new WorldServer", """
                            world = (WorldServer) (new WorldServer(this, idatamanager, worlddata, dimension, this.methodProfiler, org.bukkit.World.Environment.getEnvironment(dimension), gen)).b();
        """);
        source.replace("before MinecraftServer/a(String, String, long, WorldType, String)/call a [6/7]", "tail MinecraftServer/a(String, String, long, WorldType, String)/block [10/14]", """
                        world.a(worldsettings);
                        this.server.scoreboardManager = new org.bukkit.craftbukkit.scoreboard.CraftScoreboardManager(this, world.getScoreboard());
        """);
        source.replace("MinecraftServer/a(String, String, long, WorldType, String)/new SecondaryWorldServer", """
                        String dim = "DIM" + dimension;

                        File newWorld = new File(new File(name), dim);
                        File oldWorld = new File(new File(s), dim);

                        if ((!newWorld.isDirectory()) && (oldWorld.isDirectory())) {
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
                                        com.google.common.io.Files.copy(new File(new File(s), "level.dat"), new File(new File(name), "level.dat"));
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

                        IDataManager idatamanager = new ServerNBTManager(server.getWorldContainer(), name, true, this.dataConverterManager);
                        // world =, b0 to dimension, s1 to name, added Environment and gen
                        WorldData worlddata = idatamanager.getWorldData();
                        if (worlddata == null) {
                            worlddata = new WorldData(worldsettings, name);
                        }
                        worlddata.checkName(name); // CraftBukkit - Migration did not rewrite the level.dat; This forces 1.8 to take the last loaded world as respawn (in this case the end)
                        world = (WorldServer) new SecondaryWorldServer(this, idatamanager, dimension, this.worlds.get(0), this.methodProfiler, worlddata, org.bukkit.World.Environment.getEnvironment(dimension), gen).b();
        """);
        source.replace("before MinecraftServer/a(String, String, long, WorldType, String)/new WorldManager", "before MinecraftServer/a(String, String, long, WorldType, String)/call R", """
                    this.server.getPluginManager().callEvent(new org.bukkit.event.world.WorldInitEvent(world.getWorld()));

                    world.addIWorldAccess(new WorldManager(this, world));
        """);
        source.replace("after MinecraftServer/a(String, String, long, WorldType, String)/call R", "after MinecraftServer/a(String, String, long, WorldType, String)/call setGameType", """
                        world.getWorldData().setGameType(this.getGamemode());
        """);
        source.insert("after MinecraftServer/a(String, String, long, WorldType, String)/if [8/8]", """

                    worlds.add(world);
                    getPlayerList().setPlayerFileData(worlds.toArray(new WorldServer[worlds.size()]));
        """);
        source.replace("after MinecraftServer/a(String, String, long, WorldType, String)/for_loop", "before MinecraftServer/a(String, String, long, WorldType, String)/call setPlayerFileData", """
                // CraftBukkit end
        """);
        source.insert("tail MinecraftServer/a(String, String, long, WorldType, String)", """

                // Paper start - Handle collideRule team for player collision toggle
                final Scoreboard scoreboard = this.getWorld().getScoreboard();
                final java.util.Collection<String> toRemove = scoreboard.getTeams().stream().filter(team -> team.getName().startsWith("collideRule_")).map(ScoreboardTeam::getName).collect(java.util.stream.Collectors.toList());
                for (String teamName : toRemove) {
                    scoreboard.removeTeam(scoreboard.getTeam(teamName)); // Clean up after ourselves
                }

                if (!com.destroystokyo.paper.PaperConfig.enablePlayerCollisions) {
                    this.getPlayerList().collideRuleTeamName = org.apache.commons.lang3.StringUtils.left("collideRule_" + this.getWorld().random.nextInt(), 16);
                    ScoreboardTeam collideTeam = scoreboard.createTeam(this.getPlayerList().collideRuleTeamName);
                    collideTeam.setCanSeeFriendlyInvisibles(false); // Because we want to mimic them not being on a team at all
                }
                // Paper end
        """);
        source.replace("before MinecraftServer/l()/call info", "after MinecraftServer/l()/j", """
                // CraftBukkit start - fire WorldLoadEvent and handle whether or not to keep the spawn in memory
                for (int m = 0; m < worlds.size(); m++) {
                    WorldServer worldserver = this.worlds.get(m);
                    MinecraftServer.LOGGER.info("Preparing start region for level " + m + " (Seed: " + worldserver.getSeed() + ")");
        """);
        source.replace("before MinecraftServer/l()/k", "after MinecraftServer/l()/i1", """
                    if (!worldserver.getWorld().getKeepSpawnInMemory()) {
                        continue;
                    }
        """);
        source.replace("before MinecraftServer/l()/if", "after MinecraftServer/l()/assignment", """
                    BlockPosition blockposition = worldserver.getSpawn();
                    long j = aw();
                    i = 0;

                    // Paper start
                    short radius = worldserver.paperConfig.keepLoadedRange;
                    for (int k = -radius; k <= radius && this.isRunning(); k += 16) {
                        for (int l = -radius; l <= radius && this.isRunning(); l += 16) {
                    // Paper end
                            long i1 = aw();

                            if (i1 - j > 1000L) {
                                this.a_("Preparing spawn area", i * 100 / 625);
                                j = i1;
                            }

                            ++i;
                            worldserver.getChunkProviderServer().getChunkAt(blockposition.getX() + k >> 4, blockposition.getZ() + l >> 4);
        """);
        source.replace("after MinecraftServer/l()/if", "after MinecraftServer/l()/plus", "");
        source.insert("before MinecraftServer/l()/call t", """
                for (WorldServer world : this.worlds) {
                    this.server.getPluginManager().callEvent(new org.bukkit.event.world.WorldLoadEvent(world.getWorld()));
                }
                // CraftBukkit end
        """);
        source.insert("tail MinecraftServer/t()", """
                this.server.enablePlugins(org.bukkit.plugin.PluginLoadOrder.POSTWORLD); // CraftBukkit
        """);
        source.replace("before MinecraftServer/saveChunks(boolean)/j", "after MinecraftServer/saveChunks(boolean)/worldserver", """
                // CraftBukkit start
                for (int j = 0; j < worlds.size(); ++j) {
                    WorldServer worldserver = worlds.get(j);
                    // CraftBukkit end
        """);
        source.insert("before MinecraftServer/saveChunks(boolean)/catch", """
                            worldserver.saveLevel(); // CraftBukkit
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
                // CraftBukkit end
        """);
        source.insert("before MinecraftServer/stop()/if [1/6]", """
                MinecraftTimings.stopServer(); // Paper
                // CraftBukkit start
                if (this.server != null) {
                    this.server.disablePlugins();
                }
                // CraftBukkit end
        """);
        source.replace("MinecraftServer/stop()/call u", """
                    this.v.u(isRestarting);
                    try { Thread.sleep(100); } catch (InterruptedException ex) {} // CraftBukkit - SPIGOT-625 - give server at least a chance to send packets
        """);
        source.insert("before MinecraftServer/stop()/block [7/9]", """
                    /* CraftBukkit start - Handled in saveChunks
        """);
        source.insert("tail MinecraftServer/stop()/block [4/9]", """
                    // CraftBukkit end */
        """);
        source.insert("tail MinecraftServer/stop()", """
                // Spigot start
                if (org.spigotmc.SpigotConfig.saveUserCacheOnStopOnly) {
                    LOGGER.info("Saving usercache.json");
                    this.Y.c(false); // Paper
                }
                // Spigot end
        """);
        source.insert("before MinecraftServer/safeShutdown()", """
            // Paper start - allow passing of the intent to restart
        """);
        source.insert("head MinecraftServer/safeShutdown()", """
                safeShutdown(false);
            }

            public void safeShutdown(boolean isRestarting) {
        """);
        source.insert("tail MinecraftServer/safeShutdown()", """
                this.isRestarting = isRestarting;
        """);
        source.insert("after MinecraftServer/safeShutdown()", """

            // Paper end

            // Paper start - Further improve server tick loop
            private static final int TPS = 20;
            private static final long SEC_IN_NANO = 1000000000;
            public static final long TICK_TIME = SEC_IN_NANO / TPS;
            private static final long MAX_CATCHUP_BUFFER = TICK_TIME * TPS * 60L;
            private static final int SAMPLE_INTERVAL = 20;
            public final RollingAverage tps1 = new RollingAverage(60);
            public final RollingAverage tps5 = new RollingAverage(60 * 5);
            public final RollingAverage tps15 = new RollingAverage(60 * 15);
            public double[] recentTps = new double[3]; // Paper - Fine have your darn compat with bad plugins

            public static class RollingAverage {
                private final int size;
                private long time;
                private double total;
                private int index = 0;
                private final double[] samples;
                private final long[] times;

                RollingAverage(int size) {
                    this.size = size;
                    this.time = size * SEC_IN_NANO;
                    this.total = TPS * SEC_IN_NANO * size;
                    this.samples = new double[size];
                    this.times = new long[size];
                    for (int i = 0; i < size; i++) {
                        this.samples[i] = TPS;
                        this.times[i] = SEC_IN_NANO;
                    }
                }

                public void add(double x, long t) {
                    time -= times[index];
                    total -= samples[index] * times[index];
                    samples[index] = x;
                    times[index] = t;
                    time += t;
                    total += x * t;
                    if (++index == size) {
                        index = 0;
                    }
                }

                public double getAverage() {
                    return total / time;
                }
            }
            // Paper End
        """);
        source.insert("before MinecraftServer/run()/access isRunning", """
                        // Spigot start
                        org.spigotmc.WatchdogThread.hasStarted = true;
                        Arrays.fill( recentTps, 20 );
                        long start = System.nanoTime(), lastTick = start - TICK_TIME, catchupTime = 0, curTime, wait, tickSection = start; // Paper - Further improve server tick loop
        """);
        source.replace("before MinecraftServer/run()/j", "tail MinecraftServer/run()/block [5/19]", """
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
        source.replace("before MinecraftServer/run()/less_than", "tail MinecraftServer/run()/block [6/19]", """
                            catchupTime = Math.min(MAX_CATCHUP_BUFFER, catchupTime - wait);
                            if ( ++MinecraftServer.currentTick % SAMPLE_INTERVAL == 0 )
                            {
                                final long diff = curTime - tickSection;
                                double currentTps = 1E9 / diff * SAMPLE_INTERVAL;
                                tps1.add(currentTps, diff);
                                tps5.add(currentTps, diff);
                                tps15.add(currentTps, diff);
                                // Backwards compat with bad plugins
                                recentTps[0] = tps1.getAverage();
                                recentTps[1] = tps5.getAverage();
                                recentTps[2] = tps15.getAverage();
                                // Paper end
                                tickSection = curTime;
        """);
        source.insert("after MinecraftServer/run()/if [3/6]", """
                            lastTick = curTime;
        """);
        source.replace("before MinecraftServer/run()/plus_assignment", "after MinecraftServer/run()/call max", """
                            this.C();
        """);
        source.insert("tail MinecraftServer/run()/block [3/19]", """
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
        source.insert("before MinecraftServer/run()/call B", """
                        // CraftBukkit start - Restore terminal to original settings
                        try {
                            net.minecrell.terminalconsole.TerminalConsoleAppender.close(); // Paper - Use TerminalConsoleAppender
                        } catch (Exception ignored) {
                        }
                        // CraftBukkit end
        """);
        source.insert("after MinecraftServer/a(ServerPing)/bytebuf", """
                    ByteBuf bytebuf1 = null; // Paper - cleanup favicon bytebuf
        """);
        source.replace("MinecraftServer/a(ServerPing)/bytebuf1", """
                        /*ByteBuf */ bytebuf1 = Base64.encode(bytebuf); // Paper - cleanup favicon bytebuf
        """);
        source.replace("MinecraftServer/a(ServerPing)/plus", """
                        serverping.setFavicon("data:image/png;base64," + bytebuf1.toString(StandardCharsets.UTF_8).replace("\\n", "")); // Paper - Fix encoding for 1.13+ clients, still compat w/ 1.12 clients
        """);
        source.insert("after MinecraftServer/a(ServerPing)/call release", """
                        // Paper start - cleanup favicon bytebuf
                        if (bytebuf1 != null) {
                            bytebuf1.release();
                        }
                        // Paper end - cleanup favicon bytebuf
        """);
        source.replace("before MinecraftServer/C()", "after MinecraftServer/C()/i", """
            protected void C() throws ExceptionWorldConflict { // CraftBukkit - added throws
                co.aikar.timings.TimingsManager.FULL_SERVER_TICK.startTiming(); // Paper
                this.slackActivityAccountant.tickStarted(); // Spigot
                long i = System.nanoTime(); long startTime = i; // Paper
        """);
        source.replace("after MinecraftServer/C()/call I", "before MinecraftServer/C()/j", """
                    GameProfile[] agameprofile = new GameProfile[Math.min(this.H(), org.spigotmc.SpigotConfig.playerSample)]; // Paper
        """);
        source.replace("before MinecraftServer/C()/if [3/5]", "head MinecraftServer/C()/block [5/7]", "");
        source.replace("before MinecraftServer/C()/call savePlayers", "after MinecraftServer/C()/call saveChunks", """

                serverAutoSave = (autosavePeriod > 0 && this.ticks % autosavePeriod == 0); // Paper
                int playerSaveInterval = com.destroystokyo.paper.PaperConfig.playerAutoSaveRate;
                if (playerSaveInterval < 0) {
                    playerSaveInterval = autosavePeriod;
                }
                if (playerSaveInterval > 0) { // CraftBukkit // Paper
                    this.v.savePlayers(playerSaveInterval);
                    // Spigot Start
                } // Paper - Incremental Auto Saving

                    // We replace this with saving each individual world as this.saveChunks(...) is broken,
                    // and causes the main thread to sleep for random amounts of time depending on chunk activity
                    // Also pass flag to only save modified chunks
                    server.playerCommandState = true;
                    for (World world : worlds) {
                        if (world.paperConfig.autoSavePeriod > 0) world.getWorld().save(false); // Paper - Incremental / Configurable Auto Saving
                    }
                    server.playerCommandState = false;
                    // this.saveChunks(true);
                    // Spigot End
        """);
        source.replace("tail MinecraftServer/C()/block [5/7]", "after MinecraftServer/C()/if [3/5]", """
                //} // Paper - Incremental Auto Saving
        """);
        source.replace("MinecraftServer/C()/access h", """
                // Spigot start
                long tickNanos;
                this.h[this.ticks % 100] = tickNanos = System.nanoTime() - i;
                // Spigot end
        """);
        source.replace("MinecraftServer/C()/call d", """
                if (getSnooperEnabled() && !this.m.d() && this.ticks > 100) {  // Spigot
        """);
        source.replace("before MinecraftServer/C()/if [5/5]", "head MinecraftServer/C()/block [7/7]", """
                if (getSnooperEnabled() && this.ticks % 6000 == 0) { // Spigot
        """);
        source.insert("tail MinecraftServer/C()", """

                org.spigotmc.WatchdogThread.tick(); // Spigot
                PaperLightingQueue.processQueue(startTime); // Paper
                this.slackActivityAccountant.tickEnded(tickNanos); // Spigot
                co.aikar.timings.TimingsManager.FULL_SERVER_TICK.stopTiming(); // Paper
        """);
        source.insert("head MinecraftServer/D()", """
                MinecraftTimings.bukkitSchedulerTimer.startTiming(); // Paper
                this.server.getScheduler().mainThreadHeartbeat(this.ticks); // CraftBukkit
                MinecraftTimings.bukkitSchedulerTimer.stopTiming(); // Paper
                MinecraftTimings.minecraftSchedulerTimer.startTiming(); // Paper
        """);
        source.replace("MinecraftServer/D()/synchronized", """
                // Spigot start
                FutureTask<?> entry;
                int count = this.j.size();
                while (count-- > 0 && (entry = this.j.poll()) != null) {
                    SystemUtils.a(entry, MinecraftServer.LOGGER);
                 }
                // Spigot end
                MinecraftTimings.minecraftSchedulerTimer.stopTiming(); // Paper
        """);
        source.insert("before MinecraftServer/D()/i", """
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
                if (this.ticks % 20 == 0) {
                    for (int i = 0; i < this.getPlayerList().players.size(); ++i) {
                        EntityPlayer entityplayer = (EntityPlayer) this.getPlayerList().players.get(i);
                        entityplayer.playerConnection.sendPacket(new PacketPlayOutUpdateTime(entityplayer.world.getTime(), entityplayer.getPlayerTime(), entityplayer.world.getGameRules().getBoolean("doDaylightCycle"))); // Add support for per player time
                    }
                }
                MinecraftTimings.timeUpdateTimer.stopTiming(); // Spigot

        """);
        source.replace("before MinecraftServer/D()/access length", "before MinecraftServer/D()/j", """
                for (i = 0; i < this.worlds.size(); ++i) { // CraftBukkit
        """);
        source.replace("before MinecraftServer/D()/conditional_or", "after MinecraftServer/D()/worldserver", """
                    // if (i == 0 || this.getAllowNether()) {
                        WorldServer worldserver = this.worlds.get(i);
                        TileEntityHopper.skipHopperEvents = worldserver.paperConfig.disableHopperMoveEvents || org.bukkit.event.inventory.InventoryMoveItemEvent.getHandlerList().getRegisteredListeners().length == 0;
        """);
        source.insert("after MinecraftServer/D()/lambda_expression", """
                        /* Drop global time updates
        """);
        source.insert("after MinecraftServer/D()/if [2/2]", """
                        // CraftBukkit end */
        """);
        source.insert("before MinecraftServer/D()/call doTick", """
                            worldserver.timings.doTick.startTiming(); // Spigot
        """);
        source.insert("before MinecraftServer/D()/throwable", """
                            worldserver.timings.doTick.stopTiming(); // Spigot
        """);
        source.insert("after MinecraftServer/D()/throwable", """
                            // Spigot Start
                            try {
        """);
        source.insert("after MinecraftServer/D()/use throwable", """
                            } catch (Throwable t){
                                throw new RuntimeException("Error generating crash report", t);
                            }
                            // Spigot End
        """);
        source.insert("before MinecraftServer/D()/call tickEntities", """
                            worldserver.timings.tickEntities.startTiming(); // Spigot
        """);
        source.insert("before MinecraftServer/D()/throwable1", """
                            worldserver.timings.tickEntities.stopTiming(); // Spigot
        """);
        source.insert("after MinecraftServer/D()/throwable1", """
                            // Spigot Start
                            try {
        """);
        source.insert("after MinecraftServer/D()/use throwable1", """
                            } catch (Throwable t){
                                throw new RuntimeException("Error generating crash report", t);
                            }
                            // Spigot End
        """);
        source.replace("tail MinecraftServer/D()/block [5/12]", "after MinecraftServer/D()/if [1/2]", """
                        worldserver.explosionDensityCache.clear(); // Paper - Optimize explosions
                    // } // CraftBukkit
        """);
        source.replace("MinecraftServer/D()/minus", """
                    // this.i[i][this.ticks % 100] = System.nanoTime() - j; // CraftBukkit
        """);
        source.insert("before MinecraftServer/D()/call an", """
                MinecraftTimings.connectionTimer.startTiming(); // Spigot
        """);
        source.insert("after MinecraftServer/D()/call an", """
                MinecraftTimings.connectionTimer.stopTiming(); // Spigot
        """);
        source.insert("before MinecraftServer/D()/call tick", """
                MinecraftTimings.playerListTimer.startTiming(); // Spigot
        """);
        source.insert("after MinecraftServer/D()/call tick", """
                MinecraftTimings.playerListTimer.stopTiming(); // Spigot
        """);
        source.insert("before MinecraftServer/D()/call aL", """
                MinecraftTimings.commandFunctionsTimer.startTiming(); // Spigot
        """);
        source.insert("after MinecraftServer/D()/call aL", """
                MinecraftTimings.commandFunctionsTimer.stopTiming(); // Spigot
        """);
        source.insert("before MinecraftServer/D()/call size", """
                MinecraftTimings.tickablesTimer.startTiming(); // Spigot
        """);
        source.insert("after MinecraftServer/D()/block [12/12]", """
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
        source.insert("before MinecraftServer/main(String[])/if [9/14]", """
                    /* CraftBukkit start
        """);
        source.insert("after MinecraftServer/main(String[])/anonymous", """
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

                    dedicatedserver.primaryThread.start();
                    // CraftBukkit end
        """);
        source.insert("head MinecraftServer/F()", """
                /* CraftBukkit start - prevent abuse
        """);
        source.insert("tail MinecraftServer/F()", """
                // CraftBukkit end */
        """);
        source.replace("head MinecraftServer/getWorldServer(int)", "tail MinecraftServer/getWorldServer(int)", """
                // CraftBukkit start
                for (WorldServer world : worlds) {
                    if (world.dimension == i) {
                        return world;
                    }
                }
                return worlds.get(0);
                // CraftBukkit end
        """);
        source.insert("before MinecraftServer/H()", """
            public int getPlayerCount() { return H(); } // Paper - OBFHELPER
        """);
        source.insert("before MinecraftServer/I()", """
            public int getMaxPlayers() { return I(); } // Paper - OBFHELPER
        """);
        source.replace("head MinecraftServer/isDebugging()", "tail MinecraftServer/isDebugging()", """
                return this.getPropertyManager().getBoolean("debug", false); // CraftBukkit - don't hardcode
        """);
        source.insert("head MinecraftServer/tabCompleteCommand(ICommandListener, String, BlockPosition, boolean)", """
                /* CraftBukkit start - Allow tab-completion of Bukkit commands
        """);
        source.insert("tail MinecraftServer/tabCompleteCommand(ICommandListener, String, BlockPosition, boolean)", """
                */
                return server.tabComplete(icommandlistener, s, blockposition, flag);
                // CraftBukkit end
        """);
        source.replace("head MinecraftServer/M()", "tail MinecraftServer/M()", """
                return true; // CraftBukkit
        """);
        source.replace("head MinecraftServer/sendMessage(IChatBaseComponent)", "tail MinecraftServer/sendMessage(IChatBaseComponent)", """
                // Paper - Log message with colors
                MinecraftServer.LOGGER.info(org.bukkit.craftbukkit.util.CraftChatMessage.fromComponent(ichatbasecomponent, net.minecraft.server.EnumChatFormat.WHITE));
        """);
        source.replace("head MinecraftServer/a(EnumDifficulty)", "after MinecraftServer/a(EnumDifficulty)/i", """
                // CraftBukkit start
                // WorldServer[] aworldserver = this.worldServer;
                int i = this.worlds.size();
        """);
        source.replace("after MinecraftServer/a(EnumDifficulty)/j", "after MinecraftServer/a(EnumDifficulty)/worldserver", """
                    WorldServer worldserver = this.worlds.get(j);
                    // CraftBukkit end
        """);
        source.replace("before MinecraftServer/a(MojangStatisticsGenerator)/array_type", "before MinecraftServer/a(MojangStatisticsGenerator)/if [3/3]", """
                    // CraftBukkit start
                    for (int j = 0; j < this.worlds.size(); ++j) {
                        WorldServer worldserver = this.worlds.get(j);
        """);
        source.insert("before MinecraftServer/a(MojangStatisticsGenerator)/worlddata", """
                            // CraftBukkit end
        """);
        source.replace("head MinecraftServer/getOnlineMode()", "tail MinecraftServer/getOnlineMode()", """
                return server.getOnlineMode(); // CraftBukkit
        """);
        source.replace("head MinecraftServer/setGamemode(EnumGamemode)", "after MinecraftServer/setGamemode(EnumGamemode)/call setGameType", """
                // CraftBukkit start
                for (int i = 0; i < this.worlds.size(); ++i) {
                    worlds.get(i).getWorldData().setGameType(enumgamemode);
        """);
        source.insert("before MinecraftServer/an()", """
            // Spigot Start
            public ServerConnection getServerConnection()
            {
                return this.p;
            }
            // Spigot End
        """);
        source.replace("head MinecraftServer/an()", "tail MinecraftServer/an()", """
                return this.p == null ? this.p = new ServerConnection(this) : this.p; // Spigot
        """);
        source.replace("head MinecraftServer/getWorld()", "tail MinecraftServer/getWorld()", """
                return this.worlds.get(0); // CraftBukkit
        """);
        source.insert("before MinecraftServer/az()", """
            public MinecraftSessionService getSessionService() { return az(); } // Paper - OBFHELPER
        """);
        source.replace("before MinecraftServer/a(UUID)/j", "after MinecraftServer/a(UUID)/worldserver", """
                // CraftBukkit start
                for (int j = 0; j < worlds.size(); ++j) {
                    WorldServer worldserver = worlds.get(j);
                    // CraftBukkit end
        """);
        source.replace("head MinecraftServer/getSendCommandFeedback()", "tail MinecraftServer/getSendCommandFeedback()", """
                return worlds.get(0).getGameRules().getBoolean("sendCommandFeedback");
        """);
        source.replace("before MinecraftServer/a(Callable<V>)/if", "before MinecraftServer/a(Callable<V>)/call create", """
                if (!this.isMainThread()) { // CraftBukkit && !this.isStopped()) {
        """);
        source.replace("MinecraftServer/a(Callable<V>)/synchronized", """
                    // Spigot start
                    this.j.add(listenablefuturetask);
                    return listenablefuturetask;
                    // Spigot end
        """);
        source.insert("before MinecraftServer/aI()", """
            public final Thread getServerThread() { return this.aI(); } // Paper - OBFHELPER
        """);
        source.replace("head MinecraftServer/getAdvancementData()", "tail MinecraftServer/getAdvancementData()", """
                return this.worlds.get(0).z(); // CraftBukkit
        """);
        source.replace("head MinecraftServer/aL()", "tail MinecraftServer/aL()", """
                return this.worlds.get(0).A(); // CraftBukkit
        """);
        source.replace("MinecraftServer/reload()/int_literal", """
                    this.worlds.get(0).getLootTableRegistry().reload(); // CraftBukkit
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
