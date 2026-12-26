package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class DedicatedServer implements SourceMixin {

    @Override
    public void apply(final Source source) {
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
        source.replace("after DedicatedServer/h", "before DedicatedServer/j", """
            private final java.util.Queue<ServerCommand> serverCommandQueue = new java.util.concurrent.ConcurrentLinkedQueue<ServerCommand>(); // Paper - use a proper queue
        """);
        source.replace("before DedicatedServer/<init>(File, DataFixer, YggdrasilAuthenticationService, MinecraftSessionService, GameProfileRepository, UserCache)", "before DedicatedServer/<init>(File, DataFixer, YggdrasilAuthenticationService, MinecraftSessionService, GameProfileRepository, UserCache)/thread", """
            // CraftBukkit start - Signature changed
            public DedicatedServer(joptsimple.OptionSet options, DataFixer datafixer, YggdrasilAuthenticationService yggdrasilauthenticationservice, MinecraftSessionService minecraftsessionservice, GameProfileRepository gameprofilerepository, UserCache usercache) {
                super(options, Proxy.NO_PROXY, datafixer, new CommandDispatcher().init(true), yggdrasilauthenticationservice, minecraftsessionservice, gameprofilerepository, usercache);
                // CraftBukkit end
        """);
        source.replace("before DedicatedServer/init()", "head DedicatedServer/init()", """
            public boolean init() throws IOException { // CraftBukkit - decompile error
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
                                if (s != null && s.trim().length() > 0) { // Trim to filter lines which are just spaces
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

                new Thread(new org.bukkit.craftbukkit.util.TerminalConsoleWriterThread(System.out, this.reader)).start();
                */
                // Paper end

                // Paper start - Use Log4j IOStreams
                System.setOut(org.apache.logging.log4j.io.IoBuilder.forLogger(logger).setLevel(Level.INFO).buildPrintStream());
                System.setErr(org.apache.logging.log4j.io.IoBuilder.forLogger(logger).setLevel(Level.WARN).buildPrintStream());
                // Paper end
                // CraftBukkit end
        """);
        source.replace("before DedicatedServer/init()/new PropertyManager", "before DedicatedServer/init()/new EULA", """
                this.propertyManager = new PropertyManager(this.options); // CraftBukkit - CLI argument support
        """);
        source.replace("after DedicatedServer/init()/new EULA", "head DedicatedServer/init()/block [3/28]", """
                // Spigot Start
                boolean eulaAgreed = Boolean.getBoolean( "com.mojang.eula.agree" );
                if ( eulaAgreed )
                {
                    System.err.println( "You have used the Spigot command line EULA agreement flag." );
                    System.err.println( "By using this setting you are indicating your agreement to Mojang's EULA (https://account.mojang.com/documents/minecraft_eula)." );
                    System.err.println( "If you do not agree to the above EULA please stop your server and remove this flag immediately." );
                }
                // Spigot End
                if (!this.eula.a() && !eulaAgreed) { // Spigot
        """);
        source.insert("after DedicatedServer/init()/if [6/18]", """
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
        source.insert("before DedicatedServer/init()/try [1/2]", """
                if (!org.spigotmc.SpigotConfig.lateBind) {
        """);
        source.insert("after DedicatedServer/init()/try [1/2]", """
                }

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
        source.replace("before DedicatedServer/init()/new DedicatedPlayerList", "before DedicatedServer/init()/j", """
                        this.convertable = new WorldLoaderServer(server.getWorldContainer().toPath(), server.getWorldContainer().toPath().resolve("../backups"), this.dataConverterManager); // CraftBukkit - moved from MinecraftServer constructor
        """);
        source.replace("DedicatedServer/init()/use ChatDeserializer", """
                            // CraftBukkit start
                            try {
                                jsonobject = ChatDeserializer.a(s2);
                            } catch (Exception ex) {
                                DedicatedServer.LOGGER.warn("Invalid generator-settings, ignoring", ex);
                            }
                            // CraftBukkit end
        """);
        source.insert("tail DedicatedServer/init()/block [27/28]", """
                            this.remoteConsole = new org.bukkit.craftbukkit.command.CraftRemoteConsoleCommandSender(this.remoteControlCommandListener); // CraftBukkit
        """);
        source.replace("before DedicatedServer/init()/call getMaxTickTime", "before DedicatedServer/init()/thread1", """
                        // CraftBukkit start
                        if (this.server.getBukkitSpawnRadius() > -1) {
                            DedicatedServer.LOGGER.info("'settings.spawn-radius' in bukkit.yml has been moved to 'spawn-protection' in server.properties. I will move your config for you.");
                            this.propertyManager.properties.remove("spawn-protection");
                            this.propertyManager.getInt("spawn-protection", this.server.getBukkitSpawnRadius());
                            this.server.removeBukkitSpawnRadius();
                            this.propertyManager.savePropertiesFile();
                        }
                        // CraftBukkit end

                if (org.spigotmc.SpigotConfig.lateBind) {
                    try {
                        this.getServerConnection().a(inetaddress, this.getPort());
                    } catch (IOException ioexception) {
                        DedicatedServer.LOGGER.warn("**** FAILED TO BIND TO PORT!");
                        DedicatedServer.LOGGER.warn("The exception was: {}", ioexception.toString());
                        DedicatedServer.LOGGER.warn("Perhaps a server is already running on that port?");
                        return false;
                    }
                }

                        if (false && this.getMaxTickTime() > 0L) {  // Spigot - disable
        """);
        source.replace("before DedicatedServer/t()", "head DedicatedServer/t()", """
            public void t() { // CraftBukkit - decompile error
        """);
        source.replace("before DedicatedServer/b(BooleanSupplier)", "head DedicatedServer/b(BooleanSupplier)", """
            public void b(BooleanSupplier booleansupplier) { // CraftBukkit - fix decompile error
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
        source.replace("head DedicatedServer/getPlugins()", "tail DedicatedServer/getPlugins()", """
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
        source.replace("before DedicatedServer/executeRemoteCommand(String)", "tail DedicatedServer/executeRemoteCommand(String)", """
            // CraftBukkit start - fire RemoteServerCommandEvent
            public String executeRemoteCommand(final String s) {
                Waitable<String> waitable = new Waitable<String>() {
                    @Override
                    protected String evaluate() {
                        remoteControlCommandListener.clearMessages();
                        // Event changes start
                        RemoteServerCommandEvent event = new RemoteServerCommandEvent(remoteConsole, s);
                        server.getPluginManager().callEvent(event);
                        if (event.isCancelled()) {
                            return "";
                        }
                        // Event change end
                        ServerCommand serverCommand = new ServerCommand(event.getCommand(), remoteControlCommandListener.f());
                        server.dispatchServerCommand(remoteConsole, serverCommand);
                        return remoteControlCommandListener.getMessages();
                    }
                };
                // Paper start
                if (s.toLowerCase().startsWith("timings") && s.toLowerCase().matches("timings (report|paste|get|merged|seperate)")) {
                    org.bukkit.command.BufferedCommandSender sender = new org.bukkit.command.BufferedCommandSender();
                    waitable = new Waitable<String>() {
                        @Override
                        protected String evaluate() {
                            return sender.getBuffer();
                        }
                    };
                    co.aikar.timings.Timings.generateReport(new co.aikar.timings.TimingsReportListener(sender, waitable));
                } else {
                    processQueue.add(waitable);
                }
                // Paper end
                try {
                    return waitable.get();
                } catch (java.util.concurrent.ExecutionException e) {
                    throw new RuntimeException("Exception processing rcon command " + s, e.getCause());
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt(); // Maintain interrupted state
                    throw new RuntimeException("Interrupted processing rcon command " + s, e);
                }
                // CraftBukkit end
        """);
        source.insert("tail DedicatedServer", """

            // CraftBukkit start
            @Override
            public PropertyManager getPropertyManager() {
                return this.propertyManager;
            }

            @Override
            public CommandSender getBukkitSender(CommandListenerWrapper wrapper) {
                return console;
            }
            // CraftBukkit end
        """);
    }
}
