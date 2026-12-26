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
        source.replace("after CommandExecute/execute(MinecraftServer, ICommandListener, String[])/s", "after CommandExecute/execute(MinecraftServer, ICommandListener, String[])/new Vec3D", """
                    CommandListenerWrapper commandlistenerwrapper = CommandListenerWrapper.a(icommandlistener).a(entity, new Vec3D(d0, d1, d2)).a(minecraftserver.worlds.get(0).getGameRules().getBoolean("commandBlockOutput")); // CraftBukkit
        """);
        source.replace("CommandExecute/execute(MinecraftServer, ICommandListener, String[])/i", """
                        // CraftBukkit start
                        org.bukkit.command.CommandSender sender = CommandBlockListenerAbstract.unwrapSender(icommandlistener);
                        int i = CommandBlockListenerAbstract.executeCommand(commandlistenerwrapper, new ProxiedNativeCommandSender(commandlistenerwrapper, sender, entity.getBukkitEntity()), s);\s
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
