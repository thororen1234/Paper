package io.papermc.paper.transforms.net.minecraft.commands;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Commands implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before Commands/<init>(Commands.CommandSelection, CommandBuildContext)/call setConsumer", """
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
        """);
        source.insert("before Commands/performPrefixedCommand(CommandSourceStack, String)", """
            // CraftBukkit start
            public void dispatchServerCommand(CommandSourceStack sender, String command) {
                com.google.common.base.Joiner joiner = com.google.common.base.Joiner.on(" ");
                if (command.startsWith("/")) {
                    command = command.substring(1);
                }

                org.bukkit.event.server.ServerCommandEvent event = new org.bukkit.event.server.ServerCommandEvent(sender.getBukkitSender(), command);
                org.bukkit.Bukkit.getPluginManager().callEvent(event);
                if (event.isCancelled()) {
                    return;
                }
                command = event.getCommand();

                String[] args = command.split(" ");
                if (args.length == 0) return; // Paper - empty commands shall not be dispatched

                // Paper - Fix permission levels for command blocks

                // Handle vanilla commands; // Paper - handled in CommandNode/CommandDispatcher

                String newCommand = joiner.join(args);
                this.performPrefixedCommand(sender, newCommand, newCommand);
            }
            // CraftBukkit end

        """);
        source.insert("head Commands/performPrefixedCommand(CommandSourceStack, String)", """
                // CraftBukkit start
                this.performPrefixedCommand(source, command, command);
            }

            public void performPrefixedCommand(CommandSourceStack source, String command, String label) {
        """);
        source.replace("before Commands/performPrefixedCommand(CommandSourceStack, String)/use this", "tail Commands/performPrefixedCommand(CommandSourceStack, String)", """
                this.performCommand(this.dispatcher.parse(command, source), command, label);
                // CraftBukkit end
        """);
        source.insert("head Commands/performCommand(ParseResults<CommandSourceStack>, String)", """
                // CraftBukkit start
                this.performCommand(parseResults, command, command);
            }

            public void performCommand(ParseResults<CommandSourceStack> parseResults, String command, String label) {
                // CraftBukkit end
                // Paper start
                this.performCommand(parseResults, command, label, false);
            }
            public void performCommand(ParseResults<CommandSourceStack> parseResults, String command, String label, boolean throwCommandError) {
                // Paper end
        """);
        source.replace("Commands/performCommand(ParseResults<CommandSourceStack>, String)/contextChain", """
                ContextChain contextChain = this.finishParsing(parseResults, command, commandSourceStack, label); // CraftBukkit // Paper - Add UnknownCommandEvent
        """);
        source.insert("before Commands/performCommand(ParseResults<CommandSourceStack>, String)/equal_to", """
                    if (throwCommandError) throw var12; // Paper
        """);
        source.replace("before Commands/performCommand(ParseResults<CommandSourceStack>, String)/call isDebugEnabled", "before Commands/performCommand(ParseResults<CommandSourceStack>, String)/array_type", """
                    LOGGER.error("Command exception: /{}", command, var12); // Paper - always show execution exception in console log
                    if (commandSourceStack.getServer().isDebugging() || LOGGER.isDebugEnabled()) { // Paper - Debugging
        """);
        source.replace("head Commands/finishParsing(ParseResults<CommandSourceStack>, String, CommandSourceStack)", "after Commands/finishParsing(ParseResults<CommandSourceStack>, String, CommandSourceStack)/source", """
            private ContextChain<CommandSourceStack> finishParsing(ParseResults<CommandSourceStack> parseResults, String command, CommandSourceStack source, String label) { // CraftBukkit // Paper - Add UnknownCommandEvent
        """);
        source.replace("Commands/finishParsing(ParseResults<CommandSourceStack>, String, CommandSourceStack)/call fromMessage", """
                    // Paper start - Add UnknownCommandEvent
                    final net.kyori.adventure.text.TextComponent.Builder builder = net.kyori.adventure.text.Component.text();
                    // source.sendFailure(ComponentUtils.fromMessage(var7.getRawMessage()));
                    builder.color(net.kyori.adventure.text.format.NamedTextColor.RED).append(io.papermc.paper.command.brigadier.MessageComponentSerializer.message().deserialize(var7.getRawMessage()));
                    // Paper end - Add UnknownCommandEvent
        """);
        source.replace("Commands/finishParsing(ParseResults<CommandSourceStack>, String, CommandSourceStack)/plus", """
                            .withStyle(style -> style.withClickEvent(new ClickEvent(ClickEvent.Action.SUGGEST_COMMAND, "/" + label))); // CraftBukkit // Paper
        """);
        source.replace("after Commands/finishParsing(ParseResults<CommandSourceStack>, String, CommandSourceStack)/access ITALIC", "tail Commands/finishParsing(ParseResults<CommandSourceStack>, String, CommandSourceStack)/block [4/6]", """
                        // Paper start - Add UnknownCommandEvent
                        // source.sendFailure(mutableComponent);
                        builder
                            .append(net.kyori.adventure.text.Component.newline())
                            .append(io.papermc.paper.adventure.PaperAdventure.asAdventure(mutableComponent));
                    }
                    org.bukkit.event.command.UnknownCommandEvent event = new org.bukkit.event.command.UnknownCommandEvent(source.getBukkitSender(), command, org.spigotmc.SpigotConfig.unknownCommandMessage.isEmpty() ? null : builder.build());
                    org.bukkit.Bukkit.getServer().getPluginManager().callEvent(event);
                    if (event.message() != null) {
                        source.sendFailure(io.papermc.paper.adventure.PaperAdventure.asVanilla(event.message()), false);
                        // Paper end - Add UnknownCommandEvent
        """);
        source.replace("head Commands/sendCommands(ServerPlayer)", "after Commands/sendCommands(ServerPlayer)/map", """
                // Paper start - Send empty commands if tab completion is disabled
                if (org.spigotmc.SpigotConfig.tabComplete < 0) {
                    player.connection.send(new ClientboundCommandsPacket(new RootCommandNode<>()));
                    return;
                }
                // Paper end - Send empty commands if tab completion is disabled
                // CraftBukkit start
                // Register Vanilla commands into builtRoot as before
                // Paper start - Perf: Async command map building
                // Copy root children to avoid concurrent modification during building
                final java.util.Collection<CommandNode<CommandSourceStack>> commandNodes = new java.util.ArrayList<>(this.dispatcher.getRoot().getChildren());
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

            private void sendAsync(ServerPlayer player, java.util.Collection<CommandNode<CommandSourceStack>> dispatcherRootChildren) {
                // Paper end - Perf: Async command map building
                Map<CommandNode<CommandSourceStack>, CommandNode<SharedSuggestionProvider>> map = Maps.newIdentityHashMap(); // Use identity to prevent aliasing issues
        """);
        source.replace("Commands/sendCommands(ServerPlayer)/call fillUsableCommands", """
                this.fillUsableCommands(dispatcherRootChildren, rootCommandNode, player.createCommandSourceStack(), map); // Paper - Perf: Async command map building; pass copy of children

                java.util.Collection<String> bukkit = new java.util.LinkedHashSet<>();
                for (CommandNode node : rootCommandNode.getChildren()) {
                    bukkit.add(node.getName());
                }
                // Paper start - Perf: Async command map building
                new com.destroystokyo.paper.event.brigadier.AsyncPlayerSendCommandsEvent<CommandSourceStack>(player.getBukkitEntity(), (RootCommandNode) rootCommandNode, false).callEvent(); // Paper - Brigadier API
                net.minecraft.server.MinecraftServer.getServer().execute(() -> {
                   runSync(player, bukkit, rootCommandNode);
                });
            }

            private void runSync(ServerPlayer player, java.util.Collection<String> bukkit, RootCommandNode<SharedSuggestionProvider> rootCommandNode) {
                // Paper end - Perf: Async command map building
                new com.destroystokyo.paper.event.brigadier.AsyncPlayerSendCommandsEvent<CommandSourceStack>(player.getBukkitEntity(), (RootCommandNode) rootCommandNode, true).callEvent(); // Paper - Brigadier API
                org.bukkit.event.player.PlayerCommandSendEvent event = new org.bukkit.event.player.PlayerCommandSendEvent(player.getBukkitEntity(), new java.util.LinkedHashSet<>(bukkit));
                event.getPlayer().getServer().getPluginManager().callEvent(event);

                // Remove labels that were removed during the event
                for (String orig : bukkit) {
                    if (!event.getCommands().contains(orig)) {
                        rootCommandNode.removeCommand(orig);
                    }
                }
                // CraftBukkit end

        """);
        source.replace("head Commands/fillUsableCommands(CommandNode<CommandSourceStack>, CommandNode<SharedSuggestionProvider>, CommandSourceStack, Map<CommandNode<CommandSourceStack>, CommandNode<SharedSuggestionProvider>>)", "after Commands/fillUsableCommands(CommandNode<CommandSourceStack>, CommandNode<SharedSuggestionProvider>, CommandSourceStack, Map<CommandNode<CommandSourceStack>, CommandNode<SharedSuggestionProvider>>)/rootCommandSource", """
                java.util.Collection<CommandNode<CommandSourceStack>> children, // Paper - Perf: Async command map building; pass copy of children
        """);
        source.replace("Commands/fillUsableCommands(CommandNode<CommandSourceStack>, CommandNode<SharedSuggestionProvider>, CommandSourceStack, Map<CommandNode<CommandSourceStack>, CommandNode<SharedSuggestionProvider>>)/commandNode", """
                commandNodeToSuggestionNode.keySet().removeIf((node) -> !org.spigotmc.SpigotConfig.sendNamespaced && node.getName().contains(":")); // Paper - Remove namedspaced from result nodes to prevent redirect trimming ~ see comment below
                boolean registeredAskServerSuggestionsForTree = false; // Paper - tell clients to ask server for suggestions for EntityArguments
                for (CommandNode<CommandSourceStack> commandNode : children) { // Paper - Perf: Async command map building; pass copy of children
                    // Paper start - Brigadier API
                    if (commandNode.clientNode != null) {
                        commandNode = commandNode.clientNode;
                    }
                    // Paper end - Brigadier API
                    if (!org.spigotmc.SpigotConfig.sendNamespaced && commandNode.getName().contains(":")) continue; // Spigot
        """);
        source.insert("before Commands/fillUsableCommands(CommandNode<CommandSourceStack>, CommandNode<SharedSuggestionProvider>, CommandSourceStack, Map<CommandNode<CommandSourceStack>, CommandNode<SharedSuggestionProvider>>)/suggestions", """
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
                        if (argumentBuilder.getRedirect() != null && commandNodeToSuggestionNode.get(argumentBuilder.getRedirect()) == null) {
                            // Create the argument builder with the same values as the specified node, but with a different literal and populated children

                            CommandNode<SharedSuggestionProvider> redirect = argumentBuilder.getRedirect();
                            // Diff copied from LiteralCommand#createBuilder
                            final com.mojang.brigadier.builder.LiteralArgumentBuilder<SharedSuggestionProvider> builder = com.mojang.brigadier.builder.LiteralArgumentBuilder.literal(commandNode.getName());
                            builder.requires(redirect.getRequirement());
                            // builder.forward(redirect.getRedirect(), redirect.getRedirectModifier(), redirect.isFork()); We don't want to migrate the forward, since it's invalid.
                            if (redirect.getCommand() != null) {
                                builder.executes(redirect.getCommand());
                            }
                            // Diff copied from LiteralCommand#createBuilder
                            for (CommandNode<SharedSuggestionProvider> child : redirect.getChildren()) {
                                builder.then(child);
                            }

                            argumentBuilder = builder;
                        }
                        // Paper end
        """);
        source.replace("Commands/fillUsableCommands(CommandNode<CommandSourceStack>, CommandNode<SharedSuggestionProvider>, CommandSourceStack, Map<CommandNode<CommandSourceStack>, CommandNode<SharedSuggestionProvider>>)/int_literal", """
                            // Paper start - fix suggestions due to falsely equal nodes
                            // Always create a new instance
                            //noinspection Convert2Lambda
                            argumentBuilder.executes(new com.mojang.brigadier.Command<>() {
                                @Override
                                public int run(com.mojang.brigadier.context.CommandContext<SharedSuggestionProvider> commandContext) {
                                    return 0;
                                }
                            });
                            // Paper end - fix suggestions due to falsely equal nodes
        """);
        source.insert("after Commands/fillUsableCommands(CommandNode<CommandSourceStack>, CommandNode<SharedSuggestionProvider>, CommandSourceStack, Map<CommandNode<CommandSourceStack>, CommandNode<SharedSuggestionProvider>>)/call suggests", """
                                // Paper start - tell clients to ask server for suggestions for EntityArguments
                                registeredAskServerSuggestionsForTree = requiredArgumentBuilder.getSuggestionsProvider() == net.minecraft.commands.synchronization.SuggestionProviders.ASK_SERVER;
                            } else if (io.papermc.paper.configuration.GlobalConfiguration.get().commands.fixTargetSelectorTagCompletion && !registeredAskServerSuggestionsForTree && requiredArgumentBuilder.getType() instanceof net.minecraft.commands.arguments.EntityArgument) {
                                requiredArgumentBuilder.suggests(requiredArgumentBuilder.getType()::listSuggestions);
                                registeredAskServerSuggestionsForTree = true; // You can only
                                // Paper end - tell clients to ask server for suggestions for EntityArguments
        """);
        source.replace("Commands/fillUsableCommands(CommandNode<CommandSourceStack>, CommandNode<SharedSuggestionProvider>, CommandSourceStack, Map<CommandNode<CommandSourceStack>, CommandNode<SharedSuggestionProvider>>)/use this", """
                            this.fillUsableCommands(commandNode.getChildren(), commandNode1, source, commandNodeToSuggestionNode); // Paper - Perf: Async command map building; pass copy of children
        """);
    }
}
