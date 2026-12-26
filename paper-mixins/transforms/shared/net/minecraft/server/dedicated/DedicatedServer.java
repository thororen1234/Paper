package io.papermc.paper.transforms.net.minecraft.server.dedicated;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class DedicatedServer implements SourceMixin {

    @Override
    public void apply(final Source source) {
        if (source.version().equals("26.3")) {
            source.replace("DedicatedServer/call newArrayList", """
                private final java.util.Queue<ConsoleInput> serverCommandQueue = new java.util.concurrent.ConcurrentLinkedQueue<>(); // Paper - Perf: use a proper queue
            """);
        }
        source.replace("DedicatedServer/rconConsoleSource", "    // private final RconConsoleSource rconConsoleSource; // CraftBukkit - remove field\n");
        if (source.version().equals("26.4.1")) {
            source.insert("after DedicatedServer/jsonRpcServer", """
                private com.destroystokyo.paper.console.@Nullable PaperConsole paperConsole; // Paper - Use pearl
            """);
        }
        source.insert("before DedicatedServer/<init>(Thread, LevelStorageSource.LevelStorageAccess, PackRepository, WorldStem, Optional<GameRules>, DedicatedServerSettings, DataFixer, Services, ManagementServer, NotificationManager)/serverThread", """
                joptsimple.OptionSet options, net.minecraft.server.WorldLoader.DataLoadContext worldLoader, // CraftBukkit - Signature changed
        """);
        source.insert("before DedicatedServer/<init>(Thread, LevelStorageSource.LevelStorageAccess, PackRepository, WorldStem, Optional<GameRules>, DedicatedServerSettings, DataFixer, Services, ManagementServer, NotificationManager)/use serverThread", """
                    options, worldLoader, // CraftBukkit - Signature changed
        """);
        source.replace("DedicatedServer/<init>(Thread, LevelStorageSource.LevelStorageAccess, PackRepository, WorldStem, Optional<GameRules>, DedicatedServerSettings, DataFixer, Services, ManagementServer, NotificationManager)/new RconConsoleSource", """
                this.setMotd(settings.getProperties().motd.get()); // Paper - set field from initial properties
                //this.rconConsoleSource = new RconConsoleSource(this); // CraftBukkit - remove field
        """);
        if (source.version().equals("26.3")) {
            source.insert("before DedicatedServer/initServer()/anonymous/run()/reader", """
                            if (!org.bukkit.craftbukkit.Main.useConsole) return; // CraftBukkit
                            // Paper start - Use TerminalConsoleAppender
                            new com.destroystokyo.paper.console.PaperConsole(DedicatedServer.this).start();
                            /*
            """);
            source.insert("after DedicatedServer/initServer()/anonymous/run()/try", """
                            */
                            // Paper end - Use TerminalConsoleAppender
            """);
        } else {
            source.insert("before DedicatedServer/initServer()/anonymous/run()/reader", """
                            // Paper start - Use pearl
                            final com.destroystokyo.paper.console.PaperConsole console = DedicatedServer.this.paperConsole;
                            if (console == null) return; // no console with -noconsole
                            console.start();
                            /*
            """);
            source.insert("after DedicatedServer/initServer()/anonymous/run()/try", """
                            */
                            // Paper end - Use pearl
            """);
        }
        source.insert("after DedicatedServer/initServer()/anonymous", """
                // CraftBukkit start - TODO: handle command-line logging arguments
                java.util.logging.Logger global = java.util.logging.Logger.getLogger("");
                global.setUseParentHandlers(false);
                for (java.util.logging.Handler handler : global.getHandlers()) {
                    global.removeHandler(handler);
                }
                global.addHandler(new org.bukkit.craftbukkit.util.ForwardLogHandler());

                final org.apache.logging.log4j.Logger logger = org.apache.logging.log4j.LogManager.getRootLogger();

                System.setOut(org.apache.logging.log4j.io.IoBuilder.forLogger(logger).setLevel(org.apache.logging.log4j.Level.INFO).buildPrintStream());
                System.setErr(org.apache.logging.log4j.io.IoBuilder.forLogger(logger).setLevel(org.apache.logging.log4j.Level.WARN).buildPrintStream());
                // CraftBukkit end
        """);
        source.replace("DedicatedServer/initServer()/call start [1/2]", """
                // consoleThread.start(); // Paper - Enhance console tab completions for brigadier commands; moved down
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
        if (source.version().equals("26.3")) {
            source.replace("DedicatedServer/initServer()/call setGameType", """
                    // Spigot start
                    this.setPlayerList(new DedicatedPlayerList(this, this.registries(), this.playerDataStorage));
                    org.spigotmc.SpigotConfig.init((java.io.File) this.options.valueOf("spigot-settings"));
                    org.spigotmc.SpigotConfig.registerCommands();
                    // Spigot end
                    // Paper start - initialize global and world-defaults configuration
                    this.paperConfigurations.initializeGlobalConfiguration(this.registryAccess());
                    this.paperConfigurations.initializeWorldDefaultsConfiguration(this.registryAccess());
                    // Paper end - initialize global and world-defaults configuration
                    this.server.spark.enableEarlyIfRequested(); // Paper - spark
                    // Paper start - fix converting txt to json file; convert old users earlier after PlayerList creation but before file load/save
                    if (this.convertOldUsers()) {
                        this.services().nameToIdCache().save(false); // Paper
                    }
                    this.getPlayerList().loadAndSaveFiles(); // Must be after convertNames
                    // Paper end - fix converting txt to json file
                    org.spigotmc.WatchdogThread.doStart(org.spigotmc.SpigotConfig.timeoutTime, org.spigotmc.SpigotConfig.restartOnCrash); // Paper - start watchdog thread
                    consoleThread.start(); // Paper - Enhance console tab completions for brigadier commands; start console thread after MinecraftServer.console & PaperConfig are initialized
                    io.papermc.paper.command.PaperCommands.registerCommands(this); // Paper - setup /paper command
                    this.server.spark.registerCommandBeforePlugins(this.server); // Paper - spark
                    com.destroystokyo.paper.Metrics.PaperMetrics.startMetrics(); // Paper - start metrics
                    com.destroystokyo.paper.VersionHistoryManager.INSTANCE.getClass(); // Paper - load version history now

                    // this.worldData.setGameType(properties.gameMode.get()); // CraftBukkit - moved to world loading
            """);
            source.insert("before DedicatedServer/initServer()/localAddress", """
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
                    bindAddress = new java.net.InetSocketAddress(localAddress, this.getPort());
                    }
                    // Paper end - Unix domain socket support
            """);
        } else {
            source.replace("DedicatedServer/initServer()/call setGameType", """
                    // Paper start - initialize global and world-defaults configuration; has to be before CraftServer
                    this.paperConfigurations.initializeGlobalConfiguration(this);
                    this.paperConfigurations.initializeWorldDefaultsConfiguration(this.registryAccess());
                    // Paper end - initialize global and world-defaults configuration
                    // Spigot start
                    this.setPlayerList(new DedicatedPlayerList(this, this.registries(), this.playerDataStorage));
                    // Spigot end
                    this.server.spark.enableEarlyIfRequested(); // Paper - spark
                    // Paper start - fix converting txt to json file; convert old users earlier after PlayerList creation but before file load/save
                    if (this.convertOldUsers()) {
                        this.services().nameToIdCache().save(false); // Paper
                    }
                    this.getPlayerList().loadAndSaveFiles(); // Must be after convertNames
                    // Paper end - fix converting txt to json file
                    org.spigotmc.WatchdogThread.doStart(io.papermc.paper.configuration.GlobalConfiguration.get().watchdog.timeoutSeconds, io.papermc.paper.configuration.GlobalConfiguration.get().watchdog.restartOnCrash); // Paper - start watchdog thread
                    if (org.bukkit.craftbukkit.Main.useConsole) this.paperConsole = new com.destroystokyo.paper.console.PaperConsole(this); // Paper - Use pearl
                    consoleThread.start(); // Paper - Enhance console tab completions for brigadier commands; start console thread after MinecraftServer.console & PaperConfig are initialized
                    io.papermc.paper.command.PaperCommands.registerCommands(this); // Paper - setup /paper command
                    this.server.spark.registerCommandBeforePlugins(this.server); // Paper - spark
                    com.destroystokyo.paper.Metrics.PaperMetrics.startMetrics(); // Paper - start metrics
                    com.destroystokyo.paper.VersionHistoryManager.INSTANCE.getClass(); // Paper - load version history now

                    // this.worldData.setGameType(properties.gameMode.get()); // CraftBukkit - moved to world loading
            """);
            source.insert("before DedicatedServer/initServer()/localAddress", """
                    // Paper start - Unix domain socket support
                    java.net.SocketAddress bindAddress;
                    if (this.getLocalIp().startsWith("unix:")) {
                        if (!io.netty.channel.epoll.Epoll.isAvailable()) {
                            LOGGER.error("**** INVALID CONFIGURATION!");
                            LOGGER.error("You are trying to use a Unix domain socket but you're not on a supported OS.");
                            return false;
                        } else if (!io.papermc.paper.configuration.GlobalConfiguration.get().proxies.velocity.enabled && !io.papermc.paper.configuration.GlobalConfiguration.get().proxies.bungeeCord.enabled) {
                            LOGGER.error("**** INVALID CONFIGURATION!");
                            LOGGER.error("Unix domain sockets require IPs to be forwarded from a proxy.");
                            return false;
                        }
                        bindAddress = new io.netty.channel.unix.DomainSocketAddress(this.getLocalIp().substring("unix:".length()));
                    } else {
            """);
            source.insert("after DedicatedServer/initServer()/if [4/12]", """
                    bindAddress = new java.net.InetSocketAddress(localAddress, this.getPort());
                    }
                    // Paper end - Unix domain socket support

                    // Paper start - Use crumple compression and cipher natives; load before the first connection
                    final String nativesDisabled = System.getProperty("paper.natives-disabled", System.getProperty("velocity.natives-disabled"));
                    final String nativesTmpDir = System.getProperty("paper.natives-tmpdir", System.getProperty("velocity.natives-tmpdir"));
                    io.papermc.crumple.Crumple.load(io.papermc.crumple.CrumpleOptions.defaults()
                        .withNativesEnabled(!Boolean.parseBoolean(nativesDisabled))
                        .withTemporaryDirectory(nativesTmpDir == null ? null : java.nio.file.Path.of(nativesTmpDir)));
                    // Paper end - Use crumple compression and cipher natives
            """);
        }
        source.replace("DedicatedServer/initServer()/call getConnection", """
                    this.getConnection().startTcpServerListener(bindAddress); // Paper - Unix domain socket support
        """);
        source.insert("before DedicatedServer/initServer()/return [1/3]", """
                    if (true) throw new IllegalStateException("Failed to bind to port", e); // Paper - Propagate failed to bind to port error
        """);
        if (source.version().equals("26.3")) {
            source.insert("before DedicatedServer/initServer()/call usesAuthentication [1/2]", """
                    // CraftBukkit start
                    this.server.loadPlugins();
                    this.server.enablePlugins(org.bukkit.plugin.PluginLoadOrder.STARTUP);
                    // CraftBukkit end

                    // Paper start - Add Velocity IP Forwarding Support
                    boolean usingProxy = org.spigotmc.SpigotConfig.bungee || io.papermc.paper.configuration.GlobalConfiguration.get().proxies.velocity.enabled;
                    String proxyFlavor = (io.papermc.paper.configuration.GlobalConfiguration.get().proxies.velocity.enabled) ? "Velocity" : "BungeeCord";
                    String proxyLink = (io.papermc.paper.configuration.GlobalConfiguration.get().proxies.velocity.enabled) ? "https://docs.papermc.io/velocity/security" : "http://www.spigotmc.org/wiki/firewall-guide/";
                    // Paper end - Add Velocity IP Forwarding Support
            """);
        } else {
            source.insert("before DedicatedServer/initServer()/call usesAuthentication [1/2]", """
                    // CraftBukkit start
                    this.server.loadPlugins();
                    this.server.enablePlugins(org.bukkit.plugin.PluginLoadOrder.STARTUP);
                    // CraftBukkit end

                    // Paper start - Add Velocity IP Forwarding Support
                    boolean usingProxy = io.papermc.paper.configuration.GlobalConfiguration.get().proxies.bungeeCord.enabled || io.papermc.paper.configuration.GlobalConfiguration.get().proxies.velocity.enabled;
                    String proxyFlavor = (io.papermc.paper.configuration.GlobalConfiguration.get().proxies.velocity.enabled) ? "Velocity" : "BungeeCord";
                    String proxyLink = (io.papermc.paper.configuration.GlobalConfiguration.get().proxies.velocity.enabled) ? "https://docs.papermc.io/velocity/security" : "http://www.spigotmc.org/wiki/firewall-guide/";
                    // Paper end - Add Velocity IP Forwarding Support
            """);
        }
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
        source.replace("DedicatedServer/initServer()/call loadLevel", "        this.loadLevel(this.storageSource.getLevelId()); // CraftBukkit\n");
        source.replace("DedicatedServer/initServer()/use time", """
                LOGGER.info("Done preparing level \\"{}\\" ({})", this.getLevelIdName(), time); // Paper - Improve startup message, add total time
                this.initPostWorld(); // Paper - don't include plugins in world preparation time
        """);
        source.replace("DedicatedServer/initServer()/call set", """
                    this.getAllLevels().forEach(l -> l.getGameRules().set(GameRules.SHOW_ADVANCEMENT_MESSAGES, properties.announcePlayerAchievements, this.overworld())); // Paper - per-world game rules
        """);
        source.replace("DedicatedServer/initServer()/call getMaxTickLength", "        if (false && this.getMaxTickLength() > 0L) { // Spigot - disable\n");
        source.insert("before DedicatedServer/isEnforceWhitelist()", """
            // Paper start
            public java.io.File getPluginsFolder() {
                return (java.io.File) this.options.valueOf("plugins");
            }
            // Paper end

        """);
        source.insert("before DedicatedServer/setUsingWhitelist(boolean)/call update", """
                new com.destroystokyo.paper.event.server.WhitelistToggleEvent(usingWhitelist).callEvent(); // Paper - WhitelistToggleEvent
        """);
        source.replace("DedicatedServer/saveAllChunks(boolean, boolean, boolean)/flush", """
            public boolean saveAllChunks(final boolean silent, final boolean flush, final boolean force, final boolean close) { // Paper - rewrite chunk system - add close param
        """);
        source.replace("DedicatedServer/saveAllChunks(boolean, boolean, boolean)/call saveAllChunks", """
                boolean savedChunks = super.saveAllChunks(silent, flush, force, close); // Paper - rewrite chunk system - add close param
        """);
        source.replace("DedicatedServer/forceDifficulty()/call get", """
                // this.setDifficulty(this.getProperties().difficulty.get(), true); // Paper - per level difficulty; Don't overwrite level.dat's difficulty, keep current
        """);
        source.replace("DedicatedServer/onServerExit()/call stop [1/3]", """
                    this.rconThread.stopNonBlocking(); // Paper - don't wait for remote connections
        """);
        source.replace("DedicatedServer/onServerExit()/call stop [2/3]", "            // this.queryThreadGs4.stop(); // Paper - don't wait for remote connections\n");
        source.insert("tail DedicatedServer/onServerExit()", """

                this.hasFullyShutdown = true; // Paper - Improved watchdog support
                System.exit(this.abnormalExit ? 70 : 0); // CraftBukkit // Paper - Improved watchdog support
        """);
        if (source.version().equals("26.3")) {
            source.insert("before DedicatedServer/handleConsoleInput(String, CommandSourceStack)", """
                private static final java.util.concurrent.atomic.AtomicInteger ASYNC_DEBUG_CHUNKS_COUNT = new java.util.concurrent.atomic.AtomicInteger(); // Paper - rewrite chunk system

            """);
            source.replace("DedicatedServer/handleConsoleInput(String, CommandSourceStack)/call add", """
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
            source.replace("before DedicatedServer/handleConsoleInputs()/call isEmpty", "after DedicatedServer/handleConsoleInputs()/call remove", """
                    // Paper start - Perf: use proper queue
                    ConsoleInput input;
                    while ((input = this.serverCommandQueue.poll()) != null) {
                        // Paper end - Perf: use proper queue
                        // CraftBukkit start - ServerCommand for preprocessing
                        org.bukkit.event.server.ServerCommandEvent event = new org.bukkit.event.server.ServerCommandEvent(this.console, input.msg);
                        this.server.getPluginManager().callEvent(event);
                        if (event.isCancelled()) continue;
                        input = new ConsoleInput(event.getCommand(), input.source);
                        // CraftBukkit end
            """);
        } else {
            source.insert("before DedicatedServer/handleConsoleInput(String)", """
                private static final java.util.concurrent.atomic.AtomicInteger ASYNC_DEBUG_CHUNKS_COUNT = new java.util.concurrent.atomic.AtomicInteger(); // Paper - rewrite chunk system

            """);
            source.insert("before DedicatedServer/handleConsoleInput(String)/call add", """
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
            """);
            source.insert("before DedicatedServer/handleConsoleInputs()/call getCommands", """
                            // CraftBukkit start - ServerCommand for preprocessing
                            org.bukkit.event.server.ServerCommandEvent event = new org.bukkit.event.server.ServerCommandEvent(this.console, input);
                            if (!event.callEvent()) continue;
                            input = event.getCommand();
                            // CraftBukkit end
            """);
        }
        source.replace("DedicatedServer/getMotd()/call get", "        return super.getMotd(); // Paper\n");
        source.replace("DedicatedServer/setMotd(String)/call update", """
                // Paper start
                super.setMotd(motd);
                this.settings.update(p -> p.motd.update(this.registryAccess(), this.getMotd()));
                // Paper end
        """);
        source.replace("DedicatedServer/enforceSecureProfile()/call canValidateProfileKeys", """
                // Paper start - Add setting for proxy online mode status
                return properties.enforceSecureProfile
                    && io.papermc.paper.configuration.GlobalConfiguration.get().proxies.isProxyOnlineMode()
                    && this.services.canValidateProfileKeys();
                // Paper end - Add setting for proxy online mode status
        """);
        source.replace("DedicatedServer/getPluginNames()/string_literal", """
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
        source.replace("before DedicatedServer/runCommand(String)/call prepareForCommand", "after DedicatedServer/runCommand(String)/call getCommandResponse", """
                // CraftBukkit start - fire RemoteServerCommandEvent
                throw new UnsupportedOperationException("Not supported - remote source required.");
            }

            public String runCommand(final RconConsoleSource rconConsoleSource, final String command) {
                if (command.isBlank()) return ""; // Paper - Do not process empty rcon commands

                rconConsoleSource.prepareForCommand();
                this.executeBlocking(() -> {
                    CommandSourceStack wrapper = rconConsoleSource.createCommandSourceStack();
                    org.bukkit.event.server.RemoteServerCommandEvent event = new org.bukkit.event.server.RemoteServerCommandEvent(rconConsoleSource.getBukkitSender(wrapper), command);
                    this.server.getPluginManager().callEvent(event);
                    if (event.isCancelled()) {
                        return;
                    }
                    this.getCommands().performPrefixedCommand(wrapper, event.getCommand());
                });
                return rconConsoleSource.getCommandResponse();
                // CraftBukkit end
        """);
        if (source.version().equals("26.4.1")) {
            source.insert("before DedicatedServer/stopServer()/call serverShuttingDown", """
                    if (this.paperConsole != null) this.paperConsole.stopping(); // Paper - Use pearl; erase the prompt before the shutdown log
            """);
        }
        source.replace("DedicatedServer/stopServer()/call shutdownExecutors", """
                //Util.shutdownExecutors(); // Paper - Improved watchdog support; moved into super
        """);
        source.insert("after DedicatedServer/getCodeOfConducts()", """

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
