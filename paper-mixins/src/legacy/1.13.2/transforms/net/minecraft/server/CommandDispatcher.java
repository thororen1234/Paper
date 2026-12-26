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
        source.replace("after CommandDispatcher/<init>(boolean)/collection", "after CommandDispatcher/<init>(boolean)/call warn",
        //? if >= 1.14.4 {
            """
                    // CommandDispatcher.LOGGER.warn("Ambiguity between arguments {} and {} with inputs: {}", this.b.getPath(commandnode1), this.b.getPath(commandnode2), collection); // CraftBukkit
        """);
        //?} else {
        /*    """
                    // CommandDispatcher.a.warn("Ambiguity between arguments {} and {} with inputs: {}", this.b.getPath(commandnode1), this.b.getPath(commandnode2), collection); // CraftBukkit
        """);
        *///?}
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
        source.replace("CommandDispatcher/a(CommandListenerWrapper, String)/b1", "");
        source.replace("after CommandDispatcher/a(CommandListenerWrapper, String)/use commandexception", "before CommandDispatcher/a(CommandListenerWrapper, String)/commandsyntaxexception", """
                        b0 = 0;
                        return b0;
        """);
        source.replace("after CommandDispatcher/a(CommandListenerWrapper, String)/j", "after CommandDispatcher/a(CommandListenerWrapper, String)/ichatbasecomponent", "");
        source.insert("before CommandDispatcher/a(CommandListenerWrapper, String)/greater_than", """
                            chatcomponenttext = new ChatComponentText("");
        """);
        source.replace("after CommandDispatcher/a(CommandListenerWrapper, String)/greater_than", "tail CommandDispatcher/a(CommandListenerWrapper, String)/block [9/15]", """
                                chatcomponenttext.a("...");
        """);
        source.replace("CommandDispatcher/a(CommandListenerWrapper, String)/minus", """
                            chatcomponenttext.a(commandsyntaxexception.getInput().substring(Math.max(0, j - 10), j));
        """);
        source.replace("CommandDispatcher/a(CommandListenerWrapper, String)/ichatbasecomponent1", """
                                ChatComponentText chatcomponenttext1 = new ChatComponentText(commandsyntaxexception.getInput().substring(j));
        """);
        source.replace("CommandDispatcher/a(CommandListenerWrapper, String)/use ichatbasecomponent1", """
                                chatcomponenttext1.getChatModifier().setColor(EnumChatFormat.RED);
                                chatcomponenttext1.getChatModifier().setUnderline(Boolean.valueOf(true));
                                chatcomponenttext.addSibling(chatcomponenttext1);
        """);
        source.replace("before CommandDispatcher/a(CommandListenerWrapper, String)/access ITALIC", "tail CommandDispatcher/a(CommandListenerWrapper, String)/block [7/15]", """
                            ChatMessage chatmessage = new ChatMessage("command.context.here", new Object[0]);

                            chatmessage.getChatModifier().setItalic(Boolean.valueOf(true));
                            chatmessage.getChatModifier().setColor(EnumChatFormat.RED);
                            chatcomponenttext.addSibling(chatmessage);
                            chatcomponenttext.getChatModifier().setColor(EnumChatFormat.GRAY);
                            chatcomponenttext.getChatModifier().setChatClickable(new ChatClickable(ChatClickable.EnumClickAction.SUGGEST_COMMAND, label)); // CraftBukkit
                            commandlistenerwrapper.sendFailureMessage(chatcomponenttext);
        """);
        source.replace("before CommandDispatcher/a(CommandListenerWrapper, String)/assignment [2/4]", "before CommandDispatcher/a(CommandListenerWrapper, String)/return [3/4]",
        //? if >= 1.14.4 {
            """
                        b0 = 0;
                    } catch (Exception exception) {
                        ChatMessage chatmessage1 = new ChatMessage("command.failed", new Object[0]);

                        chatcomponenttext = new ChatComponentText(exception.getMessage() == null ? exception.getClass().getName() : exception.getMessage());
                        if (CommandDispatcher.LOGGER.isDebugEnabled()) {
                            StackTraceElement[] astacktraceelement = exception.getStackTrace();

                            for (int k = 0; k < Math.min(astacktraceelement.length, 3); ++k) {
                                chatcomponenttext.a("\\n\\n" + astacktraceelement[k].getMethodName() + "\\n " + astacktraceelement[k].getFileName() + ":" + astacktraceelement[k].getLineNumber());
                            }
                        }

                        chatmessage1.getChatModifier().setChatHoverable(new ChatHoverable(ChatHoverable.EnumHoverAction.SHOW_TEXT, chatcomponenttext));
                        commandlistenerwrapper.sendFailureMessage(chatmessage1);
                        byte b1 = 0;

        """);
        //?} else {
        /*    """
                        b0 = 0;
                    } catch (Exception exception) {
                        ChatMessage chatmessage1 = new ChatMessage("command.failed", new Object[0]);

                        chatcomponenttext = new ChatComponentText(exception.getMessage() == null ? exception.getClass().getName() : exception.getMessage());
                        if (CommandDispatcher.a.isDebugEnabled()) {
                            StackTraceElement[] astacktraceelement = exception.getStackTrace();

                            for (int k = 0; k < Math.min(astacktraceelement.length, 3); ++k) {
                                chatcomponenttext.a("\\n\\n" + astacktraceelement[k].getMethodName() + "\\n " + astacktraceelement[k].getFileName() + ":" + astacktraceelement[k].getLineNumber());
                            }
                        }

                        chatmessage1.getChatModifier().setChatHoverable(new ChatHoverable(ChatHoverable.EnumHoverAction.SHOW_TEXT, chatcomponenttext));
                        commandlistenerwrapper.sendFailureMessage(chatmessage1);
                        byte b1 = 0;

        """);
        *///?}
        source.replace("before CommandDispatcher/a(CommandListenerWrapper, String)/exception", "after CommandDispatcher/a(CommandListenerWrapper, String)/erroneous", "");
        source.replace("after CommandDispatcher/a(CommandListenerWrapper, String)/try [2/2]", "tail CommandDispatcher/a(CommandListenerWrapper, String)/block [3/15]", "");
        source.replace("head CommandDispatcher/a(EntityPlayer)", "after CommandDispatcher/a(EntityPlayer)/map", """
                if ( org.spigotmc.SpigotConfig.tabComplete < 0 ) return; // Spigot
                // CraftBukkit start
                // Register Vanilla commands into builtRoot as before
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
