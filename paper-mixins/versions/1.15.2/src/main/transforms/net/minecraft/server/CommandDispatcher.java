package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class CommandDispatcher implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before CommandDispatcher", """
        // CraftBukkit start
        import com.google.common.base.Joiner;
        import java.util.LinkedHashSet;
        import org.bukkit.craftbukkit.command.VanillaCommandWrapper;
        import org.bukkit.event.player.PlayerCommandSendEvent;
        import org.bukkit.event.server.ServerCommandEvent;
        // CraftBukkit end

        """);
        source.replace("before CommandDispatcher/<init>(boolean)", "head CommandDispatcher/<init>(boolean)", """
            // CraftBukkit start
            public final CommandDispatcher init(boolean flag) {
        """);
        source.replace("after CommandDispatcher/<init>(boolean)/collection", "after CommandDispatcher/<init>(boolean)/call warn", """
                    // CommandDispatcher.LOGGER.warn("Ambiguity between arguments {} and {} with inputs: {}", this.b.getPath(commandnode1), this.b.getPath(commandnode2), collection); // CraftBukkit
        """);
        source.insert("before CommandDispatcher/<init>(boolean)/i", """
                return this;
            }

            public CommandDispatcher() {
                // CraftBukkit end
        """);
        source.insert("before CommandDispatcher/a(CommandListenerWrapper, String)", """
            // CraftBukkit start
            public int dispatchServerCommand(CommandListenerWrapper sender, String command) {
                Joiner joiner = Joiner.on(" ");
                if (command.startsWith("/")) {
                    command = command.substring(1);
                }

                ServerCommandEvent event = new ServerCommandEvent(sender.getBukkitSender(), command);
                org.bukkit.Bukkit.getPluginManager().callEvent(event);
                if (event.isCancelled()) {
                    return 0;
                }
                command = event.getCommand();

                String[] args = command.split(" ");

                String cmd = args[0];
                if (cmd.startsWith("minecraft:")) cmd = cmd.substring("minecraft:".length());
                if (cmd.startsWith("bukkit:")) cmd = cmd.substring("bukkit:".length());

                // Block disallowed commands
                if (cmd.equalsIgnoreCase("stop") || cmd.equalsIgnoreCase("kick") || cmd.equalsIgnoreCase("op")
                        || cmd.equalsIgnoreCase("deop") || cmd.equalsIgnoreCase("ban") || cmd.equalsIgnoreCase("ban-ip")
                        || cmd.equalsIgnoreCase("pardon") || cmd.equalsIgnoreCase("pardon-ip") || cmd.equalsIgnoreCase("reload")) {
                    return 0;
                }

                // Handle vanilla commands;
                if (sender.getWorld().getServer().getCommandBlockOverride(args[0])) {
                    args[0] = "minecraft:" + args[0];
                }

                return this.a(sender, joiner.join(args));
            }

        """);
        source.insert("head CommandDispatcher/a(CommandListenerWrapper, String)", """
                return this.a(commandlistenerwrapper, s, s);
            }

            public int a(CommandListenerWrapper commandlistenerwrapper, String s, String label) {
                // CraftBukkit end
        """);
        source.replace("CommandDispatcher/a(CommandListenerWrapper, String)/new ChatClickable", """
                                chatmodifier.setChatClickable(new ChatClickable(ChatClickable.EnumClickAction.SUGGEST_COMMAND, label)); // CraftBukkit
        """);
        source.replace("head CommandDispatcher/a(EntityPlayer)", "after CommandDispatcher/a(EntityPlayer)/map", """
                if ( org.spigotmc.SpigotConfig.tabComplete < 0 ) return; // Spigot
                // CraftBukkit start
                // Register Vanilla commands into builtRoot as before
                // Paper start - Async command map building
                java.util.concurrent.ForkJoinPool.commonPool().execute(() -> {
                    sendAsync(entityplayer);
                });
            }

            private void sendAsync(EntityPlayer entityplayer) {
                // Paper end - Async command map building
                Map<CommandNode<CommandListenerWrapper>, CommandNode<ICompletionProvider>> map = Maps.newIdentityHashMap(); // Use identity to prevent aliasing issues
                RootCommandNode vanillaRoot = new RootCommandNode();

                RootCommandNode<CommandListenerWrapper> vanilla = entityplayer.server.vanillaCommandDispatcher.a().getRoot();
                map.put(vanilla, vanillaRoot);
                this.a(vanilla, vanillaRoot, entityplayer.getCommandListener(), (Map) map);

                // Now build the global commands in a second pass
        """);
        source.insert("after CommandDispatcher/a(EntityPlayer)/call a", """

                Collection<String> bukkit = new LinkedHashSet<>();
                for (CommandNode node : rootcommandnode.getChildren()) {
                    bukkit.add(node.getName());
                }
                // Paper start - Async command map building
                new com.destroystokyo.paper.event.brigadier.AsyncPlayerSendCommandsEvent<CommandListenerWrapper>(entityplayer.getBukkitEntity(), (RootCommandNode) rootcommandnode, false).callEvent(); // Paper
                MinecraftServer.getServer().execute(() -> {
                   runSync(entityplayer, bukkit, rootcommandnode);
                });
            }

            private void runSync(EntityPlayer entityplayer, Collection<String> bukkit, RootCommandNode<ICompletionProvider> rootcommandnode) {
                // Paper end - Async command map building
                new com.destroystokyo.paper.event.brigadier.AsyncPlayerSendCommandsEvent<CommandListenerWrapper>(entityplayer.getBukkitEntity(), (RootCommandNode) rootcommandnode, false).callEvent(); // Paper
                PlayerCommandSendEvent event = new PlayerCommandSendEvent(entityplayer.getBukkitEntity(), new LinkedHashSet<>(bukkit));
                event.getPlayer().getServer().getPluginManager().callEvent(event);

                // Remove labels that were removed during the event
                for (String orig : bukkit) {
                    if (!event.getCommands().contains(orig)) {
                        rootcommandnode.removeCommand(orig);
                    }
                }
                // CraftBukkit end
        """);
        source.insert("after CommandDispatcher/a(CommandNode<CommandListenerWrapper>, CommandNode<ICompletionProvider>, CommandListenerWrapper, Map<CommandNode<CommandListenerWrapper>, CommandNode<ICompletionProvider>>)/call next", """
                    if ( !org.spigotmc.SpigotConfig.sendNamespaced && commandnode2.getName().contains( ":" ) ) continue; // Spigot
        """);
        source.replace("after CommandDispatcher/a(CommandNode<CommandListenerWrapper>, CommandNode<ICompletionProvider>, CommandListenerWrapper, Map<CommandNode<CommandListenerWrapper>, CommandNode<ICompletionProvider>>)/call canUse", "after CommandDispatcher/a(CommandNode<CommandListenerWrapper>, CommandNode<ICompletionProvider>, CommandListenerWrapper, Map<CommandNode<CommandListenerWrapper>, CommandNode<ICompletionProvider>>)/argumentbuilder", """
                        ArgumentBuilder argumentbuilder = commandnode2.createBuilder(); // CraftBukkit - decompile error
        """);
        source.replace("CommandDispatcher/a(CommandNode<CommandListenerWrapper>, CommandNode<ICompletionProvider>, CommandListenerWrapper, Map<CommandNode<CommandListenerWrapper>, CommandNode<ICompletionProvider>>)/call build", """
                        CommandNode commandnode3 = argumentbuilder.build(); // CraftBukkit - decompile error
        """);
    }
}
