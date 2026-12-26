package io.papermc.paper.transforms.net.minecraft.server.dedicated;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class DedicatedServer implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("after access command", "after access craftbukkit", """
        import co.aikar.timings.MinecraftTimings; // Paper
        """);
        source.insert("after access ServerCommandEvent", """
        import org.bukkit.craftbukkit.util.Waitable;
        """);
        source.replace("after DedicatedServer/SHA1", "after DedicatedServer/consoleInput",
        //? if >= 1.18.2 {
            """
            private final java.util.Queue<ConsoleInput> serverCommandQueue = new java.util.concurrent.ConcurrentLinkedQueue<>(); // Paper - use a proper queuemmands
        """);
        //?} else {
        /*    """
            private final java.util.Queue<ConsoleInput> serverCommandQueue = new java.util.concurrent.ConcurrentLinkedQueue<>(); // Paper - use a proper queue
        """);
        *///?}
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
        source.insert("after DedicatedServer/initServer()/new org.bukkit.craftbukkit.util.TerminalConsoleWriterThread", """
                */
                // Paper end
        """);
        source.replace("after DedicatedServer/initServer()/new DefaultUncaughtExceptionHandler", "before DedicatedServer/initServer()/call getName", """
                // thread.start(); // Paper - moved down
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
                // Paper end
        """);
        source.replace("after DedicatedServer/initServer()/call registerCommands", "before DedicatedServer/initServer()/call setPvpAllowed", """
                // Spigot end
                // Paper start - moved up to right after PlayerList creation but before file load/save
                if (this.convertOldUsers()) {
                    this.getProfileCache().save(false); // Paper
                }
                this.getPlayerList().loadAndSaveFiles(); // Must be after convertNames
                // Paper end
                // Paper start
                try {
                    com.destroystokyo.paper.PaperConfig.init((java.io.File) options.valueOf("paper-settings"));
                } catch (Exception e) {
                    DedicatedServer.LOGGER.error("Unable to load server configuration", e);
                    return false;
                }
                thread.start(); // Paper - start console thread after MinecraftServer.console & PaperConfig are initialized
                com.destroystokyo.paper.PaperConfig.registerCommands();
                com.destroystokyo.paper.VersionHistoryManager.INSTANCE.getClass(); // load version history now
                io.papermc.paper.util.ObfHelper.INSTANCE.getClass(); // load mappings for stacktrace deobf and etc.
                io.papermc.paper.brigadier.PaperBrigadierProviderImpl.INSTANCE.getClass(); // init PaperBrigadierProvider
                // Paper end

        """);
        source.insert("before DedicatedServer/initServer()/inetaddress",
        //? if >= 1.18.2 {
            """
                // Paper start - Unix domain socket support
                java.net.SocketAddress bindAddress;
                if (this.getLocalIp().startsWith("unix:")) {
                    if (!io.netty.channel.epoll.Epoll.isAvailable()) {
                        DedicatedServer.LOGGER.error("**** INVALID CONFIGURATION!");
                        DedicatedServer.LOGGER.error("You are trying to use a Unix domain socket but you're not on a supported OS.");
                        return false;
                    } else if (!com.destroystokyo.paper.PaperConfig.velocitySupport && !org.spigotmc.SpigotConfig.bungee) {
                        DedicatedServer.LOGGER.error("**** INVALID CONFIGURATION!");
                        DedicatedServer.LOGGER.error("Unix domain sockets require IPs to be forwarded from a proxy.");
                        return false;
                    }
                    bindAddress = new io.netty.channel.unix.DomainSocketAddress(this.getLocalIp().substring("unix:".length()));
                } else {
        """);
        //?} else {
        /*    """
                // Paper start - Unix domain socket support
                java.net.SocketAddress bindAddress;
                if (this.getLocalIp().startsWith("unix:")) {
                    if (!io.netty.channel.epoll.Epoll.isAvailable()) {
                        DedicatedServer.LOGGER.fatal("**** INVALID CONFIGURATION!");
                        DedicatedServer.LOGGER.fatal("You are trying to use a Unix domain socket but you're not on a supported OS.");
                        return false;
                    } else if (!com.destroystokyo.paper.PaperConfig.velocitySupport && !org.spigotmc.SpigotConfig.bungee) {
                        DedicatedServer.LOGGER.fatal("**** INVALID CONFIGURATION!");
                        DedicatedServer.LOGGER.fatal("Unix domain sockets require IPs to be forwarded from a proxy.");
                        return false;
                    }
                    bindAddress = new io.netty.channel.unix.DomainSocketAddress(this.getLocalIp().substring("unix:".length()));
                } else {
        """);
        *///?}
        source.insert("after DedicatedServer/initServer()/if [5/14]", """
                bindAddress = new java.net.InetSocketAddress(inetaddress, this.getPort());
                }
                // Paper end
        """);
        source.replace("before DedicatedServer/initServer()/call getConnection", "before DedicatedServer/initServer()/catch", """
                    this.getConnection().bind(bindAddress); // Paper - Unix domain socket support
        """);
        source.replace("before DedicatedServer/initServer()/call convertOldUsers", "after DedicatedServer/initServer()/if [8/14]", "");
        source.replace("before DedicatedServer/initServer()/use s", "before DedicatedServer/initServer()/not_equal_to", """
                    //DedicatedServer.LOGGER.info("Done ({})! For help, type \\"help\\"", s); // Paper moved to after init
        """);
        //? if >= 1.18.2 {
        source.replace("DedicatedServer/initServer()/call set", """
                        ((GameRules.BooleanValue) this.getGameRules().getRule(GameRules.RULE_ANNOUNCE_ADVANCEMENTS)).set(dedicatedserverproperties.announcePlayerAchievements, null); // Paper
        """);
        //?}
        source.replace("head DedicatedServer/forceDifficulty()/block", "tail DedicatedServer/forceDifficulty()", """
                //this.a(this.getDedicatedServerProperties().difficulty, true); // Paper - Don't overwrite level.dat's difficulty, keep current
        """);
        source.replace("head DedicatedServer/onServerExit()/block [4/5]", "tail DedicatedServer/onServerExit()/block [4/5]", """
                    //this.remoteControlListener.b(); // Paper - don't wait for remote connections
        """);
        source.replace("head DedicatedServer/onServerExit()/block [5/5]", "tail DedicatedServer/onServerExit()/block [5/5]", """
                    //this.remoteStatusListener.b(); // Paper - don't wait for remote connections
        """);
        source.replace("before DedicatedServer/onServerExit()/call exit", "tail DedicatedServer/onServerExit()", """
                hasFullyShutdown = true; // Paper
                System.exit(this.abnormalExit ? 70 : 0); // CraftBukkit // Paper
        """);
        source.replace("head DedicatedServer/handleConsoleInput(String, CommandSourceStack)", "tail DedicatedServer/handleConsoleInput(String, CommandSourceStack)", """
                this.serverCommandQueue.add(new ConsoleInput(command, commandSource));
        """);
        source.replace("head DedicatedServer/handleConsoleInputs()", "after DedicatedServer/handleConsoleInputs()/type_cast", """
                MinecraftTimings.serverCommandTimer.startTiming(); // Spigot
                // Paper start - use proper queue
                ConsoleInput servercommand;
                while ((servercommand = this.serverCommandQueue.poll()) != null) {
                    // Paper end
        """);
        source.replace("before DedicatedServer/handleConsoleInputs()/call stopTiming", "tail DedicatedServer/handleConsoleInputs()", """
                MinecraftTimings.serverCommandTimer.stopTiming(); // Spigot
        """);
        source.insert("after DedicatedServer/runCommand(String)/command", """
                Waitable[] waitableArray = new Waitable[1];
        """);
        source.insert("after DedicatedServer/runCommand(String)/if", """
                    // Paper start
                    if (command.toLowerCase().startsWith("timings") && command.toLowerCase().matches("timings (report|paste|get|merged|seperate)")) {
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
        """);
        source.insert("after DedicatedServer/runCommand(String)/call dispatchServerCommand", """
                    } // Paper
        """);
        source.insert("after DedicatedServer/runCommand(String)/lambda_expression", """
                // Paper start
                if (waitableArray[0] != null) {
                    //noinspection unchecked
                    Waitable<String> waitable = waitableArray[0];
                    try {
                        return waitable.get();
                    } catch (java.util.concurrent.ExecutionException e) {
                        throw new RuntimeException("Exception processing rcon command " + command, e.getCause());
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt(); // Maintain interrupted state
                        throw new RuntimeException("Interrupted processing rcon command " + command, e);
                    }

                }
                // Paper end
        """);
        //? if >= 1.18.2 {
        source.replace("after DedicatedServer/stopServer()/call stopServer", "before DedicatedServer/stopServer()/call clear", """
                //Util.shutdownExecutors(); // Paper - moved into super
        """);
        //?} else {
        /*source.replace("after DedicatedServer/stopServer()/call stopServer", "tail DedicatedServer/stopServer()", """
                //SystemUtils.h(); // Paper - moved into super
        """);
        *///?}
    }
}
