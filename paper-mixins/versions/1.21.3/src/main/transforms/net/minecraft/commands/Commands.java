package io.papermc.paper.transforms.net.minecraft.commands;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Commands implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("head Commands/<init>(Commands.CommandSelection, CommandBuildContext)", "after Commands/<init>(Commands.CommandSelection, CommandBuildContext)/call this", """
                // Paper
        """);
        source.replace("after Commands/<init>(Commands.CommandSelection, CommandBuildContext)/if [5/5]", "before Commands/<init>()/use this", """

                // Paper start - Vanilla command permission fixes
                for (final CommandNode<CommandSourceStack> node : this.dispatcher.getRoot().getChildren()) {
                    if (node.getRequirement() == com.mojang.brigadier.builder.ArgumentBuilder.<CommandSourceStack>defaultRequirement()) {
                        node.requirement = stack -> stack.source == CommandSource.NULL || stack.getBukkitSender().hasPermission(org.bukkit.craftbukkit.command.VanillaCommandWrapper.getPermission(node));
                    }
                }
                // Paper end - Vanilla command permission fixes
                // Paper start - Brigadier Command API
                // Create legacy minecraft namespace commands
                for (final CommandNode<CommandSourceStack> node : new java.util.ArrayList<>(this.dispatcher.getRoot().getChildren())) {
                    // The brigadier dispatcher is not able to resolve nested redirects.
                    // E.g. registering the alias minecraft:tp cannot redirect to tp, as tp itself redirects to teleport.
                    // Instead, target the first none redirecting node.
                    CommandNode<CommandSourceStack> flattenedAliasTarget = node;
                    while (flattenedAliasTarget.getRedirect() != null) flattenedAliasTarget = flattenedAliasTarget.getRedirect();

                    this.dispatcher.register(
                        com.mojang.brigadier.builder.LiteralArgumentBuilder.<CommandSourceStack>literal("minecraft:" + node.getName())
                            .executes(flattenedAliasTarget.getCommand())
                            .requires(flattenedAliasTarget.getRequirement())
                            .redirect(flattenedAliasTarget)
                    );
                }
                // Paper end - Brigadier Command API
                // Paper - remove public constructor, no longer needed
        """);
        source.insert("after Commands/dispatchServerCommand(CommandSourceStack, String)/args", """
                if (args.length == 0) return; // Paper - empty commands shall not be dispatched
        """);
        source.replace("before Commands/dispatchServerCommand(CommandSourceStack, String)/cmd", "after Commands/dispatchServerCommand(CommandSourceStack, String)/if [6/6]", """
                // Paper - Fix permission levels for command blocks

                // Handle vanilla commands; // Paper - handled in CommandNode/CommandDispatcher
        """);
        source.insert("head Commands/performCommand(ParseResults<CommandSourceStack>, String, String)", """
                // Paper start
                this.performCommand(parseresults, s, label, false);
            }
            public void performCommand(ParseResults<CommandSourceStack> parseresults, String s, String label, boolean throwCommandError) {
                // Paper end
        """);
        source.replace("Commands/performCommand(ParseResults<CommandSourceStack>, String, String)/use label", """
                ContextChain contextchain = this.finishParsing(parseresults, s, commandlistenerwrapper, label); // CraftBukkit // Paper - Add UnknownCommandEvent
        """);
        source.insert("before Commands/performCommand(ParseResults<CommandSourceStack>, String, String)/equal_to", """
                    if (throwCommandError) throw exception;
        """);
        source.replace("before Commands/performCommand(ParseResults<CommandSourceStack>, String, String)/call isDebugEnabled", "before Commands/performCommand(ParseResults<CommandSourceStack>, String, String)/array_type", """
                    Commands.LOGGER.error("Command exception: /{}", s, exception); // Paper - always show execution exception in console log
                    if (commandlistenerwrapper.getServer().isDebugging() || Commands.LOGGER.isDebugEnabled()) { // Paper - Debugging
        """);
        source.replace("head Commands/finishParsing(ParseResults<CommandSourceStack>, String, CommandSourceStack, String)", "after Commands/finishParsing(ParseResults<CommandSourceStack>, String, CommandSourceStack, String)/s", """
            private ContextChain<CommandSourceStack> finishParsing(ParseResults<CommandSourceStack> parseresults, String s, CommandSourceStack commandlistenerwrapper, String label) { // CraftBukkit // Paper - Add UnknownCommandEvent
        """);
        source.replace("Commands/finishParsing(ParseResults<CommandSourceStack>, String, CommandSourceStack, String)/call fromMessage", """
                    // Paper start - Add UnknownCommandEvent
                    final net.kyori.adventure.text.TextComponent.Builder builder = net.kyori.adventure.text.Component.text();
                    // commandlistenerwrapper.sendFailure(ComponentUtils.fromMessage(commandsyntaxexception.getRawMessage()));
                    builder.color(net.kyori.adventure.text.format.NamedTextColor.RED).append(io.papermc.paper.brigadier.PaperBrigadier.componentFromMessage(commandsyntaxexception.getRawMessage()));
                    // Paper end - Add UnknownCommandEvent
        """);
        source.replace("Commands/finishParsing(ParseResults<CommandSourceStack>, String, CommandSourceStack, String)/use label", """
                            return chatmodifier.withClickEvent(new ClickEvent(ClickEvent.Action.SUGGEST_COMMAND, "/" + label)); // CraftBukkit // Paper
        """);
        source.replace("after Commands/finishParsing(ParseResults<CommandSourceStack>, String, CommandSourceStack, String)/access ITALIC", "tail Commands/finishParsing(ParseResults<CommandSourceStack>, String, CommandSourceStack, String)/block [5/8]", """
                        // Paper start - Add UnknownCommandEvent
                        // commandlistenerwrapper.sendFailure(ichatmutablecomponent);
                        builder
                            .append(net.kyori.adventure.text.Component.newline())
                            .append(io.papermc.paper.adventure.PaperAdventure.asAdventure(ichatmutablecomponent));
                    }
                    org.bukkit.event.command.UnknownCommandEvent event = new org.bukkit.event.command.UnknownCommandEvent(commandlistenerwrapper.getBukkitSender(), s, org.spigotmc.SpigotConfig.unknownCommandMessage.isEmpty() ? null : builder.build());
                    org.bukkit.Bukkit.getServer().getPluginManager().callEvent(event);
                    if (event.message() != null) {
                        commandlistenerwrapper.sendFailure(io.papermc.paper.adventure.PaperAdventure.asVanilla(event.message()), false);
                        // Paper end - Add UnknownCommandEvent
        """);
        source.replace("head Commands/sendCommands(ServerPlayer)", "after Commands/sendCommands(ServerPlayer)/return", """
                // Paper start - Send empty commands if tab completion is disabled
                if (org.spigotmc.SpigotConfig.tabComplete < 0) {
                    player.connection.send(new ClientboundCommandsPacket(new RootCommandNode<>()));
                    return;
                }
                // Paper end - Send empty commands if tab completion is disabled
        """);
        source.replace("before Commands/sendCommands(ServerPlayer)/map", "before Commands/sendCommands(ServerPlayer)/rootcommandnode", """
                // Paper start - Perf: Async command map building
                // Copy root children to avoid concurrent modification during building
                final Collection<CommandNode<CommandSourceStack>> commandNodes = new java.util.ArrayList<>(this.dispatcher.getRoot().getChildren());
                COMMAND_SENDING_POOL.execute(() -> this.sendAsync(player, commandNodes));
            }

            // Fixed pool, but with discard policy
            public static final java.util.concurrent.ExecutorService COMMAND_SENDING_POOL = new java.util.concurrent.ThreadPoolExecutor(
                2, 2, 0, java.util.concurrent.TimeUnit.MILLISECONDS,
                new java.util.concurrent.LinkedBlockingQueue<>(),
                new com.google.common.util.concurrent.ThreadFactoryBuilder()
                    .setNameFormat("Paper Async Command Builder Thread Pool - %1$d")
                    .setUncaughtExceptionHandler(new net.minecraft.DefaultUncaughtExceptionHandlerWithName(net.minecraft.server.MinecraftServer.LOGGER))
                    .build(),
                new java.util.concurrent.ThreadPoolExecutor.DiscardPolicy()
            );

            private void sendAsync(ServerPlayer player, Collection<CommandNode<CommandSourceStack>> dispatcherRootChildren) {
                // Paper end - Perf: Async command map building
                Map<CommandNode<CommandSourceStack>, CommandNode<SharedSuggestionProvider>> map = Maps.newIdentityHashMap(); // Use identity to prevent aliasing issues
                // Paper - brigadier API removes the need to fill the map twice
        """);
        source.replace("Commands/sendCommands(ServerPlayer)/use map [4/4]", """
                this.fillUsableCommands(dispatcherRootChildren, rootcommandnode, player.createCommandSourceStack(), map); // Paper - Perf: Async command map building; pass copy of children
        """);
        source.insert("after Commands/sendCommands(ServerPlayer)/block [2/4]", """
                // Paper start - Perf: Async command map building
                new com.destroystokyo.paper.event.brigadier.AsyncPlayerSendCommandsEvent<CommandSourceStack>(player.getBukkitEntity(), (RootCommandNode) rootcommandnode, false).callEvent(); // Paper - Brigadier API
                net.minecraft.server.MinecraftServer.getServer().execute(() -> {
                   runSync(player, bukkit, rootcommandnode);
                });
            }
        """);
        source.insert("before Commands/sendCommands(ServerPlayer)/event", """
            private void runSync(ServerPlayer player, Collection<String> bukkit, RootCommandNode<SharedSuggestionProvider> rootcommandnode) {
                // Paper end - Perf: Async command map building
                new com.destroystokyo.paper.event.brigadier.AsyncPlayerSendCommandsEvent<CommandSourceStack>(player.getBukkitEntity(), (RootCommandNode) rootcommandnode, true).callEvent(); // Paper - Brigadier API
        """);
        source.replace("before Commands/fillUsableCommands(CommandNode<CommandSourceStack>, CommandNode<SharedSuggestionProvider>, CommandSourceStack, Map<CommandNode<CommandSourceStack>, CommandNode<SharedSuggestionProvider>>)", "after Commands/fillUsableCommands(CommandNode<CommandSourceStack>, CommandNode<SharedSuggestionProvider>, CommandSourceStack, Map<CommandNode<CommandSourceStack>, CommandNode<SharedSuggestionProvider>>)/iterator", """
            // Paper start - Perf: Async command map building; pass copy of children
            private void fillUsableCommands(Collection<CommandNode<CommandSourceStack>> children, CommandNode<SharedSuggestionProvider> result, CommandSourceStack source, Map<CommandNode<CommandSourceStack>, CommandNode<SharedSuggestionProvider>> resultNodes) {
                resultNodes.keySet().removeIf((node) -> !org.spigotmc.SpigotConfig.sendNamespaced && node.getName().contains( ":" )); // Paper - Remove namedspaced from result nodes to prevent redirect trimming ~ see comment below
                Iterator iterator = children.iterator();
                // Paper end - Perf: Async command map building
        """);
        source.insert("before Commands/fillUsableCommands(CommandNode<CommandSourceStack>, CommandNode<SharedSuggestionProvider>, CommandSourceStack, Map<CommandNode<CommandSourceStack>, CommandNode<SharedSuggestionProvider>>)/while_loop", """
                boolean registeredAskServerSuggestionsForTree = false; // Paper - tell clients to ask server for suggestions for EntityArguments
        """);
        source.insert("before Commands/fillUsableCommands(CommandNode<CommandSourceStack>, CommandNode<SharedSuggestionProvider>, CommandSourceStack, Map<CommandNode<CommandSourceStack>, CommandNode<SharedSuggestionProvider>>)/use org", """
                    // Paper start - Brigadier API
                    if (commandnode2.clientNode != null) {
                        commandnode2 = commandnode2.clientNode;
                    }
                    // Paper end - Brigadier API
        """);
        source.insert("after Commands/fillUsableCommands(CommandNode<CommandSourceStack>, CommandNode<SharedSuggestionProvider>, CommandSourceStack, Map<CommandNode<CommandSourceStack>, CommandNode<SharedSuggestionProvider>>)/argumentbuilder", """
                        // Paper start
                        /*
                        Because of how commands can be yeeted right left and center due to bad bukkit practices
                        we need to be able to ensure that ALL commands are registered (even redirects).

                        What this will do is IF the redirect seems to be "dead" it will create a builder and essentially populate (flatten)
                        all the children from the dead redirect to the node.

                        So, if minecraft:msg redirects to msg but the original msg node has been overriden minecraft:msg will now act as msg and will explicilty inherit its children.

                        The only way to fix this is to either:
                        - Send EVERYTHING flattened, don't use redirects
                        - Don't allow command nodes to be deleted
                        - Do this :)
                         */

                        // Is there an invalid command redirect?
                        if (argumentbuilder.getRedirect() != null && (CommandNode) resultNodes.get(argumentbuilder.getRedirect()) == null) {
                            // Create the argument builder with the same values as the specified node, but with a different literal and populated children

                            CommandNode<CommandSourceStack> redirect = argumentbuilder.getRedirect();
                            // Diff copied from LiteralCommand#createBuilder
                            final com.mojang.brigadier.builder.LiteralArgumentBuilder<CommandSourceStack> builder = com.mojang.brigadier.builder.LiteralArgumentBuilder.literal(commandnode2.getName());
                            builder.requires(redirect.getRequirement());
                            // builder.forward(redirect.getRedirect(), redirect.getRedirectModifier(), redirect.isFork()); We don't want to migrate the forward, since it's invalid.
                            if (redirect.getCommand() != null) {
                                builder.executes(redirect.getCommand());
                            }
                            // Diff copied from LiteralCommand#createBuilder
                            for (CommandNode<CommandSourceStack> child : redirect.getChildren()) {
                                builder.then(child);
                            }

                            argumentbuilder = builder;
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
        source.replace("Commands/fillUsableCommands(CommandNode<CommandSourceStack>, CommandNode<SharedSuggestionProvider>, CommandSourceStack, Map<CommandNode<CommandSourceStack>, CommandNode<SharedSuggestionProvider>>)/use this", """
                            this.fillUsableCommands(commandnode2.getChildren(), commandnode3, source, resultNodes); // Paper - Perf: Async command map building; pass children directly
        """);
    }
}
