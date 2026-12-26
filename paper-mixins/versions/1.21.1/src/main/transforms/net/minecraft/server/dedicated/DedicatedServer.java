package io.papermc.paper.transforms.net.minecraft.server.dedicated;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class DedicatedServer implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("after access command", "after access SpigotTimings", """
        import co.aikar.timings.MinecraftTimings; // Paper
        """);
        source.insert("after access ServerCommandEvent", """
        import org.bukkit.craftbukkit.util.Waitable; // Paper
        """);
        source.replace("DedicatedServer/consoleInput", """
            private final java.util.Queue<ConsoleInput> serverCommandQueue = new java.util.concurrent.ConcurrentLinkedQueue<>(); // Paper - Perf: use a proper queue
        """);
        source.insert("before DedicatedServer/initServer()/anonymous/run()/bufferedreader", """
                        // Paper start - Use TerminalConsoleAppender
                        new com.destroystokyo.paper.console.PaperConsole(DedicatedServer.this).start();
                        /*
        """);
        source.replace("after DedicatedServer/initServer()/anonymous/run()/call trim", "after DedicatedServer/initServer()/anonymous/run()/call handleConsoleInput", """
                                    DedicatedServer.this.issueCommand(s, DedicatedServer.this.getServerCommandListener());
        """);
        source.insert("tail DedicatedServer/initServer()/anonymous/run()", """
                        */
                        // Paper end
        """);
        source.insert("before DedicatedServer/initServer()/logger", """
                // Paper start - Not needed with TerminalConsoleAppender
                final org.apache.logging.log4j.Logger logger = LogManager.getRootLogger();
                /*
        """);
        source.insert("after DedicatedServer/initServer()/call start [1/3]", """
                */
                // Paper end - Not needed with TerminalConsoleAppender
        """);
        source.replace("after DedicatedServer/initServer()/new DefaultUncaughtExceptionHandler", "before DedicatedServer/initServer()/call getName", """
                // thread.start(); // Paper - Enhance console tab completions for brigadier commands; moved down
        """);
        source.insert("after DedicatedServer/initServer()/if [2/14]", """

                // Paper start - detect running as root
                if (io.papermc.paper.util.ServerEnvironment.userIsRootOrAdmin()) {
                    DedicatedServer.LOGGER.warn("****************************");
                    DedicatedServer.LOGGER.warn("YOU ARE RUNNING THIS SERVER AS AN ADMINISTRATIVE OR ROOT USER. THIS IS NOT ADVISED.");
                    DedicatedServer.LOGGER.warn("YOU ARE OPENING YOURSELF UP TO POTENTIAL RISKS WHEN DOING THIS.");
                    DedicatedServer.LOGGER.warn("FOR MORE INFORMATION, SEE https://madelinemiller.dev/blog/root-minecraft-server/");
                    DedicatedServer.LOGGER.warn("****************************");
                }
                // Paper end - detect running as root
        """);
        source.replace("after DedicatedServer/initServer()/call registerCommands", "before DedicatedServer/initServer()/call setPvpAllowed", """
                // Spigot end
                io.papermc.paper.util.ObfHelper.INSTANCE.getClass(); // Paper - load mappings for stacktrace deobf and etc.
                // Paper start - initialize global and world-defaults configuration
                this.paperConfigurations.initializeGlobalConfiguration(this.registryAccess());
                this.paperConfigurations.initializeWorldDefaultsConfiguration(this.registryAccess());
                // Paper end - initialize global and world-defaults configuration
                this.server.spark.enableEarlyIfRequested(); // Paper - spark
                // Paper start - fix converting txt to json file; convert old users earlier after PlayerList creation but before file load/save
                if (this.convertOldUsers()) {
                    this.getProfileCache().save(false); // Paper
                }
                this.getPlayerList().loadAndSaveFiles(); // Must be after convertNames
                // Paper end - fix converting txt to json file
                org.spigotmc.WatchdogThread.doStart(org.spigotmc.SpigotConfig.timeoutTime, org.spigotmc.SpigotConfig.restartOnCrash); // Paper - start watchdog thread
                thread.start(); // Paper - Enhance console tab completions for brigadier commands; start console thread after MinecraftServer.console & PaperConfig are initialized
                io.papermc.paper.command.PaperCommands.registerCommands(this); // Paper - setup /paper command
                this.server.spark.registerCommandBeforePlugins(this.server); // Paper - spark
                com.destroystokyo.paper.Metrics.PaperMetrics.startMetrics(); // Paper - start metrics
                com.destroystokyo.paper.VersionHistoryManager.INSTANCE.getClass(); // Paper - load version history now

        """);
        source.insert("before DedicatedServer/initServer()/inetaddress", """
                // Paper start - Unix domain socket support
                java.net.SocketAddress bindAddress;
                if (this.getLocalIp().startsWith("unix:")) {
                    if (!io.netty.channel.epoll.Epoll.isAvailable()) {
                        DedicatedServer.LOGGER.error("**** INVALID CONFIGURATION!");
                        DedicatedServer.LOGGER.error("You are trying to use a Unix domain socket but you're not on a supported OS.");
                        return false;
                    } else if (!io.papermc.paper.configuration.GlobalConfiguration.get().proxies.velocity.enabled && !org.spigotmc.SpigotConfig.bungee) {
                        DedicatedServer.LOGGER.error("**** INVALID CONFIGURATION!");
                        DedicatedServer.LOGGER.error("Unix domain sockets require IPs to be forwarded from a proxy.");
                        return false;
                    }
                    bindAddress = new io.netty.channel.unix.DomainSocketAddress(this.getLocalIp().substring("unix:".length()));
                } else {
        """);
        source.insert("after DedicatedServer/initServer()/if [5/14]", """
                bindAddress = new java.net.InetSocketAddress(inetaddress, this.getPort());
                }
                // Paper end - Unix domain socket support
        """);
        source.replace("before DedicatedServer/initServer()/call getConnection", "before DedicatedServer/initServer()/catch", """
                    this.getConnection().bind(bindAddress); // Paper - Unix domain socket support
        """);
        source.insert("before DedicatedServer/initServer()/return [1/3]", """
                    if (true) throw new IllegalStateException("Failed to bind to port", ioexception); // Paper - Propagate failed to bind to port error
        """);
        source.insert("before DedicatedServer/initServer()/if [6/14]", """
                // Paper start - Add Velocity IP Forwarding Support
                boolean usingProxy = org.spigotmc.SpigotConfig.bungee || io.papermc.paper.configuration.GlobalConfiguration.get().proxies.velocity.enabled;
                String proxyFlavor = (io.papermc.paper.configuration.GlobalConfiguration.get().proxies.velocity.enabled) ? "Velocity" : "BungeeCord";
                String proxyLink = (io.papermc.paper.configuration.GlobalConfiguration.get().proxies.velocity.enabled) ? "https://docs.papermc.io/velocity/security" : "http://www.spigotmc.org/wiki/firewall-guide/";
                // Paper end - Add Velocity IP Forwarding Support
        """);
        source.replace("before DedicatedServer/initServer()/access bungee", "tail DedicatedServer/initServer()/block [13/22]", """
                    // Paper start - Add Velocity IP Forwarding Support
                    if (usingProxy) {
                        DedicatedServer.LOGGER.warn("Whilst this makes it possible to use " + proxyFlavor + ", unless access to your server is properly restricted, it also opens up the ability for hackers to connect with any username they choose.");
                        DedicatedServer.LOGGER.warn("Please see " + proxyLink + " for further information.");
                    // Paper end - Add Velocity IP Forwarding Support
        """);
        source.replace("before DedicatedServer/initServer()/call convertOldUsers", "after DedicatedServer/initServer()/if [8/14]", "");
        source.replace("before DedicatedServer/initServer()/use s", "before DedicatedServer/initServer()/not_equal_to", """
                    DedicatedServer.LOGGER.info("Done preparing level \\"{}\\" ({})", this.getLevelIdName(), s); // Paper - clarify startup log messages & add total time
        """);
        source.insert("before DedicatedServer/isSpawningAnimals()", """
            // Paper start
            public java.io.File getPluginsFolder() {
                return (java.io.File) this.options.valueOf("plugins");
            }
            // Paper end

        """);
        source.replace("head DedicatedServer/forceDifficulty()/block", "tail DedicatedServer/forceDifficulty()", """
                // this.setDifficulty(this.getProperties().difficulty, true); // Paper - per level difficulty; Don't overwrite level.dat's difficulty, keep current
        """);
        source.replace("head DedicatedServer/onServerExit()/block [4/5]", "tail DedicatedServer/onServerExit()/block [4/5]", """
                    this.rconThread.stopNonBlocking(); // Paper - don't wait for remote connections
        """);
        source.replace("head DedicatedServer/onServerExit()/block [5/5]", "tail DedicatedServer/onServerExit()/block [5/5]", """
                    // this.remoteStatusListener.stop(); // Paper - don't wait for remote connections
        """);
        source.replace("before DedicatedServer/onServerExit()/call exit", "tail DedicatedServer/onServerExit()", """
                hasFullyShutdown = true; // Paper
                System.exit(this.abnormalExit ? 70 : 0); // CraftBukkit // Paper
        """);
        source.insert("before DedicatedServer/handleConsoleInput(String, CommandSourceStack)", """
            private static final java.util.concurrent.atomic.AtomicInteger ASYNC_DEBUG_CHUNKS_COUNT = new java.util.concurrent.atomic.AtomicInteger(); // Paper - rewrite chunk system

        """);
        source.replace("head DedicatedServer/handleConsoleInput(String, CommandSourceStack)", "tail DedicatedServer/handleConsoleInput(String, CommandSourceStack)", """
                // Paper start - rewrite chunk system
                if (command.equalsIgnoreCase("paper debug chunks --async")) {
                    LOGGER.info("Scheduling async debug chunks");
                    Runnable run = () -> {
                        LOGGER.info("Async debug chunks executing");
                        ca.spottedleaf.moonrise.patches.chunk_system.scheduling.ChunkTaskScheduler.dumpAllChunkLoadInfo(this, false);
                        CommandSender sender = MinecraftServer.getServer().console;
                        java.io.File file = ca.spottedleaf.moonrise.patches.chunk_system.scheduling.ChunkTaskScheduler.getChunkDebugFile();
                        sender.sendMessage(net.kyori.adventure.text.Component.text("Writing chunk information dump to " + file, net.kyori.adventure.text.format.NamedTextColor.GREEN));
                        try {
                            ca.spottedleaf.moonrise.common.util.JsonUtil.writeJson(ca.spottedleaf.moonrise.patches.chunk_system.scheduling.ChunkTaskScheduler.debugAllWorlds(this), file);
                            sender.sendMessage(net.kyori.adventure.text.Component.text("Successfully written chunk information!", net.kyori.adventure.text.format.NamedTextColor.GREEN));
                        } catch (Throwable thr) {
                            MinecraftServer.LOGGER.warn("Failed to dump chunk information to file " + file.toString(), thr);
                            sender.sendMessage(net.kyori.adventure.text.Component.text("Failed to dump chunk information, see console", net.kyori.adventure.text.format.NamedTextColor.RED));
                        }
                    };
                    Thread t = new Thread(run);
                    t.setName("Async debug thread #" + ASYNC_DEBUG_CHUNKS_COUNT.getAndIncrement());
                    t.setDaemon(true);
                    t.start();
                    return;
                }
                // Paper end - rewrite chunk system
                this.serverCommandQueue.add(new ConsoleInput(command, commandSource)); // Paper - Perf: use proper queue
        """);
        source.replace("head DedicatedServer/handleConsoleInputs()", "after DedicatedServer/handleConsoleInputs()/type_cast", """
                MinecraftTimings.serverCommandTimer.startTiming(); // Spigot
                // Paper start - Perf: use proper queue
                ConsoleInput servercommand;
                while ((servercommand = this.serverCommandQueue.poll()) != null) {
                    // Paper end - Perf: use proper queue
        """);
        source.replace("before DedicatedServer/handleConsoleInputs()/call stopTiming", "tail DedicatedServer/handleConsoleInputs()", """
                MinecraftTimings.serverCommandTimer.stopTiming(); // Spigot
        """);
        source.replace("before DedicatedServer/enforceSecureProfile()/return", "tail DedicatedServer/enforceSecureProfile()", """
                // Paper start - Add setting for proxy online mode status
                return dedicatedserverproperties.enforceSecureProfile
                    && io.papermc.paper.configuration.GlobalConfiguration.get().proxies.isProxyOnlineMode()
                    && this.services.canValidateProfileKeys();
                // Paper end - Add setting for proxy online mode status
        """);
        source.insert("head DedicatedServer/runCommand(RconConsoleSource, String)", """
                Waitable[] waitableArray = new Waitable[1]; // Paper
        """);
        source.insert("before DedicatedServer/runCommand(RconConsoleSource, String)/lambda_expression", """
                final java.util.concurrent.atomic.AtomicReference<String> command = new java.util.concurrent.atomic.AtomicReference<>(s); // Paper
        """);
        source.insert("after DedicatedServer/runCommand(RconConsoleSource, String)/if", """
                    // Paper start
                    command.set(event.getCommand());
                    if (event.getCommand().toLowerCase(java.util.Locale.ROOT).startsWith("timings") && event.getCommand().toLowerCase(java.util.Locale.ROOT).matches("timings (report|paste|get|merged|seperate)")) {
                        org.bukkit.command.BufferedCommandSender sender = new org.bukkit.command.BufferedCommandSender();
                        Waitable<String> waitable = new Waitable<>() {
                            @Override
                            protected String evaluate() {
                                return sender.getBuffer();
                            }
                        };
                        waitableArray[0] = waitable;
                        co.aikar.timings.Timings.generateReport(new co.aikar.timings.TimingsReportListener(sender, waitable));
                    } else {
                    // Paper end
        """);
        source.insert("after DedicatedServer/runCommand(RconConsoleSource, String)/call getSender", """
                    } // Paper
        """);
        source.insert("after DedicatedServer/runCommand(RconConsoleSource, String)/lambda_expression", """
                // Paper start
                if (waitableArray[0] != null) {
                    //noinspection unchecked
                    Waitable<String> waitable = waitableArray[0];
                    try {
                        return waitable.get();
                    } catch (java.util.concurrent.ExecutionException e) {
                        throw new RuntimeException("Exception processing rcon command " + command.get(), e.getCause());
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt(); // Maintain interrupted state
                        throw new RuntimeException("Interrupted processing rcon command " + command.get(), e);
                    }

                }
                // Paper end
        """);
        source.replace("after DedicatedServer/stopServer()/call stopServer", "before DedicatedServer/stopServer()/call clear", """
                //Util.shutdownExecutors(); // Paper - moved into super
        """);
    }
}
