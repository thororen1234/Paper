package io.papermc.paper.transforms.net.minecraft.commands;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Commands implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after Commands/dispatcher", """
            public final java.util.List<CommandNode<CommandSourceStack>> vanillaCommandNodes = new java.util.ArrayList<>(); // Paper
        """);
        source.insert("after Commands/<init>(Commands.CommandSelection, CommandBuildContext)/if [4/4]", """
                this.vanillaCommandNodes.addAll(this.dispatcher.getRoot().getChildren()); // Paper
        """);
        source.replace("after Commands/<init>(Commands.CommandSelection, CommandBuildContext)/if [4/4]", "tail Commands/<init>(Commands.CommandSelection, CommandBuildContext)", """

                // Paper start
                for (final CommandNode<CommandSourceStack> node : this.dispatcher.getRoot().getChildren()) {
                    if (node.getRequirement() == com.mojang.brigadier.builder.ArgumentBuilder.<CommandSourceStack>defaultRequirement()) {
                        node.requirement = stack -> stack.source == CommandSource.NULL || stack.getBukkitSender().hasPermission(org.bukkit.craftbukkit.command.VanillaCommandWrapper.getPermission(node));
                    }
                }
                // Paper end
                // CraftBukkit start
        """);
        source.insert("after Commands/dispatchServerCommand(CommandSourceStack, String)/args", """
                if (args.length == 0) return 0; // Paper - empty commands shall not be dispatched
        """);
        source.replace("before Commands/performCommand(ParseResults<CommandSourceStack>, String, String)/call fromMessage", "before Commands/performCommand(ParseResults<CommandSourceStack>, String, String)/not_equal_to", """
                        // Paper start
                        final net.kyori.adventure.text.TextComponent.Builder builder = net.kyori.adventure.text.Component.text();
                        if ((parseresults.getContext().getNodes().isEmpty() || !this.vanillaCommandNodes.contains(parseresults.getContext().getNodes().get(0).getNode()))) {
                            if (!org.spigotmc.SpigotConfig.unknownCommandMessage.isEmpty()) {
                                builder.append(net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer.legacySection().deserialize(org.spigotmc.SpigotConfig.unknownCommandMessage));
                            }
                        } else {
                        // commandlistenerwrapper.sendFailure(ComponentUtils.fromMessage(commandsyntaxexception.getRawMessage()));
                        builder.color(net.kyori.adventure.text.format.NamedTextColor.RED).append(io.papermc.paper.brigadier.PaperBrigadier.componentFromMessage(commandsyntaxexception.getRawMessage()));
                        // Paper end
        """);
        source.replace("after Commands/performCommand(ParseResults<CommandSourceStack>, String, String)/call empty", "after Commands/performCommand(ParseResults<CommandSourceStack>, String, String)/new ClickEvent", """
                                return chatmodifier.withClickEvent(new ClickEvent(ClickEvent.Action.SUGGEST_COMMAND, "/" + label)); // CraftBukkit // Paper
        """);
        source.replace("after Commands/performCommand(ParseResults<CommandSourceStack>, String, String)/access ITALIC", "tail Commands/performCommand(ParseResults<CommandSourceStack>, String, String)/block [7/16]", """
                        // Paper start
                            // commandlistenerwrapper.sendFailure(ichatmutablecomponent);
                            builder
                                .append(net.kyori.adventure.text.Component.newline())
                                .append(io.papermc.paper.adventure.PaperAdventure.asAdventure(ichatmutablecomponent));
                        }
                        }
                        org.bukkit.event.command.UnknownCommandEvent event = new org.bukkit.event.command.UnknownCommandEvent(commandlistenerwrapper.getBukkitSender(), s, org.spigotmc.SpigotConfig.unknownCommandMessage.isEmpty() ? null : builder.build());
                        org.bukkit.Bukkit.getServer().getPluginManager().callEvent(event);
                        if (event.message() != null) {
                            commandlistenerwrapper.sendFailure(io.papermc.paper.adventure.PaperAdventure.asVanilla(event.message()), false);
                        // Paper end
        """);
        source.replace("head Commands/sendCommands(ServerPlayer)", "after Commands/sendCommands(ServerPlayer)/return", """
                // Paper start - Send empty commands if tab completion is disabled
                if ( org.spigotmc.SpigotConfig.tabComplete < 0 ) { //return; // Spigot
                    player.connection.send(new ClientboundCommandsPacket(new RootCommandNode<>()));
                    return;
                }
                // Paper end
        """);
        source.insert("before Commands/sendCommands(ServerPlayer)/map", """
                // Paper start - Async command map building
                COMMAND_SENDING_POOL.execute(() -> {
                        this.sendAsync(player);
                });
            }

            public static final java.util.concurrent.ThreadPoolExecutor COMMAND_SENDING_POOL = new java.util.concurrent.ThreadPoolExecutor(
                0, 2, 60L, java.util.concurrent.TimeUnit.SECONDS,
                new java.util.concurrent.LinkedBlockingQueue<>(),
                new com.google.common.util.concurrent.ThreadFactoryBuilder()
                    .setNameFormat("Paper Async Command Builder Thread Pool - %1$d")
                    .setUncaughtExceptionHandler(new net.minecraft.DefaultUncaughtExceptionHandlerWithName(net.minecraft.server.MinecraftServer.LOGGER))
                    .build(),
                new java.util.concurrent.ThreadPoolExecutor.DiscardPolicy()
            );

            private void sendAsync(ServerPlayer player) {
                // Paper end - Async command map building
        """);
        source.insert("after Commands/sendCommands(ServerPlayer)/block [2/4]", """
                // Paper start - Async command map building
                new com.destroystokyo.paper.event.brigadier.AsyncPlayerSendCommandsEvent<CommandSourceStack>(player.getBukkitEntity(), (RootCommandNode) rootcommandnode, false).callEvent(); // Paper
                net.minecraft.server.MinecraftServer.getServer().execute(() -> {
                   runSync(player, bukkit, rootcommandnode);
                });
            }
        """);
        source.insert("before Commands/sendCommands(ServerPlayer)/event", """
            private void runSync(ServerPlayer player, Collection<String> bukkit, RootCommandNode<SharedSuggestionProvider> rootcommandnode) {
                // Paper end - Async command map building
                new com.destroystokyo.paper.event.brigadier.AsyncPlayerSendCommandsEvent<CommandSourceStack>(player.getBukkitEntity(), (RootCommandNode) rootcommandnode, false).callEvent(); // Paper
        """);
        source.insert("before Commands/fillUsableCommands(CommandNode<CommandSourceStack>, CommandNode<SharedSuggestionProvider>, CommandSourceStack, Map<CommandNode<CommandSourceStack>, CommandNode<SharedSuggestionProvider>>)/while_loop", """
                boolean registeredAskServerSuggestionsForTree = false; // Paper - tell clients to ask server for suggestions for EntityArguments
        """);
        source.insert("after Commands/fillUsableCommands(CommandNode<CommandSourceStack>, CommandNode<SharedSuggestionProvider>, CommandSourceStack, Map<CommandNode<CommandSourceStack>, CommandNode<SharedSuggestionProvider>>)/call next", """
                    // Paper start
                    if (commandnode2.clientNode != null) {
                        commandnode2 = commandnode2.clientNode;
                    }
                    // Paper end
        """);
        source.insert("after Commands/fillUsableCommands(CommandNode<CommandSourceStack>, CommandNode<SharedSuggestionProvider>, CommandSourceStack, Map<CommandNode<CommandSourceStack>, CommandNode<SharedSuggestionProvider>>)/call suggests", """
                                // Paper start - tell clients to ask server for suggestions for EntityArguments
                                registeredAskServerSuggestionsForTree = requiredargumentbuilder.getSuggestionsProvider() == net.minecraft.commands.synchronization.SuggestionProviders.ASK_SERVER;
                            } else if (io.papermc.paper.configuration.GlobalConfiguration.get().commands.fixTargetSelectorTagCompletion && !registeredAskServerSuggestionsForTree && requiredargumentbuilder.getType() instanceof net.minecraft.commands.arguments.EntityArgument) {
                                requiredargumentbuilder.suggests(requiredargumentbuilder.getType()::listSuggestions);
                                registeredAskServerSuggestionsForTree = true; // You can only
                                // Paper end - tell clients to ask server for suggestions for EntityArguments
        """);
    }
}
