package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class DedicatedServer implements SourceMixin {

    @Override
    public void apply(final Source source) {
        //? if < 1.10.2 {
        /*source.replace("after access yggdrasil", "before access File", """

        """);
        source.replace("after access IOException", "before access InetAddress", "");
        *///?}
        source.insert("before DedicatedServer", """
        // CraftBukkit start
        import java.io.PrintStream;
        import org.apache.logging.log4j.Level;

        import org.bukkit.craftbukkit.LoggerOutputStream;
        import co.aikar.timings.MinecraftTimings; // Paper
        import org.bukkit.event.server.ServerCommandEvent;
        import org.bukkit.craftbukkit.util.Waitable;
        import org.bukkit.event.server.RemoteServerCommandEvent;
        // CraftBukkit end

        """);
        source.replace(
            //? if >= 1.10.2 {
            "after DedicatedServer/l", "before DedicatedServer/n",
            //?} else {
            /*"after DedicatedServer/LOGGER", "before DedicatedServer/m",
            *///?}
            """
            private final List<ServerCommand> serverCommandQueue = Collections.synchronizedList(Lists.<ServerCommand>newArrayList()); // CraftBukkit - fix decompile error
        """);
        source.replace("before DedicatedServer/<init>(File, DataConverterManager, YggdrasilAuthenticationService, MinecraftSessionService, GameProfileRepository, UserCache)", "before DedicatedServer/<init>(File, DataConverterManager, YggdrasilAuthenticationService, MinecraftSessionService, GameProfileRepository, UserCache)/thread", """
            // CraftBukkit start - Signature changed
            public DedicatedServer(joptsimple.OptionSet options, DataConverterManager dataconvertermanager, YggdrasilAuthenticationService yggdrasilauthenticationservice, MinecraftSessionService minecraftsessionservice, GameProfileRepository gameprofilerepository, UserCache usercache) {
                super(options, Proxy.NO_PROXY, dataconvertermanager, yggdrasilauthenticationservice, minecraftsessionservice, gameprofilerepository, usercache);
                // CraftBukkit end
        """);
        //? if >= 1.10.2 {
        source.replace("before DedicatedServer/init()", "head DedicatedServer/init()", """
            public boolean init() throws IOException {
        """);
        //?}
        source.replace("head DedicatedServer/init()/anonymous/run()", "after DedicatedServer/init()/anonymous/run()/bufferedreader", """
                        // CraftBukkit start
                        if (!org.bukkit.craftbukkit.Main.useConsole) {
                            return;
                        }
                        // CraftBukkit end
        """);
        source.insert("before DedicatedServer/init()/anonymous/run()/s", """
                        jline.console.ConsoleReader bufferedreader = reader; // CraftBukkit
        """);
        source.replace("before DedicatedServer/init()/anonymous/run()/while_loop", "after DedicatedServer/init()/anonymous/run()/call issueCommand", """
                            // CraftBukkit start - JLine disabling compatibility
                            while (!isStopped() && isRunning()) {
                                if (org.bukkit.craftbukkit.Main.useJline) {
                                    s = bufferedreader.readLine(">", null);
                                } else {
                                    s = bufferedreader.readLine();
                                }
                                if (s != null && s.trim().length() > 0) { // Trim to filter lines which are just spaces
                                    issueCommand(s, DedicatedServer.this);
                                }
                                // CraftBukkit end
        """);
        source.insert("after DedicatedServer/init()/thread", """

                // CraftBukkit start - TODO: handle command-line logging arguments
                java.util.logging.Logger global = java.util.logging.Logger.getLogger("");
                global.setUseParentHandlers(false);
                for (java.util.logging.Handler handler : global.getHandlers()) {
                    global.removeHandler(handler);
                }
                global.addHandler(new org.bukkit.craftbukkit.util.ForwardLogHandler());

                final org.apache.logging.log4j.core.Logger logger = ((org.apache.logging.log4j.core.Logger) LogManager.getRootLogger());
                for (org.apache.logging.log4j.core.Appender appender : logger.getAppenders().values()) {
                    if (appender instanceof org.apache.logging.log4j.core.appender.ConsoleAppender) {
                        logger.removeAppender(appender);
                    }
                }

                new Thread(new org.bukkit.craftbukkit.util.TerminalConsoleWriterThread(System.out, this.reader)).start();

                System.setOut(new PrintStream(new LoggerOutputStream(logger, Level.INFO), true));
                System.setErr(new PrintStream(new LoggerOutputStream(logger, Level.WARN), true));
                // CraftBukkit end
        """);
        source.replace("before DedicatedServer/init()/new PropertyManager", "before DedicatedServer/init()/new EULA", """
                this.propertyManager = new PropertyManager(this.options); // CraftBukkit - CLI argument support
        """);
        source.replace("after DedicatedServer/init()/new EULA", "head DedicatedServer/init()/block [3/25]",
        //? if >= 1.10.2 {
            """
                // Spigot Start
                boolean eulaAgreed = Boolean.getBoolean( "com.mojang.eula.agree" );
                if ( eulaAgreed )
                {
                    System.err.println( "You have used the Spigot command line EULA agreement flag." );
                    System.err.println( "By using this setting you are indicating your agreement to Mojang's EULA (https://account.mojang.com/documents/minecraft_eula)." );
                    System.err.println( "If you do not agree to the above EULA please stop your server and remove this flag immediately." );
                }
                // Spigot End
                if (!this.r.a() && !eulaAgreed) { // Spigot
        """);
        //?} else {
        /*    """
                // Spigot Start
                boolean eulaAgreed = Boolean.getBoolean( "com.mojang.eula.agree" );
                if ( eulaAgreed )
                {
                    System.err.println( "You have used the Spigot command line EULA agreement flag." );
                    System.err.println( "By using this setting you are indicating your agreement to Mojang's EULA (https://account.mojang.com/documents/minecraft_eula)." );
                    System.err.println( "If you do not agree to the above EULA please stop your server and remove this flag immediately." );
                }
                // Spigot End
                if (!this.q.a() && !eulaAgreed) { // Spigot
        """);
        *///?}
        source.insert("after DedicatedServer/init()/if [6/16]", """
                    // Spigot start
                    this.a((PlayerList) (new DedicatedPlayerList(this)));
                    org.spigotmc.SpigotConfig.init((File) options.valueOf("spigot-settings"));
                    org.spigotmc.SpigotConfig.registerCommands();
                    // Spigot end
                    // Paper start
                    com.destroystokyo.paper.PaperConfig.init((File) options.valueOf("paper-settings"));
                    com.destroystokyo.paper.PaperConfig.registerCommands();
                    // Paper end
        """);
        source.insert("before DedicatedServer/init()/try [1/2]", """
                if (!org.spigotmc.SpigotConfig.lateBind) {
        """);
        source.insert("after DedicatedServer/init()/try [1/2]", """
                }

                    // Spigot Start - Move DedicatedPlayerList up and bring plugin loading from CraftServer to here
                    // this.a((PlayerList) (new DedicatedPlayerList(this))); // CraftBukkit
                    server.loadPlugins();
                    server.enablePlugins(org.bukkit.plugin.PluginLoadOrder.STARTUP);
                    // Spigot End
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
                        this.convertable = new WorldLoaderServer(server.getWorldContainer(), this.getDataConverterManager()); // CraftBukkit - moved from MinecraftServer constructor
        """);
        source.insert("tail DedicatedServer/init()/block [24/25]", """
                            this.remoteConsole = new org.bukkit.craftbukkit.command.CraftRemoteConsoleCommandSender(this.remoteControlCommandListener); // CraftBukkit
        """);
        source.replace("DedicatedServer/init()/call aP", """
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
                        this.am().a(inetaddress, this.P());
                    } catch (IOException ioexception) {
                        DedicatedServer.LOGGER.warn("**** FAILED TO BIND TO PORT!");
                        DedicatedServer.LOGGER.warn("The exception was: {}", new Object[] { ioexception.toString()});
                        DedicatedServer.LOGGER.warn("Perhaps a server is already running on that port?");
                        return false;
                    }
                }

                        if (false && this.aP() > 0L) {  // Spigot - disable
        """);
        //? if >= 1.10.2 {
        source.replace("tail DedicatedServer/a(CrashReport)", "head DedicatedServer/a(CrashReport)", """
            public void a(CrashReport crashreport) {}
        """);
        source.replace("before DedicatedServer/B()", "head DedicatedServer/B()", """
            public void B() {
        """);
        //?}
        source.replace("before DedicatedServer/D()", "head DedicatedServer/D()", """
            public void D() { // CraftBukkit - fix decompile error
        """);
        source.insert("head DedicatedServer/aL()", """
                MinecraftTimings.serverCommandTimer.startTiming(); // Spigot
        """);
        source.replace("DedicatedServer/aL()/call a", """
                    // CraftBukkit start - ServerCommand for preprocessing
                    ServerCommandEvent event = new ServerCommandEvent(console, servercommand.command);
                    server.getPluginManager().callEvent(event);
                    if (event.isCancelled()) continue;
                    servercommand = new ServerCommand(event.getCommand(), servercommand.source);

                    // this.getCommandHandler().a(servercommand.source, servercommand.command); // Called in dispatchServerCommand
                    server.dispatchServerCommand(console, servercommand);
                    // CraftBukkit end
        """);
        source.insert("tail DedicatedServer/aL()", """
                MinecraftTimings.serverCommandTimer.stopTiming(); // Spigot
        """);
        source.insert("head DedicatedServer/aO()", """
                server.getLogger().info( "**** Beginning UUID conversion, this may take A LONG time ****"); // Spigot, let the user know whats up!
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
                        ServerCommand serverCommand = new ServerCommand(event.getCommand(), remoteControlCommandListener);
                        server.dispatchServerCommand(remoteConsole, serverCommand);
                        return remoteControlCommandListener.getMessages();
                    }
                };
                processQueue.add(waitable);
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
            // CraftBukkit end
        """);
    }
}
