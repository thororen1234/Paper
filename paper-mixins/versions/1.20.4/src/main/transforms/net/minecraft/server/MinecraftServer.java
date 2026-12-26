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
        source.replace("use jline", """
        // import jline.console.ConsoleReader; // Paper
        """);
        source.replace("access SpigotTimings", """
        import co.aikar.timings.MinecraftTimings; // Paper
        """);
        source.insert("before MinecraftServer/LOGGER", """
            private static MinecraftServer SERVER; // Paper
        """);
        source.insert("after MinecraftServer/LOGGER", """
            public static final net.kyori.adventure.text.logger.slf4j.ComponentLogger COMPONENT_LOGGER = net.kyori.adventure.text.logger.slf4j.ComponentLogger.logger(LOGGER.getName()); // Paper
        """);
        source.insert("after MinecraftServer/running", """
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
        source.replace("after MinecraftServer/console", "after MinecraftServer/type_cast", """
            public static int currentTick; // Paper - improve tick loop
        """);
        source.replace("MinecraftServer/forceTicks", """
            public boolean forceTicks; // Paper
        """);
        source.replace("after MinecraftServer/TICK_TIME", "before MinecraftServer/recentTps", """
            private static final int SAMPLE_INTERVAL = 20; // Paper - improve server tick loop
            @Deprecated(forRemoval = true) // Paper
        """);
        source.replace("after MinecraftServer/recentTps", "before MinecraftServer/spin(Function<Thread, S>)", """
            // Spigot end
            public final io.papermc.paper.configuration.PaperConfigurations paperConfigurations; // Paper - add paper configuration files
            public static long currentTickLong = 0L; // Paper - track current tick as a long
            public boolean isIteratingOverLevels = false; // Paper - Throw exception on world create while being ticked

            public volatile Thread shutdownThread; // Paper
            public volatile boolean abnormalExit = false; // Paper
            public static final long SERVER_INIT = System.nanoTime(); // Paper - Lag compensation

        """);
        source.replace("before MinecraftServer/spin(Function<Thread, S>)/thread", "before MinecraftServer/spin(Function<Thread, S>)/call get", """
                Thread thread = new io.papermc.paper.util.TickThread(() -> { // Paper - rewrite chunk system
        """);
        source.insert("before MinecraftServer/spin(Function<Thread, S>)/if", """
                thread.setPriority(Thread.NORM_PRIORITY+2); // Paper - Perf: Boost priority
        """);
        source.insert("after MinecraftServer/<init>(OptionSet, WorldLoader.DataLoadContext, Thread, LevelStorageSource.LevelStorageAccess, PackRepository, WorldStem, Proxy, DataFixer, Services, ChunkProgressListenerFactory)/call super", """
                SERVER = this; // Paper - better singleton
        """);
        source.insert("after MinecraftServer/<init>(OptionSet, WorldLoader.DataLoadContext, Thread, LevelStorageSource.LevelStorageAccess, PackRepository, WorldStem, Proxy, DataFixer, Services, ChunkProgressListenerFactory)/access commands", """
                // Paper start - Handled by TerminalConsoleAppender
        """);
        source.insert("before MinecraftServer/<init>(OptionSet, WorldLoader.DataLoadContext, Thread, LevelStorageSource.LevelStorageAccess, PackRepository, WorldStem, Proxy, DataFixer, Services, ChunkProgressListenerFactory)/equal_to", """
                /*
        """);
        source.insert("before MinecraftServer/<init>(OptionSet, WorldLoader.DataLoadContext, Thread, LevelStorageSource.LevelStorageAccess, PackRepository, WorldStem, Proxy, DataFixer, Services, ChunkProgressListenerFactory)/call getRuntime", """
                */
                // Paper end
        """);
        source.insert("tail MinecraftServer/<init>(OptionSet, WorldLoader.DataLoadContext, Thread, LevelStorageSource.LevelStorageAccess, PackRepository, WorldStem, Proxy, DataFixer, Services, ChunkProgressListenerFactory)", """
                this.paperConfigurations = services.paperConfigurations(); // Paper - add paper configuration files
        """);
        source.replace("after MinecraftServer/loadWorld0(String)/call checkName", "after MinecraftServer/loadWorld0(String)/if [15/18]", """
                    // Paper - fix and optimise world upgrading; move down
        """);
        source.replace("MinecraftServer/loadWorld0(String)/worldInfo", """
                    org.bukkit.generator.WorldInfo worldInfo = new org.bukkit.craftbukkit.generator.CraftWorldInfo(iworlddataserver, worldSession, org.bukkit.World.Environment.getEnvironment(dimension), worlddimension.type().value(), worlddimension.generator(), this.registryAccess()); // Paper - Expose vanilla BiomeProvider from WorldInfo
        """);
        source.insert("before MinecraftServer/loadWorld0(String)/worldKey", """
                    // Paper start - fix and optimise world upgrading
                    if (options.has("forceUpgrade")) {
                        net.minecraft.server.Main.convertWorldButItWorks(
                            dimensionKey, worldSession, DataFixers.getDataFixer(), worlddimension.generator().getTypeNameForDataFixer(), options.has("eraseCache")
                        );
                    }
                    // Paper end - fix and optimise world upgrading
        """);
        source.replace("MinecraftServer/loadWorld0(String)/call overworld", """
                        // Paper start - option to use the dimension_type to check if spawners should be added. I imagine mojang will add some datapack-y way of managing this in the future.
                        final List<CustomSpawner> spawners;
                        if (io.papermc.paper.configuration.GlobalConfiguration.get().misc.useDimensionTypeForCustomSpawners && this.registryAccess().registryOrThrow(Registries.DIMENSION_TYPE).getResourceKey(worlddimension.type().value()).orElseThrow() == net.minecraft.world.level.dimension.BuiltinDimensionTypes.OVERWORLD) {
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
                    //worldserver.entityManager.tick(); // SPIGOT-6526: Load pending entities so they are available to the API // Paper - rewrite chunk system, not required to "tick" anything
        """);
        source.insert("after MinecraftServer/loadWorld0(String)/block [39/39]", """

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
        source.insert("head MinecraftServer/prepareLevels(ChunkProgressListener, ServerLevel)", """
                ServerChunkCache chunkproviderserver = worldserver.getChunkSource(); // Paper - Configurable Keep Spawn Loaded range per world
        """);
        source.replace("after MinecraftServer/prepareLevels(ChunkProgressListener, ServerLevel)/assignment [1/3]", "before MinecraftServer/prepareLevels(ChunkProgressListener, ServerLevel)/call info", """
                // CraftBukkit end
                if (worldserver.getWorld().getKeepSpawnInMemory()) { // Paper - Configurable Keep Spawn Loaded range per world

        """);
        source.replace("after MinecraftServer/prepareLevels(ChunkProgressListener, ServerLevel)/call updateSpawnPos", "after MinecraftServer/prepareLevels(ChunkProgressListener, ServerLevel)/chunkproviderserver", """
                //ChunkProviderServer chunkproviderserver = worldserver.getChunkProvider(); // Paper - Configurable Keep Spawn Loaded range per world; move up
        """);
        source.replace("after MinecraftServer/prepareLevels(ChunkProgressListener, ServerLevel)/call getNanos", "after MinecraftServer/prepareLevels(ChunkProgressListener, ServerLevel)/call addRegionTicket", """
                // Paper start - Configurable Keep Spawn Loaded range per world
                int radiusBlocks = worldserver.paperConfig().spawn.keepSpawnLoadedRange * 16;
                int radiusChunks = radiusBlocks / 16 + ((radiusBlocks & 15) != 0 ? 1 : 0);
                int totalChunks = ((radiusChunks) * 2 + 1);
                totalChunks *= totalChunks;
                worldloadlistener.setChunkRadius(radiusBlocks / 16);
        """);
        source.replace("before MinecraftServer/prepareLevels(ChunkProgressListener, ServerLevel)/call getTickingGenerated", "after MinecraftServer/prepareLevels(ChunkProgressListener, ServerLevel)/if [1/3]", """
                worldserver.addTicketsForSpawn(radiusBlocks, blockposition);
                // Paper end - Configurable Keep Spawn Loaded range per world
        """);
        source.replace("after MinecraftServer/prepareLevels(ChunkProgressListener, ServerLevel)/expression_statement [7/12]", "before MinecraftServer/prepareLevels(ChunkProgressListener, ServerLevel)/if [2/3]", """
                // Iterator iterator = this.levels.values().iterator();
                } // Paper - Configurable Keep Spawn Loaded range per world

        """);
        source.replace("MinecraftServer/prepareLevels(ChunkProgressListener, ServerLevel)/call stop", """
                if (worldserver.getWorld().getKeepSpawnInMemory()) worldloadlistener.stop(); // Paper - Configurable Keep Spawn Loaded range per world
        """);
        source.replace("MinecraftServer/prepareLevels(ChunkProgressListener, ServerLevel)/call setSpawnSettings", """
                worldserver.setSpawnSettings(worldserver.serverLevelData.getDifficulty() != Difficulty.PEACEFUL && ((DedicatedServer) this).settings.getProperties().spawnMonsters, this.isSpawningAnimals()); // Paper - per level difficulty (from setDifficulty(ServerLevel, Difficulty, boolean))
        """);
        source.insert("head MinecraftServer/saveAllChunks(boolean, boolean, boolean)", """
                // Paper start - rewrite chunk system - add close param
                // This allows us to avoid double saving chunks by closing instead of saving then closing
                return this.saveAllChunks(suppressLogs, flush, force, false);
            }
            public boolean saveAllChunks(boolean suppressLogs, boolean flush, boolean force, boolean close) {
                // Paper end - rewrite chunk system - add close param
        """);
        source.replace("after MinecraftServer/saveAllChunks(boolean, boolean, boolean)/if [1/2]", "after MinecraftServer/saveAllChunks(boolean, boolean, boolean)/call save", """
                    // Paper start - rewrite chunk system
                    worldserver.save((ProgressListener) null, flush, worldserver.noSave && !force, close);
                    if (flush) {
                        MinecraftServer.LOGGER.info("ThreadedAnvilChunkStorage ({}): All chunks are saved", worldserver.getChunkSource().chunkMap.getStorageName());
                    }
                    // Paper end - rewrite chunk system
        """);
        source.replace("MinecraftServer/saveAllChunks(boolean, boolean, boolean)/call getStorageName", """
                        //MinecraftServer.LOGGER.info("ThreadedAnvilChunkStorage ({}): All chunks are saved", worldserver2.getChunkSource().chunkMap.getStorageName()); // Paper - move up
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
                if (!isSameThread()) {
                    MinecraftServer.LOGGER.info("Stopping main thread (Ignore any thread death message you see! - DO NOT REPORT THREAD DEATH TO PAPER)");
                    while (this.getRunningThread().isAlive()) {
                        this.getRunningThread().stop();
                        try {
                            Thread.sleep(1);
                        } catch (InterruptedException e) {}
                    }
                }
                // Paper end
        """);
        source.insert("after MinecraftServer/stopServer()/call info [1/4]", """
                Commands.COMMAND_SENDING_POOL.shutdownNow(); // Paper - Perf: Async command map building; Shutdown and don't bother finishing
                MinecraftTimings.stopServer(); // Paper
        """);
        source.insert("after MinecraftServer/stopServer()/call disablePlugins", """
                    this.server.waitForAsyncTasksShutdown(); // Paper - Wait for Async Tasks during shutdown
        """);
        source.replace("after MinecraftServer/stopServer()/call saveAll", "before MinecraftServer/stopServer()/ex", """
                    this.playerList.removeAll(this.isRestarting); // Paper
        """);
        source.replace("before MinecraftServer/stopServer()/call stream", "after MinecraftServer/stopServer()/block [13/19]", """
                this.saveAllChunks(false, true, false, true); // Paper - rewrite chunk system - move closing into here
        """);
        source.insert("before MinecraftServer/stopServer()/use org", """
                io.papermc.paper.util.MCUtil.asyncExecutor.shutdown(); // Paper
                try { io.papermc.paper.util.MCUtil.asyncExecutor.awaitTermination(30, java.util.concurrent.TimeUnit.SECONDS); // Paper
                } catch (java.lang.InterruptedException ignored) {} // Paper
        """);
        source.replace("MinecraftServer/stopServer()/call save", """
                    this.getProfileCache().save(false); // Paper - Perf: Async GameProfileCache saving
        """);
        source.insert("tail MinecraftServer/stopServer()", """
                // Paper start - move final shutdown items here
                LOGGER.info("Flushing Chunk IO");
                // Paper end - move final shutdown items here
                io.papermc.paper.chunk.system.io.RegionFileIOThread.close(true); // Paper - rewrite chunk system
                // Paper start - move final shutdown items here
                LOGGER.info("Closing Thread Pool");
                Util.shutdownExecutors(); // Paper
                LOGGER.info("Closing Server");
                try {
                    net.minecrell.terminalconsole.TerminalConsoleAppender.close(); // Paper - Use TerminalConsoleAppender
                } catch (Exception e) {
                }
                io.papermc.paper.log.CustomLogManager.forceReset(); // Paper - Reset loggers after shutdown
                this.onServerExit();
                // Paper end - move final shutdown items here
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
        source.replace("after MinecraftServer/calcTps(double, double, double)", "before MinecraftServer/runServer()", """
            // Spigot End

            public static volatile RuntimeException chunkSystemCrash; // Paper - rewrite chunk system

        """);
        source.insert("before MinecraftServer/runServer()/call initServer", """
                    long serverStartTime = Util.getNanos(); // Paper
        """);
        source.insert("before MinecraftServer/runServer()/call fill", """
                    // Paper start - move done tracking
                    LOGGER.info("Running delayed init tasks");
                    this.server.getScheduler().mainThreadHeartbeat(this.tickCount); // run all 1 tick delay tasks during init,
                    // this is going to be the first thing the tick process does anyways, so move done and run it after
                    // everything is init before watchdog tick.
                    // anything at 3+ won't be caught here but also will trip watchdog....
                    // tasks are default scheduled at -1 + delay, and first tick will tick at 1
                    String doneTime = String.format(java.util.Locale.ROOT, "%.3fs", (double) (Util.getNanos() - serverStartTime) / 1.0E9D);
                    LOGGER.info("Done ({})! For help, type \\"help\\"", doneTime);
                    // Paper end

                    org.spigotmc.WatchdogThread.tick(); // Paper
                    org.spigotmc.WatchdogThread.hasStarted = true; // Paper
        """);
        source.replace("after MinecraftServer/runServer()/call fill", "after MinecraftServer/runServer()/tickCount", """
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
        source.insert("before MinecraftServer/runServer()/i", """
                        // Paper start - rewrite chunk system
                        // guarantee that nothing can stop the server from halting if it can at least still tick
                        if (this.chunkSystemCrash != null) {
                            throw this.chunkSystemCrash;
                        }
                        // Paper end - rewrite chunk system
        """);
        source.replace("before MinecraftServer/runServer()/remainder", "tail MinecraftServer/runServer()/block [8/21]", """
                        ++MinecraftServer.currentTickLong; // Paper - track current tick as a long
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
        source.insert("after MinecraftServer/runServer()/if [5/9]", """
                        // Paper end - further improve server tick loop
        """);
        source.replace("MinecraftServer/runServer()/call currentTimeMillis", """
                        //MinecraftServer.currentTick = (int) (System.currentTimeMillis() / 50); // CraftBukkit // Paper - don't overwrite current tick time
                        lastTick = currentTime;
        """);
        source.insert("after MinecraftServer/runServer()/throwable", """
                    // Paper start
                    if (throwable instanceof ThreadDeath) {
                        MinecraftServer.LOGGER.error("Main thread terminated by WatchDog due to hard crash", throwable);
                        return;
                    }
                    // Paper end
        """);
        source.replace("MinecraftServer/runServer()/call doStop", """
                        //org.spigotmc.WatchdogThread.doStop(); // Spigot // Paper - move into stop
        """);
        source.replace("before MinecraftServer/runServer()/call restore", "before MinecraftServer/runServer()/ignored", """
                            //net.minecrell.terminalconsole.TerminalConsoleAppender.close(); // Paper - Move into stop
        """);
        source.replace("MinecraftServer/runServer()/call onServerExit", """
                        //io.papermc.paper.log.CustomLogManager.forceReset(); // Paper - Reset loggers after shutdown
                        //this.onServerExit(); // Paper - moved into stop
        """);
        source.insert("head MinecraftServer/haveTime()", """
                // Paper start
                if (this.forceTicks) {
                    return true;
                }
                // Paper end
        """);
        source.insert("before MinecraftServer/haveTime()/return", """
                if (isOversleep) return canOversleep(); // Paper - because of our changes, this logic is broken
        """);
        source.insert("after MinecraftServer/haveTime()", """

            // Paper start
            boolean isOversleep = false;
            private boolean canOversleep() {
                return this.mayHaveDelayedTasks && Util.getNanos() < this.delayedTasksMaxNextTickTimeNanos;
            }

            private boolean canSleepForTickNoOversleep() {
                return this.forceTicks || this.runningTask() || Util.getNanos() < this.nextTickTimeNanos;
            }
            // Paper end
        """);
        source.replace("head MinecraftServer/waitUntilNextTick()", "after MinecraftServer/waitUntilNextTick()/call runAllTasks", """
                //this.executeAll(); // Paper - move this into the tick method for timings
        """);
        source.replace("MinecraftServer/waitUntilNextTick()/return", """
                    return !this.canSleepForTickNoOversleep(); // Paper - move oversleep into full server tick
        """);
        source.insert("head MinecraftServer/wrapRunnable(Runnable)/block", """
                // Paper start - anything that does try to post to main during watchdog crash, run on watchdog
                if (this.hasStopped && Thread.currentThread().equals(shutdownThread)) {
                    runnable.run();
                    runnable = () -> {};
                }
                // Paper end
        """);
        source.insert("before MinecraftServer/pollTaskInternal()", """
            // Paper start - execute chunk tasks mid tick
            static final long CHUNK_TASK_QUEUE_BACKOFF_MIN_TIME = 25L * 1000L; // 25us
            static final long MAX_CHUNK_EXEC_TIME = 1000L; // 1us

            static final long TASK_EXECUTION_FAILURE_BACKOFF = 5L * 1000L; // 5us

            private static long lastMidTickExecute;
            private static long lastMidTickExecuteFailure;

            private boolean tickMidTickTasks() {
                // give all worlds a fair chance at by targetting them all.
                // if we execute too many tasks, that's fine - we have logic to correctly handle overuse of allocated time.
                boolean executed = false;
                for (ServerLevel world : this.getAllLevels()) {
                    long currTime = System.nanoTime();
                    if (currTime - world.lastMidTickExecuteFailure <= TASK_EXECUTION_FAILURE_BACKOFF) {
                        continue;
                    }
                    if (!world.getChunkSource().pollTask()) {
                        // we need to back off if this fails
                        world.lastMidTickExecuteFailure = currTime;
                    } else {
                        executed = true;
                    }
                }

                return executed;
            }

            public final void executeMidTickTasks() {
                org.spigotmc.AsyncCatcher.catchOp("mid tick chunk task execution");
                long startTime = System.nanoTime();
                if ((startTime - lastMidTickExecute) <= CHUNK_TASK_QUEUE_BACKOFF_MIN_TIME || (startTime - lastMidTickExecuteFailure) <= TASK_EXECUTION_FAILURE_BACKOFF) {
                    // it's shown to be bad to constantly hit the queue (chunk loads slow to a crawl), even if no tasks are executed.
                    // so, backoff to prevent this
                    return;
                }

                co.aikar.timings.MinecraftTimings.midTickChunkTasks.startTiming();
                try {
                    for (;;) {
                        boolean moreTasks = this.tickMidTickTasks();
                        long currTime = System.nanoTime();
                        long diff = currTime - startTime;

                        if (!moreTasks || diff >= MAX_CHUNK_EXEC_TIME) {
                            if (!moreTasks) {
                                lastMidTickExecuteFailure = currTime;
                            }

                            // note: negative values reduce the time
                            long overuse = diff - MAX_CHUNK_EXEC_TIME;
                            if (overuse >= (10L * 1000L * 1000L)) { // 10ms
                                // make sure something like a GC or dumb plugin doesn't screw us over...
                                overuse = 10L * 1000L * 1000L; // 10ms
                            }

                            double overuseCount = (double)overuse/(double)MAX_CHUNK_EXEC_TIME;
                            long extraSleep = (long)Math.round(overuseCount*CHUNK_TASK_QUEUE_BACKOFF_MIN_TIME);

                            lastMidTickExecute = currTime + extraSleep;
                            return;
                        }
                    }
                } finally {
                    co.aikar.timings.MinecraftTimings.midTickChunkTasks.stopTiming();
                }
            }
            // Paper end - execute chunk tasks mid tick

        """);
        source.insert("after MinecraftServer/pollTaskInternal()/use super", """
                    this.executeMidTickTasks(); // Paper - execute chunk tasks mid tick
        """);
        source.insert("before MinecraftServer/pollTaskInternal()/call haveTime", """
                    boolean ret = false; // Paper - force execution of all worlds, do not just bias the first
        """);
        source.replace("after MinecraftServer/pollTaskInternal()/call getChunkSource", "tail MinecraftServer/pollTaskInternal()/block [6/6]", """
                                ret = true; // Paper - force execution of all worlds, do not just bias the first
        """);
        source.replace("before MinecraftServer/pollTaskInternal()/return [3/3]", "tail MinecraftServer/pollTaskInternal()/block [3/6]", """
                    return ret; // Paper - force execution of all worlds, do not just bias the first
        """);
        source.replace("head MinecraftServer/tickServer(BooleanSupplier)", "before MinecraftServer/tickServer(BooleanSupplier)/i", """
                co.aikar.timings.TimingsManager.FULL_SERVER_TICK.startTiming(); // Paper
        """);
        source.insert("after MinecraftServer/tickServer(BooleanSupplier)/i", """

                // Paper start - move oversleep into full server tick
                isOversleep = true;MinecraftTimings.serverOversleep.startTiming();
                this.managedBlock(() -> {
                    return !this.canOversleep();
                });
                isOversleep = false;MinecraftTimings.serverOversleep.stopTiming();
                // Paper end
                new com.destroystokyo.paper.event.server.ServerTickStartEvent(this.tickCount+1).callEvent(); // Paper - Server Tick Events
        """);
        source.replace("after MinecraftServer/tickServer(BooleanSupplier)/prefix_decrement", "tail MinecraftServer/tickServer(BooleanSupplier)/block [3/3]", """
                // Paper start - Incremental chunk and player saving
                int playerSaveInterval = io.papermc.paper.configuration.GlobalConfiguration.get().playerAutoSave.rate;
                if (playerSaveInterval < 0) {
                    playerSaveInterval = autosavePeriod;
        """);
        source.replace("after MinecraftServer/tickServer(BooleanSupplier)/if [2/2]", "before MinecraftServer/tickServer(BooleanSupplier)/call push [2/2]", """
                this.profiler.push("save");
                final boolean fullSave = autosavePeriod > 0 && this.tickCount % autosavePeriod == 0;
                try {
                    this.isSaving = true;
                    if (playerSaveInterval > 0) {
                        this.playerList.saveAll(playerSaveInterval);
                    }
                    for (ServerLevel level : this.getAllLevels()) {
                        if (level.paperConfig().chunks.autoSaveInterval.value() > 0) {
                            level.saveIncrementally(fullSave);
                        }
                    }
                } finally {
                    this.isSaving = false;
                }
                this.profiler.pop();
                // Paper end - Incremental chunk and player saving
                io.papermc.paper.util.CachedLists.reset(); // Paper
                // Paper start - move executeAll() into full server tick timing
                try (co.aikar.timings.Timing ignored = MinecraftTimings.processTasksTimer.startTiming()) {
                    this.runAllTasks();
                }
                // Paper end
                // Paper start - Server Tick Events
                long endTime = System.nanoTime();
                long remaining = (TICK_TIME - (endTime - lastTick)) - catchupTime;
                new com.destroystokyo.paper.event.server.ServerTickEndEvent(this.tickCount, ((double)(endTime - lastTick) / 1000000D), remaining).callEvent();
                // Paper end - Server Tick Events
        """);
        source.insert("before MinecraftServer/tickServer(BooleanSupplier)/call logTickTime", """
                // Paper start - Add tick times API and /mspt command
                tickTimes5s.add(this.tickCount, j);
                tickTimes10s.add(this.tickCount, j);
                tickTimes60s.add(this.tickCount, j);
                // Paper end - Add tick times API and /mspt command
        """);
        source.replace("after MinecraftServer/tickServer(BooleanSupplier)/access WatchdogThread", "tail MinecraftServer/tickServer(BooleanSupplier)", """
                co.aikar.timings.TimingsManager.FULL_SERVER_TICK.stopTiming(); // Paper
        """);
        source.replace("before MinecraftServer/buildServerStatus()/return", "tail MinecraftServer/buildServerStatus()", """
                return new ServerStatus(io.papermc.paper.adventure.PaperAdventure.asVanilla(this.motd), Optional.of(serverping_serverpingplayersample), Optional.of(ServerStatus.Version.current()), Optional.ofNullable(this.statusIcon), this.enforceSecureProfile()); // Paper - Adventure
        """);
        source.replace("MinecraftServer/buildPlayerStatus()/j", """
                    int j = Math.min(list.size(), org.spigotmc.SpigotConfig.playerSample); // Paper - PaperServerListPingEvent
        """);
        source.replace("after MinecraftServer/tickChildren(BooleanSupplier)/call forEach", "before MinecraftServer/tickChildren(BooleanSupplier)/call getScheduler", """
                MinecraftTimings.bukkitSchedulerTimer.startTiming(); // Spigot // Paper
        """);
        source.replace("after MinecraftServer/tickChildren(BooleanSupplier)/call getScheduler", "before MinecraftServer/tickChildren(BooleanSupplier)/call push [1/3]", """
                MinecraftTimings.bukkitSchedulerTimer.stopTiming(); // Spigot // Paper
                // Paper start - Folia scheduler API
                ((io.papermc.paper.threadedregions.scheduler.FoliaGlobalRegionScheduler) Bukkit.getGlobalRegionScheduler()).tick();
                getAllLevels().forEach(level -> {
                    for (final Entity entity : level.getEntityLookup().getAllCopy()) { // Paper - rewrite chunk system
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
        source.replace("after MinecraftServer/tickChildren(BooleanSupplier)/call push [1/3]", "before MinecraftServer/tickChildren(BooleanSupplier)/call getFunctions", """
                MinecraftTimings.commandFunctionsTimer.startTiming(); // Spigot // Paper
        """);
        source.replace("after MinecraftServer/tickChildren(BooleanSupplier)/call getFunctions", "before MinecraftServer/tickChildren(BooleanSupplier)/call popPush [1/5]", """
                MinecraftTimings.commandFunctionsTimer.stopTiming(); // Spigot // Paper
        """);
        source.replace("MinecraftServer/tickChildren(BooleanSupplier)/iterator", """
                //Iterator iterator = this.getAllLevels().iterator(); // Paper - Throw exception on world create while being ticked; moved down
        """);
        source.replace("before MinecraftServer/tickChildren(BooleanSupplier)/call startTiming [3/8]", "before MinecraftServer/tickChildren(BooleanSupplier)/call isEmpty", """
                MinecraftTimings.processQueueTimer.startTiming(); // Spigot
        """);
        source.replace("after MinecraftServer/tickChildren(BooleanSupplier)/block [3/12]", "after MinecraftServer/tickChildren(BooleanSupplier)/call stopTiming [3/8]", """
                MinecraftTimings.processQueueTimer.stopTiming(); // Spigot
        """);
        source.replace("MinecraftServer/tickChildren(BooleanSupplier)/call startTiming [4/8]", """
                MinecraftTimings.timeUpdateTimer.startTiming(); // Spigot // Paper
        """);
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
        """);
        source.replace("after MinecraftServer/tickChildren(BooleanSupplier)/if [1/2]", "after MinecraftServer/tickChildren(BooleanSupplier)/call stopTiming [4/8]", """
                // Paper end - Perf: Optimize time updates
                MinecraftTimings.timeUpdateTimer.stopTiming(); // Spigot // Paper
        """);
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
        source.insert("after MinecraftServer/tickChildren(BooleanSupplier)/use shouldKeepTicking", """
                        // Paper start
                        for (final io.papermc.paper.chunk.SingleThreadChunkRegionManager regionManager : worldserver.getChunkSource().chunkMap.regionManagers) {
                            regionManager.recalculateRegions();
                        }
                        // Paper end
        """);
        source.insert("tail MinecraftServer/tickChildren(BooleanSupplier)/block [6/12]", """
                    worldserver.explosionDensityCache.clear(); // Paper - Optimize explosions
        """);
        source.insert("after MinecraftServer/tickChildren(BooleanSupplier)/block [6/12]", """
                this.isIteratingOverLevels = false; // Paper - Throw exception on world create while being ticked
        """);
        source.replace("after MinecraftServer/tickChildren(BooleanSupplier)/call popPush [2/5]", "before MinecraftServer/tickChildren(BooleanSupplier)/call getConnection", """
                MinecraftTimings.connectionTimer.startTiming(); // Spigot // Paper
        """);
        source.replace("after MinecraftServer/tickChildren(BooleanSupplier)/call getConnection", "before MinecraftServer/tickChildren(BooleanSupplier)/call popPush [3/5]", """
                MinecraftTimings.connectionTimer.stopTiming(); // Spigot // Paper
        """);
        source.replace("after MinecraftServer/tickChildren(BooleanSupplier)/call popPush [3/5]", "before MinecraftServer/tickChildren(BooleanSupplier)/call tick [4/5]", """
                MinecraftTimings.playerListTimer.startTiming(); // Spigot // Paper
        """);
        source.replace("after MinecraftServer/tickChildren(BooleanSupplier)/call tick [4/5]", "before MinecraftServer/tickChildren(BooleanSupplier)/conditional_and", """
                MinecraftTimings.playerListTimer.stopTiming(); // Spigot // Paper
        """);
        source.replace("before MinecraftServer/tickChildren(BooleanSupplier)/call startTiming [8/8]", "before MinecraftServer/tickChildren(BooleanSupplier)/i [2/2]", """
                MinecraftTimings.tickablesTimer.startTiming(); // Spigot // Paper
        """);
        source.replace("after MinecraftServer/tickChildren(BooleanSupplier)/block [11/12]", "after MinecraftServer/tickChildren(BooleanSupplier)/call stopTiming [8/8]", """
                MinecraftTimings.tickablesTimer.stopTiming(); // Spigot // Paper
        """);
        source.replace("head MinecraftServer/getServerModName()/block", "tail MinecraftServer/getServerModName()", """
                return "Paper"; // Paper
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
                    level.setSpawnSettings(worldData.getDifficulty() != Difficulty.PEACEFUL && ((DedicatedServer) this).settings.getProperties().spawnMonsters, this.isSpawningAnimals());
                    // this.getPlayerList().getPlayers().forEach(this::sendDifficultyUpdate);
                    // Paper end - per level difficulty
        """);
        source.replace("MinecraftServer/updateMobSpawningFlags()/expression_statement", """
                    worldserver.setSpawnSettings(worldserver.serverLevelData.getDifficulty() != Difficulty.PEACEFUL && ((DedicatedServer) this).settings.getProperties().spawnMonsters, this.isSpawningAnimals()); // Paper - per level difficulty (from setDifficulty(ServerLevel, Difficulty, boolean))
        """);
        source.insert("head MinecraftServer/getMotd()/block", """
                return net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer.legacySection().serialize(this.motd); // Paper - Adventure
            }

            public void setMotd(String motd) {
                // Paper start - Adventure
                this.motd = net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer.legacySection().deserializeOr(motd, net.kyori.adventure.text.Component.empty());
            }

            public net.kyori.adventure.text.Component motd() {
        """);
        source.replace("before MinecraftServer/setMotd(String)", "head MinecraftServer/setMotd(String)", """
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
        source.replace("MinecraftServer/reloadResources(Collection<String>)/call saveAll", """
                    net.minecraft.world.item.alchemy.PotionBrewing.reload(); // Paper - Custom Potion Mixes
                    // Paper start
                    if (Thread.currentThread() != this.serverThread) {
                        return;
                    }
                    // this.getPlayerList().saveAll(); // Paper - we don't need to save everything, just advancements
                    for (ServerPlayer player : this.getPlayerList().getPlayers()) {
                        player.getAdvancements().save();
                    }
                    // Paper end
        """);
        source.insert("after MinecraftServer/reloadResources(Collection<String>)/call onResourceManagerReload", """
                    org.bukkit.craftbukkit.block.data.CraftBlockData.reloadCache(); // Paper - cache block data strings; they can be defined by datapacks so refresh it here
                    new io.papermc.paper.event.server.ServerResourcesReloadedEvent(cause).callEvent(); // Paper - Add ServerResourcesReloadedEvent; fire after everything has been reloaded
        """);
        source.insert("before MinecraftServer/kickUnlistedPlayers(CommandSourceStack)/list", """
                    if (!((DedicatedServer) getServer()).getProperties().whiteList.get()) return; // Paper - whitelist not enabled
        """);
        source.replace("before MinecraftServer/kickUnlistedPlayers(CommandSourceStack)/logical_complement", "after MinecraftServer/kickUnlistedPlayers(CommandSourceStack)/string_literal", """
                        if (!whitelist.isWhiteListed(entityplayer.getGameProfile()) && !this.getPlayerList().isOp(entityplayer.getGameProfile())) { // Paper - Fix kicking ops when whitelist is reloaded (MC-171420)
                            entityplayer.connection.disconnect(org.spigotmc.SpigotConfig.whitelistMessage, org.bukkit.event.player.PlayerKickEvent.Cause.WHITELIST); // Paper - use configurable message
        """);
        source.replace("after MinecraftServer/dumpNativeModules(Path)", "before MinecraftServer/isDebugging()", """

            // Paper start - rewrite chunk system
            @Override
            public boolean isSameThread() {
                return io.papermc.paper.util.TickThread.isTickThread();
            }
            // Paper end - rewrite chunk system

            // CraftBukkit start
        """);
        source.replace("before MinecraftServer/getServer()", "head MinecraftServer/getServer()", "");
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
        source.replace("after MinecraftServer/logChatMessage(Component, ChatType.Bound, String)", "before MinecraftServer/chatExecutor", """

        """);
        source.replace("before MinecraftServer/call build", "before MinecraftServer/getChatDecorator()", """
                    new com.google.common.util.concurrent.ThreadFactoryBuilder().setDaemon(true).setNameFormat("Async Chat Thread - #%d").setUncaughtExceptionHandler(new net.minecraft.DefaultUncaughtExceptionHandlerWithName(net.minecraft.server.MinecraftServer.LOGGER)).build()); // Paper

        """);
        source.insert("before MinecraftServer/getChatDecorator()", """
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
        """);
    }
}
