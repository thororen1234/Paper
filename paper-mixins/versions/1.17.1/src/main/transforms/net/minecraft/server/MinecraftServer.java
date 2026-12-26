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
        source.insert("before use it", """
        import io.papermc.paper.adventure.PaperAdventure; // Paper
        """);
        source.replace("after access TextComponent", "before access Packet", "");
        source.insert("after access Vec3", """
        import net.minecraft.world.scores.PlayerTeam; // Paper
        """);
        source.replace("use jline", """
        // import jline.console.ConsoleReader; // Paper
        """);
        source.replace("before access SpigotTimings", "before access spigotmc", """
        import co.aikar.timings.MinecraftTimings; // Paper
        """);
        source.insert("before MinecraftServer/LOGGER", """
            private static MinecraftServer SERVER; // Paper
        """);
        source.insert("after MinecraftServer/running", """
            private volatile boolean isRestarting = false; // Paper - flag to signify we're attempting to restart
        """);
        source.insert("before MinecraftServer/keyPair", """
            // Paper start
            public final TickTimes tickTimes5s = new TickTimes(100);
            public final TickTimes tickTimes10s = new TickTimes(200);
            public final TickTimes tickTimes60s = new TickTimes(1200);
            // Paper end
        """);
        source.replace("before MinecraftServer/reader", "after MinecraftServer/type_cast", """
            //public ConsoleReader reader; // Paper
            public static int currentTick = 0; // Paper - Further improve tick loop
        """);
        source.insert("after MinecraftServer/autosavePeriod", """
            public boolean serverAutoSave = false; // Paper
        """);
        source.replace("MinecraftServer/forceTicks", """
            public boolean forceTicks; // Paper
        """);
        source.replace("after MinecraftServer/TICK_TIME", "before MinecraftServer/recentTps", """
            private static final int SAMPLE_INTERVAL = 20; // Paper
        """);
        source.replace("after MinecraftServer/slackActivityAccountant", "before MinecraftServer/spin(Function<Thread, S>)", """
            // Spigot end
            public static long currentTickLong = 0L; // Paper

            public volatile Thread shutdownThread; // Paper
            public volatile boolean abnormalExit = false; // Paper

        """);
        source.insert("after MinecraftServer/spin(Function<Thread, S>)/call set", """
                thread.setPriority(Thread.NORM_PRIORITY+2); // Paper - boost priority
        """);
        source.insert("before MinecraftServer/<init>(OptionSet, DataPackConfig, Thread, RegistryAccess.RegistryHolder, LevelStorageSource.LevelStorageAccess, WorldData, PackRepository, Proxy, DataFixer, ServerResources, MinecraftSessionService, GameProfileRepository, GameProfileCache, ChunkProgressListenerFactory)", """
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
        source.insert("after MinecraftServer/<init>(OptionSet, DataPackConfig, Thread, RegistryAccess.RegistryHolder, LevelStorageSource.LevelStorageAccess, WorldData, PackRepository, Proxy, DataFixer, ServerResources, MinecraftSessionService, GameProfileRepository, GameProfileCache, ChunkProgressListenerFactory)/call super", """
                SERVER = this; // Paper - better singleton
        """);
        source.insert("after MinecraftServer/<init>(OptionSet, DataPackConfig, Thread, RegistryAccess.RegistryHolder, LevelStorageSource.LevelStorageAccess, WorldData, PackRepository, Proxy, DataFixer, ServerResources, MinecraftSessionService, GameProfileRepository, GameProfileCache, ChunkProgressListenerFactory)/access commands", """
                // Paper start - Handled by TerminalConsoleAppender
        """);
        source.insert("before MinecraftServer/<init>(OptionSet, DataPackConfig, Thread, RegistryAccess.RegistryHolder, LevelStorageSource.LevelStorageAccess, WorldData, PackRepository, Proxy, DataFixer, ServerResources, MinecraftSessionService, GameProfileRepository, GameProfileCache, ChunkProgressListenerFactory)/equal_to", """
                /*
        """);
        source.insert("before MinecraftServer/<init>(OptionSet, DataPackConfig, Thread, RegistryAccess.RegistryHolder, LevelStorageSource.LevelStorageAccess, WorldData, PackRepository, Proxy, DataFixer, ServerResources, MinecraftSessionService, GameProfileRepository, GameProfileCache, ChunkProgressListenerFactory)/call getRuntime", """
                */
                // Paper end
        """);
        source.replace("after MinecraftServer/loadWorld(String)/call checkName", "after MinecraftServer/loadWorld(String)/if [14/20]", """
                    // Paper - move down
        """);
        source.replace("after MinecraftServer/loadWorld(String)/list", "after MinecraftServer/loadWorld(String)/call get", """
                    // Paper start - Use correct LevelStem registry
                    final LevelStem worlddimension;
                    if (dimensionKey == LevelStem.END || dimensionKey == LevelStem.NETHER) {
                        worlddimension = generatorsettings.dimensions().get(dimensionKey);
                    } else {
                        worlddimension = registrymaterials.get(dimensionKey);
                    }
                    // Paper end
        """);
        source.insert("after MinecraftServer/loadWorld(String)/if [17/20]", """

                    // Paper start - fix and optimise world upgrading
                    if (options.has("forceUpgrade")) {
                        net.minecraft.server.Main.convertWorldButItWorks(
                                dimensionKey, Level.getDimensionKey(dimensionmanager), worldSession, DataFixers.getDataFixer(), options.has("eraseCache")
                        );
                    }
                    // Paper end - fix and optimise world upgrading
        """);
        source.insert("after MinecraftServer/loadWorld(String)/worldserver", """
                    worldserver.paperConfig.removeOldValues(); // Paper - callback for clearing old config options, after any migrations have taken place
        """);
        source.insert("after MinecraftServer/loadWorld(String)/block [38/38]", """

                // Paper start - Handle collideRule team for player collision toggle
                final ServerScoreboard scoreboard = this.getScoreboard();
                final java.util.Collection<String> toRemove = scoreboard.getPlayerTeams().stream().filter(team -> team.getName().startsWith("collideRule_")).map(PlayerTeam::getName).collect(java.util.stream.Collectors.toList());
                for (String teamName : toRemove) {
                    scoreboard.removePlayerTeam(scoreboard.getPlayerTeam(teamName)); // Clean up after ourselves
                }

                if (!com.destroystokyo.paper.PaperConfig.enablePlayerCollisions) {
                    this.getPlayerList().collideRuleTeamName = org.apache.commons.lang3.StringUtils.left("collideRule_" + java.util.concurrent.ThreadLocalRandom.current().nextInt(), 16);
                    PlayerTeam collideTeam = scoreboard.addPlayerTeam(this.getPlayerList().collideRuleTeamName);
                    collideTeam.setSeeFriendlyInvisibles(false); // Because we want to mimic them not being on a team at all
                }
                // Paper end
        """);
        source.replace("after MinecraftServer/setInitialSpawn(ServerLevel, ServerLevelData, boolean, boolean)/chunkgenerator", "after MinecraftServer/setInitialSpawn(ServerLevel, ServerLevelData, boolean, boolean)/chunkcoordintpair", """
                    // Paper start - moved down
        """);
        source.replace("after MinecraftServer/setInitialSpawn(ServerLevel, ServerLevelData, boolean, boolean)/if [2/11]", "before MinecraftServer/setInitialSpawn(ServerLevel, ServerLevelData, boolean, boolean)/if [5/11]", """
                    // CraftBukkit end
                    // Paper start - if the generator created a spawn for us, then there is no need for us to also create a spawn -
                    // only do it if the generator did not
                    BiomeSource worldchunkmanager = chunkgenerator.getBiomeSource();
                    Random random = new Random(world.getSeed());
                    BlockPos blockposition = worldchunkmanager.findBiomeHorizontal(0, world.getSeaLevel(), 0, 256, (biomebase) -> {
                        return biomebase.getMobSettings().playerSpawnFriendly();
                    }, random);
                    ChunkPos chunkcoordintpair = blockposition == null ? new ChunkPos(0, 0) : new ChunkPos(blockposition);
                    // Paper end

        """);
        source.replace("head MinecraftServer/loadSpawn(ChunkProgressListener, ServerLevel)", "after MinecraftServer/loadSpawn(ChunkProgressListener, ServerLevel)/if [1/3]", """
                ServerChunkCache chunkproviderserver = worldserver.getChunkSource(); // Paper
        """);
        source.replace("after MinecraftServer/loadSpawn(ChunkProgressListener, ServerLevel)/assignment [1/3]", "before MinecraftServer/loadSpawn(ChunkProgressListener, ServerLevel)/call info", """
                // CraftBukkit end
                if (worldserver.getWorld().getKeepSpawnInMemory()) { // Paper

        """);
        source.replace("after MinecraftServer/loadSpawn(ChunkProgressListener, ServerLevel)/call updateSpawnPos", "after MinecraftServer/loadSpawn(ChunkProgressListener, ServerLevel)/chunkproviderserver", """
                //ChunkProviderServer chunkproviderserver = worldserver.getChunkProvider(); // Paper - move up
        """);
        source.replace("after MinecraftServer/loadSpawn(ChunkProgressListener, ServerLevel)/call getMillis", "after MinecraftServer/loadSpawn(ChunkProgressListener, ServerLevel)/call addRegionTicket", """
                // Paper start - configurable spawn reason
                int radiusBlocks = worldserver.paperConfig.keepLoadedRange;
                int radiusChunks = radiusBlocks / 16 + ((radiusBlocks & 15) != 0 ? 1 : 0);
                int totalChunks = ((radiusChunks) * 2 + 1);
                totalChunks *= totalChunks;
                worldloadlistener.setChunkRadius(radiusBlocks / 16);
        """);
        source.replace("before MinecraftServer/loadSpawn(ChunkProgressListener, ServerLevel)/call getTickingGenerated", "after MinecraftServer/loadSpawn(ChunkProgressListener, ServerLevel)/block [3/6]", """
                worldserver.addTicketsForSpawn(radiusBlocks, blockposition);
                // Paper end
        """);
        source.replace("after MinecraftServer/loadSpawn(ChunkProgressListener, ServerLevel)/expression_statement [8/14]", "before MinecraftServer/loadSpawn(ChunkProgressListener, ServerLevel)/if [2/3]", """
                // Iterator iterator = this.worldServer.values().iterator();
                }

        """);
        source.replace("before MinecraftServer/loadSpawn(ChunkProgressListener, ServerLevel)/call stop", "after MinecraftServer/loadSpawn(ChunkProgressListener, ServerLevel)/int_literal [4/4]", """
                if (worldserver.getWorld().getKeepSpawnInMemory()) worldloadlistener.stop(); // Paper
                chunkproviderserver.getLightEngine().setTaskPerBatch(worldserver.paperConfig.lightQueueSize); // Paper - increase light queue size
        """);
        source.replace("MinecraftServer/loadSpawn(ChunkProgressListener, ServerLevel)/call setSpawnSettings", """
                worldserver.setSpawnSettings(worldserver.serverLevelData.getDifficulty() != Difficulty.PEACEFUL && ((DedicatedServer) this).settings.getProperties().spawnMonsters, this.isSpawningAnimals()); // Paper - per level difficulty (from setDifficulty(ServerLevel, Difficulty, boolean))
        """);
        source.insert("before MinecraftServer/stopLock", """
            public volatile boolean hasFullyShutdown = false; // Paper
            private boolean hasLoggedStop = false; // Paper
        """);
        source.insert("after MinecraftServer/stopServer()/synchronized", """
                if (!hasLoggedStop && isDebugging()) io.papermc.paper.util.TraceUtil.dumpTraceForThread("Server stopped"); // Paper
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
                MinecraftTimings.stopServer(); // Paper
        """);
        source.insert("after MinecraftServer/stopServer()/call disablePlugins", """
                    this.server.waitForAsyncTasksShutdown(); // Paper
        """);
        source.replace("before MinecraftServer/stopServer()/call saveAll", "before MinecraftServer/stopServer()/ex", """
                    this.playerList.removeAll(this.isRestarting); // Paper
        """);
        source.insert("before MinecraftServer/stopServer()/use org", """
                MCUtil.asyncExecutor.shutdown(); // Paper
                try { MCUtil.asyncExecutor.awaitTermination(30, java.util.concurrent.TimeUnit.SECONDS); // Paper
                } catch (java.lang.InterruptedException ignored) {} // Paper
        """);
        source.replace("MinecraftServer/stopServer()/call save", """
                    this.getProfileCache().save(false); // Paper
        """);
        source.replace("after MinecraftServer/stopServer()/if [8/8]", "tail MinecraftServer/stopServer()", """
                // Spigot end
                // Paper start - move final shutdown items here
                LOGGER.info("Flushing Chunk IO");
                com.destroystokyo.paper.io.PaperFileIOThread.Holder.INSTANCE.close(true, true); // Paper
                LOGGER.info("Closing Thread Pool");
                Util.shutdownExecutors(); // Paper
                LOGGER.info("Closing Server");
                try {
                    net.minecrell.terminalconsole.TerminalConsoleAppender.close(); // Paper - Use TerminalConsoleAppender
                } catch (Exception e) {
                }
                this.onServerExit();
                // Paper end
        """);
        source.insert("head MinecraftServer/halt(boolean)", """
                // Paper start - allow passing of the intent to restart
                this.safeShutdown(flag, false);
            }
            public void safeShutdown(boolean flag, boolean isRestarting) {
                this.isRestarting = isRestarting;
                this.hasLoggedStop = true; // Paper
                if (isDebugging()) io.papermc.paper.util.TraceUtil.dumpTraceForThread("Server stopped"); // Paper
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
            // Paper End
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
        source.replace("MinecraftServer/runServer()/curTime", """
                        long start = System.nanoTime(), curTime, tickSection = start; // Paper - Further improve server tick loop
                        lastTick = start - TICK_TIME; // Paper
        """);
        source.replace("MinecraftServer/runServer()/i", """
                            long i = ((curTime = System.nanoTime()) / (1000L * 1000L)) - this.nextTickTime; // Paper
        """);
        source.replace("MinecraftServer/runServer()/call warn", """
                                    MinecraftServer.LOGGER.warn("Can't keep up! Is the server overloaded? Running {}ms or {} ticks behind", i, j);
        """);
        source.replace("MinecraftServer/runServer()/equal_to", """
                            ++MinecraftServer.currentTickLong; // Paper
                            if ( ++MinecraftServer.currentTick % MinecraftServer.SAMPLE_INTERVAL == 0 )
        """);
        source.replace("before MinecraftServer/runServer()/currentTps", "after MinecraftServer/runServer()/assignment [6/16]", """
                                final long diff = curTime - tickSection;
                                java.math.BigDecimal currentTps = TPS_BASE.divide(new java.math.BigDecimal(diff), 30, java.math.RoundingMode.HALF_UP);
                                tps1.add(currentTps, diff);
                                tps5.add(currentTps, diff);
                                tps15.add(currentTps, diff);
                                // Backwards compat with bad plugins
                                this.recentTps[0] = tps1.getAverage();
                                this.recentTps[1] = tps5.getAverage();
                                this.recentTps[2] = tps15.getAverage();
                                // Paper end
        """);
        source.replace("MinecraftServer/runServer()/call currentTimeMillis", """
                            //MinecraftServer.currentTick = (int) (System.currentTimeMillis() / 50); // CraftBukkit // Paper - don't overwrite current tick time
                            lastTick = curTime;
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
                        //this.exit(); // Paper - moved into stop
        """);
        source.insert("before MinecraftServer/haveTime()/return", """
                if (isOversleep) return canOversleep();// Paper - because of our changes, this logic is broken
        """);
        source.insert("after MinecraftServer/haveTime()", """

            // Paper start
            boolean isOversleep = false;
            private boolean canOversleep() {
                return this.mayHaveDelayedTasks && Util.getMillis() < this.delayedTasksMaxNextTickTime;
            }

            private boolean canSleepForTickNoOversleep() {
                return this.forceTicks || this.runningTask() || Util.getMillis() < this.nextTickTime;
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
        source.insert("after MinecraftServer/pollTaskInternal()/use super", """
                    this.executeMidTickTasks(); // Paper - execute chunk tasks mid tick
        """);
        source.replace("head MinecraftServer/tickServer(BooleanSupplier)", "before MinecraftServer/tickServer(BooleanSupplier)/call tickStarted", """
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
                new com.destroystokyo.paper.event.server.ServerTickStartEvent(this.tickCount+1).callEvent(); // Paper
        """);
        source.replace("before MinecraftServer/tickServer(BooleanSupplier)/call min", "before MinecraftServer/tickServer(BooleanSupplier)/j", """
                    GameProfile[] agameprofile = new GameProfile[Math.min(this.getPlayerCount(), org.spigotmc.SpigotConfig.playerSample)]; // Paper
        """);
        source.replace("before MinecraftServer/tickServer(BooleanSupplier)/access autosavePeriod", "after MinecraftServer/tickServer(BooleanSupplier)/call debug [1/2]", """
                // if (this.autosavePeriod > 0 && this.tickCount % this.autosavePeriod == 0) { // CraftBukkit // Paper - move down
                //     MinecraftServer.LOGGER.debug("Autosave started"); // Paper
                serverAutoSave = (autosavePeriod > 0 && this.tickCount % autosavePeriod == 0); // Paper
                // Paper start
                int playerSaveInterval = com.destroystokyo.paper.PaperConfig.playerAutoSaveRate;
                if (playerSaveInterval < 0) {
                    playerSaveInterval = autosavePeriod;
                }
                // Paper end
        """);
        source.replace("before MinecraftServer/tickServer(BooleanSupplier)/call saveAll", "after MinecraftServer/tickServer(BooleanSupplier)/boolean_literal", """
                if (playerSaveInterval > 0) { // Paper
                    this.playerList.savePlayers(playerSaveInterval); // Paper
                    // this.saveAllChunks(true, false, false); // Paper - saved incrementally below
                } // Paper start
                for (ServerLevel level : this.getAllLevels()) {
                    if (level.paperConfig.autoSavePeriod > 0) {
                        level.saveIncrementally(this.serverAutoSave);
                    }
                }
                // Paper end
        """);
        source.replace("after MinecraftServer/tickServer(BooleanSupplier)/call pop [1/3]", "after MinecraftServer/tickServer(BooleanSupplier)/if [2/4]", """
                    // MinecraftServer.LOGGER.debug("Autosave finished"); // Paper
                //} // Paper
        """);
        source.insert("before MinecraftServer/tickServer(BooleanSupplier)/call pop [2/3]", """
                io.papermc.paper.util.CachedLists.reset(); // Paper
        """);
        source.insert("after MinecraftServer/tickServer(BooleanSupplier)/call pop [2/3]", """

                // Paper start - move executeAll() into full server tick timing
                try (co.aikar.timings.Timing ignored = MinecraftTimings.processTasksTimer.startTiming()) {
                    this.runAllTasks();
                }
                // Paper end

                // Paper start
                long endTime = System.nanoTime();
                long remaining = (TICK_TIME - (endTime - lastTick)) - catchupTime;
                new com.destroystokyo.paper.event.server.ServerTickEndEvent(this.tickCount, ((double)(endTime - lastTick) / 1000000D), remaining).callEvent();
                // Paper end

        """);
        source.insert("before MinecraftServer/tickServer(BooleanSupplier)/call logFrameDuration", """
                // Paper start
                tickTimes5s.add(this.tickCount, l);
                tickTimes10s.add(this.tickCount, l);
                tickTimes60s.add(this.tickCount, l);
                // Paper end

        """);
        source.replace("after MinecraftServer/tickServer(BooleanSupplier)/call tickEnded", "tail MinecraftServer/tickServer(BooleanSupplier)", """
                co.aikar.timings.TimingsManager.FULL_SERVER_TICK.stopTiming(); // Paper
        """);
        source.replace("head MinecraftServer/tickChildren(BooleanSupplier)", "before MinecraftServer/tickChildren(BooleanSupplier)/call getScheduler", """
                MinecraftTimings.bukkitSchedulerTimer.startTiming(); // Spigot // Paper
        """);
        source.replace("after MinecraftServer/tickChildren(BooleanSupplier)/call getScheduler", "before MinecraftServer/tickChildren(BooleanSupplier)/call push [1/3]", """
                MinecraftTimings.bukkitSchedulerTimer.stopTiming(); // Spigot // Paper
        """);
        source.replace("after MinecraftServer/tickChildren(BooleanSupplier)/call push [1/3]", "before MinecraftServer/tickChildren(BooleanSupplier)/call getFunctions", """
                MinecraftTimings.commandFunctionsTimer.startTiming(); // Spigot // Paper
        """);
        source.replace("after MinecraftServer/tickChildren(BooleanSupplier)/call getFunctions", "before MinecraftServer/tickChildren(BooleanSupplier)/call popPush [1/4]", """
                MinecraftTimings.commandFunctionsTimer.stopTiming(); // Spigot // Paper
        """);
        source.replace("before MinecraftServer/tickChildren(BooleanSupplier)/call startTiming [3/8]", "before MinecraftServer/tickChildren(BooleanSupplier)/call isEmpty", """
                MinecraftTimings.processQueueTimer.startTiming(); // Spigot
        """);
        source.replace("after MinecraftServer/tickChildren(BooleanSupplier)/block [2/12]", "after MinecraftServer/tickChildren(BooleanSupplier)/call stopTiming [3/8]", """
                MinecraftTimings.processQueueTimer.stopTiming(); // Spigot
        """);
        source.replace("MinecraftServer/tickChildren(BooleanSupplier)/call startTiming [4/8]", """
                MinecraftTimings.timeUpdateTimer.startTiming(); // Spigot // Paper
        """);
        source.replace("before MinecraftServer/tickChildren(BooleanSupplier)/equal_to", "after MinecraftServer/tickChildren(BooleanSupplier)/call send", """
                // Paper start - optimize time updates
                for (final ServerLevel world : this.getAllLevels()) {
                    final boolean doDaylight = world.getGameRules().getBoolean(GameRules.RULE_DAYLIGHT);
                    final long dayTime = world.getDayTime();
                    long worldTime = world.getGameTime();
                    final ClientboundSetTimePacket worldPacket = new ClientboundSetTimePacket(worldTime, dayTime, doDaylight);
                    for (Player entityhuman : world.players()) {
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
                // Paper end
                MinecraftTimings.timeUpdateTimer.stopTiming(); // Spigot // Paper
        """);
        source.insert("after MinecraftServer/tickChildren(BooleanSupplier)/call next", """
                    worldserver.hasPhysicsEvent =  org.bukkit.event.block.BlockPhysicsEvent.getHandlerList().getRegisteredListeners().length > 0; // Paper
                    worldserver.hasEntityMoveEvent =  io.papermc.paper.event.entity.EntityMoveEvent.getHandlerList().getRegisteredListeners().length > 0; // Paper
                    net.minecraft.world.level.block.entity.HopperBlockEntity.skipHopperEvents = worldserver.paperConfig.disableHopperMoveEvents || org.bukkit.event.inventory.InventoryMoveItemEvent.getHandlerList().getRegisteredListeners().length == 0; // Paper
        """);
        source.insert("after MinecraftServer/tickChildren(BooleanSupplier)/use shouldKeepTicking", """
                        // Paper start
                        for (final io.papermc.paper.chunk.SingleThreadChunkRegionManager regionManager : worldserver.getChunkSource().chunkMap.regionManagers) {
                            regionManager.recalculateRegions();
                        }
                        // Paper end
        """);
        source.insert("after MinecraftServer/tickChildren(BooleanSupplier)/t", """
                            if (throwable instanceof ThreadDeath) { throw (ThreadDeath)throwable; } // Paper
        """);
        source.insert("tail MinecraftServer/tickChildren(BooleanSupplier)/block [5/12]", """
                    worldserver.explosionDensityCache.clear(); // Paper - Optimize explosions
        """);
        source.replace("after MinecraftServer/tickChildren(BooleanSupplier)/call popPush [2/4]", "before MinecraftServer/tickChildren(BooleanSupplier)/call getConnection", """
                MinecraftTimings.connectionTimer.startTiming(); // Spigot
        """);
        source.replace("after MinecraftServer/tickChildren(BooleanSupplier)/call getConnection", "before MinecraftServer/tickChildren(BooleanSupplier)/call popPush [3/4]", """
                MinecraftTimings.connectionTimer.stopTiming(); // Spigot
        """);
        source.replace("after MinecraftServer/tickChildren(BooleanSupplier)/call popPush [3/4]", "before MinecraftServer/tickChildren(BooleanSupplier)/access playerList", """
                MinecraftTimings.playerListTimer.startTiming(); // Spigot // Paper
        """);
        source.replace("after MinecraftServer/tickChildren(BooleanSupplier)/access playerList", "before MinecraftServer/tickChildren(BooleanSupplier)/use SharedConstants", """
                MinecraftTimings.playerListTimer.stopTiming(); // Spigot // Paper
        """);
        source.replace("before MinecraftServer/tickChildren(BooleanSupplier)/call startTiming [8/8]", "before MinecraftServer/tickChildren(BooleanSupplier)/i [2/2]", """
                MinecraftTimings.tickablesTimer.startTiming(); // Spigot // Paper
        """);
        source.replace("after MinecraftServer/tickChildren(BooleanSupplier)/block [12/12]", "after MinecraftServer/tickChildren(BooleanSupplier)/call stopTiming [8/8]", """
                MinecraftTimings.tickablesTimer.stopTiming(); // Spigot // Paper
        """);
        source.replace("head MinecraftServer/getServerModName()/block", "tail MinecraftServer/getServerModName()", """
                return "Paper"; // Paper - Paper > // Spigot - Spigot > // CraftBukkit - cb > vanilla!
        """);
        source.replace("head MinecraftServer/sendMessage(Component, UUID)/block", "tail MinecraftServer/sendMessage(Component, UUID)", """
                MinecraftServer.LOGGER.info(PaperAdventure.LEGACY_SECTION_UXRC.serialize(PaperAdventure.asAdventure(message))); // Paper - Log message with colors
        """);
        source.replace("before MinecraftServer/setDifficulty(Difficulty, boolean)", "after MinecraftServer/setDifficulty(Difficulty, boolean)/call forEach", """
            // Paper start - remember per level difficulty
            public void setDifficulty(ServerLevel level, Difficulty difficulty, boolean forceUpdate) {
                PrimaryLevelData worldData = level.serverLevelData;
                if (forceUpdate || !worldData.isDifficultyLocked()) {
                    worldData.setDifficulty(worldData.isHardcore() ? Difficulty.HARD : difficulty);
                    level.setSpawnSettings(worldData.getDifficulty() != Difficulty.PEACEFUL && ((DedicatedServer) this).settings.getProperties().spawnMonsters, this.isSpawningAnimals());
                    // this.getPlayerList().getPlayers().forEach(this::sendDifficultyUpdate);
                    // Paper end
        """);
        source.replace("MinecraftServer/updateMobSpawningFlags()/expression_statement", """
                    worldserver.setSpawnSettings(worldserver.serverLevelData.getDifficulty() != Difficulty.PEACEFUL && ((DedicatedServer) this).settings.getProperties().spawnMonsters, this.isSpawningAnimals()); // Paper - per level difficulty (from setDifficulty(ServerLevel, Difficulty, boolean))
        """);
        source.insert("before MinecraftServer/reloadResources(Collection<String>)", """
            // Paper start - add cause
            @Deprecated
        """);
        source.insert("head MinecraftServer/reloadResources(Collection<String>)", """
                return this.reloadResources(datapacks, io.papermc.paper.event.server.ServerResourcesReloadedEvent.Cause.PLUGIN);
            }
            public CompletableFuture<Void> reloadResources(Collection<String> datapacks, io.papermc.paper.event.server.ServerResourcesReloadedEvent.Cause cause) {
                // Paper end
        """);
        source.replace("MinecraftServer/reloadResources(Collection<String>)/call map", """
                    return stream.<Pack>map(resourcepackrepository::getPack).filter(Objects::nonNull).map(Pack::open).collect(ImmutableList.toImmutableList()); // CraftBukkit - decompile error // Paper - decompile error
        """);
        source.replace("MinecraftServer/reloadResources(Collection<String>)/call saveAll", """
                    new io.papermc.paper.event.server.ServerResourcesReloadedEvent(cause).callEvent(); // Paper
                    if (Thread.currentThread() != this.serverThread) return; // Paper
                    //this.getPlayerList().savePlayers(); // Paper - we don't need to do this
        """);
        source.insert("after MinecraftServer/reloadResources(Collection<String>)/call getResourceManager", """
                    org.bukkit.craftbukkit.block.data.CraftBlockData.reloadCache(); // Paper - cache block data strings, they can be defined by datapacks so refresh it here
        """);
        source.insert("before MinecraftServer/kickUnlistedPlayers(CommandSourceStack)/list", """
                    if (!((DedicatedServer)getServer()).getProperties().whiteList.get()) return; // Paper - white list not enabled
        """);
        source.replace("before MinecraftServer/kickUnlistedPlayers(CommandSourceStack)/logical_complement", "after MinecraftServer/kickUnlistedPlayers(CommandSourceStack)/string_literal", """
                        if (!whitelist.isWhiteListed(entityplayer.getGameProfile()) && !this.getPlayerList().isOp(entityplayer.getGameProfile())) { // Paper - Fix kicking ops when whitelist is reloaded (MC-171420)
                            entityplayer.connection.disconnect(org.spigotmc.SpigotConfig.whitelistMessage, org.bukkit.event.player.PlayerKickEvent.Cause.WHITELIST); // Paper - use configurable message
        """);
        source.replace("head MinecraftServer/isSameThread()/block", "tail MinecraftServer/isSameThread()", """
                return super.isSameThread() /*|| this.isStopped()*/; // CraftBukkit - MC-142590 // Paper - causes issues elsewhere
        """);
        source.replace("head MinecraftServer/getServer()/block", "tail MinecraftServer/getServer()", """
                return SERVER; // Paper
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
