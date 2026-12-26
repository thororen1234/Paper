package io.papermc.paper.transforms.net.minecraft.server.dedicated;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class DedicatedServer implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("DedicatedServer/use List", """
            private final java.util.Queue<ConsoleInput> serverCommandQueue = new java.util.concurrent.ConcurrentLinkedQueue<>(); // Paper - Perf: use a proper queue
        """);
        source.replace("DedicatedServer/rconConsoleSource", """
            // private final RconConsoleSource rconConsoleSource; // CraftBukkit - remove field
        """);
        source.insert("head DedicatedServer/<init>(Thread, LevelStorageSource.LevelStorageAccess, PackRepository, WorldStem, DedicatedServerSettings, DataFixer, Services, ChunkProgressListenerFactory)", """
                joptsimple.OptionSet options, net.minecraft.server.WorldLoader.DataLoadContext worldLoader, // CraftBukkit - Signature changed
        """);
        source.replace("head DedicatedServer/<init>(Thread, LevelStorageSource.LevelStorageAccess, PackRepository, WorldStem, DedicatedServerSettings, DataFixer, Services, ChunkProgressListenerFactory)/block", "after DedicatedServer/<init>(Thread, LevelStorageSource.LevelStorageAccess, PackRepository, WorldStem, DedicatedServerSettings, DataFixer, Services, ChunkProgressListenerFactory)/use Proxy", """
                super(options, worldLoader, serverThread, storageSource, packRepository, worldStem, Proxy.NO_PROXY, fixerUpper, services, progressListenerFactory); // CraftBukkit - Signature changed
        """);
        source.replace("DedicatedServer/<init>(Thread, LevelStorageSource.LevelStorageAccess, PackRepository, WorldStem, DedicatedServerSettings, DataFixer, Services, ChunkProgressListenerFactory)/new RconConsoleSource", """
                //this.rconConsoleSource = new RconConsoleSource(this); // CraftBukkit - remove field
        """);
        source.replace("before DedicatedServer/initServer()/anonymous/run()/access in", "before DedicatedServer/initServer()/anonymous/run()/string1", """
                        // CraftBukkit start
                        if (!org.bukkit.craftbukkit.Main.useConsole) return;
                        // Paper start - Use TerminalConsoleAppender
                        new com.destroystokyo.paper.console.PaperConsole(DedicatedServer.this).start();
                        /*
                        jline.console.ConsoleReader bufferedreader = DedicatedServer.this.reader;
                        // MC-33041, SPIGOT-5538: if System.in is not valid due to javaw, then return
                        try {
                            System.in.available();
                        } catch (IOException ex) {
                            return;
                        }
                        // CraftBukkit end
        """);
        source.replace("before DedicatedServer/initServer()/anonymous/run()/assignment", "after DedicatedServer/initServer()/anonymous/run()/call handleConsoleInput", """
                            // CraftBukkit start - JLine disabling compatibility
                            while (!DedicatedServer.this.isStopped() && DedicatedServer.this.isRunning()) {
                                if (org.bukkit.craftbukkit.Main.useJline) {
                                    string1 = bufferedreader.readLine(">", null);
                                } else {
                                    string1 = bufferedreader.readLine();
                                }

                                // SPIGOT-5220: Throttle if EOF (ctrl^d) or stdin is /dev/null
                                if (string1 == null) {
                                    try {
                                        Thread.sleep(50L);
                                    } catch (InterruptedException ex) {
                                        Thread.currentThread().interrupt();
                                    }
                                    continue;
                                }
                                if (string1.trim().length() > 0) { // Trim to filter lines which are just spaces
                                    DedicatedServer.this.issueCommand(s, DedicatedServer.this.getServerCommandListener());
                                }
                                // CraftBukkit end
        """);
        source.insert("tail DedicatedServer/initServer()/anonymous/run()", """
                        */
                        // Paper end
        """);
        source.insert("after DedicatedServer/initServer()/thread", """
                // CraftBukkit start - TODO: handle command-line logging arguments
                java.util.logging.Logger global = java.util.logging.Logger.getLogger("");
                global.setUseParentHandlers(false);
                for (java.util.logging.Handler handler : global.getHandlers()) {
                    global.removeHandler(handler);
                }
                global.addHandler(new org.bukkit.craftbukkit.util.ForwardLogHandler());

                // Paper start - Not needed with TerminalConsoleAppender
                final org.apache.logging.log4j.Logger logger = org.apache.logging.log4j.LogManager.getRootLogger();
                /*
                final org.apache.logging.log4j.core.Logger logger = ((org.apache.logging.log4j.core.Logger) LogManager.getRootLogger());
                for (org.apache.logging.log4j.core.Appender appender : logger.getAppenders().values()) {
                    if (appender instanceof org.apache.logging.log4j.core.appender.ConsoleAppender) {
                        logger.removeAppender(appender);
                    }
                }

                TerminalConsoleWriterThread writerThread = new TerminalConsoleWriterThread(System.out, this.reader);
                this.reader.setCompletionHandler(new TerminalCompletionHandler(writerThread, this.reader.getCompletionHandler()));
                writerThread.start();
                */
                // Paper end - Not needed with TerminalConsoleAppender

                System.setOut(org.apache.logging.log4j.io.IoBuilder.forLogger(logger).setLevel(org.apache.logging.log4j.Level.INFO).buildPrintStream());
                System.setErr(org.apache.logging.log4j.io.IoBuilder.forLogger(logger).setLevel(org.apache.logging.log4j.Level.WARN).buildPrintStream());
                // CraftBukkit end
        """);
        source.replace("after DedicatedServer/initServer()/new DefaultUncaughtExceptionHandler", "before DedicatedServer/initServer()/call getName", """
                // thread.start(); // Paper - Enhance console tab completions for brigadier commands; moved down
        """);
        source.insert("before DedicatedServer/initServer()/call info [2/9]", """
                // Paper start - detect running as root
                if (io.papermc.paper.util.ServerEnvironment.userIsRootOrAdmin()) {
                    LOGGER.warn("****************************");
                    LOGGER.warn("YOU ARE RUNNING THIS SERVER AS AN ADMINISTRATIVE OR ROOT USER. THIS IS NOT ADVISED.");
                    LOGGER.warn("YOU ARE OPENING YOURSELF UP TO POTENTIAL RISKS WHEN DOING THIS.");
                    LOGGER.warn("FOR MORE INFORMATION, SEE https://madelinemiller.dev/blog/root-minecraft-server/");
                    LOGGER.warn("****************************");
                }
                // Paper end - detect running as root

        """);
        source.insert("before DedicatedServer/initServer()/access pvp", """
                // Spigot start
                this.setPlayerList(new DedicatedPlayerList(this, this.registries(), this.playerDataStorage));
                org.spigotmc.SpigotConfig.init((java.io.File) this.options.valueOf("spigot-settings"));
                org.spigotmc.SpigotConfig.registerCommands();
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
        source.replace("DedicatedServer/initServer()/access worldData", """
                // this.worldData.setGameType(properties.gamemode); // CraftBukkit - moved to world loading
        """);
        source.insert("before DedicatedServer/initServer()/inetAddress", """
                // Paper start - Unix domain socket support
                java.net.SocketAddress bindAddress;
                if (this.getLocalIp().startsWith("unix:")) {
                    if (!io.netty.channel.epoll.Epoll.isAvailable()) {
                        LOGGER.error("**** INVALID CONFIGURATION!");
                        LOGGER.error("You are trying to use a Unix domain socket but you're not on a supported OS.");
                        return false;
                    } else if (!io.papermc.paper.configuration.GlobalConfiguration.get().proxies.velocity.enabled && !org.spigotmc.SpigotConfig.bungee) {
                        LOGGER.error("**** INVALID CONFIGURATION!");
                        LOGGER.error("Unix domain sockets require IPs to be forwarded from a proxy.");
                        return false;
                    }
                    bindAddress = new io.netty.channel.unix.DomainSocketAddress(this.getLocalIp().substring("unix:".length()));
                } else {
        """);
        source.insert("after DedicatedServer/initServer()/if [4/12]", """
                bindAddress = new java.net.InetSocketAddress(inetAddress, this.getPort());
                }
                // Paper end - Unix domain socket support
        """);
        source.replace("DedicatedServer/initServer()/call getConnection", """
                    this.getConnection().startTcpServerListener(bindAddress); // Paper - Unix domain socket support
        """);
        source.insert("before DedicatedServer/initServer()/return [1/3]", """
                    if (true) throw new IllegalStateException("Failed to bind to port", var10); // Paper - Propagate failed to bind to port error
        """);
        source.insert("before DedicatedServer/initServer()/if [5/12]", """
                // CraftBukkit start
                // this.setPlayerList(new DedicatedPlayerList(this, this.registries(), this.playerDataStorage)); // Spigot - moved up
                this.server.loadPlugins();
                this.server.enablePlugins(org.bukkit.plugin.PluginLoadOrder.STARTUP);
                // CraftBukkit end

                // Paper start - Add Velocity IP Forwarding Support
                boolean usingProxy = org.spigotmc.SpigotConfig.bungee || io.papermc.paper.configuration.GlobalConfiguration.get().proxies.velocity.enabled;
                String proxyFlavor = (io.papermc.paper.configuration.GlobalConfiguration.get().proxies.velocity.enabled) ? "Velocity" : "BungeeCord";
                String proxyLink = (io.papermc.paper.configuration.GlobalConfiguration.get().proxies.velocity.enabled) ? "https://docs.papermc.io/velocity/security" : "http://www.spigotmc.org/wiki/firewall-guide/";
                // Paper end - Add Velocity IP Forwarding Support
        """);
        source.replace("DedicatedServer/initServer()/call warn [7/8]", """
                    // Spigot start
                    // Paper start - Add Velocity IP Forwarding Support
                    if (usingProxy) {
                        LOGGER.warn("Whilst this makes it possible to use {}, unless access to your server is properly restricted, it also opens up the ability for hackers to connect with any username they choose.", proxyFlavor);
                        LOGGER.warn("Please see {} for further information.", proxyLink);
                        // Paper end - Add Velocity IP Forwarding Support
                    } else {
                        LOGGER.warn("While this makes the game possible to play without internet access, it also opens up the ability for hackers to connect with any username they choose.");
                    }
                    // Spigot end
        """);
        source.insert("before DedicatedServer/initServer()/call convertOldUsers", """
                // CraftBukkit start
                /*
        """);
        source.insert("after DedicatedServer/initServer()/if [6/12]", """
                */
                // CraftBukkit end
        """);
        source.replace("DedicatedServer/initServer()/call registries", """
                    // this.setPlayerList(new DedicatedPlayerList(this, this.registries(), this.playerDataStorage)); // CraftBukkit - moved up
        """);
        source.replace("DedicatedServer/initServer()/call loadLevel", """
                    this.loadLevel(this.storageSource.getLevelId()); // CraftBukkit
        """);
        source.replace("DedicatedServer/initServer()/use string", """
                    LOGGER.info("Done preparing level \\"{}\\" ({})", this.getLevelIdName(), string); // Paper - Improve startup message, add total time
        """);
        source.replace("DedicatedServer/initServer()/call set", """
                        this.getGameRules().getRule(GameRules.RULE_ANNOUNCE_ADVANCEMENTS).set(properties.announcePlayerAchievements, this.overworld()); // CraftBukkit - per-world
        """);
        source.replace("DedicatedServer/initServer()/greater_than", """
                    if (false && this.getMaxTickLength() > 0L) { // Spigot - disable
        """);
        source.insert("before DedicatedServer/isSpawningMonsters()", """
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
        source.insert("tail DedicatedServer/onServerExit()", """

                this.hasFullyShutdown = true; // Paper - Improved watchdog support
                System.exit(this.abnormalExit ? 70 : 0); // CraftBukkit // Paper - Improved watchdog support
        """);
        source.insert("before DedicatedServer/handleConsoleInput(String, CommandSourceStack)", """
            private static final java.util.concurrent.atomic.AtomicInteger ASYNC_DEBUG_CHUNKS_COUNT = new java.util.concurrent.atomic.AtomicInteger(); // Paper - rewrite chunk system

        """);
        source.replace("head DedicatedServer/handleConsoleInput(String, CommandSourceStack)", "tail DedicatedServer/handleConsoleInput(String, CommandSourceStack)", """
                // Paper start - rewrite chunk system
                if (msg.equalsIgnoreCase("paper debug chunks --async")) {
                    LOGGER.info("Scheduling async debug chunks");
                    Runnable run = () -> {
                        LOGGER.info("Async debug chunks executing");
                        ca.spottedleaf.moonrise.patches.chunk_system.scheduling.ChunkTaskScheduler.dumpAllChunkLoadInfo(this, false);
                        org.bukkit.command.CommandSender sender = MinecraftServer.getServer().console;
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
                this.serverCommandQueue.add(new ConsoleInput(msg, source)); // Paper - Perf: use proper queue
        """);
        source.replace("head DedicatedServer/handleConsoleInputs()", "after DedicatedServer/handleConsoleInputs()/access msg", """
                // Paper start - Perf: use proper queue
                ConsoleInput servercommand;
                while ((servercommand = this.serverCommandQueue.poll()) != null) {
                    // Paper end - Perf: use proper queue
                    // CraftBukkit start - ServerCommand for preprocessing
                    org.bukkit.event.server.ServerCommandEvent event = new org.bukkit.event.server.ServerCommandEvent(this.console, servercommand.msg);
                    this.server.getPluginManager().callEvent(event);
                    if (event.isCancelled()) continue;
                    servercommand = new ConsoleInput(event.getCommand(), servercommand.source);

                    // this.getCommands().performPrefixedCommand(servercommand.source, servercommand.msg); // Called in dispatchServerCommand
                    this.server.dispatchServerCommand(this.console, servercommand);
                    // CraftBukkit end
        """);
        source.replace("before DedicatedServer/enforceSecureProfile()/return", "tail DedicatedServer/enforceSecureProfile()", """
                // Paper start - Add setting for proxy online mode status
                return properties.enforceSecureProfile
                    && io.papermc.paper.configuration.GlobalConfiguration.get().proxies.isProxyOnlineMode()
                    && this.services.canValidateProfileKeys();
                // Paper end - Add setting for proxy online mode status
        """);
        source.replace("head DedicatedServer/getPluginNames()/block", "tail DedicatedServer/getPluginNames()", """
                // CraftBukkit start - Whole method
                StringBuilder result = new StringBuilder();
                org.bukkit.plugin.Plugin[] plugins = this.server.getPluginManager().getPlugins();

                result.append(this.server.getName());
                result.append(" on Bukkit ");
                result.append(this.server.getBukkitVersion());

                if (plugins.length > 0 && this.server.getQueryPlugins()) {
                    result.append(": ");

                    for (int i = 0; i < plugins.length; i++) {
                        if (i > 0) {
                            result.append("; ");
                        }

                        result.append(plugins[i].getDescription().getName());
                        result.append(" ");
                        result.append(plugins[i].getDescription().getVersion().replaceAll(";", ","));
                    }
                }

                return result.toString();
                // CraftBukkit end
        """);
        source.replace("head DedicatedServer/runCommand(String)/block", "tail DedicatedServer/runCommand(String)", """
                // CraftBukkit start - fire RemoteServerCommandEvent
                throw new UnsupportedOperationException("Not supported - remote source required.");
            }

            public String runCommand(RconConsoleSource rconConsoleSource, String s) {
                rconConsoleSource.prepareForCommand();
                this.executeBlocking(() -> {
                    CommandSourceStack wrapper = rconConsoleSource.createCommandSourceStack();
                    org.bukkit.event.server.RemoteServerCommandEvent event = new org.bukkit.event.server.RemoteServerCommandEvent(rconConsoleSource.getBukkitSender(wrapper), s);
                    this.server.getPluginManager().callEvent(event);
                    if (event.isCancelled()) {
                        return;
                    }
                    ConsoleInput serverCommand = new ConsoleInput(event.getCommand(), wrapper);
                    this.server.dispatchServerCommand(event.getSender(), serverCommand);
                });
                return rconConsoleSource.getCommandResponse();
                // CraftBukkit end
        """);
        source.replace("DedicatedServer/stopServer()/use Util", """
                //Util.shutdownExecutors(); // Paper - Improved watchdog support; moved into super
        """);
        source.insert("tail DedicatedServer", """

            // CraftBukkit start
            public boolean isDebugging() {
                return this.getProperties().debug;
            }

            @Override
            public org.bukkit.command.CommandSender getBukkitSender(CommandSourceStack wrapper) {
                return this.console;
            }
            // CraftBukkit end
        """);
    }
}
