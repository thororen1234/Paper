package io.papermc.paper.structural.shared;

import io.papermc.paper.structural.Source;

public final class MinecraftServerEdits {

    private MinecraftServerEdits() {
    }

    public static void addChunkSystemTasks(final Source source, final String location) {
        source.insert(location, """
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
    }

    public static void addRollingAverage(final Source source) {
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
    }

    public static void addSpigotTickAverages(final Source source) {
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
    }

    public static void addTickTimes(final Source source) {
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

    public static void applyLaunchOptions(final Source source) {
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
    }

    public static void postDuringShutdown(final Source source, final String location) {
        source.insert(location, """
                // Paper start - anything that does try to post to main during watchdog crash, run on watchdog
                if (this.hasStopped && Thread.currentThread().equals(shutdownThread)) {
                    runnable.run();
                    runnable = () -> {};
                }
                // Paper end
        """);
    }

    public static void replaceLegacyTickAverages(final Source source) {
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
    }

    public static void replaceTickAverages(final Source source) {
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
    }

    public static void resolveDimensionDirectory(final Source source) {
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
    }

    public static void runMidTickTasks(final Source source, final String location) {
        source.insert(location, """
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
    }

    public static void storeLaunchOptions(final Source source, final String location) {
        source.insert(location, """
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
    }
}
