package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class DedicatedServer implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after access Random", """
        import java.util.concurrent.CompletableFuture;
        import java.util.concurrent.ExecutionException;
        """);
        source.insert("before DedicatedServer", """
        // CraftBukkit start
        import java.io.PrintStream;
        import org.apache.logging.log4j.Level;

        import org.bukkit.command.CommandSender;
        import org.bukkit.craftbukkit.LoggerOutputStream;
        import co.aikar.timings.MinecraftTimings; // Paper
        import org.bukkit.event.server.ServerCommandEvent;
        import org.bukkit.craftbukkit.util.Waitable;
        import org.bukkit.event.server.RemoteServerCommandEvent;
        // CraftBukkit end

        """);
        source.replace("after DedicatedServer/i", "after DedicatedServer/call newArrayList", """
            private final java.util.Queue<ServerCommand> serverCommandQueue = new java.util.concurrent.ConcurrentLinkedQueue<ServerCommand>(); // Paper - use a proper queue
        """);
        source.replace("before DedicatedServer/<init>(File, DedicatedServerSettings, DataFixer, YggdrasilAuthenticationService, MinecraftSessionService, GameProfileRepository, UserCache, WorldLoadListenerFactory, String)", "after DedicatedServer/<init>(File, DedicatedServerSettings, DataFixer, YggdrasilAuthenticationService, MinecraftSessionService, GameProfileRepository, UserCache, WorldLoadListenerFactory, String)/call super", """
            // CraftBukkit start - Signature changed
            public DedicatedServer(joptsimple.OptionSet options, DedicatedServerSettings dedicatedserversettings, DataFixer datafixer, YggdrasilAuthenticationService yggdrasilauthenticationservice, MinecraftSessionService minecraftsessionservice, GameProfileRepository gameprofilerepository, UserCache usercache, WorldLoadListenerFactory worldloadlistenerfactory, String s) {
                super(options, Proxy.NO_PROXY, datafixer, new CommandDispatcher().init(true), yggdrasilauthenticationservice, minecraftsessionservice, gameprofilerepository, usercache, worldloadlistenerfactory, s);
                // CraftBukkit end
        """);
        source.replace("head DedicatedServer/init()/anonymous/run()", "after DedicatedServer/init()/anonymous/run()/bufferedreader", """
                        // CraftBukkit start
                        if (!org.bukkit.craftbukkit.Main.useConsole) {
                            return;
                        }
                        // Paper start - Use TerminalConsoleAppender
                        new com.destroystokyo.paper.console.PaperConsole(DedicatedServer.this).start();
                        /*
                        jline.console.ConsoleReader bufferedreader = reader;

                        // MC-33041, SPIGOT-5538: if System.in is not valid due to javaw, then return
                        try {
                            System.in.available();
                        } catch (IOException ex) {
                            return;
                        }
                        // CraftBukkit end
        """);
        source.replace("before DedicatedServer/init()/anonymous/run()/while_loop", "after DedicatedServer/init()/anonymous/run()/call issueCommand", """
                            // CraftBukkit start - JLine disabling compatibility
                            while (!DedicatedServer.this.isStopped() && DedicatedServer.this.isRunning()) {
                                if (org.bukkit.craftbukkit.Main.useJline) {
                                    s = bufferedreader.readLine(">", null);
                                } else {
                                    s = bufferedreader.readLine();
                                }

                                // SPIGOT-5220: Throttle if EOF (ctrl^d) or stdin is /dev/null
                                if (s == null) {
                                    try {
                                        Thread.sleep(50L);
                                    } catch (InterruptedException ex) {
                                        Thread.currentThread().interrupt();
                                    }
                                    continue;
                                }
                                if (s.trim().length() > 0) { // Trim to filter lines which are just spaces
                                    DedicatedServer.this.issueCommand(s, DedicatedServer.this.getServerCommandListener());
                                }
                                // CraftBukkit end
        """);
        source.insert("tail DedicatedServer/init()/anonymous/run()", """
                        */
                        // Paper end
        """);
        source.insert("after DedicatedServer/init()/thread", """

                // CraftBukkit start - TODO: handle command-line logging arguments
                java.util.logging.Logger global = java.util.logging.Logger.getLogger("");
                global.setUseParentHandlers(false);
                for (java.util.logging.Handler handler : global.getHandlers()) {
                    global.removeHandler(handler);
                }
                global.addHandler(new org.bukkit.craftbukkit.util.ForwardLogHandler());

                // Paper start - Not needed with TerminalConsoleAppender
                final org.apache.logging.log4j.Logger logger = LogManager.getRootLogger();
                /*
                final org.apache.logging.log4j.core.Logger logger = ((org.apache.logging.log4j.core.Logger) LogManager.getRootLogger());
                for (org.apache.logging.log4j.core.Appender appender : logger.getAppenders().values()) {
                    if (appender instanceof org.apache.logging.log4j.core.appender.ConsoleAppender) {
                        logger.removeAppender(appender);
                    }
                }

                new org.bukkit.craftbukkit.util.TerminalConsoleWriterThread(System.out, this.reader).start();
                */
                // Paper end

                // Paper start - Use Log4j IOStreams
                System.setOut(org.apache.logging.log4j.io.IoBuilder.forLogger(logger).setLevel(Level.INFO).buildPrintStream());
                System.setErr(org.apache.logging.log4j.io.IoBuilder.forLogger(logger).setLevel(Level.WARN).buildPrintStream());
                // Paper end
                // CraftBukkit end
        """);
        source.insert("after DedicatedServer/init()/if [2/14]", """
                // Spigot start
                this.a((PlayerList) (new DedicatedPlayerList(this)));
                org.spigotmc.SpigotConfig.init((File) options.valueOf("spigot-settings"));
                org.spigotmc.SpigotConfig.registerCommands();
                // Spigot end
                // Paper start
                try {
                    com.destroystokyo.paper.PaperConfig.init((File) options.valueOf("paper-settings"));
                } catch (Exception e) {
                    DedicatedServer.LOGGER.error("Unable to load server configuration", e);
                    return false;
                }
                com.destroystokyo.paper.PaperConfig.registerCommands();
                com.destroystokyo.paper.VersionHistoryManager.INSTANCE.getClass(); // load version history now
                // Paper end
        """);
        source.insert("before DedicatedServer/init()/if [5/15]", """
                // CraftBukkit start
                // this.a((PlayerList) (new DedicatedPlayerList(this))); // Spigot - moved up
                server.loadPlugins();
                server.enablePlugins(org.bukkit.plugin.PluginLoadOrder.STARTUP);
                // CraftBukkit end

        """);
        source.replace("after DedicatedServer/init()/call warn [6/8]", "after DedicatedServer/init()/call warn [7/8]", """
                    // Spigot start
                    if (org.spigotmc.SpigotConfig.bungee) {
                        DedicatedServer.LOGGER.warn("Whilst this makes it possible to use BungeeCord, unless access to your server is properly restricted, it also opens up the ability for hackers to connect with any username they choose.");
                        DedicatedServer.LOGGER.warn("Please see http://www.spigotmc.org/wiki/firewall-guide/ for further information.");
                    } else {
                        DedicatedServer.LOGGER.warn("While this makes the game possible to play without internet access, it also opens up the ability for hackers to connect with any username they choose.");
                    }
                    // Spigot end
        """);
        source.replace("before DedicatedServer/init()/new DedicatedPlayerList", "before DedicatedServer/init()/i", """
                    this.convertable = new Convertable(server.getWorldContainer().toPath(), server.getWorldContainer().toPath().resolve("../backups"), this.dataConverterManager); // CraftBukkit - moved from MinecraftServer constructor
        """);
        source.replace("DedicatedServer/init()/use ChatDeserializer", """
                        // CraftBukkit start
                        try {
                            jsonobject = ChatDeserializer.a(s1);
                        } catch (Exception ex) {
                            DedicatedServer.LOGGER.warn("Invalid generator-settings, ignoring", ex);
                        }
                        // CraftBukkit end
        """);
        source.replace("DedicatedServer/init()/use s2", """
                    //DedicatedServer.LOGGER.info("Done ({})! For help, type \\"help\\"", s2); // Paper moved to after init
        """);
        source.insert("tail DedicatedServer/init()/block [21/22]", """
                        this.remoteConsole = new org.bukkit.craftbukkit.command.CraftRemoteConsoleCommandSender(this.remoteControlCommandListener); // CraftBukkit
        """);
        source.replace("before DedicatedServer/init()/greater_than", "before DedicatedServer/init()/thread1", """
                    if (false && this.getMaxTickTime() > 0L) {  // Spigot - disable
        """);
        source.replace("head DedicatedServer/exit()/block [3/4]", "tail DedicatedServer/exit()/block [3/4]", """
                    //this.remoteControlListener.b(); // Paper - don't wait for remote connections
        """);
        source.replace("head DedicatedServer/exit()/block [4/4]", "tail DedicatedServer/exit()/block [4/4]", """
                    //this.remoteStatusListener.b(); // Paper - don't wait for remote connections
        """);
        source.insert("tail DedicatedServer/exit()", """
                hasFullyShutdown = true; // Paper
                System.exit(0); // CraftBukkit
        """);
        source.replace("head DedicatedServer/handleCommandQueue()", "after DedicatedServer/handleCommandQueue()/type_cast", """
                MinecraftTimings.serverCommandTimer.startTiming(); // Spigot
                // Paper start - use proper queue
                ServerCommand servercommand;
                while ((servercommand = this.serverCommandQueue.poll()) != null) {
                    // Paper end
        """);
        source.replace("DedicatedServer/handleCommandQueue()/call a", """
                    // CraftBukkit start - ServerCommand for preprocessing
                    ServerCommandEvent event = new ServerCommandEvent(console, servercommand.command);
                    server.getPluginManager().callEvent(event);
                    if (event.isCancelled()) continue;
                    servercommand = new ServerCommand(event.getCommand(), servercommand.source);

                    // this.getCommandDispatcher().a(servercommand.source, servercommand.command); // Called in dispatchServerCommand
                    server.dispatchServerCommand(console, servercommand);
                    // CraftBukkit end
        """);
        source.insert("tail DedicatedServer/handleCommandQueue()", """
                MinecraftTimings.serverCommandTimer.stopTiming(); // Spigot
        """);
        source.replace("head DedicatedServer/getPlugins()/block", "tail DedicatedServer/getPlugins()", """
                // CraftBukkit start - Whole method
                StringBuilder result = new StringBuilder();
                org.bukkit.plugin.Plugin[] plugins = server.getPluginManager().getPlugins();

                result.append(server.getName());
                result.append(" on Bukkit ");
                result.append(server.getBukkitVersion());

                if (plugins.length > 0 && server.getQueryPlugins()) {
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
        source.insert("after DedicatedServer/executeRemoteCommand(String)/s", """
                Waitable[] waitableArray = new Waitable[1];
        """);
        source.replace("DedicatedServer/executeRemoteCommand(String)/call a", """
                    // CraftBukkit start - fire RemoteServerCommandEvent
                    RemoteServerCommandEvent event = new RemoteServerCommandEvent(remoteConsole, s);
                    server.getPluginManager().callEvent(event);
                    if (event.isCancelled()) {
                        return;
                    }
                    // Paper start
                    if (s.toLowerCase().startsWith("timings") && s.toLowerCase().matches("timings (report|paste|get|merged|seperate)")) {
                        org.bukkit.command.BufferedCommandSender sender = new org.bukkit.command.BufferedCommandSender();
                        Waitable<String> waitable = new Waitable<String>() {
                            @Override
                            protected String evaluate() {
                                return sender.getBuffer();
                            }
                        };
                        waitableArray[0] = waitable;
                        co.aikar.timings.Timings.generateReport(new co.aikar.timings.TimingsReportListener(sender, waitable));
                    } else {
                    // Paper end
                    ServerCommand serverCommand = new ServerCommand(event.getCommand(), remoteControlCommandListener.getWrapper());
                    server.dispatchServerCommand(remoteConsole, serverCommand);
                    } // Paper
                    // CraftBukkit end
        """);
        source.insert("before DedicatedServer/executeRemoteCommand(String)/return", """
                // Paper start
                if (waitableArray[0] != null) {
                    //noinspection unchecked
                    Waitable<String> waitable = waitableArray[0];
                    try {
                        return waitable.get();
                    } catch (java.util.concurrent.ExecutionException e) {
                        throw new RuntimeException("Exception processing rcon command " + s, e.getCause());
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt(); // Maintain interrupted state
                        throw new RuntimeException("Interrupted processing rcon command " + s, e);
                    }

                }
                // Paper end
        """);
        source.replace("before DedicatedServer/stop()/call f", "tail DedicatedServer/stop()", """
                //SystemUtils.f(); // Paper - moved into super
        """);
        source.insert("tail DedicatedServer", """

            // CraftBukkit start
            @Override
            public boolean isDebugging() {
                return this.getDedicatedServerProperties().debug;
            }

            @Override
            public CommandSender getBukkitSender(CommandListenerWrapper wrapper) {
                return console;
            }
            // CraftBukkit end
        """);
    }
}
