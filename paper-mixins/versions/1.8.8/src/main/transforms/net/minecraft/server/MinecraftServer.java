package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class MinecraftServer implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before MinecraftServer", """
        // CraftBukkit start
        import java.io.IOException;

        import jline.console.ConsoleReader;
        import joptsimple.OptionSet;

        import org.bukkit.craftbukkit.Main;
        import co.aikar.timings.SpigotTimings; // Spigot
        // CraftBukkit end

        """);
        source.replace("MinecraftServer/q", """
            private ServerConnection q; // Spigot
        """);
        source.replace("after MinecraftServer/Z", "after MinecraftServer/j", """
            protected final Queue<FutureTask<?>> j = new java.util.concurrent.ConcurrentLinkedQueue<FutureTask<?>>(); // Spigot, PAIL: Rename
        """);
        source.replace("before MinecraftServer/<init>(File, Proxy, File)", "head MinecraftServer/<init>(File, Proxy, File)", """
            // CraftBukkit start
            public List<WorldServer> worlds = new ArrayList<WorldServer>();
            public org.bukkit.craftbukkit.CraftServer server;
            public OptionSet options;
            public org.bukkit.command.ConsoleCommandSender console;
            public org.bukkit.command.RemoteConsoleCommandSender remoteConsole;
            public ConsoleReader reader;
            public static int currentTick = 0; // PaperSpigot - Further improve tick loop
            public final Thread primaryThread;
            public java.util.Queue<Runnable> processQueue = new java.util.concurrent.ConcurrentLinkedQueue<Runnable>();
            public int autosavePeriod;
            // CraftBukkit end

            public MinecraftServer(OptionSet options, Proxy proxy, File file1) {
                io.netty.util.ResourceLeakDetector.setEnabled( false ); // Spigot - disable
        """);
        source.replace("after MinecraftServer/<init>(File, Proxy, File)/access l", "before MinecraftServer/<init>(File, Proxy, File)/new UserCache", """
                // this.universe = file; // CraftBukkit
                // this.q = new ServerConnection(this); // Spigot
        """);
        source.replace("after MinecraftServer/<init>(File, Proxy, File)/call h", "before MinecraftServer/<init>(File, Proxy, File)/call toString", """
                // this.convertable = new WorldLoaderServer(file); // CraftBukkit - moved to DedicatedServer.init
        """);
        source.insert("tail MinecraftServer/<init>(File, Proxy, File)", """
                // CraftBukkit start
                this.options = options;
                // Try to see if we're actually running in a terminal, disable jline if not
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
                Runtime.getRuntime().addShutdownHook(new org.bukkit.craftbukkit.util.ServerShutdownThread(this));

                this.serverThread = primaryThread = new Thread(this, "Server thread"); // Moved from main
        """);
        source.insert("after MinecraftServer/<init>(File, Proxy, File)", """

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
                        IDataManager idatamanager = new ServerNBTManager(server.getWorldContainer(), s1, true);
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

                        IDataManager idatamanager = new ServerNBTManager(server.getWorldContainer(), name, true);
                        // world =, b0 to dimension, s1 to name, added Environment and gen
                        WorldData worlddata = idatamanager.getWorldData();
                        if (worlddata == null) {
                            worlddata = new WorldData(worldsettings, name);
                        }
                        worlddata.checkName(name); // CraftBukkit - Migration did not rewrite the level.dat; This forces 1.8 to take the last loaded world as respawn (in this case the end)
                        world = (WorldServer) new SecondaryWorldServer(this, idatamanager, dimension, this.worlds.get(0), this.methodProfiler, worlddata, org.bukkit.World.Environment.getEnvironment(dimension), gen).b();
        """);
        source.replace("before MinecraftServer/a(String, String, long, WorldType, String)/new WorldManager", "before MinecraftServer/a(String, String, long, WorldType, String)/call T", """
                    this.server.getPluginManager().callEvent(new org.bukkit.event.world.WorldInitEvent(world.getWorld()));

                    world.addIWorldAccess(new WorldManager(this, world));
        """);
        source.replace("after MinecraftServer/a(String, String, long, WorldType, String)/call T", "after MinecraftServer/a(String, String, long, WorldType, String)/call setGameType", """
                        world.getWorldData().setGameType(this.getGamemode());
        """);
        source.insert("after MinecraftServer/a(String, String, long, WorldType, String)/if [8/8]", """

                    worlds.add(world);
                    getPlayerList().setPlayerFileData(worlds.toArray(new WorldServer[worlds.size()]));
        """);
        source.replace("before MinecraftServer/a(String, String, long, WorldType, String)/call setPlayerFileData", "before MinecraftServer/a(String, String, long, WorldType, String)/call getDifficulty", """
                // CraftBukkit end
        """);
        source.replace("before MinecraftServer/k()/call info", "after MinecraftServer/k()/j", """
                // CraftBukkit start - fire WorldLoadEvent and handle whether or not to keep the spawn in memory
                for (int m = 0; m < worlds.size(); m++) {
                    WorldServer worldserver = this.worlds.get(m);
                    LOGGER.info("Preparing start region for level " + m + " (Seed: " + worldserver.getSeed() + ")");
        """);
        source.replace("before MinecraftServer/k()/k", "after MinecraftServer/k()/i1", """
                    if (!worldserver.getWorld().getKeepSpawnInMemory()) {
                        continue;
                    }
        """);
        source.replace("before MinecraftServer/k()/if", "after MinecraftServer/k()/assignment", """
                    BlockPosition blockposition = worldserver.getSpawn();
                    long j = az();
                    i = 0;

                    for (int k = -192; k <= 192 && this.isRunning(); k += 16) {
                        for (int l = -192; l <= 192 && this.isRunning(); l += 16) {
                            long i1 = az();

                            if (i1 - j > 1000L) {
                                this.a_("Preparing spawn area", i * 100 / 625);
                                j = i1;
                            }

                            ++i;
                            worldserver.chunkProviderServer.getChunkAt(blockposition.getX() + k >> 4, blockposition.getZ() + l >> 4);
        """);
        source.replace("after MinecraftServer/k()/if", "after MinecraftServer/k()/call getX", "");
        source.insert("before MinecraftServer/k()/call s", """
                for (WorldServer world : this.worlds) {
                    this.server.getPluginManager().callEvent(new org.bukkit.event.world.WorldLoadEvent(world.getWorld()));
                }
                // CraftBukkit end
        """);
        source.insert("tail MinecraftServer/s()", """

                this.server.enablePlugins(org.bukkit.plugin.PluginLoadOrder.POSTWORLD); // CraftBukkit
        """);
        source.replace("before MinecraftServer/saveChunks(boolean)", "head MinecraftServer/saveChunks(boolean)", """
            protected void saveChunks(boolean flag) throws ExceptionWorldConflict { // CraftBukkit - added throws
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
        source.insert("before MinecraftServer/stop()/if [2/5]", """
                    SpigotTimings.stopServer(); // Spigot

                    // CraftBukkit start
                    if (this.server != null) {
                        this.server.disablePlugins();
                    }
                    // CraftBukkit end
        """);
        source.insert("after MinecraftServer/stop()/call u", """
                        try { Thread.sleep(100); } catch (InterruptedException ex) {} // CraftBukkit - SPIGOT-625 - give server at least a chance to send packets
        """);
        source.insert("before MinecraftServer/stop()/i", """
                        /* CraftBukkit start - Handled in saveChunks
        """);
        source.insert("after MinecraftServer/stop()/for_loop", """
                        // CraftBukkit end */
        """);
        source.replace("after MinecraftServer/stop()/if [5/5]", "tail MinecraftServer/stop()/block [2/7]", """
                    // Spigot start
                    if( org.spigotmc.SpigotConfig.saveUserCacheOnStopOnly )
                    {
                        LOGGER.info("Saving usercache.json");
                        this.Z.c();
                    }
                    //Spigot end
        """);
        source.insert("before MinecraftServer/run()", """
            // PaperSpigot start - Further improve tick loop
            private static final int TPS = 20;
            private static final long SEC_IN_NANO = 1000000000;
            private static final long TICK_TIME = SEC_IN_NANO / TPS;
            private static final long MAX_CATCHUP_BUFFER = TICK_TIME * TPS * 60L;
            private static final int SAMPLE_INTERVAL = 20;
            public final RollingAverage tps1 = new RollingAverage(60);
            public final RollingAverage tps5 = new RollingAverage(60 * 5);
            public final RollingAverage tps15 = new RollingAverage(60 * 15);
            public double[] recentTps = new double[ 3 ]; // PaperSpigot - Fine have your darn compat with bad plugins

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
            // PaperSpigot End
        \s
        """);
        source.insert("before MinecraftServer/run()/access isRunning", """
                        // Spigot start
                        // PaperSpigot start - Further improve tick loop
                        Arrays.fill( recentTps, 20 );
                        //long lastTick = System.nanoTime(), catchupTime = 0, curTime, wait, tickSection = lastTick;
                        long start = System.nanoTime(), lastTick = start - TICK_TIME, catchupTime = 0, curTime, wait, tickSection = start;
                        // PaperSpigot end
        """);
        source.replace("before MinecraftServer/run()/j", "tail MinecraftServer/run()/block [5/19]", """
                            curTime = System.nanoTime();
                            // PaperSpigot start - Further improve tick loop
                            wait = TICK_TIME - (curTime - lastTick);
                            if (wait > 0) {
                                if (catchupTime < 2E6) {
                                    wait += Math.abs(catchupTime);
                                }
                                if (wait < catchupTime) {
                                    catchupTime -= wait;
                                    wait = 0;
                                } else if (catchupTime > 2E6) {
                                    wait -= catchupTime;
                                    catchupTime -= catchupTime;
                                }
                            }
                            if (wait > 0) {
                                Thread.sleep(wait / 1000000);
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
                                tickSection = curTime;
                                // PaperSpigot end
        """);
        source.insert("after MinecraftServer/run()/if [3/6]", """
                            lastTick = curTime;
        """);
        source.replace("before MinecraftServer/run()/plus_assignment", "after MinecraftServer/run()/call max", """
                            this.A();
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
        source.insert("before MinecraftServer/run()/call z", """
                        // CraftBukkit start - Restore terminal to original settings
                        try {
                            reader.getTerminal().restore();
                        } catch (Exception ignored) {
                        }
                        // CraftBukkit end
        """);
        source.replace("before MinecraftServer/A()", "head MinecraftServer/A()", """
            protected void A() throws ExceptionWorldConflict { // CraftBukkit - added throws
                co.aikar.timings.TimingsManager.FULL_SERVER_TICK.startTiming(); // Spigot
        """);
        source.replace("before MinecraftServer/A()/if [3/5]", "head MinecraftServer/A()/block [5/7]", """
                if (autosavePeriod > 0 && this.ticks % autosavePeriod == 0) { // CraftBukkit
                    SpigotTimings.worldSaveTimer.startTiming(); // Spigot
        """);
        source.replace("after MinecraftServer/A()/call savePlayers", "after MinecraftServer/A()/call saveChunks", """
                    // Spigot Start
                    // We replace this with saving each individual world as this.saveChunks(...) is broken,
                    // and causes the main thread to sleep for random amounts of time depending on chunk activity
                    // Also pass flag to only save modified chunks
                    server.playerCommandState = true;
                    for (World world : worlds) {
                        world.getWorld().save(false);
                    }
                    server.playerCommandState = false;
                    // this.saveChunks(true);
                    // Spigot End
        """);
        source.insert("tail MinecraftServer/A()/block [5/7]", """
                    SpigotTimings.worldSaveTimer.stopTiming(); // Spigot
        """);
        source.replace("MinecraftServer/A()/call d", """
                if (getSnooperEnabled() && !this.n.d() && this.ticks > 100) {  // Spigot
        """);
        source.replace("before MinecraftServer/A()/if [5/5]", "head MinecraftServer/A()/block [7/7]", """
                if (getSnooperEnabled() && this.ticks % 6000 == 0) { // Spigot
        """);
        source.insert("tail MinecraftServer/A()", """
                org.spigotmc.WatchdogThread.tick(); // Spigot
                co.aikar.timings.TimingsManager.FULL_SERVER_TICK.stopTiming(); // Spigot
        """);
        source.insert("head MinecraftServer/B()", """
                SpigotTimings.minecraftSchedulerTimer.startTiming(); // Spigot
        """);
        source.replace("MinecraftServer/B()/synchronized", """
                // Spigot start
                FutureTask<?> entry;
                int count = this.j.size();
                while (count-- > 0 && (entry = this.j.poll()) != null) {
                    SystemUtils.a(entry, MinecraftServer.LOGGER);
                 }
                // Spigot end
                SpigotTimings.minecraftSchedulerTimer.stopTiming(); // Spigot
        """);
        source.insert("before MinecraftServer/B()/i", """
                SpigotTimings.bukkitSchedulerTimer.startTiming(); // Spigot
                // CraftBukkit start
                this.server.getScheduler().mainThreadHeartbeat(this.ticks);
                SpigotTimings.bukkitSchedulerTimer.stopTiming(); // Spigot

                // Run tasks that are waiting on processing
                SpigotTimings.processQueueTimer.startTiming(); // Spigot
                while (!processQueue.isEmpty()) {
                    processQueue.remove().run();
                }
                SpigotTimings.processQueueTimer.stopTiming(); // Spigot

                SpigotTimings.chunkIOTickTimer.startTiming(); // Spigot
                org.bukkit.craftbukkit.chunkio.ChunkIOExecutor.tick();
                SpigotTimings.chunkIOTickTimer.stopTiming(); // Spigot

                SpigotTimings.timeUpdateTimer.startTiming(); // Spigot
                // Send time updates to everyone, it will get the right time from the world the player is in.
                if (this.ticks % 20 == 0) {
                    for (int i = 0; i < this.getPlayerList().players.size(); ++i) {
                        EntityPlayer entityplayer = (EntityPlayer) this.getPlayerList().players.get(i);
                        entityplayer.playerConnection.sendPacket(new PacketPlayOutUpdateTime(entityplayer.world.getTime(), entityplayer.getPlayerTime(), entityplayer.world.getGameRules().getBoolean("doDaylightCycle"))); // Add support for per player time
                    }
                }
                SpigotTimings.timeUpdateTimer.stopTiming(); // Spigot

        """);
        source.replace("before MinecraftServer/B()/access length", "before MinecraftServer/B()/j", """
                for (i = 0; i < this.worlds.size(); ++i) {
        """);
        source.replace("before MinecraftServer/B()/conditional_or", "after MinecraftServer/B()/worldserver", """
                    // if (i == 0 || this.getAllowNether()) {
                        WorldServer worldserver = this.worlds.get(i);
        """);
        source.insert("after MinecraftServer/B()/call getName", """
                        /* Drop global time updates
        """);
        source.insert("after MinecraftServer/B()/if [2/2]", """
                        // CraftBukkit end */
        """);
        source.insert("before MinecraftServer/B()/call doTick", """
                            worldserver.timings.doTick.startTiming(); // Spigot
        """);
        source.insert("before MinecraftServer/B()/throwable", """
                            worldserver.timings.doTick.stopTiming(); // Spigot
        """);
        source.insert("after MinecraftServer/B()/throwable", """
                            // Spigot Start
                            try {
        """);
        source.insert("after MinecraftServer/B()/use throwable", """
                            } catch (Throwable t){
                                throw new RuntimeException("Error generating crash report", t);
                            }
                            // Spigot End
        """);
        source.insert("before MinecraftServer/B()/call tickEntities", """
                            worldserver.timings.tickEntities.startTiming(); // Spigot
        """);
        source.insert("before MinecraftServer/B()/throwable1", """
                            worldserver.timings.tickEntities.stopTiming(); // Spigot
        """);
        source.insert("after MinecraftServer/B()/throwable1", """
                            // Spigot Start
                            try {
        """);
        source.insert("after MinecraftServer/B()/use throwable1", """
                            } catch (Throwable t){
                                throw new RuntimeException("Error generating crash report", t);
                            }
                            // Spigot End
        """);
        source.insert("before MinecraftServer/B()/call getTracker", """
                        worldserver.timings.tracker.startTiming(); // Spigot
        """);
        source.insert("after MinecraftServer/B()/call getTracker", """
                        worldserver.timings.tracker.stopTiming(); // Spigot
        """);
        source.replace("tail MinecraftServer/B()/block [5/11]", "after MinecraftServer/B()/if [1/2]", """
                        worldserver.explosionDensityCache.clear(); // PaperSpigot - Optimize explosions
                    // } // CraftBukkit
        """);
        source.replace("MinecraftServer/B()/minus", """
                    // this.i[i][this.ticks % 100] = System.nanoTime() - j; // CraftBukkit
        """);
        source.insert("before MinecraftServer/B()/call aq", """
                SpigotTimings.connectionTimer.startTiming(); // Spigot
        """);
        source.insert("after MinecraftServer/B()/call aq", """
                SpigotTimings.connectionTimer.stopTiming(); // Spigot
        """);
        source.insert("before MinecraftServer/B()/call tick", """
                SpigotTimings.playerListTimer.startTiming(); // Spigot
        """);
        source.insert("after MinecraftServer/B()/call tick", """
                SpigotTimings.playerListTimer.stopTiming(); // Spigot
        """);
        source.insert("before MinecraftServer/B()/call size", """
                SpigotTimings.tickablesTimer.startTiming(); // Spigot
        """);
        source.insert("after MinecraftServer/B()/block [11/11]", """
                SpigotTimings.tickablesTimer.stopTiming(); // Spigot
        """);
        source.replace("before MinecraftServer/main(String[])", "head MinecraftServer/main(String[])", """
            public static void main(final OptionSet options) { // CraftBukkit - replaces main(String[] astring)
        """);
        source.insert("before MinecraftServer/main(String[])/flag", """
                    /* CraftBukkit start - Replace everything
        """);
        source.insert("after MinecraftServer/main(String[])/anonymous", """
                    */

                    DedicatedServer dedicatedserver = new DedicatedServer(options);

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
        source.replace("before MinecraftServer/D()", "head MinecraftServer/D()", """
            public void C() {
                /* CraftBukkit start - prevent abuse
        """);
        source.insert("tail MinecraftServer/D()", """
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
        source.replace("head MinecraftServer/isDebugging()", "tail MinecraftServer/isDebugging()", """
                return this.getPropertyManager().getBoolean("debug", false); // CraftBukkit - don't hardcode
        """);
        source.insert("head MinecraftServer/tabCompleteCommand(ICommandListener, String, BlockPosition)", """
                /* CraftBukkit start - Allow tab-completion of Bukkit commands
        """);
        source.insert("tail MinecraftServer/tabCompleteCommand(ICommandListener, String, BlockPosition)", """
                */
                return server.tabComplete(icommandlistener, s, blockposition); // PaperSpigot - add Location argument
                // CraftBukkit end
        """);
        source.replace("head MinecraftServer/O()", "tail MinecraftServer/O()", """
                return true; // CraftBukkit
        """);
        source.replace("head MinecraftServer/a(EnumDifficulty)", "after MinecraftServer/a(EnumDifficulty)/worldserver", """
                // CraftBukkit start
                for (int i = 0; i < this.worlds.size(); ++i) {
                    WorldServer worldserver = this.worlds.get(i);
                    // CraftBukkit end
        """);
        source.replace("before MinecraftServer/aa()/i", "before MinecraftServer/aa()/if", """
                // CraftBukkit start
                for (int i = 0; i < this.worlds.size(); ++i) {
                    WorldServer worldserver = this.worlds.get(i);
                    // CraftBukkit end
        \s\s\s\s\s\s\s\s\s\s\s\s
        """);
        source.replace("MinecraftServer/aa()/call e", """
                this.getConvertable().e(this.worlds.get(0).getDataManager().g()); // CraftBukkit
        """);
        source.replace("before MinecraftServer/a(MojangStatisticsGenerator)/j", "before MinecraftServer/a(MojangStatisticsGenerator)/worlddata", """
                    // CraftBukkit start
                    for (int j = 0; j < this.worlds.size(); ++j) {
                        WorldServer worldserver = this.worlds.get(j);
                        if (worldserver != null) {
                            // CraftBukkit end
        """);
        source.replace("head MinecraftServer/getOnlineMode()", "tail MinecraftServer/getOnlineMode()", """
                return server.getOnlineMode(); // CraftBukkit
        """);
        source.replace("head MinecraftServer/setGamemode(WorldSettings.EnumGamemode)", "after MinecraftServer/setGamemode(WorldSettings.EnumGamemode)/array_access", """
                // CraftBukkit start
                for (int i = 0; i < this.worlds.size(); ++i) {
                    getServer().worlds.get(i).getWorldData().setGameType(worldsettings_enumgamemode);
        """);
        source.insert("before MinecraftServer/aq()", """
            // Spigot Start
            public ServerConnection getServerConnection()
            {
                return this.q;
            }
            // Spigot End
        """);
        source.replace("head MinecraftServer/aq()", "tail MinecraftServer/aq()", """
                return this.q == null ? this.q = new ServerConnection(this) : this.q; // Spigot
        """);
        source.replace("head MinecraftServer/getWorld()", "tail MinecraftServer/getWorld()", """
                return this.worlds.get(0); // CraftBukkit
        """);
        source.replace("before MinecraftServer/a(UUID)/j", "after MinecraftServer/a(UUID)/worldserver", """
                // CraftBukkit start
                for (int j = 0; j < worlds.size(); ++j) {
                    WorldServer worldserver = worlds.get(j);
                    // CraftBukkit end
        """);
        source.replace("head MinecraftServer/getSendCommandFeedback()", "tail MinecraftServer/getSendCommandFeedback()", """
                return getServer().worlds.get(0).getGameRules().getBoolean("sendCommandFeedback");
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
    }
}
