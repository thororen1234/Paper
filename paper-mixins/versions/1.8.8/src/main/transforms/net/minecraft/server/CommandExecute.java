package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class CommandExecute implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after access List", """
        // CraftBukkit start
        import org.bukkit.craftbukkit.command.ProxiedNativeCommandSender;
        import org.bukkit.craftbukkit.command.VanillaCommandWrapper;
        // CraftBukkit end
        """);
        source.replace("CommandExecute/execute(ICommandListener, String[])/j", """
                        // CraftBukkit start
                        org.bukkit.command.CommandSender sender = null;
                        if (icommandlistener instanceof DedicatedServer) {
                            sender = MinecraftServer.getServer().server.getConsoleSender();
                        } else if (icommandlistener instanceof CommandBlockListenerAbstract) {
                            sender = ((CommandBlockListenerAbstract) icommandlistener).sender;
                        } else if (VanillaCommandWrapper.lastSender != null) {
                            sender = VanillaCommandWrapper.lastSender;
                        }else if (icommandlistener.f() != null) {
                            sender = icommandlistener.f().getBukkitEntity();
                        } else {
                            throw new CommandException("Unhandled executor " + icommandlistener.getClass().getSimpleName(), new Object[0]);
                        }
                        int j = CommandBlockListenerAbstract.executeCommand(icommandlistener1, new ProxiedNativeCommandSender(icommandlistener1, sender, entity.getBukkitEntity()), s);\s
                        // CraftBukkit end
        """);
        source.insert("after CommandExecute/execute(ICommandListener, String[])/throwable", """
                        // CraftBukkit start
                        if (throwable instanceof CommandException) {
                            throw (CommandException) throwable;
                        }
                        // CraftBukkit end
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
