package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class MinecraftServer implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before access Lists", """
        import co.aikar.timings.Timings;
        import com.destroystokyo.paper.event.server.PaperServerListPingEvent;
        import com.google.common.base.Stopwatch;
        """);
        source.replace("access RejectedExecutionException", "");
        source.replace("use jline", """
        // import jline.console.ConsoleReader; // Paper
        """);
        source.replace("before access CraftServer", "after access Main", "");
        source.replace("access SpigotTimings", "");
        source.replace("before MinecraftServer", "after MinecraftServer/use TickTask", """
        public abstract class MinecraftServer extends ReentrantBlockableEventLoop<TickTask> implements ServerInfo, ChunkIOErrorReporter, CommandSource, ca.spottedleaf.moonrise.patches.chunk_system.server.ChunkSystemMinecraftServer { // Paper - rewrite chunk system
        """);
        source.insert("before MinecraftServer/LOGGER", """
            private static MinecraftServer SERVER; // Paper
        """);
        source.insert("before MinecraftServer/VANILLA_BRAND", """
            public static final net.kyori.adventure.text.logger.slf4j.ComponentLogger COMPONENT_LOGGER = net.kyori.adventure.text.logger.slf4j.ComponentLogger.logger(LOGGER.getName()); // Paper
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
        source.replace("before MinecraftServer/reader", "after MinecraftServer/type_cast", """
            public static int currentTick; // Paper - improve tick loop
        """);
        source.replace("before MinecraftServer/use Commands", "after MinecraftServer/forceTicks", """
            // Paper - don't store the vanilla dispatcher
            public boolean forceTicks; // Paper - Improved watchdog support
        """);
        source.replace("MinecraftServer/SAMPLE_INTERVAL", """
            private static final int SAMPLE_INTERVAL = 20; // Paper - improve server tick loop
            @Deprecated(forRemoval = true) // Paper
        """);
        source.replace("after MinecraftServer/new_array", "before MinecraftServer/spin(Function<Thread, S>)", """
            // Spigot end
            public final io.papermc.paper.configuration.PaperConfigurations paperConfigurations; // Paper - add paper configuration files
            public boolean isIteratingOverLevels = false; // Paper - Throw exception on world create while being ticked

            public volatile Thread shutdownThread; // Paper
            public volatile boolean abnormalExit = false; // Paper
            public static final long SERVER_INIT = System.nanoTime(); // Paper - Lag compensation
            private final Set<String> pluginsBlockingSleep = new java.util.HashSet<>(); // Paper - API to allow/disallow tick sleeping

        """);
        source.replace("before MinecraftServer/spin(Function<Thread, S>)/thread", "before MinecraftServer/spin(Function<Thread, S>)/call get", """
                Thread thread = new ca.spottedleaf.moonrise.common.util.TickThread(() -> { // Paper - rewrite chunk system
        """);
        source.insert("before MinecraftServer/spin(Function<Thread, S>)/if", """
                thread.setPriority(Thread.NORM_PRIORITY+2); // Paper - Perf: Boost priority
        """);
        source.insert("before MinecraftServer/<init>(OptionSet, WorldLoader.DataLoadContext, Thread, LevelStorageSource.LevelStorageAccess, PackRepository, WorldStem, Proxy, DataFixer, Services, ChunkProgressListenerFactory)", """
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
        source.insert("before MinecraftServer/<init>(OptionSet, WorldLoader.DataLoadContext, Thread, LevelStorageSource.LevelStorageAccess, PackRepository, WorldStem, Proxy, DataFixer, Services, ChunkProgressListenerFactory)/access INSTANCE", """
                SERVER = this; // Paper - better singleton
        """);
        source.replace("MinecraftServer/<init>(OptionSet, WorldLoader.DataLoadContext, Thread, LevelStorageSource.LevelStorageAccess, PackRepository, WorldStem, Proxy, DataFixer, Services, ChunkProgressListenerFactory)/access commands", """
                // Paper start - Handled by TerminalConsoleAppender
        """);
        source.insert("before MinecraftServer/<init>(OptionSet, WorldLoader.DataLoadContext, Thread, LevelStorageSource.LevelStorageAccess, PackRepository, WorldStem, Proxy, DataFixer, Services, ChunkProgressListenerFactory)/equal_to", """
                /*
        """);
        source.insert("before MinecraftServer/<init>(OptionSet, WorldLoader.DataLoadContext, Thread, LevelStorageSource.LevelStorageAccess, PackRepository, WorldStem, Proxy, DataFixer, Services, ChunkProgressListenerFactory)/use org", """
                */
                // Paper end
                io.papermc.paper.util.LogManagerShutdownThread.unhook(); // Paper
        """);
        source.insert("tail MinecraftServer/<init>(OptionSet, WorldLoader.DataLoadContext, Thread, LevelStorageSource.LevelStorageAccess, PackRepository, WorldStem, Proxy, DataFixer, Services, ChunkProgressListenerFactory)", """
                this.paperConfigurations = services.paperConfigurations(); // Paper - add paper configuration files
        """);
        source.replace("MinecraftServer/loadWorld0(String)/call type", """
                    org.bukkit.generator.WorldInfo worldInfo = new org.bukkit.craftbukkit.generator.CraftWorldInfo(iworlddataserver, worldSession, org.bukkit.World.Environment.getEnvironment(dimension), worlddimension.type().value(), worlddimension.generator(), this.registryAccess()); // Paper - Expose vanilla BiomeProvider from WorldInfo
        """);
        source.replace("MinecraftServer/loadWorld0(String)/call overworld", """
                        // Paper start - option to use the dimension_type to check if spawners should be added. I imagine mojang will add some datapack-y way of managing this in the future.
                        final List<CustomSpawner> spawners;
                        if (io.papermc.paper.configuration.GlobalConfiguration.get().misc.useDimensionTypeForCustomSpawners && this.registryAccess().lookupOrThrow(Registries.DIMENSION_TYPE).getResourceKey(worlddimension.type().value()).orElseThrow() == net.minecraft.world.level.dimension.BuiltinDimensionTypes.OVERWORLD) {
                            spawners = list;
                        } else {
                            spawners = Collections.emptyList();
                        }
                        world = new ServerLevel(this, this.executor, worldSession, iworlddataserver, worldKey, worlddimension, worldloadlistener, flag, j, spawners, true, this.overworld().getRandomSequences(), org.bukkit.World.Environment.getEnvironment(dimension), gen, biomeProvider);
                        // Paper end - option to use the dimension_type to check if spawners should be added
        """);
        source.insert("before MinecraftServer/loadWorld0(String)/call initWorld", """
                    this.addLevel(world); // Paper - Put world into worldlist before initing the world; move up
        """);
        source.replace("MinecraftServer/loadWorld0(String)/call addLevel", """
                    // Paper - Put world into worldlist before initing the world; move up
        """);
        source.replace("MinecraftServer/loadWorld0(String)/call tick", """
                    // Paper - rewrite chunk system
        """);
        source.insert("before MinecraftServer/loadWorld0(String)/access plugin", """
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

        """);
        source.insert("before MinecraftServer/loadWorld0(String)/access STARTUP", """
                this.server.spark.registerCommandBeforePlugins(this.server); // Paper - spark
                this.server.spark.enableAfterPlugins(this.server); // Paper - spark
                if (io.papermc.paper.plugin.PluginInitializerManager.instance().pluginRemapper != null) io.papermc.paper.plugin.PluginInitializerManager.instance().pluginRemapper.pluginsEnabled(); // Paper - Remap plugins
                io.papermc.paper.command.brigadier.PaperCommands.INSTANCE.setValid(); // Paper - reset invalid state for event fire below
                io.papermc.paper.plugin.lifecycle.event.LifecycleEventRunner.INSTANCE.callReloadableRegistrarEvent(io.papermc.paper.plugin.lifecycle.event.types.LifecycleEvents.COMMANDS, io.papermc.paper.command.brigadier.PaperCommands.INSTANCE, org.bukkit.plugin.Plugin.class, io.papermc.paper.plugin.lifecycle.event.registrar.ReloadableRegistrarEvent.Cause.INITIAL); // Paper - call commands event for regular plugins
                ((org.bukkit.craftbukkit.help.SimpleHelpMap) this.server.getHelpMap()).initializeCommands();
        """);
        source.replace("MinecraftServer/setInitialSpawn(ServerLevel, ServerLevelData, boolean, boolean)/call sampler", """
                    // ChunkPos chunkcoordintpair = new ChunkPos(chunkproviderserver.randomState().sampler().findSpawnPosition()); // Paper - Move down, only attempt to find spawn position if there isn't a fixed spawn position set
        """);
        source.insert("before MinecraftServer/setInitialSpawn(ServerLevel, ServerLevelData, boolean, boolean)/i", """
                    ChunkPos chunkcoordintpair = new ChunkPos(chunkproviderserver.randomState().sampler().findSpawnPosition()); // Paper - Only attempt to find spawn position if there isn't a fixed spawn position set
        """);
        source.replace("MinecraftServer/prepareLevels(ChunkProgressListener, ServerLevel)/call setSpawnSettings", """
                worldserver.setSpawnSettings(worldserver.serverLevelData.getDifficulty() != Difficulty.PEACEFUL && ((DedicatedServer) this).settings.getProperties().spawnMonsters); // Paper - per level difficulty (from setDifficulty(ServerLevel, Difficulty, boolean))
        """);
        source.insert("head MinecraftServer/saveAllChunks(boolean, boolean, boolean)", """
                // Paper start - add close param
                return this.saveAllChunks(suppressLogs, flush, force, false);
            }
            public boolean saveAllChunks(boolean suppressLogs, boolean flush, boolean force, boolean close) {
                // Paper end - add close param
        """);
        source.replace("MinecraftServer/saveAllChunks(boolean, boolean, boolean)/call save", """
                    worldserver.save((ProgressListener) null, flush, worldserver.noSave && !force, close); // Paper - add close param
        """);
        source.replace("MinecraftServer/saveEverything(boolean, boolean, boolean)/call saveAll", """
                    this.getPlayerList().saveAll(); // Paper - Incremental chunk and player saving; diff on change
        """);
        source.insert("before MinecraftServer/stopLock", """
            private boolean hasLoggedStop = false; // Paper - Debugging
            public volatile boolean hasFullyShutdown = false; // Paper
        """);
        source.insert("after MinecraftServer/stopServer()/synchronized", """
                if (!hasLoggedStop && isDebugging()) io.papermc.paper.util.TraceUtil.dumpTraceForThread("Server stopped"); // Paper - Debugging
                // Paper start - kill main thread, and kill it hard
                shutdownThread = Thread.currentThread();
                org.spigotmc.WatchdogThread.doStop(); // Paper
                // Paper end
        """);
        source.insert("after MinecraftServer/stopServer()/call info [1/4]", """
                Commands.COMMAND_SENDING_POOL.shutdownNow(); // Paper - Perf: Async command map building; Shutdown and don't bother finishing
        """);
        source.insert("before MinecraftServer/stopServer()/call disablePlugins", """
                    this.server.spark.disable(); // Paper - spark
        """);
        source.insert("after MinecraftServer/stopServer()/call disablePlugins", """
                    this.server.waitForAsyncTasksShutdown(); // Paper - Wait for Async Tasks during shutdown
        """);
        source.insert("before MinecraftServer/stopServer()/call stop", """
                if (io.papermc.paper.plugin.PluginInitializerManager.instance().pluginRemapper != null) io.papermc.paper.plugin.PluginInitializerManager.instance().pluginRemapper.shutdown(); // Paper - Plugin remapping
        """);
        source.replace("MinecraftServer/stopServer()/call removeAll", """
                    this.playerList.removeAll(this.isRestarting); // Paper
        """);
        source.replace("MinecraftServer/stopServer()/call stream", """
                while (false && this.levels.values().stream().anyMatch((worldserver1) -> { // Paper - rewrite chunk system
        """);
        source.replace("before MinecraftServer/stopServer()/call saveAllChunks", "after MinecraftServer/stopServer()/block [13/19]", """
                this.saveAllChunks(false, true, true, true); // Paper - rewrite chunk system
        """);
        source.insert("before MinecraftServer/stopServer()/use org", """
                io.papermc.paper.util.MCUtil.ASYNC_EXECUTOR.shutdown(); // Paper
                try { io.papermc.paper.util.MCUtil.ASYNC_EXECUTOR.awaitTermination(30, java.util.concurrent.TimeUnit.SECONDS); // Paper
                } catch (java.lang.InterruptedException ignored) {} // Paper
        """);
        source.replace("MinecraftServer/stopServer()/call save", """
                    this.getProfileCache().save(false); // Paper - Perf: Async GameProfileCache saving
        """);
        source.insert("tail MinecraftServer/stopServer()", """
                // Paper start - rewrite chunk system
                LOGGER.info("Waiting for I/O tasks to complete...");
                ca.spottedleaf.moonrise.patches.chunk_system.io.MoonriseRegionFileIO.flush((MinecraftServer)(Object)this);
                LOGGER.info("All I/O tasks to complete");
                if ((Object)this instanceof DedicatedServer) {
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
                this.safeShutdown(waitForShutdown, false);
            }
            public void safeShutdown(boolean waitForShutdown, boolean isRestarting) {
                this.isRestarting = isRestarting;
                this.hasLoggedStop = true; // Paper - Debugging
                if (isDebugging()) io.papermc.paper.util.TraceUtil.dumpTraceForThread("Server stopped"); // Paper - Debugging
                // Paper end
        """);
        source.insert("after MinecraftServer/calcTps(double, double, double)", """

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
        source.insert("before MinecraftServer/runServer()/call initServer", """
                    long serverStartTime = Util.getNanos(); // Paper
        """);
        source.insert("before MinecraftServer/runServer()/call fill", """
                    // Paper start - Improved Watchdog Support
                    LOGGER.info("Running delayed init tasks");
                    this.server.getScheduler().mainThreadHeartbeat(); // run all 1 tick delay tasks during init,
                    // this is going to be the first thing the tick process does anyways, so move done and run it after
                    // everything is init before watchdog tick.
                    // anything at 3+ won't be caught here but also will trip watchdog....
                    // tasks are default scheduled at -1 + delay, and first tick will tick at 1
                    final long actualDoneTimeMs = System.currentTimeMillis() - org.bukkit.craftbukkit.Main.BOOT_TIME.toEpochMilli(); // Paper - Add total time
                    LOGGER.info("Done ({})! For help, type \\"help\\"", String.format(java.util.Locale.ROOT, "%.3fs", actualDoneTimeMs / 1000.00D)); // Paper - Add total time
                    this.server.spark.enableBeforePlugins(); // Paper - spark
                    org.spigotmc.WatchdogThread.tick();
                    // Paper end - Improved Watchdog Support
                    org.spigotmc.WatchdogThread.hasStarted = true; // Paper
        """);
        source.replace("MinecraftServer/runServer()/tickCount", """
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
        source.replace("before MinecraftServer/runServer()/remainder", "tail MinecraftServer/runServer()/block [8/29]", """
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
        """);
        source.insert("after MinecraftServer/runServer()/if [5/11]", """
                        // Paper end - further improve server tick loop
        """);
        source.replace("MinecraftServer/runServer()/use System", """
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
        source.insert("after MinecraftServer/runServer()/throwable2", """
                    // Paper start
                    if (throwable2 instanceof ThreadDeath) {
                        MinecraftServer.LOGGER.error("Main thread terminated by WatchDog due to hard crash", throwable2);
                        return;
                    }
                    // Paper end
        """);
        source.replace("MinecraftServer/runServer()/use org", """
                        //org.spigotmc.WatchdogThread.doStop(); // Spigot // Paper - move into stop
        """);
        source.replace("MinecraftServer/runServer()/call restore", """
                            //net.minecrell.terminalconsole.TerminalConsoleAppender.close(); // Paper - Move into stop
        """);
        source.replace("MinecraftServer/runServer()/call onServerExit", """
                        //io.papermc.paper.log.CustomLogManager.forceReset(); // Paper - Reset loggers after shutdown
                        //this.onServerExit(); // Paper - moved into stop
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
        source.replace("after MinecraftServer/pollTaskInternal()/use worldserver", "tail MinecraftServer/pollTaskInternal()/block [6/6]", """
                                ret = true; // Paper - force execution of all worlds, do not just bias the first
        """);
        source.replace("before MinecraftServer/pollTaskInternal()/return [3/3]", "tail MinecraftServer/pollTaskInternal()/block [3/6]", """
                    return ret; // Paper - force execution of all worlds, do not just bias the first
        """);
        source.insert("before MinecraftServer/tickServer(BooleanSupplier)/if [1/6]", """
                this.removeDisabledPluginsBlockingSleep(); // Paper - API to allow/disallow tick sleeping
        """);
        source.replace("MinecraftServer/tickServer(BooleanSupplier)/call isSprinting", """
                    if (this.playerList.getPlayerCount() == 0 && !this.tickRateManager.isSprinting() && this.pluginsBlockingSleep.isEmpty()) { // Paper - API to allow/disallow tick sleeping
        """);
        source.insert("before MinecraftServer/tickServer(BooleanSupplier)/if [4/6]", """
                        this.server.spark.tickStart(); // Paper - spark
        """);
        source.insert("before MinecraftServer/tickServer(BooleanSupplier)/call tickConnection", """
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
        source.replace("MinecraftServer/tickServer(BooleanSupplier)/call startTiming", """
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
                this.tickTimes5s.add(this.tickCount, k);
                this.tickTimes10s.add(this.tickCount, k);
                this.tickTimes60s.add(this.tickCount, k);
                // Paper end - Add tick times API and /mspt command
        """);
        source.replace("before MinecraftServer/tickServer(BooleanSupplier)/call stopTiming", "tail MinecraftServer/tickServer(BooleanSupplier)", "");
        source.replace("MinecraftServer/autoSave()/call startTiming", "");
        source.replace("before MinecraftServer/autoSave()/call stopTiming", "tail MinecraftServer/autoSave()", "");
        source.replace("before MinecraftServer/buildServerStatus()/return", "tail MinecraftServer/buildServerStatus()", """
                return new ServerStatus(io.papermc.paper.adventure.PaperAdventure.asVanilla(this.motd), Optional.of(serverping_serverpingplayersample), Optional.of(ServerStatus.Version.current()), Optional.ofNullable(this.statusIcon), this.enforceSecureProfile()); // Paper - Adventure
        """);
        source.replace("MinecraftServer/buildPlayerStatus()/j", """
                    int j = Math.min(list.size(), org.spigotmc.SpigotConfig.playerSample); // Paper - PaperServerListPingEvent
        """);
        source.replace("after MinecraftServer/tickChildren(BooleanSupplier)/call forEach", "before MinecraftServer/tickChildren(BooleanSupplier)/access server", "");
        source.replace("after MinecraftServer/tickChildren(BooleanSupplier)/access server", "after MinecraftServer/tickChildren(BooleanSupplier)/call stopTiming [1/8]", """
                // Paper start - Folia scheduler API
                ((io.papermc.paper.threadedregions.scheduler.FoliaGlobalRegionScheduler) Bukkit.getGlobalRegionScheduler()).tick();
                getAllLevels().forEach(level -> {
                    for (final Entity entity : level.getEntities().getAll()) {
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
        source.replace("before MinecraftServer/tickChildren(BooleanSupplier)/call startTiming [2/8]", "before MinecraftServer/tickChildren(BooleanSupplier)/call getFunctions", "");
        source.replace("after MinecraftServer/tickChildren(BooleanSupplier)/call getFunctions", "after MinecraftServer/tickChildren(BooleanSupplier)/call stopTiming [2/8]", "");
        source.replace("MinecraftServer/tickChildren(BooleanSupplier)/iterator", """
                //Iterator iterator = this.getAllLevels().iterator(); // Paper - Throw exception on world create while being ticked; moved down
        """);
        source.replace("before MinecraftServer/tickChildren(BooleanSupplier)/call startTiming [3/8]", "before MinecraftServer/tickChildren(BooleanSupplier)/call isEmpty", "");
        source.replace("MinecraftServer/tickChildren(BooleanSupplier)/call stopTiming [3/8]", "");
        source.replace("MinecraftServer/tickChildren(BooleanSupplier)/call startTiming [4/8]", "");
        source.replace("before MinecraftServer/tickChildren(BooleanSupplier)/equal_to", "after MinecraftServer/tickChildren(BooleanSupplier)/call send", """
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
        """);
        source.replace("MinecraftServer/tickChildren(BooleanSupplier)/call stopTiming [4/8]", "");
        source.insert("before MinecraftServer/tickChildren(BooleanSupplier)/block [6/12]", """
                this.isIteratingOverLevels = true; // Paper - Throw exception on world create while being ticked
                Iterator iterator = this.getAllLevels().iterator(); // Paper - Throw exception on world create while being ticked; move down
        """);
        source.insert("after MinecraftServer/tickChildren(BooleanSupplier)/worldserver", """
                    worldserver.hasPhysicsEvent = org.bukkit.event.block.BlockPhysicsEvent.getHandlerList().getRegisteredListeners().length > 0; // Paper - BlockPhysicsEvent
                    worldserver.hasEntityMoveEvent = io.papermc.paper.event.entity.EntityMoveEvent.getHandlerList().getRegisteredListeners().length > 0; // Paper - Add EntityMoveEvent
                    net.minecraft.world.level.block.entity.HopperBlockEntity.skipHopperEvents = worldserver.paperConfig().hopper.disableMoveEvent || org.bukkit.event.inventory.InventoryMoveItemEvent.getHandlerList().getRegisteredListeners().length == 0; // Paper - Perf: Optimize Hoppers
                    worldserver.updateLagCompensationTick(); // Paper - lag compensation
        """);
        source.replace("head MinecraftServer/tickChildren(BooleanSupplier)/block [8/12]", "before MinecraftServer/tickChildren(BooleanSupplier)/use shouldKeepTicking", "");
        source.replace("after MinecraftServer/tickChildren(BooleanSupplier)/use shouldKeepTicking", "before MinecraftServer/tickChildren(BooleanSupplier)/catch", "");
        source.insert("tail MinecraftServer/tickChildren(BooleanSupplier)/block [6/12]", """
                    worldserver.explosionDensityCache.clear(); // Paper - Optimize explosions
        """);
        source.insert("after MinecraftServer/tickChildren(BooleanSupplier)/block [6/12]", """
                this.isIteratingOverLevels = false; // Paper - Throw exception on world create while being ticked
        """);
        source.replace("before MinecraftServer/tickChildren(BooleanSupplier)/call startTiming [6/8]", "before MinecraftServer/tickChildren(BooleanSupplier)/call tickConnection", "");
        source.replace("after MinecraftServer/tickChildren(BooleanSupplier)/call tickConnection", "after MinecraftServer/tickChildren(BooleanSupplier)/call stopTiming [6/8]", "");
        source.replace("MinecraftServer/tickChildren(BooleanSupplier)/call startTiming [7/8]", "");
        source.replace("before MinecraftServer/tickChildren(BooleanSupplier)/call stopTiming [7/8]", "before MinecraftServer/tickChildren(BooleanSupplier)/conditional_and", "");
        source.replace("MinecraftServer/tickChildren(BooleanSupplier)/call startTiming [8/8]", "");
        source.replace("MinecraftServer/tickChildren(BooleanSupplier)/call stopTiming [8/8]", "");
        source.replace("head MinecraftServer/getServerModName()/block", "tail MinecraftServer/getServerModName()", """
                return io.papermc.paper.ServerBuildInfo.buildInfo().brandName(); // Paper
        """);
        source.replace("head MinecraftServer/sendSystemMessage(Component)/block", "tail MinecraftServer/sendSystemMessage(Component)", """
                MinecraftServer.LOGGER.info(io.papermc.paper.adventure.PaperAdventure.ANSI_SERIALIZER.serialize(io.papermc.paper.adventure.PaperAdventure.asAdventure(message))); // Paper - Log message with colors
        """);
        source.replace("before MinecraftServer/setDifficulty(Difficulty, boolean)", "after MinecraftServer/setDifficulty(Difficulty, boolean)/call forEach", """
            // Paper start - per level difficulty
            public void setDifficulty(ServerLevel level, Difficulty difficulty, boolean forceUpdate) {
                PrimaryLevelData worldData = level.serverLevelData;
                if (forceUpdate || !worldData.isDifficultyLocked()) {
                    worldData.setDifficulty(worldData.isHardcore() ? Difficulty.HARD : difficulty);
                    level.setSpawnSettings(worldData.getDifficulty() != Difficulty.PEACEFUL && ((DedicatedServer) this).settings.getProperties().spawnMonsters);
                    // this.getPlayerList().getPlayers().forEach(this::sendDifficultyUpdate);
                    // Paper end - per level difficulty
        """);
        source.replace("MinecraftServer/updateMobSpawningFlags()/use worldserver", """
                    worldserver.setSpawnSettings(worldserver.serverLevelData.getDifficulty() != Difficulty.PEACEFUL && ((DedicatedServer) this).settings.getProperties().spawnMonsters); // Paper - per level difficulty (from setDifficulty(ServerLevel, Difficulty, boolean))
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
        source.replace("MinecraftServer/executeIfPossible(Runnable)/throw", """
                    throw new io.papermc.paper.util.ServerStopRejectedExecutionException("Server already shutting down"); // Paper - do not prematurely disconnect players on stop
        """);
        source.insert("before MinecraftServer/reloadResources(Collection<String>)", """
            // Paper start - Add ServerResourcesReloadedEvent
            @Deprecated @io.papermc.paper.annotation.DoNotUse
        """);
        source.insert("head MinecraftServer/reloadResources(Collection<String>)", """
                return this.reloadResources(dataPacks, io.papermc.paper.event.server.ServerResourcesReloadedEvent.Cause.PLUGIN);
            }
            public CompletableFuture<Void> reloadResources(Collection<String> dataPacks, io.papermc.paper.event.server.ServerResourcesReloadedEvent.Cause cause) {
                // Paper end - Add ServerResourcesReloadedEvent
        """);
        source.replace("MinecraftServer/reloadResources(Collection<String>)/call map", """
                    return stream.<Pack>map(resourcepackrepository::getPack).filter(Objects::nonNull).map(Pack::open).collect(ImmutableList.toImmutableList()); // CraftBukkit - decompile error // Paper - decompile error // todo: is this needed anymore?
        """);
        source.replace("MinecraftServer/reloadResources(Collection<String>)/list", """
                    List<Registry.PendingTags<?>> list = TagLoader.loadTagsForExistingRegistries(resourcemanager, this.registries.compositeAccess(), io.papermc.paper.plugin.lifecycle.event.registrar.ReloadableRegistrarEvent.Cause.RELOAD); // Paper - tag lifecycle - add cause
        """);
        source.insert("after MinecraftServer/reloadResources(Collection<String>)/call thenCompose", """
                    io.papermc.paper.command.brigadier.PaperBrigadier.moveBukkitCommands(this.resources.managers().getCommands(), minecraftserver_reloadableresources.managers().commands); // Paper
        """);
        source.replace("MinecraftServer/reloadResources(Collection<String>)/access server", "");
        source.replace("MinecraftServer/reloadResources(Collection<String>)/call saveAll", """
                    this.potionBrewing = this.potionBrewing.reload(this.worldData.enabledFeatures()); // Paper - Custom Potion Mixes
                    // Paper start
                    if (Thread.currentThread() != this.serverThread) {
                        return;
                    }
                    // this.getPlayerList().saveAll(); // Paper - we don't need to save everything, just advancements // TODO Move this to a different patch
                    for (ServerPlayer player : this.getPlayerList().getPlayers()) {
                        player.getAdvancements().save();
                    }
                    // Paper end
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
        source.insert("before MinecraftServer/kickUnlistedPlayers(CommandSourceStack)/list", """
                    if (!((DedicatedServer) getServer()).getProperties().whiteList.get()) return; // Paper - whitelist not enabled
        """);
        source.replace("before MinecraftServer/kickUnlistedPlayers(CommandSourceStack)/use whitelist", "after MinecraftServer/kickUnlistedPlayers(CommandSourceStack)/use Component", """
                        if (!whitelist.isWhiteListed(entityplayer.getGameProfile()) && !this.getPlayerList().isOp(entityplayer.getGameProfile())) { // Paper - Fix kicking ops when whitelist is reloaded (MC-171420)
                            entityplayer.connection.disconnect(net.kyori.adventure.text.Component.text(org.spigotmc.SpigotConfig.whitelistMessage), org.bukkit.event.player.PlayerKickEvent.Cause.WHITELIST); // Paper - use configurable message & kick event cause
        """);
        source.replace("after MinecraftServer/dumpNativeModules(Path)", "before MinecraftServer/isDebugging()", """

            // Paper start - rewrite chunk system
            @Override
            public boolean isSameThread() {
                return ca.spottedleaf.moonrise.common.util.TickThread.isTickThread();
            }
            // Paper end - rewrite chunk system

            // CraftBukkit start
        """);
        source.replace("before MinecraftServer/getServer()", "after MinecraftServer/getServer()/annotation", "");
        source.replace("head MinecraftServer/getServer()/block", "tail MinecraftServer/getServer()", """
                return SERVER; // Paper
        """);
        source.replace("head MinecraftServer/logChatMessage(Component, ChatType.Bound, String)", "after MinecraftServer/logChatMessage(Component, ChatType.Bound, String)/s1", """
                // Paper start
                net.kyori.adventure.text.Component s1 = io.papermc.paper.adventure.PaperAdventure.asAdventure(params.decorate(message));
        """);
        source.replace("after MinecraftServer/logChatMessage(Component, ChatType.Bound, String)/not_equal_to", "tail MinecraftServer/logChatMessage(Component, ChatType.Bound, String)/block [2/3]", """
                    MinecraftServer.COMPONENT_LOGGER.info("[{}] {}", prefix, s1);
        """);
        source.replace("head MinecraftServer/logChatMessage(Component, ChatType.Bound, String)/block [3/3]", "tail MinecraftServer/logChatMessage(Component, ChatType.Bound, String)/block [3/3]", """
                    MinecraftServer.COMPONENT_LOGGER.info("{}", s1);
                    // Paper end
        """);
        source.replace("after MinecraftServer/logChatMessage(Component, ChatType.Bound, String)", "before MinecraftServer/chatExecutor", "\n");
        source.replace("before MinecraftServer/use com", "before MinecraftServer/getChatDecorator()", """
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
