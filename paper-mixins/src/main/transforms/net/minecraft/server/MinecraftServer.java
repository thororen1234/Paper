package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class MinecraftServer implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("MinecraftServer/use TickTask", """
        public abstract class MinecraftServer extends ReentrantBlockableEventLoop<TickTask> implements CommandSource, ServerInfo, ChunkIOErrorReporter, ca.spottedleaf.moonrise.patches.chunk_system.server.ChunkSystemMinecraftServer { // Paper - rewrite chunk system
            private static MinecraftServer SERVER; // Paper
        """);
        source.insert("before MinecraftServer/VANILLA_BRAND", """
            public static final net.kyori.adventure.text.logger.slf4j.ComponentLogger COMPONENT_LOGGER = net.kyori.adventure.text.logger.slf4j.ComponentLogger.logger(LOGGER.getName()); // Paper
        """);
        source.replace("MinecraftServer/divide", """
            private static final long OVERLOADED_THRESHOLD_NANOS = 30L * TimeUtil.NANOSECONDS_PER_SECOND / 20L; // CraftBukkit
        """);
        if (source.version().equals("26.3")) {
            source.insert("before MinecraftServer/call newArrayList", """
                public final io.papermc.paper.world.MapDataCache mapDataCache = new io.papermc.paper.world.MapDataCache(this); // Paper - Unload unused map data
            """);
        } else {
            source.insert("before MinecraftServer/tickables", """
                public final io.papermc.paper.world.MapDataCache mapDataCache = new io.papermc.paper.world.MapDataCache(this); // Paper - Unload unused map data
            """);
        }
        source.replace("MinecraftServer/gameRules", "    // Paper - per-level GameRules\n");
        source.replace("MinecraftServer/levelLoadListener", "    // Paper - per world load listener - moved LevelLoadListener to ServerLevel\n");
        source.insert("before MinecraftServer/stopped", """
            public volatile boolean hasStarted = false; // Paper
            private volatile boolean isRestarting = false; // Paper - flag to signify we're attempting to restart
        """);
        source.replace("MinecraftServer/motd", "    private net.kyori.adventure.text.Component motd; // Paper - Adventure\n");
        source.replace("MinecraftServer/weatherData", "    // Paper - per-level WeatherData\n");
        source.replace("MinecraftServer/scheduledEvents", "    // Paper - per-level scheduledEvents\n");
        source.insert("before MinecraftServer/spin(Function<Thread, S>)/serverReference", """
                ca.spottedleaf.dataconverter.minecraft.datatypes.MCTypeRegistry.init(); // Paper - rewrite data converter system
        """);
        source.replace("MinecraftServer/spin(Function<Thread, S>)/call get", """
                Thread thread = new ca.spottedleaf.moonrise.common.util.TickThread(() -> serverReference.get().runServer(), "Server thread");
        """);
        source.insert("before MinecraftServer/spin(Function<Thread, S>)/call getRuntime", """
                thread.setPriority(Thread.NORM_PRIORITY + 2); // Paper - Perf: Boost priority
        """);
        if (source.version().equals("26.3")) {
            source.insert("before MinecraftServer/<init>(Thread, LevelStorageSource.LevelStorageAccess, PackRepository, WorldStem, Optional<GameRules>, Proxy, DataFixer, Services, LevelLoadListener, boolean, NotificationManager)", """
                // CraftBukkit start
                public final WorldLoader.DataLoadContext worldLoaderContext;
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
                // Spigot end
                public volatile boolean hasFullyShutdown; // Paper - Improved watchdog support
                public volatile boolean abnormalExit; // Paper - Improved watchdog support
                public volatile Thread shutdownThread; // Paper - Improved watchdog support
                public final io.papermc.paper.configuration.PaperConfigurations paperConfigurations; // Paper - add paper configuration files
                public boolean isIteratingOverLevels = false; // Paper - Throw exception on world create while being ticked
                private final Set<String> pluginsBlockingSleep = new java.util.HashSet<>(); // Paper - API to allow/disallow tick sleeping
                public static final long SERVER_INIT = System.nanoTime(); // Paper - Lag compensation
                // Paper start - improve tick loop
                public final ca.spottedleaf.common.time.TickData tickTimes1s  = new ca.spottedleaf.common.time.TickData(java.util.concurrent.TimeUnit.SECONDS.toNanos(1L));
                public final ca.spottedleaf.common.time.TickData tickTimes5s  = new ca.spottedleaf.common.time.TickData(java.util.concurrent.TimeUnit.SECONDS.toNanos(5L));
                public final ca.spottedleaf.common.time.TickData tickTimes10s = new ca.spottedleaf.common.time.TickData(java.util.concurrent.TimeUnit.SECONDS.toNanos(10L));
                public final ca.spottedleaf.common.time.TickData tickTimes15s = new ca.spottedleaf.common.time.TickData(java.util.concurrent.TimeUnit.SECONDS.toNanos(15L));
                public final ca.spottedleaf.common.time.TickData tickTimes1m  = new ca.spottedleaf.common.time.TickData(java.util.concurrent.TimeUnit.MINUTES.toNanos(1L));
                public final ca.spottedleaf.common.time.TickData tickTimes5m  = new ca.spottedleaf.common.time.TickData(java.util.concurrent.TimeUnit.MINUTES.toNanos(5L));
                public final ca.spottedleaf.common.time.TickData tickTimes15m = new ca.spottedleaf.common.time.TickData(java.util.concurrent.TimeUnit.MINUTES.toNanos(15L));

                private final ca.spottedleaf.common.time.Schedule tickSchedule = new ca.spottedleaf.common.time.Schedule(0L);

                private long lastTickStart;
                private long currentTickStart;
                private long scheduledTickStart;
                private long taskExecutionTime;
                /**
                 * The tickCount field is not incremented exactly where and when we want for our
                 * usage here.
                 * <p></p>
                 * There are two problems we need to fix:
                 * <ol>
                 *     <li>The tickCount field is not incremented when paused through integrated server.</li>
                 *     <li>The tickCount field is incremented after draining tasks (during server tick).</li>
                 * </ol>
                 * Our goal with the tick count here is to prevent executing tasks scheduled after the start
                 * of the current tick, which is marked by the task draining.
                 *
                 * @see #runAllTasksAtTickStart
                 */
                private final java.util.concurrent.atomic.AtomicInteger tickTaskTickCount = new java.util.concurrent.atomic.AtomicInteger();
                private final Object statsLock = new Object();
                private double @Nullable [] tps;
                private ca.spottedleaf.common.time.TickData.@Nullable MSPTData msptData5s;

                private void addTickTime(final ca.spottedleaf.common.time.TickTime time) {
                    synchronized (this.statsLock) {
                        this.tickTimes1s.addDataFrom(time);
                        this.tickTimes5s.addDataFrom(time);
                        this.tickTimes10s.addDataFrom(time);
                        this.tickTimes15s.addDataFrom(time);
                        this.tickTimes1m.addDataFrom(time);
                        this.tickTimes5m.addDataFrom(time);
                        this.tickTimes15m.addDataFrom(time);
                        this.clearTickTimeStatistics();
                    }
                }

                private void clearTickTimeStatistics() {
                    this.msptData5s = null;
                    this.tps = null;
                }

                private static double getTPS(final ca.spottedleaf.common.time.TickData tickData, final long tickInterval) {
                    final Double avg = tickData.getTPSAverage(null, tickInterval);
                    if (avg == null) {
                        return 1.0E9 / (double)tickInterval;
                    }

                    return avg;
                }

                public double[] getTPS() {
                    synchronized (this.statsLock) {
                        double @Nullable [] tps = this.tps;
                        if (tps == null) {
                            tps = this.computeTPS();
                            this.tps = tps;
                        }
                        return tps.clone();
                    }
                }

                public ca.spottedleaf.common.time.TickData.@Nullable MSPTData getMSPTData5s() {
                    synchronized (this.statsLock) {
                        if (this.msptData5s == null) {
                            this.msptData5s = this.tickTimes5s.getMSPTData(null, this.tickRateManager().nanosecondsPerTick());
                        }
                        return this.msptData5s;
                    }
                }

                public double[] computeTPS() {
                    final long interval = this.tickRateManager().nanosecondsPerTick();
                    return new double[] {
                        getTPS(this.tickTimes1m, interval),
                        getTPS(this.tickTimes5m, interval),
                        getTPS(this.tickTimes15m, interval)
                    };
                }
                // Paper end - improve tick loop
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

                @Override
                public final void moonrise$issueEmergencySave() {
                    LOGGER.warn("Performing emergency save...");
                    LOGGER.info("Saving all players...");
                    this.getPlayerList().saveAll();
                    LOGGER.info("Saved all players");
                    LOGGER.info("Saving all worlds...");
                    for (final ServerLevel world : this.getAllLevels()) {
                        LOGGER.info("Saving chunks in world '" + ca.spottedleaf.moonrise.common.util.WorldUtil.getWorldName(world) + "'...");
                        ((ca.spottedleaf.moonrise.patches.chunk_system.level.ChunkSystemServerLevel)world).moonrise$issueEmergencySave();
                        LOGGER.info("Saved chunks in world '" + ca.spottedleaf.moonrise.common.util.WorldUtil.getWorldName(world) + "'...");
                    }
                    LOGGER.info("Saved all worlds");
                    LOGGER.warn("Performed emergency save");
                }
                // Paper end - rewrite chunk system

            """);
            source.insert("before MinecraftServer/<init>(Thread, LevelStorageSource.LevelStorageAccess, PackRepository, WorldStem, Optional<GameRules>, Proxy, DataFixer, Services, LevelLoadListener, boolean, NotificationManager)/serverThread", """
                    // CraftBukkit start
                    joptsimple.OptionSet options,
                    WorldLoader.DataLoadContext worldLoaderContext,
                    // CraftBukkit end
            """);
            source.insert("before MinecraftServer/<init>(Thread, LevelStorageSource.LevelStorageAccess, PackRepository, WorldStem, Optional<GameRules>, Proxy, DataFixer, Services, LevelLoadListener, boolean, NotificationManager)/call registries", """
                    SERVER = this; // Paper - better singleton
            """);
            source.replace("MinecraftServer/<init>(Thread, LevelStorageSource.LevelStorageAccess, PackRepository, WorldStem, Optional<GameRules>, Proxy, DataFixer, Services, LevelLoadListener, boolean, NotificationManager)/call containsKey", """
                    if (false && !this.registries.compositeAccess().lookupOrThrow(Registries.LEVEL_STEM).containsKey(LevelStem.OVERWORLD)) { // CraftBukkit - initialised later
            """);
            source.replace("MinecraftServer/<init>(Thread, LevelStorageSource.LevelStorageAccess, PackRepository, WorldStem, Optional<GameRules>, Proxy, DataFixer, Services, LevelLoadListener, boolean, NotificationManager)/call getLevelPath", """
                    this.savedDataStorage = new SavedDataStorage(storageSource.getLevelPath(LevelResource.ROOT).resolve(LevelResource.DATA.id()), fixerUpper, this.registries.compositeAccess()); // Paper - save in level storage
            """);
            source.replace("MinecraftServer/<init>(Thread, LevelStorageSource.LevelStorageAccess, PackRepository, WorldStem, Optional<GameRules>, Proxy, DataFixer, Services, LevelLoadListener, boolean, NotificationManager)/call set", """
                    // this.savedDataStorage.set(WorldGenSettings.TYPE, this.worldGenSettings); // Paper - save in level storage
            """);
            source.replace("MinecraftServer/<init>(Thread, LevelStorageSource.LevelStorageAccess, PackRepository, WorldStem, Optional<GameRules>, Proxy, DataFixer, Services, LevelLoadListener, boolean, NotificationManager)/new ServerConnectionListener", """
                    // this.connection = new ServerConnectionListener(this); // Spigot
            """);
            source.replace("MinecraftServer/<init>(Thread, LevelStorageSource.LevelStorageAccess, PackRepository, WorldStem, Optional<GameRules>, Proxy, DataFixer, Services, LevelLoadListener, boolean, NotificationManager)/use levelLoadListener", """
                    // Paper - per-level load listener - move LevelLoadListener to ServerLevel
            """);
            source.replace("before MinecraftServer/<init>(Thread, LevelStorageSource.LevelStorageAccess, PackRepository, WorldStem, Optional<GameRules>, Proxy, DataFixer, Services, LevelLoadListener, boolean, NotificationManager)/use WeatherData", "after MinecraftServer/<init>(Thread, LevelStorageSource.LevelStorageAccess, PackRepository, WorldStem, Optional<GameRules>, Proxy, DataFixer, Services, LevelLoadListener, boolean, NotificationManager)/call setAll", """
                    // Paper - per-level WeatherData
                    // Paper - per-level GameRules
            """);
            source.replace("MinecraftServer/<init>(Thread, LevelStorageSource.LevelStorageAccess, PackRepository, WorldStem, Optional<GameRules>, Proxy, DataFixer, Services, LevelLoadListener, boolean, NotificationManager)/use TimerQueue", """
                    // Paper - per-level scheduledEvents
                    // CraftBukkit start
                    this.options = options;
                    this.worldLoaderContext = worldLoaderContext;
                    io.papermc.paper.log.LogManagerShutdownThread.unhook(); // Paper - Improved watchdog support
                    Runtime.getRuntime().addShutdownHook(new org.bukkit.craftbukkit.util.ServerShutdownThread(this));
                    // CraftBukkit end
                    this.paperConfigurations = services.paper().configurations(); // Paper - add paper configuration files
            """);
        } else {
            source.insert("before MinecraftServer/<init>(Thread, LevelStorageSource.LevelStorageAccess, PackRepository, WorldStem, Optional<GameRules>, Proxy, DataFixer, Services, LevelLoadListener, boolean, NotificationManager, long)", """
                // CraftBukkit start
                public final WorldLoader.DataLoadContext worldLoaderContext;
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
                // Spigot end
                public volatile boolean hasFullyShutdown; // Paper - Improved watchdog support
                public volatile boolean abnormalExit; // Paper - Improved watchdog support
                public volatile Thread shutdownThread; // Paper - Improved watchdog support
                public final io.papermc.paper.configuration.PaperConfigurations paperConfigurations; // Paper - add paper configuration files
                public boolean isIteratingOverLevels = false; // Paper - Throw exception on world create while being ticked
                private final Set<String> pluginsBlockingSleep = new java.util.HashSet<>(); // Paper - API to allow/disallow tick sleeping
                public static final long SERVER_INIT = System.nanoTime(); // Paper - Lag compensation
                // Paper start - improve tick loop
                public final ca.spottedleaf.common.time.TickData tickTimes1s  = new ca.spottedleaf.common.time.TickData(java.util.concurrent.TimeUnit.SECONDS.toNanos(1L));
                public final ca.spottedleaf.common.time.TickData tickTimes5s  = new ca.spottedleaf.common.time.TickData(java.util.concurrent.TimeUnit.SECONDS.toNanos(5L));
                public final ca.spottedleaf.common.time.TickData tickTimes10s = new ca.spottedleaf.common.time.TickData(java.util.concurrent.TimeUnit.SECONDS.toNanos(10L));
                public final ca.spottedleaf.common.time.TickData tickTimes15s = new ca.spottedleaf.common.time.TickData(java.util.concurrent.TimeUnit.SECONDS.toNanos(15L));
                public final ca.spottedleaf.common.time.TickData tickTimes1m  = new ca.spottedleaf.common.time.TickData(java.util.concurrent.TimeUnit.MINUTES.toNanos(1L));
                public final ca.spottedleaf.common.time.TickData tickTimes5m  = new ca.spottedleaf.common.time.TickData(java.util.concurrent.TimeUnit.MINUTES.toNanos(5L));
                public final ca.spottedleaf.common.time.TickData tickTimes15m = new ca.spottedleaf.common.time.TickData(java.util.concurrent.TimeUnit.MINUTES.toNanos(15L));

                private final ca.spottedleaf.common.time.Schedule tickSchedule = new ca.spottedleaf.common.time.Schedule(0L);

                private long lastTickStart;
                private long currentTickStart;
                private long scheduledTickStart;
                private long taskExecutionTime;
                /**
                 * The tickCount field is not incremented exactly where and when we want for our
                 * usage here.
                 * <p></p>
                 * There are two problems we need to fix:
                 * <ol>
                 *     <li>The tickCount field is not incremented when paused through integrated server.</li>
                 *     <li>The tickCount field is incremented after draining tasks (during server tick).</li>
                 * </ol>
                 * Our goal with the tick count here is to prevent executing tasks scheduled after the start
                 * of the current tick, which is marked by the task draining.
                 *
                 * @see #runAllTasksAtTickStart
                 */
                private final java.util.concurrent.atomic.AtomicInteger tickTaskTickCount = new java.util.concurrent.atomic.AtomicInteger();
                private final Object statsLock = new Object();
                private double @Nullable [] tps;
                private ca.spottedleaf.common.time.TickData.@Nullable MSPTData msptData5s;

                private void addTickTime(final ca.spottedleaf.common.time.TickTime time) {
                    synchronized (this.statsLock) {
                        this.tickTimes1s.addDataFrom(time);
                        this.tickTimes5s.addDataFrom(time);
                        this.tickTimes10s.addDataFrom(time);
                        this.tickTimes15s.addDataFrom(time);
                        this.tickTimes1m.addDataFrom(time);
                        this.tickTimes5m.addDataFrom(time);
                        this.tickTimes15m.addDataFrom(time);
                        this.clearTickTimeStatistics();
                    }
                }

                private void clearTickTimeStatistics() {
                    this.msptData5s = null;
                    this.tps = null;
                }

                private static double getTPS(final ca.spottedleaf.common.time.TickData tickData, final long tickInterval) {
                    final Double avg = tickData.getTPSAverage(null, tickInterval);
                    if (avg == null) {
                        return 1.0E9 / (double)tickInterval;
                    }

                    return avg;
                }

                public double[] getTPS() {
                    synchronized (this.statsLock) {
                        double @Nullable [] tps = this.tps;
                        if (tps == null) {
                            tps = this.computeTPS();
                            this.tps = tps;
                        }
                        return tps.clone();
                    }
                }

                public ca.spottedleaf.common.time.TickData.@Nullable MSPTData getMSPTData5s() {
                    synchronized (this.statsLock) {
                        if (this.msptData5s == null) {
                            this.msptData5s = this.tickTimes5s.getMSPTData(null, this.tickRateManager().nanosecondsPerTick());
                        }
                        return this.msptData5s;
                    }
                }

                public double[] computeTPS() {
                    final long interval = this.tickRateManager().nanosecondsPerTick();
                    return new double[] {
                        getTPS(this.tickTimes1m, interval),
                        getTPS(this.tickTimes5m, interval),
                        getTPS(this.tickTimes15m, interval)
                    };
                }
                // Paper end - improve tick loop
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

                @Override
                public final void moonrise$issueEmergencySave() {
                    LOGGER.warn("Performing emergency save...");
                    LOGGER.info("Saving all players...");
                    this.getPlayerList().saveAll();
                    LOGGER.info("Saved all players");
                    LOGGER.info("Saving all worlds...");
                    for (final ServerLevel world : this.getAllLevels()) {
                        LOGGER.info("Saving chunks in world '" + ca.spottedleaf.moonrise.common.util.WorldUtil.getWorldName(world) + "'...");
                        ((ca.spottedleaf.moonrise.patches.chunk_system.level.ChunkSystemServerLevel)world).moonrise$issueEmergencySave();
                        LOGGER.info("Saved chunks in world '" + ca.spottedleaf.moonrise.common.util.WorldUtil.getWorldName(world) + "'...");
                    }
                    LOGGER.info("Saved all worlds");
                    LOGGER.warn("Performed emergency save");
                }
                // Paper end - rewrite chunk system

            """);
            source.insert("before MinecraftServer/<init>(Thread, LevelStorageSource.LevelStorageAccess, PackRepository, WorldStem, Optional<GameRules>, Proxy, DataFixer, Services, LevelLoadListener, boolean, NotificationManager, long)/serverThread", """
                    // CraftBukkit start
                    joptsimple.OptionSet options,
                    WorldLoader.DataLoadContext worldLoaderContext,
                    // CraftBukkit end
            """);
            source.insert("before MinecraftServer/<init>(Thread, LevelStorageSource.LevelStorageAccess, PackRepository, WorldStem, Optional<GameRules>, Proxy, DataFixer, Services, LevelLoadListener, boolean, NotificationManager, long)/call registries", """
                    SERVER = this; // Paper - better singleton
            """);
            source.replace("MinecraftServer/<init>(Thread, LevelStorageSource.LevelStorageAccess, PackRepository, WorldStem, Optional<GameRules>, Proxy, DataFixer, Services, LevelLoadListener, boolean, NotificationManager, long)/call containsKey", """
                    if (false && !this.registries.compositeAccess().lookupOrThrow(Registries.LEVEL_STEM).containsKey(LevelStem.OVERWORLD)) { // CraftBukkit - initialised later
            """);
            source.replace("MinecraftServer/<init>(Thread, LevelStorageSource.LevelStorageAccess, PackRepository, WorldStem, Optional<GameRules>, Proxy, DataFixer, Services, LevelLoadListener, boolean, NotificationManager, long)/call getLevelPath", """
                    this.savedDataStorage = new SavedDataStorage(storageSource.getLevelPath(LevelResource.ROOT).resolve(LevelResource.DATA.id()), fixerUpper, this.registries.compositeAccess()); // Paper - save in level storage
            """);
            source.replace("MinecraftServer/<init>(Thread, LevelStorageSource.LevelStorageAccess, PackRepository, WorldStem, Optional<GameRules>, Proxy, DataFixer, Services, LevelLoadListener, boolean, NotificationManager, long)/call set", """
                    // this.savedDataStorage.set(WorldGenSettings.TYPE, this.worldGenSettings); // Paper - save in level storage
            """);
            source.replace("MinecraftServer/<init>(Thread, LevelStorageSource.LevelStorageAccess, PackRepository, WorldStem, Optional<GameRules>, Proxy, DataFixer, Services, LevelLoadListener, boolean, NotificationManager, long)/new ServerConnectionListener", """
                    // this.connection = new ServerConnectionListener(this); // Spigot
            """);
            source.replace("MinecraftServer/<init>(Thread, LevelStorageSource.LevelStorageAccess, PackRepository, WorldStem, Optional<GameRules>, Proxy, DataFixer, Services, LevelLoadListener, boolean, NotificationManager, long)/use levelLoadListener", """
                    // Paper - per-level load listener - move LevelLoadListener to ServerLevel
            """);
            source.replace("before MinecraftServer/<init>(Thread, LevelStorageSource.LevelStorageAccess, PackRepository, WorldStem, Optional<GameRules>, Proxy, DataFixer, Services, LevelLoadListener, boolean, NotificationManager, long)/use WeatherData", "after MinecraftServer/<init>(Thread, LevelStorageSource.LevelStorageAccess, PackRepository, WorldStem, Optional<GameRules>, Proxy, DataFixer, Services, LevelLoadListener, boolean, NotificationManager, long)/call setAll", """
                    // Paper - per-level WeatherData
                    // Paper - per-level GameRules
            """);
            source.replace("MinecraftServer/<init>(Thread, LevelStorageSource.LevelStorageAccess, PackRepository, WorldStem, Optional<GameRules>, Proxy, DataFixer, Services, LevelLoadListener, boolean, NotificationManager, long)/use TimerQueue", """
                    // Paper - per-level scheduledEvents
                    // CraftBukkit start
                    this.options = options;
                    this.worldLoaderContext = worldLoaderContext;
                    io.papermc.paper.log.LogManagerShutdownThread.unhook(); // Paper - Improved watchdog support
                    Runtime.getRuntime().addShutdownHook(new org.bukkit.craftbukkit.util.ServerShutdownThread(this));
                    // CraftBukkit end
                    this.paperConfigurations = services.paper().configurations(); // Paper - add paper configuration files
            """);
        }
        source.replace("MinecraftServer/loadLevel()/modifiers", "    protected void loadLevel(final String levelId) { // CraftBukkit\n");
        source.replace("before MinecraftServer/loadLevel()/call setModdedInfo", "after MinecraftServer/loadLevel()/call prepareLevels", """
                // Paper start - rework world loading process
                io.papermc.paper.world.PaperWorldLoader loader = io.papermc.paper.world.PaperWorldLoader.create(this, levelId);
                loader.loadInitialWorlds();
                // Paper end - rework world loading process
        """);
        if (source.version().equals("26.3")) {
            source.insert("before MinecraftServer/forceDifficulty()", """
                // Paper start - rework world loading process
                protected void initPostWorld() {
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
                    // Paper end - Configurable player collision; Handle collideRule team for player collision toggle
                    this.server.enablePlugins(org.bukkit.plugin.PluginLoadOrder.POSTWORLD);
                    this.server.spark.registerCommandBeforePlugins(this.server); // Paper - spark
                    this.server.spark.enableAfterPlugins(this.server); // Paper - spark
                    io.papermc.paper.command.brigadier.PaperCommands.INSTANCE.setValid(); // Paper - reset invalid state for event fire below
                    io.papermc.paper.plugin.lifecycle.event.LifecycleEventRunner.INSTANCE.callReloadableRegistrarEvent(io.papermc.paper.plugin.lifecycle.event.types.LifecycleEvents.COMMANDS, io.papermc.paper.command.brigadier.PaperCommands.INSTANCE, org.bukkit.plugin.Plugin.class, io.papermc.paper.plugin.lifecycle.event.registrar.ReloadableRegistrarEvent.Cause.INITIAL); // Paper - call commands event for regular plugins
                    this.server.getCommandMap().registerServerAliases(); // Paper - relocate initial CommandMap#registerServerAliases() call
                    ((org.bukkit.craftbukkit.help.SimpleHelpMap) this.server.getHelpMap()).initializeCommands();
                    this.server.getPluginManager().callEvent(new org.bukkit.event.server.ServerLoadEvent(org.bukkit.event.server.ServerLoadEvent.LoadType.STARTUP));
                    this.connection.acceptConnections();
                }
                // Paper end - rework world loading process

            """);
        } else {
            source.insert("before MinecraftServer/forceDifficulty()", """
                // Paper start - rework world loading process
                protected void initPostWorld() {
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
                    // Paper end - Configurable player collision; Handle collideRule team for player collision toggle
                    this.server.enablePlugins(org.bukkit.plugin.PluginLoadOrder.POSTWORLD);
                    this.server.spark.registerCommandBeforePlugins(this.server); // Paper - spark
                    this.server.spark.enableAfterPlugins(this.server); // Paper - spark
                    io.papermc.paper.command.brigadier.PaperCommands.INSTANCE.setValid(); // Paper - reset invalid state for event fire below
                    io.papermc.paper.plugin.lifecycle.event.LifecycleEventRunner.INSTANCE.callReloadableRegistrarEvent(io.papermc.paper.plugin.lifecycle.event.types.LifecycleEvents.COMMANDS, io.papermc.paper.command.brigadier.PaperCommands.INSTANCE, org.bukkit.plugin.Plugin.class, io.papermc.paper.plugin.lifecycle.event.registrar.ReloadableRegistrarEvent.Cause.INITIAL); // Paper - call commands event for regular plugins
                    this.server.getCommandMap().registerServerAliases(); // Paper - relocate initial CommandMap#registerServerAliases() call
                    ((org.bukkit.craftbukkit.help.SimpleHelpMap) this.server.getHelpMap()).initializeCommands();
                    this.server.getPluginManager().callEvent(new org.bukkit.event.server.ServerLoadEvent(org.bukkit.event.server.ServerLoadEvent.LoadType.STARTUP));
                    if (this.consoleCommandView != null) this.consoleCommandView.build(); // Paper - Console command view
                    this.connection.acceptConnections();
                }
                // Paper end - rework world loading process

            """);
        }
        source.replace("before MinecraftServer/createLevels()", "after MinecraftServer/createLevels()/call options", """
            // Paper start - rework world loading process
            public void createLevel(
                LevelStem levelStem,
                io.papermc.paper.world.PaperWorldLoader.WorldLoadingInfoAndData loading,
                net.minecraft.world.level.storage.LevelDataAndDimensions.WorldDataAndGenSettings worldDataAndGenSettings
            ) {
                final WorldOptions worldOptions = worldDataAndGenSettings.genSettings().options();
                final ResourceKey<Level> dimensionKey = loading.info().dimensionKey();
                final SavedDataStorage savedDataStorage = new SavedDataStorage(this.storageSource.getDimensionPath(dimensionKey).resolve(LevelResource.DATA.id()), this.getFixerUpper(), this.registryAccess());
                savedDataStorage.set(WorldGenSettings.TYPE, new WorldGenSettings(worldDataAndGenSettings.genSettings().options(), worldDataAndGenSettings.genSettings().dimensions()));
        """);
        source.replace("MinecraftServer/createLevels()/new CatSpawner", """
                    new PhantomSpawner(), new PatrolSpawner(), new CatSpawner(), new VillageSiege(), new WanderingTraderSpawner(savedDataStorage) // Paper - save to world data
        """);
        source.replace("before MinecraftServer/createLevels()/overworldData", "after MinecraftServer/createLevels()/use overworldData", """
                final org.bukkit.generator.ChunkGenerator chunkGenerator = this.server.getGenerator(loading.data().bukkitName());
                org.bukkit.generator.BiomeProvider biomeProvider = this.server.getBiomeProvider(loading.data().bukkitName());
                final org.bukkit.generator.WorldInfo worldInfo = new org.bukkit.craftbukkit.generator.CraftWorldInfo(
                    loading.data().bukkitName(),
                    org.bukkit.craftbukkit.util.CraftNamespacedKey.fromMinecraft(loading.info().dimensionKey().identifier()),
                    worldDataAndGenSettings.genSettings().options().seed(),
                    worldDataAndGenSettings.data().enabledFeatures(),
                    loading.info().environment(),
                    levelStem.type().value(),
                    levelStem.generator(),
                    this.registryAccess(),
                    loading.data().uuid()
        """);
        if (source.version().equals("26.3")) {
            source.replace("MinecraftServer/createLevels()/call put [1/2]", """
                    if (biomeProvider == null && chunkGenerator != null) {
                        biomeProvider = chunkGenerator.getDefaultBiomeProvider(worldInfo);
                    }
                    ServerLevel serverLevel;
                    if (loading.info().stemKey() == LevelStem.OVERWORLD) {
                        serverLevel = new ServerLevel(
                            this,
                            this.executor,
                            this.storageSource,
                            worldDataAndGenSettings.genSettings(),
                            dimensionKey,
                            levelStem,
                            worldDataAndGenSettings.data().isDebugWorld(),
                            biomeZoomSeed,
                            overworldCustomSpawners,
                            true,
                            loading.info().stemKey(),
                            loading.info().environment(),
                            chunkGenerator,
                            biomeProvider,
                            savedDataStorage,
                            loading.data()
                        );
                        this.worldData = worldDataAndGenSettings.data();
                        this.worldData.setGameType(((net.minecraft.server.dedicated.DedicatedServer) this).getProperties().gameMode.get()); // From DedicatedServer.init
            """);
            source.insert("before MinecraftServer/createLevels()/call isInitialized", """
                        this.server.scoreboardManager = new org.bukkit.craftbukkit.scoreboard.CraftScoreboardManager(this, serverLevel.getScoreboard());
                    } else {
                        final List<CustomSpawner> spawners;
                        if (io.papermc.paper.configuration.GlobalConfiguration.get().misc.useDimensionTypeForCustomSpawners && levelStem.type().is(net.minecraft.world.level.dimension.BuiltinDimensionTypes.OVERWORLD)) {
                            spawners = overworldCustomSpawners;
                        } else {
                            spawners = Collections.emptyList();
                        }
                        serverLevel = new ServerLevel(
                            this,
                            this.executor,
                            this.storageSource,
                            worldDataAndGenSettings.genSettings(),
                            dimensionKey,
                            levelStem,
                            this.worldData.isDebugWorld(),
                            biomeZoomSeed,
                            spawners,
                            true,
                            loading.info().stemKey(),
                            loading.info().environment(),
                            chunkGenerator,
                            biomeProvider,
                            savedDataStorage,
                            loading.data()
                        );
                    }
                    this.addLevel(serverLevel);
                    this.initWorld(serverLevel, null);
                }
                public void initWorld(ServerLevel overworld, org.bukkit.@Nullable WorldCreator worldCreator) {
                    final net.minecraft.world.level.storage.ServerLevelData levelData = overworld.serverLevelData;
                    final WorldOptions worldOptions = overworld.worldGenSettings.options();
                    final boolean isDebug = this.worldData.isDebugWorld();
                    if (overworld.generator != null) {
                        overworld.getWorld().getPopulators().addAll(overworld.generator.getDefaultPopulators(overworld.getWorld()));
                    }
                    overworld.getWorldBorder().world = overworld;
                    overworld.getWorldBorder().setAbsoluteMaxSize(this.getAbsoluteMaxWorldSize());
                    this.getPlayerList().addWorldborderListener(overworld);
                    this.server.getPluginManager().callEvent(new org.bukkit.event.world.WorldInitEvent(overworld.getWorld()));
                // Paper end - rework world loading process
            """);
        } else {
            source.replace("MinecraftServer/createLevels()/call put [1/2]", """
                    if (biomeProvider == null && chunkGenerator != null) {
                        biomeProvider = chunkGenerator.getDefaultBiomeProvider(worldInfo);
                    }
                    ServerLevel serverLevel;
                    if (loading.info().stemKey() == LevelStem.OVERWORLD) {
                        serverLevel = new ServerLevel(
                            this,
                            this.executor,
                            this.storageSource,
                            worldDataAndGenSettings.genSettings(),
                            dimensionKey,
                            levelStem,
                            overworldCustomSpawners,
                            true,
                            loading.info().stemKey(),
                            loading.info().environment(),
                            chunkGenerator,
                            biomeProvider,
                            savedDataStorage,
                            loading.data()
                        );
                        this.worldData = worldDataAndGenSettings.data();
                        this.worldData.setGameType(((net.minecraft.server.dedicated.DedicatedServer) this).getProperties().gameMode.get()); // From DedicatedServer.init
            """);
            source.insert("before MinecraftServer/createLevels()/call isInitialized", """
                        this.server.scoreboardManager = new org.bukkit.craftbukkit.scoreboard.CraftScoreboardManager(this, serverLevel.getScoreboard());
                    } else {
                        final List<CustomSpawner> spawners;
                        if (io.papermc.paper.configuration.GlobalConfiguration.get().misc.useDimensionTypeForCustomSpawners && levelStem.type().is(net.minecraft.world.level.dimension.BuiltinDimensionTypes.OVERWORLD)) {
                            spawners = overworldCustomSpawners;
                        } else {
                            spawners = Collections.emptyList();
                        }
                        serverLevel = new ServerLevel(
                            this,
                            this.executor,
                            this.storageSource,
                            worldDataAndGenSettings.genSettings(),
                            dimensionKey,
                            levelStem,
                            spawners,
                            true,
                            loading.info().stemKey(),
                            loading.info().environment(),
                            chunkGenerator,
                            biomeProvider,
                            savedDataStorage,
                            loading.data()
                        );
                    }
                    this.addLevel(serverLevel);
                    this.initWorld(serverLevel, null);
                }
                public void initWorld(ServerLevel overworld, org.bukkit.@Nullable WorldCreator worldCreator) {
                    final net.minecraft.world.level.storage.ServerLevelData levelData = overworld.serverLevelData;
                    final WorldOptions worldOptions = overworld.worldGenSettings.options();
                    final boolean isDebug = this.worldData.isDebugWorld();
                    if (overworld.generator != null) {
                        overworld.getWorld().getPopulators().addAll(overworld.generator.getDefaultPopulators(overworld.getWorld()));
                    }
                    overworld.getWorldBorder().world = overworld;
                    overworld.getWorldBorder().setAbsoluteMaxSize(this.getAbsoluteMaxWorldSize());
                    this.getPlayerList().addWorldborderListener(overworld);
                    this.server.getPluginManager().callEvent(new org.bukkit.event.world.WorldInitEvent(overworld.getWorld()));
                // Paper end - rework world loading process
            """);
        }
        source.replace("MinecraftServer/createLevels()/call setInitialSpawn", """
                        // Paper start - Allow direct setting spawn location
                        if (worldCreator != null && worldCreator.forcedSpawnPosition() != null) {
                            levelData.setSpawn(LevelData.RespawnData.of(overworld.dimension(),
                                io.papermc.paper.util.MCUtil.toBlockPos(worldCreator.forcedSpawnPosition()),
                                Objects.requireNonNullElse(worldCreator.forcedSpawnYaw(), LevelData.RespawnData.DEFAULT.yaw()),
                                Objects.requireNonNullElse(worldCreator.forcedSpawnPitch(), LevelData.RespawnData.DEFAULT.pitch())
                            ));
                        } else {
                            setInitialSpawn(overworld, levelData, worldOptions.generateBonusChest(), isDebug, overworld.levelLoadListener); // Paper - per world level load listener
                        }
                        // Paper end - Allow direct setting spawn location
        """);
        source.replace("MinecraftServer/createLevels()/call setupDebugLevel", """
                            this.setupDebugLevel(this.worldData, overworld); // Paper - per-level GameRules
        """);
        source.replace("before MinecraftServer/createLevels()/call pos", "after MinecraftServer/createLevels()/enhanced_for_loop", """
                overworld.levelLoadListener.updateFocus(focusPos.dimension(), ChunkPos.containing(focusPos.pos())); // Paper - per world load listener
        """);
        source.insert("before MinecraftServer/setInitialSpawn(ServerLevel, ServerLevelData, boolean, boolean, LevelLoadListener)/call getOrigin", """
                    // CraftBukkit start
                    if (level.generator != null) {
                        java.util.Random rand = new java.util.Random(level.getSeed());
                        org.bukkit.Location spawn = level.generator.getFixedSpawnLocation(level.getWorld(), rand);

                        if (spawn != null && spawn.getWorld() != null) {
                            if (spawn.getWorld() != level.getWorld()) {
                                throw new IllegalStateException("Cannot set spawn point for " + levelData.getLevelName() + " to be in another world (" + spawn.getWorld().key().asString() + ")");
                            } else {
                                levelData.setSpawn(
                                    LevelData.RespawnData.of(
                                        level.dimension(),
                                        org.bukkit.craftbukkit.util.CraftLocation.toBlockPos(spawn),
                                        spawn.getYaw(),
                                        spawn.getPitch()
                                    )
                                );
                                return;
                            }
                        }
                    }
                    // CraftBukkit end
        """);
        source.replace("MinecraftServer/setupDebugLevel(WorldData)/worldData", """
            private void setupDebugLevel(final WorldData worldData, final ServerLevel level) { // Paper - pass level
        """);
        if (source.version().equals("26.3")) {
            source.replace("MinecraftServer/setupDebugLevel(WorldData)/call set", """
                    level.getGameRules().set(GameRules.ADVANCE_WEATHER, false, level); // Paper - per-level GameRules
            """);
        } else {
            source.replace("before MinecraftServer/setupDebugLevel(WorldData)/access ADVANCE_WEATHER", "after MinecraftServer/setupDebugLevel(WorldData)/access TNT_EXPLODES", """
                    level.getGameRules().set(GameRules.ADVANCE_WEATHER, false, level); // Paper - per-level GameRules
                    level.getGameRules().set(GameRules.ADVANCE_TIME, false, level); // Paper - per-level GameRules
                    level.getGameRules().set(GameRules.SPAWN_WANDERING_TRADERS, false, level); // Paper - per-level GameRules
                    level.getGameRules().set(GameRules.TNT_EXPLODES, false, level); // Paper - per-level GameRules
            """);
        }
        source.replace("MinecraftServer/prepareLevels()/modifiers", """
            // CraftBukkit start
            public void prepareLevel(ServerLevel level) {
                this.forceTicks = true;
                // CraftBukkit end
        """);
        source.replace("MinecraftServer/prepareLevels()/call values", "        if (true) { // CraftBukkit\n");
        source.replace("MinecraftServer/prepareLevels()/call start", """
                level.levelLoadListener.start(LevelLoadListener.Stage.LOAD_INITIAL_CHUNKS, chunkLoadCounter.totalChunks()); // Paper - per world load listener
        """);
        source.replace("before MinecraftServer/prepareLevels()/call update", "after MinecraftServer/prepareLevels()/call waitUntilNextTick", """
                    level.levelLoadListener.update(LevelLoadListener.Stage.LOAD_INITIAL_CHUNKS, chunkLoadCounter.readyChunks(), chunkLoadCounter.totalChunks()); // Paper - per world load listener
                    this.executeModerately(); // CraftBukkit
        """);
        source.replace("before MinecraftServer/prepareLevels()/call finish", "after MinecraftServer/prepareLevels()/call updateMobSpawningFlags", """
                level.levelLoadListener.finish(LevelLoadListener.Stage.LOAD_INITIAL_CHUNKS); // Paper - per world load listener
                level.setSpawnSettings(level.isSpawningMonsters()); // Paper - per level difficulty (from setDifficulty(ServerLevel, Difficulty, boolean))
        """);
        source.insert("after MinecraftServer/prepareLevels()/call updateEffectiveRespawnData", """
                this.forceTicks = false; // CraftBukkit
                //level.entityManager.tick(); // SPIGOT-6526: Load pending entities so they are available to the API // Paper - rewrite chunk system
                new org.bukkit.event.world.WorldLoadEvent(level.getWorld()).callEvent(); // Paper - call WorldLoadEvent
        """);
        source.replace("MinecraftServer/saveAllChunks(boolean, boolean, boolean)/call getDataStorage", """
                // Paper start - add close param
                return this.saveAllChunks(silent, flush, force, false);
            }
            public boolean saveAllChunks(final boolean silent, final boolean flush, final boolean force, final boolean close) {
                // Paper end - add close param
                this.saveGlobalData(flush); // Paper - move to saveGlobalData()
        """);
        source.replace("MinecraftServer/saveAllChunks(boolean, boolean, boolean)/call save", """
                    level.save(null, flush, SharedConstants.DEBUG_DONT_SAVE_WORLD || level.noSave && !force, close); // Paper - add close param
        """);
        source.insert("before MinecraftServer/saveAllChunks(boolean, boolean, boolean)/call getSingleplayerProfile", """
                // Paper start - split out global level data
                return result;
            }

            public void saveGlobalData(final boolean flush) {
                this.scoreboard.storeToSaveDataIfDirty(this.getDataStorage().computeIfAbsent(ScoreboardSaveData.TYPE));
                // Paper end - split out global level data
        """);
        source.insert("after MinecraftServer/saveAllChunks(boolean, boolean, boolean)/call id", """
                this.mapDataCache.unloadUnused(); // Paper - Unload unused map data
        """);
        source.replace("after MinecraftServer/saveAllChunks(boolean, boolean, boolean)/if [2/2]", "after MinecraftServer/saveAllChunks(boolean, boolean, boolean)/return", """
                // Paper - split out global level data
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
        source.insert("before MinecraftServer/stopServer()/access packetProcessor", """
                if (Thread.currentThread() == this.serverThread) this.executeAllRecentInternalTasks(); // Paper - execute tasks on stop
                // CraftBukkit start - prevent double stopping on multiple threads
                synchronized (this.stopLock) {
                    if (this.hasStopped) return;
                    this.hasStopped = true;
                }
                if (!this.hasLoggedStop && this.isDebugging()) io.papermc.paper.util.TraceUtil.dumpTraceForThread("Server stopped"); // Paper - Debugging
                this.shutdownThread = Thread.currentThread(); // Paper - Improved watchdog support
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
        """);
        if (source.version().equals("26.3")) {
            source.replace("MinecraftServer/stopServer()/call removeAll", """
                        this.playerList.removeAll(this.isRestarting); // Paper
                        this.getConnection().handleAllDisconnections(); // Paper
            """);
        } else {
            source.replace("MinecraftServer/stopServer()/call removeAllForShutdown", """
                        this.playerList.removeAllForShutdown(this.isRestarting); // Paper
                        this.getConnection().handleAllDisconnections(); // Paper
            """);
        }
        source.replace("MinecraftServer/stopServer()/call stream", """
                while (false && this.levels.values().stream().anyMatch(l -> l.getChunkSource().chunkMap.hasWork())) { // Paper - rewrite chunk system
        """);
        source.replace("before MinecraftServer/stopServer()/call saveAllChunks", "after MinecraftServer/stopServer()/if [4/4]", """
                // Paper start - rewrite chunk system
                // note: make sure we call deactivateTicketsOnClosing
                for (final ServerLevel world : this.getAllLevels()) {
                    world.getChunkSource().deactivateTicketsOnClosing();
        """);
        source.insert("after MinecraftServer/stopServer()/enhanced_for_loop [3/3]", """
                // Paper end - rewrite chunk system

                this.saveAllChunks(false, true, false, true); // Paper - rewrite chunk system
        """);
        if (source.version().equals("26.3")) {
            source.insert("tail MinecraftServer/stopServer()", """
                    // Spigot start
                    io.papermc.paper.util.MCUtil.ASYNC_EXECUTOR.shutdown(); // Paper
                    try {
                        io.papermc.paper.util.MCUtil.ASYNC_EXECUTOR.awaitTermination(30, java.util.concurrent.TimeUnit.SECONDS); // Paper
                    } catch (InterruptedException _) {} // Paper
                    if (org.spigotmc.SpigotConfig.saveUserCacheOnStopOnly) {
                        LOGGER.info("Saving usercache.json");
                        this.services().nameToIdCache().save(false); // Paper - Perf: Async GameProfileCache saving
                    }
                    // Spigot end
                    // Paper start - rewrite chunk system
                    LOGGER.info("Waiting for all RegionFile I/O tasks to complete...");
                    ca.spottedleaf.moonrise.patches.chunk_system.io.MoonriseRegionFileIO.flush((MinecraftServer)(Object)this);
                    LOGGER.info("All RegionFile I/O tasks to complete");
                    if ((Object)this instanceof net.minecraft.server.dedicated.DedicatedServer) {
                        ca.spottedleaf.moonrise.common.util.MoonriseCommon.haltExecutors();
                    }
                    // Paper end - rewrite chunk system
                    // Paper start - Improved watchdog support - move final shutdown items here
                    Util.shutdownExecutors();
                    this.onServerExit();
                    // Paper end - Improved watchdog support - move final shutdown items here
            """);
        } else {
            source.insert("tail MinecraftServer/stopServer()", """
                    // Spigot start
                    io.papermc.paper.util.MCUtil.ASYNC_EXECUTOR.shutdown(); // Paper
                    try {
                        io.papermc.paper.util.MCUtil.ASYNC_EXECUTOR.awaitTermination(30, java.util.concurrent.TimeUnit.SECONDS); // Paper
                    } catch (InterruptedException _) {} // Paper
                    if (io.papermc.paper.configuration.GlobalConfiguration.get().players.saveUserCacheOnStopOnly) {
                        LOGGER.info("Saving usercache.json");
                        this.services().nameToIdCache().save(false); // Paper - Perf: Async GameProfileCache saving
                    }
                    // Spigot end
                    // Paper start - rewrite chunk system
                    LOGGER.info("Waiting for all RegionFile I/O tasks to complete...");
                    ca.spottedleaf.moonrise.patches.chunk_system.io.MoonriseRegionFileIO.flush((MinecraftServer)(Object)this);
                    LOGGER.info("All RegionFile I/O tasks to complete");
                    if ((Object)this instanceof net.minecraft.server.dedicated.DedicatedServer) {
                        ca.spottedleaf.moonrise.common.util.MoonriseCommon.haltExecutors();
                    }
                    // Paper end - rewrite chunk system
                    // Paper start - Improved watchdog support - move final shutdown items here
                    Util.shutdownExecutors();
                    this.onServerExit();
                    // Paper end - Improved watchdog support - move final shutdown items here
            """);
        }
        source.insert("before MinecraftServer/halt(boolean)/access running", """
                // Paper start - allow passing of the intent to restart
                this.halt(wait, false);
            }
            public void halt(final boolean wait, final boolean isRestarting) {
                this.isRestarting = isRestarting;
                this.hasLoggedStop = true; // Paper - Debugging
                if (this.isDebugging()) io.papermc.paper.util.TraceUtil.dumpTraceForThread("Server stopped"); // Paper - Debugging
                // Paper end
        """);
        source.insert("before MinecraftServer/runServer()", """
            // Paper start - improve tick loop
            private void initTickSchedule() {
                final long interval;
                if (this.isPaused() || !this.tickRateManager.isSprinting()) {
                    interval = this.tickRateManager.nanosecondsPerTick();
                } else {
                    interval = 0L;
                }
                this.tickSchedule.setNextPeriod(this.nextTickTimeNanos, interval);
                this.lastTickStart = ca.spottedleaf.common.util.TimeUtil.DEADLINE_NOT_SET;
                this.scheduledTickStart = this.tickSchedule.getDeadline(interval);
            }

            private void recordEndOfTick() {
                final long prevStart = this.lastTickStart;
                final long currStart = this.currentTickStart;
                this.lastTickStart = this.currentTickStart;
                final long scheduledStart = this.scheduledTickStart;
                this.scheduledTickStart = this.nextTickTimeNanos; // set scheduledStart for next tick

                final long now = Util.getNanos();

                final ca.spottedleaf.common.time.TickTime time = new ca.spottedleaf.common.time.TickTime(
                    prevStart,
                    scheduledStart,
                    currStart,
                    0L,
                    now,
                    0L,
                    this.taskExecutionTime,
                    0L,
                    false
                );
                this.taskExecutionTime = 0L;

                this.addTickTime(time);
            }

            private void runAllTasksAtTickStart() {
                this.startMeasuringTaskExecutionTime();

                // note: To avoid possibly spinning forever, only execute tasks that are roughly available at the beginning
                //       of this call. Packet processing and chunk system tasks are possibly always being queued.
                final ProfilerFiller profiler = Profiler.get();
                profiler.push("moonrise:run_all_tasks");

                profiler.push("moonrise:run_all_server");
                // avoid calling pollTask - we just want to execute queued tasks
                final int currentTick = this.tickTaskTickCount.incrementAndGet();
                final java.util.function.Predicate<net.minecraft.server.TickTask> taskPredicate = (final TickTask task) -> {
                    // only run tasks scheduled before the current tick - which we incremented above
                    return currentTick - task.getTick() > 0; // currentTick > tick accounting for overflow
                };
                while (this.runTaskIf(taskPredicate)) {
                    // execute small amounts of other tasks just in case the number of tasks we are
                    // draining is large - chunk system and packet processing may be latency sensitive

                    ((ca.spottedleaf.moonrise.patches.chunk_system.server.ChunkSystemMinecraftServer)this).moonrise$executeMidTickTasks(); // Paper - rewrite chunk system
                    this.packetProcessor.executeSinglePacket();
                }
                profiler.popPush("moonrise:run_all_packets");
                while (this.packetProcessor.executeSinglePacket()) {
                    // execute possibly latency sensitive chunk system tasks (see above)
                    ((ca.spottedleaf.moonrise.patches.chunk_system.server.ChunkSystemMinecraftServer)this).moonrise$executeMidTickTasks(); // Paper - rewrite chunk system
                }
                profiler.popPush("moonrise:run_all_chunk");
                // Paper start - rewrite chunk system
                for (final ServerLevel world : this.getAllLevels()) {
                    profiler.push(world.toString() + " " + world.dimension().identifier()); // keep same formatting from regular tick, see tickChildren

                    // note: legacy tasks may expect a distance manager update
                    profiler.push("moonrise:distance_manager_update");
                    ((ca.spottedleaf.moonrise.patches.chunk_system.level.ChunkSystemServerLevel)world).moonrise$getChunkTaskScheduler().chunkHolderManager.processTicketUpdates();
                    profiler.popPush("moonrise:legacy_chunk_tasks");
                    world.getChunkSource().mainThreadProcessor.executeAllRecentInternalTasks();
                    profiler.popPush("moonrise:chunk_system_tasks");
                    ((ca.spottedleaf.moonrise.patches.chunk_system.level.ChunkSystemServerLevel)world).moonrise$getChunkTaskScheduler().executeAllRecentlyQueuedMainThreadTasks();
                    profiler.pop();

                    profiler.pop(); // world name
                }
                // Paper end - rewrite chunk system
                profiler.pop(); // moonrise:run_all_chunk
                profiler.pop(); // moonrise:run_all_tasks

                this.finishMeasuringTaskExecutionTime();
            }

            private void recordTaskExecutionTimeWhileWaiting() {
                final ProfilerFiller profiler = Profiler.get();

                profiler.push("moonrise:execute_tasks_until_tick");
                this.waitingForNextTick = true;
                // implement waitForTasks
                final boolean isLoggingEnabled = this.isTickTimeLoggingEnabled();
                try {
                    final long deadline = this.nextTickTimeNanos;
                    for (;;) {
                        final long start = Util.getNanos();
                        if (start - deadline >= 0L) {
                            // start is ahead of deadline
                            break;
                        }

                        // execute tasks while there are tasks and there is time left
                        while (this.pollTask() && (Util.getNanos() - deadline < 0L));

                        final long now = Util.getNanos();

                        // record execution time
                        this.taskExecutionTime += (now - start);

                        // wait for unpark or deadline
                        final long toWait = deadline - now;
                        if (toWait > 0L) {
                            LockSupport.parkNanos("waiting for tick or tasks", toWait);
                            if (isLoggingEnabled) {
                                this.idleTimeNanos += Util.getNanos() - now;
                            }
                        } else {
                            // done
                            break;
                        }
                    }
                } finally {
                    this.waitingForNextTick = false;
                }
                profiler.pop();
            }
            // Paper end - improve tick loop

        """);
        source.insert("before MinecraftServer/runServer()/call orElse", "            this.initTickSchedule(); // Paper - improve tick loop\n");
        source.insert("before MinecraftServer/runServer()/while_loop", """
                    this.server.spark.enableBeforePlugins(); // Paper - spark
                    // Spigot start
                    // Paper start
                    LOGGER.info("Running delayed init tasks");
                    new io.papermc.paper.threadedregions.RegionizedServerInitEvent().callEvent(); // Call Folia init event
                    this.server.getScheduler().mainThreadHeartbeat(); // run all 1 tick delay tasks during init,
                    // this is going to be the first thing the tick process does anyway, so move done and run it after
                    // everything is init before watchdog tick.
                    // anything at 3+ won't be caught here but also will trip watchdog....
                    // tasks are default scheduled at -1 + delay, and first tick will tick at 1
                    final long actualDoneTimeMs = System.currentTimeMillis() - org.bukkit.craftbukkit.Main.BOOT_TIME.toEpochMilli(); // Paper - Improve startup message
                    LOGGER.info("Done ({})! For help, type \\"help\\"", String.format(java.util.Locale.ROOT, "%.3fs", actualDoneTimeMs / 1000.00D)); // Paper - Improve startup message
                    this.hasStarted = true;
                    org.spigotmc.WatchdogThread.tick();
                    // Paper end
                    org.spigotmc.WatchdogThread.hasStarted = true; // Paper
                    // Paper start - Add onboarding message for initial server start
                    if (io.papermc.paper.configuration.GlobalConfiguration.isFirstStart) {
                        LOGGER.info("*************************************************************************************");
                        LOGGER.info("This is the first time you're starting this server.");
                        LOGGER.info("It's recommended you read our 'Getting Started' documentation for guidance.");
                        LOGGER.info("View this and more helpful information here: https://docs.papermc.io/paper/next-steps");
                        LOGGER.info("*************************************************************************************");
                    }
                    // Paper end - Add onboarding message for initial server start
                    // Paper start - Improve outdated version checking
                    if (System.getProperty("paper.disableStartupVersionCheck") == null && io.papermc.paper.configuration.GlobalConfiguration.get().updateChecker.enabled) {
                        CompletableFuture.runAsync(com.destroystokyo.paper.PaperVersionFetcher::getUpdateStatusStartupMessage, io.papermc.paper.util.MCUtil.ASYNC_EXECUTOR);
                    }
                    // Paper end - Improve outdated version checking

        """);
        source.replace("MinecraftServer/runServer()/thisTickNanos", """
                        final long tickStart = System.nanoTime(); // Paper - improve tick loop
                        long thisTickNanos; // Paper - improve tick loop - diff on change, expect this to be tick interval
        """);
        source.replace("before MinecraftServer/runServer()/call getNanos [2/5]", "after MinecraftServer/runServer()/use this [8/35]", """
                            this.tickSchedule.setNextPeriod(tickStart, thisTickNanos); // Paper - improve tick loop
        """);
        source.replace("before MinecraftServer/runServer()/behindTimeNanos", "after MinecraftServer/runServer()/use this [13/35]", """
                            // Paper start - improve tick loop
                            // handle catchup logic
                            final long ticksBehind = Math.max(1L, this.tickSchedule.getPeriodsAhead(thisTickNanos, tickStart));
                            final long catchup = (long)Math.max(
                                1,
                                io.papermc.paper.configuration.GlobalConfiguration.get().misc.catchupTicks.or(5)
                            );

                            // adjust ticksBehind so that it is not greater-than catchup
                            if (ticksBehind - catchup > 0L) {
                                final long difference = ticksBehind - catchup;
                                this.tickSchedule.advanceBy(difference, thisTickNanos);
        """);
        source.insert("after MinecraftServer/runServer()/if [3/6]", """

                            // start next tick
                            this.tickSchedule.advanceBy(1L, thisTickNanos);
                            // Paper end - improve tick loop
        """);
        source.insert("before MinecraftServer/runServer()/equal_to", """
                        this.nextTickTimeNanos = this.tickSchedule.getDeadline(thisTickNanos);
                        this.lastOverloadWarningNanos = this.nextTickTimeNanos;

                        this.currentTickStart = tickStart;
                        ++MinecraftServer.currentTick;
                        // Paper end - improve tick loop

        """);
        source.replace("MinecraftServer/runServer()/plus_assignment [2/2]", "                // Paper - improve tick loop - done above\n");
        source.replace("MinecraftServer/runServer()/call waitUntilNextTick", """
                            this.recordTaskExecutionTimeWhileWaiting(); // Paper - improve tick loop - record task execution here on MSPT
        """);
        source.replace("MinecraftServer/runServer()/call onServerExit", """
                        //this.onServerExit(); // Paper - Improved watchdog support; moved into stop
        """);
        source.replace("MinecraftServer/haveTime()/call getNanos", """
                // CraftBukkit start
                return this.forceTicks || this.runningTask() || Util.getNanos() < (this.mayHaveDelayedTasks ? this.delayedTasksMaxNextTickTimeNanos : this.nextTickTimeNanos);
            }

            private void executeModerately() {
                this.runAllTasks();
                java.util.concurrent.locks.LockSupport.parkNanos("executing tasks", 1000L);
                // CraftBukkit end
        """);
        source.replace("MinecraftServer/waitUntilNextTick()/call runAllTasks", "        // Paper - improve tick loop - moved to start of tick\n");
        source.replace("MinecraftServer/waitUntilNextTick()/call haveTime", """
                    this.managedBlock(() -> Util.getNanos() - this.nextTickTimeNanos >= 0L); // Paper - improve tick loop - do not oversleep
        """);
        source.replace("before MinecraftServer/wrapRunnable(Runnable)/runnable", "after MinecraftServer/wrapRunnable(Runnable)/new TickTask", """
            // Paper start - anything that does try to post to main during watchdog crash, run on watchdog
            public TickTask wrapRunnable(Runnable runnable) {
                if (this.hasStopped && Thread.currentThread().equals(this.shutdownThread)) {
                    runnable.run();
                    runnable = () -> {};
                }
                // Paper end - anything that does try to post to main during watchdog crash, run on watchdog
                return new TickTask(this.tickTaskTickCount.get(), runnable); // Paper - use different tick field for tick tasks (see #shouldRun)
        """);
        source.replace("MinecraftServer/shouldRun(TickTask)/call getTick", """
                // Paper start - improve tick loop - do not stall queued tasks
                // note: make this overflow safe as well
                return this.tickTaskTickCount.getPlain() - task.getTick() > 0 ||
                    /*
                     * Ensure that we execute any task as long as we are waiting for the next tick.
                     * The Vanilla server will use managedBlock when awaiting the next tick, but
                     * we do not. The Vanilla managedBlock function will bypass task execution
                     * checks, and in order to ensure we execute tasks like Vanilla we need to also
                     * bypass task execution checks.
                     * This fixes {@link #recordTaskExecutionTimeWhileWaiting} not executing tasks
                     * that it should be executing.
                     */
                    this.waitingForNextTick ||
                    this.haveTime();
                // Paper end - improve tick loop - do not stall queued tasks
        """);
        source.replace("MinecraftServer/pollTask()/call pollTaskInternal", """
                boolean mayHaveMoreTasks = this.packetProcessor.executeSinglePacket() | this.pollTaskInternal(); // Paper - improve tick loop - process packets while waiting inbetween ticks
        """);
        source.insert("after MinecraftServer/pollTaskInternal()/use super", "            this.moonrise$executeMidTickTasks(); // Paper - rewrite chunk system\n");
        source.insert("before MinecraftServer/pollTaskInternal()/call haveTime", """
                boolean ret = false; // Paper - force execution of all worlds, do not just bias the first
        """);
        source.replace("MinecraftServer/pollTaskInternal()/return [2/3]", """
                            ret = true; // Paper - force execution of all worlds, do not just bias the first
        """);
        source.replace("MinecraftServer/pollTaskInternal()/return [3/3]", "        return ret; // Paper - force execution of all worlds, do not just bias the first\n");
        source.insert("before MinecraftServer/tickServer(BooleanSupplier)/nano", "        org.spigotmc.WatchdogThread.tick(); // Spigot\n");
        source.insert("before MinecraftServer/tickServer(BooleanSupplier)/greater_than", """
                this.removeDisabledPluginsBlockingSleep(); // Paper - API to allow/disallow tick sleeping
        """);
        source.replace("MinecraftServer/tickServer(BooleanSupplier)/call isSprinting", """
                    if (this.playerList.getPlayerCount() == 0 && !this.tickRateManager.isSprinting() && this.pluginsBlockingSleep.isEmpty()) { // Paper - API to allow/disallow tick sleeping
        """);
        source.insert("before MinecraftServer/tickServer(BooleanSupplier)/equal_to [2/2]", "                this.server.spark.tickStart(); // Paper - spark\n");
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
                        this.server.spark.tickEnd(((double)(System.nanoTime() - this.currentTickStart) / 1000000D)); // Paper - spark
        """);
        source.insert("before MinecraftServer/tickServer(BooleanSupplier)/postfix_increment [2/2]", """
                this.server.spark.tickStart(); // Paper - spark
                new com.destroystokyo.paper.event.server.ServerTickStartEvent(this.tickCount+1).callEvent(); // Paper - Server Tick Events
        """);
        if (source.version().equals("26.3")) {
            source.replace("before MinecraftServer/tickServer(BooleanSupplier)/less_than_equal", "after MinecraftServer/tickServer(BooleanSupplier)/call autoSave [2/2]", """
                    // Paper start - Incremental chunk and player saving
                    int playerSaveInterval = io.papermc.paper.configuration.GlobalConfiguration.get().playerAutoSave.rate;
                    if (playerSaveInterval < 0) {
                        playerSaveInterval = this.autosavePeriod;
            """);
            source.insert("after MinecraftServer/tickServer(BooleanSupplier)/if [6/6]", """
                    Profiler.get().push("save");
                    final boolean fullSave = this.autosavePeriod > 0 && this.tickCount % this.autosavePeriod == 0;
                    try {
                        this.isSaving = true;
                        if (playerSaveInterval > 0) {
                            this.playerList.saveAll(playerSaveInterval);
                        }
                        if (fullSave) {
                            this.saveGlobalData(false);
                        }
                        for (final ServerLevel level : this.getAllLevels()) {
                            if (level.paperConfig().chunks.autoSaveInterval.value() > 0) {
                                level.saveIncrementally(fullSave);
                            }
                        }
                    } finally {
                        this.isSaving = false;
                    }
                    Profiler.get().pop();
                    // Paper end - Incremental chunk and player saving
            """);
        } else {
            source.replace("before MinecraftServer/tickServer(BooleanSupplier)/less_than_equal", "after MinecraftServer/tickServer(BooleanSupplier)/call autoSave [2/2]", """
                    // Paper start - Incremental chunk and player saving
                    int playerSaveInterval = io.papermc.paper.configuration.GlobalConfiguration.get().players.autoSave.rate;
                    if (playerSaveInterval < 0) {
                        playerSaveInterval = this.autosavePeriod;
            """);
            source.insert("after MinecraftServer/tickServer(BooleanSupplier)/if [6/6]", """
                    Profiler.get().push("save");
                    final boolean fullSave = this.autosavePeriod > 0 && this.tickCount % this.autosavePeriod == 0;
                    try {
                        this.isSaving = true;
                        if (playerSaveInterval > 0) {
                            this.playerList.saveAll(playerSaveInterval);
                        }
                        if (fullSave) {
                            this.saveGlobalData(false);
                        }
                        for (final ServerLevel level : this.getAllLevels()) {
                            if (level.paperConfig().chunks.autoSaveInterval > 0) {
                                level.saveIncrementally(fullSave);
                            }
                        }
                    } finally {
                        this.isSaving = false;
                    }
                    Profiler.get().pop();
                    // Paper end - Incremental chunk and player saving
            """);
        }
        source.insert("before MinecraftServer/tickServer(BooleanSupplier)/call push", """
                this.server.spark.executeMainThreadTasks(); // Paper - spark
                // Paper start - Server Tick Events
                long endTime = System.nanoTime();
                long remaining = this.nextTickTimeNanos - endTime;
                new com.destroystokyo.paper.event.server.ServerTickEndEvent(this.tickCount, ((double)(endTime - this.currentTickStart) / 1000000D), remaining).callEvent();
                // Paper end - Server Tick Events
                this.server.spark.tickEnd(((double)(endTime - this.currentTickStart) / 1000000D)); // Paper - spark
        """);
        source.replace("after MinecraftServer/processPacketsAndTick(boolean)/call start", "before MinecraftServer/processPacketsAndTick(boolean)/call tickServer", """
                // Paper - improve tick loop - moved into runAllTasksAtTickStart
                this.runAllTasksAtTickStart(); // Paper - improve tick loop
        """);
        source.insert("before MinecraftServer/processPacketsAndTick(boolean)/call end", """
                // Paper start - rewrite chunk system
                final Throwable crash = this.chunkSystemCrash;
                if (crash != null) {
                    this.chunkSystemCrash = null;
                    throw new RuntimeException("Chunk system crash propagated to tick()", crash);
                }
                // Paper end - rewrite chunk system
        """);
        source.insert("after MinecraftServer/processPacketsAndTick(boolean)/call end", "        this.recordEndOfTick(); // Paper - improve tick loop\n");
        source.replace("MinecraftServer/autoSave()/call computeNextAutosaveInterval", "        this.ticksUntilAutosave = this.autosavePeriod; // CraftBukkit\n");
        source.replace("MinecraftServer/buildServerStatus()/call getMotd", """
                    io.papermc.paper.adventure.PaperAdventure.asVanilla(this.motd), // Paper - Adventure
        """);
        if (source.version().equals("26.3")) {
            source.replace("MinecraftServer/buildPlayerStatus()/call min", """
                    int sampleSize = Math.min(players.size(), org.spigotmc.SpigotConfig.playerSample); // Paper - PaperServerListPingEvent
            """);
        } else {
            source.replace("MinecraftServer/buildPlayerStatus()/call min", """
                    int sampleSize = Math.min(players.size(), io.papermc.paper.configuration.GlobalConfiguration.get().players.sampleCount); // Paper - PaperServerListPingEvent
            """);
        }
        source.insert("before MinecraftServer/tickChildren(BooleanSupplier)", """
            public final io.papermc.paper.threadedregions.EntityScheduler.EntitySchedulerTickList entitySchedulerTickList = new io.papermc.paper.threadedregions.EntityScheduler.EntitySchedulerTickList(); // Paper - optimise Folia entity scheduler

        """);
        source.insert("after MinecraftServer/tickChildren(BooleanSupplier)/call forEach", """
                this.server.getScheduler().mainThreadHeartbeat(); // CraftBukkit
                // Paper start - optimise Folia entity scheduler
                ((io.papermc.paper.threadedregions.scheduler.FoliaGlobalRegionScheduler)org.bukkit.Bukkit.getGlobalRegionScheduler()).tick();
                for (io.papermc.paper.threadedregions.EntityScheduler scheduler : this.entitySchedulerTickList.getAllSchedulers()) {
                    if (scheduler.isRetired()) {
                        continue;
                    }

                    scheduler.executeTick();
                }
                // Paper end - optimise Folia entity scheduler
                // Paper end - Folia scheduler API
                io.papermc.paper.adventure.providers.ClickCallbackProviderImpl.ADVENTURE_CLICK_MANAGER.handleQueue(this.tickCount); // Paper
                io.papermc.paper.adventure.providers.ClickCallbackProviderImpl.DIALOG_CLICK_MANAGER.handleQueue(this.tickCount); // Paper
        """);
        source.replace("MinecraftServer/tickChildren(BooleanSupplier)/access clockManager", """
                    // Paper start - per-world time
                    if (io.papermc.paper.configuration.GlobalConfiguration.get().time.affectsAllWorlds) {
                        this.clockManager.tick();
                    } else {
                        for (ServerLevel level : this.getAllLevels()) {
                            level.clockManager().tick();
                        }
                    }
                    // Paper end - per-world time
        """);
        source.insert("before MinecraftServer/tickChildren(BooleanSupplier)/call push [4/6]", """
                // CraftBukkit start
                // Run tasks that are waiting on processing
                while (!this.processQueue.isEmpty()) {
                    this.processQueue.remove().run();
                }

        """);
        source.insert("before MinecraftServer/tickChildren(BooleanSupplier)/call getAllLevels", """
                this.isIteratingOverLevels = true; // Paper - Throw exception on world create while being ticked
        """);
        source.insert("before MinecraftServer/tickChildren(BooleanSupplier)/call dimension", """
                    level.hasPhysicsEvent = org.bukkit.event.block.BlockPhysicsEvent.getHandlerList().getRegisteredListeners().length > 0; // Paper - BlockPhysicsEvent
                    level.hasEntityMoveEvent = io.papermc.paper.event.entity.EntityMoveEvent.getHandlerList().getRegisteredListeners().length > 0; // Paper - Add EntityMoveEvent
                    level.updateLagCompensationTick(); // Paper - lag compensation
                    net.minecraft.world.level.block.entity.HopperBlockEntity.skipHopperEvents = level.paperConfig().hopper.disableMoveEvent || org.bukkit.event.inventory.InventoryMoveItemEvent.getHandlerList().getRegisteredListeners().length == 0; // Paper - Perf: Optimize Hoppers
        """);
        source.insert("after MinecraftServer/tickChildren(BooleanSupplier)/call pop [5/6]", """
                    level.explosionDensityCache.clear(); // Paper - Optimize explosions
        """);
        source.insert("after MinecraftServer/tickChildren(BooleanSupplier)/enhanced_for_loop [1/3]", """
                this.isIteratingOverLevels = false; // Paper - Throw exception on world create while being ticked
        """);
        source.replace("before MinecraftServer/updateEffectiveRespawnData()", "after MinecraftServer/updateEffectiveRespawnData()/call overworldData", """
            // Paper start - per world respawn data
            public void updateEffectiveRespawnData() {
        """);
        source.insert("before MinecraftServer/updateEffectiveRespawnData()/call getWorldBorderAdjustedRespawnData", """
                LevelData.RespawnData respawnData = respawnLevel.serverLevelData.getRespawnData();
                this.worldData.overworldData().setSpawn(respawnData); // Sync back to level.dat for Paper->Vanilla spawn integrity
                // Paper end - per world respawn data
        """);
        source.replace("MinecraftServer/forceGameTimeSynchronization()/call of", """
                // Paper start - per-world time
                for (ServerLevel level : this.getAllLevels()) {
                    this.playerList.broadcastAll(new ClientboundSetTimePacket(level.getGameTime(), Map.of()), level.dimension());
                }
                // Paper end - per-world time
        """);
        if (source.version().equals("26.3")) {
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
        } else {
            source.insert("before MinecraftServer/levelKeys()", """
                // CraftBukkit start
                public void addLevel(ServerLevel level) {
                    Map<ResourceKey<Level>, ServerLevel> oldLevels = this.levels;
                    Map<ResourceKey<Level>, ServerLevel> newLevels = new LinkedHashMap<>(oldLevels);
                    newLevels.put(level.dimension(), level);
                    this.levels = Collections.unmodifiableMap(newLevels);
                    this.invalidateConsoleCommandData(); // Paper - Console command view
                }

                public void removeLevel(ServerLevel level) {
                    Map<ResourceKey<Level>, ServerLevel> oldLevels = this.levels;
                    Map<ResourceKey<Level>, ServerLevel> newLevels = new LinkedHashMap<>(oldLevels);
                    newLevels.remove(level.dimension());
                    this.levels = Collections.unmodifiableMap(newLevels);
                    this.invalidateConsoleCommandData(); // Paper - Console command view
                }
                // CraftBukkit end

                // Paper start - Console command view
                public io.papermc.paper.console.@Nullable ConsoleCommandView consoleCommandView;

                public void invalidateConsoleCommandTree() {
                    final io.papermc.paper.console.ConsoleCommandView view = this.consoleCommandView;
                    if (view != null) {
                        view.invalidateTree();
                    }
                }

                public void invalidateConsoleCommandData() {
                    final io.papermc.paper.console.ConsoleCommandView view = this.consoleCommandView;
                    if (view != null) {
                        view.invalidateData();
                    }
                }
                // Paper end - Console command view

            """);
        }
        source.replace("MinecraftServer/getServerModName()/string_literal", "        return io.papermc.paper.ServerBuildInfo.buildInfo().brandName(); // Paper\n");
        source.replace("MinecraftServer/sendSystemMessage(Component)/call info", """
                // Paper start - Log messages with colors
                LOGGER.info(io.papermc.paper.adventure.PaperAdventure.ANSI_SERIALIZER.serialize(
                    net.kyori.adventure.text.Component.text().content("System chat: ")
                        .append(io.papermc.paper.adventure.PaperAdventure.asAdventure(message)).build()
                ));
                // Paper end - Log messages with colors
        """);
        source.replace("before MinecraftServer/setDifficulty(Difficulty, boolean)", "after MinecraftServer/setDifficulty(Difficulty, boolean)/call forEach", """
            // Paper start - per level difficulty, WorldDifficultyChangeEvent
            public void setDifficulty(final ServerLevel level, final Difficulty difficulty, final @Nullable CommandSourceStack source, final boolean ignoreLock) {
                io.papermc.paper.world.saveddata.PaperLevelOverrides worldData = level.serverLevelData;
                if (ignoreLock || !worldData.isDifficultyLocked()) {
                    new io.papermc.paper.event.world.WorldDifficultyChangeEvent(
                        level.getWorld(), source, org.bukkit.craftbukkit.util.CraftDifficulty.toBukkit(difficulty)
                    ).callEvent();
                    worldData.setDifficulty(worldData.isHardcore() ? Difficulty.HARD : difficulty);
                    level.setSpawnSettings(level.isSpawningMonsters());
                    level.players().forEach(this::sendDifficultyUpdate);
                    // Paper end - per level difficulty
        """);
        source.insert("before MinecraftServer/setDifficultyLocked(boolean)/call forEach", """
                // Paper start - set for all worlds
                for (final ServerLevel level : this.getAllLevels()) {
                    level.serverLevelData.setDifficultyLocked(locked);
                }
                // Paper end - set for all worlds
        """);
        source.replace("MinecraftServer/getMotd()/use this", """
                return net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer.legacySection().serialize(this.motd); // Paper - Adventure
        """);
        source.insert("before MinecraftServer/setMotd(String)/use this", """
                // Paper start - Adventure
                this.motd = net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer.legacySection().deserializeOr(motd, net.kyori.adventure.text.Component.empty());
            }

            public net.kyori.adventure.text.Component motd() {
                return this.motd;
            }

            public void motd(final net.kyori.adventure.text.Component motd) {
                // Paper end - Adventure
        """);
        source.replace("before MinecraftServer/enforceGameTypeForPlayers(GameType)/call setGameMode", "after MinecraftServer/enforceGameTypeForPlayers(GameType)/postfix_increment", """
                    // Paper start - Expand PlayerGameModeChangeEvent
                    org.bukkit.event.player.PlayerGameModeChangeEvent event = player.setGameMode(gameType, org.bukkit.event.player.PlayerGameModeChangeEvent.Cause.DEFAULT_GAMEMODE, null);
                    if (event == null || event.isCancelled()) {
                        continue;
        """);
        source.insert("after MinecraftServer/enforceGameTypeForPlayers(GameType)/if [2/2]", """
                    count++;
                    // Paper end - Expand PlayerGameModeChangeEvent
        """);
        source.replace("MinecraftServer/getConnection()/use this", """
                return this.connection == null ? this.connection = new ServerConnectionListener(this) : this.connection; // Spigot
        """);
        source.replace("MinecraftServer/executeIfPossible(Runnable)/throw", """
                    throw new io.papermc.paper.util.ServerStopRejectedExecutionException("Server already shutting down"); // Paper - do not prematurely disconnect players on stop
        """);
        source.insert("before MinecraftServer/reloadResources(Collection<String>)", """
            // Paper start - Add ServerResourcesReloadedEvent
            @Deprecated @io.papermc.paper.annotation.DoNotUse
        """);
        source.insert("before MinecraftServer/reloadResources(Collection<String>)/call thenCompose", """
                return this.reloadResources(packsToEnable, io.papermc.paper.event.server.ServerResourcesReloadedEvent.Cause.PLUGIN);
            }

            public CompletableFuture<Void> reloadResources(
                final Collection<String> packsToEnable, final io.papermc.paper.event.server.ServerResourcesReloadedEvent.Cause cause
            ) {
                // Paper end - Add ServerResourcesReloadedEvent
        """);
        source.replace("MinecraftServer/reloadResources(Collection<String>)/call compositeAccess", """
                            List<Registry.PendingTags<?>> postponedTags = TagLoader.loadTagsForExistingRegistries(resources, this.registries.compositeAccess(), io.papermc.paper.plugin.lifecycle.event.registrar.ReloadableRegistrarEvent.Cause.RELOAD); // Paper - tag lifecycle - add cause
        """);
        source.insert("after MinecraftServer/reloadResources(Collection<String>)/use this [9/23]", """
                                    , io.papermc.paper.plugin.lifecycle.event.registrar.ReloadableRegistrarEvent.Cause.RELOAD // Paper - add registrar event cause
        """);
        source.insert("after MinecraftServer/reloadResources(Collection<String>)/newResources", """
                        io.papermc.paper.command.brigadier.PaperBrigadier.moveBukkitCommands(this.resources.managers().getCommands(), newResources.managers().getCommands()); // Paper
        """);
        source.replace("MinecraftServer/reloadResources(Collection<String>)/call setSelected", """
                        this.packRepository.setSelected(packsToEnable, false); // Paper - add pendingReload flag to determine required pack loading - false as this is *after* a reload (see above)
        """);
        if (source.version().equals("26.3")) {
            source.replace("MinecraftServer/reloadResources(Collection<String>)/call saveAll", """
                            if (Thread.currentThread() != this.serverThread) return; // Paper
                            // Paper start - we don't need to save everything, just advancements
                            // this.getPlayerList().saveAll();
                            for (final ServerPlayer player : this.getPlayerList().getPlayers()) {
                                player.getAdvancements().save();
                            }
                            // Paper end - we don't need to save everything, just advancements
            """);
            source.insert("after MinecraftServer/reloadResources(Collection<String>)/call onResourceManagerReload", """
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
        } else {
            source.replace("MinecraftServer/reloadResources(Collection<String>)/call saveAll", """
                            if (Thread.currentThread() != this.serverThread) return; // Paper
                            // this.getPlayerList().saveAll() // Paper - we don't need to save everything: only the advancements need to be saved before the reload, and reloadResources() now saves them when it reloads the advancements
            """);
            source.insert("after MinecraftServer/reloadResources(Collection<String>)/call onResourceManagerReload", """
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
                            this.invalidateConsoleCommandTree(); // Paper - Console command view; the command tree was replaced
                            new io.papermc.paper.event.server.ServerResourcesReloadedEvent(cause).callEvent(); // Paper - Add ServerResourcesReloadedEvent; fire after everything has been reloaded
            """);
        }
        source.replace("MinecraftServer/configurePackRepository(PackRepository, WorldDataConfiguration, boolean, boolean)/call reload", """
                packRepository.reload(true); // Paper - will load resource packs
        """);
        source.replace("MinecraftServer/configureRepositoryWithSelection(PackRepository, Collection<String>, FeatureFlagSet, boolean)/call setSelected", """
                packRepository.setSelected(selected, true); // Paper - add pendingReload flag to determine required pack loading - before the initial server load
        """);
        source.replace("MinecraftServer/enableForcedFeaturePacks(PackRepository, FeatureFlagSet)/call setSelected", """
                    packRepository.setSelected(selected, true); // Paper - add pendingReload flag to determine required pack loading - before the initial server start
        """);
        if (source.version().equals("26.3")) {
            source.replace("before MinecraftServer/kickUnlistedPlayers()/call nameAndId", "after MinecraftServer/kickUnlistedPlayers()/call disconnect", """
                            if (!whiteList.isWhiteListed(player.nameAndId()) && !this.getPlayerList().isOp(player.nameAndId())) { // Paper - Fix kicking ops when whitelist is reloaded (MC-171420)
                                player.connection.disconnect(net.kyori.adventure.text.Component.text(org.spigotmc.SpigotConfig.whitelistMessage), org.bukkit.event.player.PlayerKickEvent.Cause.WHITELIST); // Paper - use configurable message & kick event cause
            """);
        } else {
            source.replace("before MinecraftServer/kickUnlistedPlayers()/call nameAndId", "after MinecraftServer/kickUnlistedPlayers()/call disconnect", """
                            if (!whiteList.isWhiteListed(player.nameAndId()) && !this.getPlayerList().isOp(player.nameAndId())) { // Paper - Fix kicking ops when whitelist is reloaded (MC-171420)
                                player.connection.disconnect(io.papermc.paper.configuration.GlobalConfiguration.get().messages.kick.whitelist, org.bukkit.event.player.PlayerKickEvent.Cause.WHITELIST); // Paper - use configurable message & kick event cause
            """);
        }
        source.replace("before MinecraftServer/findRespawnDimension()/call getWorldData", "after MinecraftServer/findRespawnDimension()/call dimension", """
                ResourceKey<Level> respawnDimension = ((net.minecraft.world.level.storage.PrimaryLevelData) this.getWorldData().overworldData()).respawnDimension; // Paper - root cross-world respawn dimension selector
        """);
        source.insert("before MinecraftServer/setRespawnData(LevelData.RespawnData)", """
            @io.papermc.paper.annotation.DoNotUse @Deprecated(forRemoval = true) // Paper - per world respawn data - set through Level
        """);
        if (source.version().equals("26.4.1")) {
            source.insert("after MinecraftServer/setRespawnData(LevelData.RespawnData)/call updateEffectiveRespawnData", """
                        this.invalidateConsoleCommandData(); // Paper - Console command view
            """);
        }
        source.replace("before MinecraftServer/setWeatherParameters(int, int, boolean, boolean)", "after MinecraftServer/setWeatherParameters(int, int, boolean, boolean)/call getWeatherData", """
            // Paper start - per-level WeatherData
            public void setWeatherParameters(final ServerLevel level, final int clearTime, final int rainTime, final boolean raining, final boolean thundering) {
                WeatherData weatherData = level.getWeatherData();
                // Paper end - per-level WeatherData
        """);
        source.replace("before MinecraftServer/setWeatherParameters(int, int, boolean, boolean)/call setRaining", "after MinecraftServer/setWeatherParameters(int, int, boolean, boolean)/call setThundering", """
                weatherData.setRaining(raining, org.bukkit.event.weather.WeatherChangeEvent.Cause.COMMAND); // Paper - per-level WeatherData
                weatherData.setThundering(thundering, org.bukkit.event.weather.ThunderChangeEvent.Cause.COMMAND); // Paper - per-level WeatherData
        """);
        source.insert("before MinecraftServer/getWeatherData()", "    @Deprecated(forRemoval = true) @io.papermc.paper.annotation.DoNotUse // Paper\n");
        source.replace("MinecraftServer/getWeatherData()/use this", """
                throw new UnsupportedOperationException("Use ServerLevel.getWeatherData() instead"); // Paper
        """);
        source.replace("MinecraftServer/dumpGameRules(Path)/call getGameRules", """
                    final GameRules gameRules = this.overworld().getGameRules(); // Paper - per-level GameRules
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
                return SERVER;
            }
            // CraftBukkit end

        """);
        source.replace("MinecraftServer/logChatMessage(Component, ChatType.Bound, String)/call decorate", """
                // Paper start
                net.kyori.adventure.text.Component decoratedMessage = io.papermc.paper.adventure.PaperAdventure.asAdventure(chatType.decorate(message));
        """);
        source.replace("MinecraftServer/logChatMessage(Component, ChatType.Bound, String)/call info [1/2]", """
                    COMPONENT_LOGGER.info("[{}] {}", tag, decoratedMessage);
        """);
        source.replace("MinecraftServer/logChatMessage(Component, ChatType.Bound, String)/call info [2/2]", """
                    COMPONENT_LOGGER.info("{}", decoratedMessage);
                    // Paper end
        """);
        source.insert("before MinecraftServer/getChatDecorator()", """
            public final java.util.concurrent.ExecutorService chatExecutor = java.util.concurrent.Executors.newCachedThreadPool(
                new com.google.common.util.concurrent.ThreadFactoryBuilder().setDaemon(true).setNameFormat("Async Chat Thread - #%d").setUncaughtExceptionHandler(new net.minecraft.DefaultUncaughtExceptionHandlerWithName(net.minecraft.server.MinecraftServer.LOGGER)).build()); // Paper
            public final ChatDecorator improvedChatDecorator = new io.papermc.paper.adventure.ImprovedChatDecorator(this); // Paper - adventure

        """);
        source.replace("MinecraftServer/getChatDecorator()/access PLAIN", """
                return this.improvedChatDecorator; // Paper - support async chat decoration events
        """);
        source.insert("before MinecraftServer/getLevelLoadListener()", """
            @io.papermc.paper.annotation.DoNotUse @Deprecated(forRemoval = true) // Paper - per level load listener
        """);
        source.replace("MinecraftServer/getLevelLoadListener()/use this", "        throw new UnsupportedOperationException(); // Paper - per level load listener\n");
        source.replace("before MinecraftServer/onGameRuleChanged(GameRule<T>, T)", "after MinecraftServer/onGameRuleChanged(GameRule<T>, T)/call onGameRuleChanged", """
            // Paper start - per-world game rules
            public <T> void onGameRuleChanged(final ServerLevel level, final GameRule<T> rule, final T value) {
                this.notificationManager().onGameRuleChanged(level, rule, value);
                // Paper end - per-world game rules
        """);
        source.replace("MinecraftServer/onGameRuleChanged(GameRule<T>, T)/player", """
                    for (ServerPlayer player : level.players()) { // Paper - per-world game rules
        """);
        source.replace("MinecraftServer/onGameRuleChanged(GameRule<T>, T)/playerx", """
                    level.players().forEach(playerx -> playerx.connection.send(packet)); // Paper - per-world game rules
        """);
        source.replace("MinecraftServer/onGameRuleChanged(GameRule<T>, T)/call getAllLevels", """
                    // this.getAllLevels().forEach(level -> { // Paper - per-world game rules
        """);
        source.insert("after MinecraftServer/onGameRuleChanged(GameRule<T>, T)/call getWaypointManager", """
                        waypointManager.locatorBarEnabled = (Boolean) value; // Paper - optimize ServerWaypointManager with locator bar disabled
        """);
        source.replace("after MinecraftServer/onGameRuleChanged(GameRule<T>, T)/if [2/3]", "before MinecraftServer/onGameRuleChanged(GameRule<T>, T)/access SPAWN_MONSTERS", """
                    // }); // Paper - per-world game rules
        """);
        source.replace("MinecraftServer/onGameRuleChanged(GameRule<T>, T)/call updateMobSpawningFlags", """
                    level.setSpawnSettings(level.isSpawningMonsters()); // Paper - per-world game rules
        """);
        source.replace("MinecraftServer/onGameRuleChanged(GameRule<T>, T)/call broadcastAll", """
                    level.players().forEach(player -> player.connection.send(level.clockManager().createFullSyncPacket(player))); // Paper - per-world time; per-player time
        """);
        source.insert("before MinecraftServer/getScheduledEvents()", "    @Deprecated(forRemoval = true) @io.papermc.paper.annotation.DoNotUse\n");
        source.replace("MinecraftServer/getScheduledEvents()/use this", """
                throw new UnsupportedOperationException("Use ServerLevel.getScheduledEvents() instead"); // Paper
        """);
        source.insert("before MinecraftServer/getGameRules()", "    @Deprecated(forRemoval = true) @io.papermc.paper.annotation.DoNotUse // Paper\n");
        source.replace("MinecraftServer/getGameRules()/use this", """
                throw new UnsupportedOperationException("Use ServerLevel.getGameRules() instead"); // Paper
        """);
        source.insert("after MinecraftServer/TimeProfiler", """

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
                return this.emptyTicks > 0 && this.emptyTicks >= this.pauseWhenEmptySeconds() * 20;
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
