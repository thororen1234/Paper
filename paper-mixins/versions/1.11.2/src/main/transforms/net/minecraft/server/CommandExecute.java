package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class CommandExecute implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after use javax", """
        // CraftBukkit start
        import org.bukkit.craftbukkit.command.ProxiedNativeCommandSender;
        import org.bukkit.craftbukkit.command.VanillaCommandWrapper;
        // CraftBukkit end
        """);
        source.replace("after CommandExecute/execute(MinecraftServer, ICommandListener, String[])/s", "head CommandExecute/execute(MinecraftServer, ICommandListener, String[])/anonymous", """
                    // CraftBukkit start - name class
                    class ProxyListener implements ICommandListener {
                        private final ICommandListener base = icommandlistener;
                    // CraftBukkit end
        """);
        source.insert("after CommandExecute/execute(MinecraftServer, ICommandListener, String[])/anonymous", """
                    ICommandListener icommandlistener1 = new ProxyListener(); // CraftBukkit
        """);
        source.replace("CommandExecute/execute(MinecraftServer, ICommandListener, String[])/i", """
                        // CraftBukkit start
                        org.bukkit.command.CommandSender sender = null;
                        ICommandListener listener = icommandlistener;
                        while (sender == null) {
                            if (listener instanceof DedicatedServer) {
                                sender = minecraftserver.console;
                            } else if (listener instanceof RemoteControlCommandListener) {
                                sender = minecraftserver.remoteConsole;
                            } else if (listener instanceof CommandBlockListenerAbstract) {
                                sender = ((CommandBlockListenerAbstract) listener).sender;
                            } else if (listener instanceof ProxyListener) {
                                listener = ((ProxyListener) listener).base; // Search deeper
                            } else if (VanillaCommandWrapper.lastSender != null) {
                                sender = VanillaCommandWrapper.lastSender;
                            } else if (listener.f() != null) {
                                sender = listener.f().getBukkitEntity();
                            } else {
                                throw new CommandException("Unhandled executor " + icommandlistener.getClass().getSimpleName(), new Object[0]);
                            }
                        }
                        int i = CommandBlockListenerAbstract.executeCommand(icommandlistener1, new ProxiedNativeCommandSender(icommandlistener1, sender, entity.getBukkitEntity()), s);\s
                        // CraftBukkit end
        """);
        source.insert("after CommandExecute/execute(MinecraftServer, ICommandListener, String[])/throwable", """
                        // CraftBukkit start
                        if (throwable instanceof CommandException) {
                            throw (CommandException) throwable;
                        }
                        // CraftBukkit end
        """);
        source.replace("head CommandExecute/tabComplete(MinecraftServer, ICommandListener, String[], BlockPosition)", "tail CommandExecute/tabComplete(MinecraftServer, ICommandListener, String[], BlockPosition)", """
                return astring.length == 1 ? a(astring, minecraftserver.getPlayers()) : (astring.length > 1 && astring.length <= 4 ? a(astring, 1, blockposition) : (astring.length > 5 && astring.length <= 8 && "detect".equals(astring[4]) ? a(astring, 5, blockposition) : (astring.length == 9 && "detect".equals(astring[4]) ? a(astring, (Collection) Block.REGISTRY.keySet()) : Collections.<String>emptyList()))); // CraftBukkit - decompile error
        """);
        source.insert("tail CommandExecute", """

            // CraftBukkit start - fix decompiler error
            @Override
            public int compareTo(ICommand o) {
                return a((ICommand) o);
            }
            // CraftBukkit end
        """);
    }
}
