package io.papermc.paper.transforms.net.minecraft.commands;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Commands implements SourceMixin {

    @Override
    public void apply(final Source source) {
        if (source.version().equals("26.3")) {
            source.insert("before Commands/COMMAND_PREFIX", "    public interface RestrictedMarker { boolean restricted(); } // Paper - restricted api\n");
            source.insert("before Commands/anonymous/suggestionId(ArgumentCommandNode<CommandSourceStack, ?>)/call getName", """
                        // Paper start - Server-side dimension suggestions
                        if (suggestionProvider == null && node.getType() instanceof net.minecraft.commands.arguments.DimensionArgument
                            && io.papermc.paper.configuration.GlobalConfiguration.get().commands.serverSideDimensionSuggestions) {
                            return SuggestionProviders.getName(SuggestionProviders.ASK_SERVER);
                        }
                        // Paper end - Server-side dimension suggestions
            """);
            source.insert("before Commands/anonymous/isRestricted(CommandNode<CommandSourceStack>)/call getRequirement", """
                        if (node.getRequirement() instanceof RestrictedMarker marker) return marker.restricted(); // Paper - restricted api
            """);
            source.insert("before Commands/<init>(Commands.CommandSelection, CommandBuildContext)/use AdvancementCommands", """
                // Paper start - Brigadier API - modern minecraft overloads that do not use redirects but are copies instead
                    this(commandSelection, context, false);
                }
                public Commands(final Commands.CommandSelection commandSelection, final CommandBuildContext context, final boolean modern) {
                // Paper end - Brigadier API - modern minecraft overloads that do not use redirects but are copies instead
            """);
            source.insert("before Commands/<init>(Commands.CommandSelection, CommandBuildContext)/call setConsumer", """
                    // Paper start - Vanilla command permission fixes
                    for (final CommandNode<CommandSourceStack> node : this.dispatcher.getRoot().getChildren()) {
                        if (node.getRequirement() == com.mojang.brigadier.builder.ArgumentBuilder.<CommandSourceStack>defaultRequirement()) {
                            node.requirement = stack -> stack.source == CommandSource.NULL || stack.getBukkitSender().hasPermission(org.bukkit.craftbukkit.command.VanillaCommandWrapper.getPermission(node));
                        } else if (node.getRequirement() instanceof PermissionProviderCheck<CommandSourceStack> check) {
                            check.vanillaNode().set(node);
                        }
                    }
                    // Paper end - Vanilla command permission fixes
                    // Paper start - Brigadier Command API
                    // Create legacy minecraft namespace commands
                    for (final CommandNode<CommandSourceStack> node : new java.util.ArrayList<>(this.dispatcher.getRoot().getChildren())) {
                        if (modern) {
                            // Modern behaviour that simply creates a full copy of the commands node.
                            // Avoids plenty of issues around registering redirects *to* these nodes from the API
                            this.dispatcher.getRoot().addChild(
                                io.papermc.paper.command.brigadier.PaperBrigadier.copyLiteral(
                                    "minecraft:" + node.getName(),
                                    (com.mojang.brigadier.tree.LiteralCommandNode<CommandSourceStack>) node
                                )
                            );
                            continue;
                        }

                        // Legacy behaviour of creating a flattened redirecting node.
                        // Used by CommandArgumentUpgrader
                        CommandNode<CommandSourceStack> flattenedAliasTarget = node;
                        while (flattenedAliasTarget.getRedirect() != null) flattenedAliasTarget = flattenedAliasTarget.getRedirect();

                        this.dispatcher.register(
                            com.mojang.brigadier.builder.LiteralArgumentBuilder.<CommandSourceStack>literal("minecraft:" + node.getName())
                                .executes(flattenedAliasTarget.getCommand())
                                .requires(flattenedAliasTarget.getRequirement())
                                .redirect(flattenedAliasTarget));
                    }
                    // Paper end - Brigadier Command API
            """);
            source.insert("before Commands/performCommand(ParseResults<CommandSourceStack>, String)/call getSource", """
                    // Paper start
                    this.performCommand(command, commandString, false);
                }

                public void performCommand(final ParseResults<CommandSourceStack> command, final String commandString, final boolean throwCommandError) {
                    org.spigotmc.AsyncCatcher.catchOp("Cannot perform command async");
                    // Paper end
            """);
            source.replace("Commands/performCommand(ParseResults<CommandSourceStack>, String)/e", """
                        // Paper start
                    } catch (Throwable e) { // always gracefully handle it, no matter how bad:tm:
                        if (throwCommandError) throw e; // rethrow directly if requested
            """);
            source.replace("before Commands/performCommand(ParseResults<CommandSourceStack>, String)/call isDebugEnabled", "before Commands/performCommand(ParseResults<CommandSourceStack>, String)/call getStackTrace", """
                        LOGGER.error("Command exception: /{}", commandString, e); // Paper - always show execution exception in console log
                        if (sender.getServer().isDebugging() || LOGGER.isDebugEnabled()) { // Paper - Debugging
            """);
            source.replace("Commands/finishParsing(ParseResults<CommandSourceStack>, String, CommandSourceStack)/call fromMessage", """
                        // Paper start - Add UnknownCommandEvent
                        final net.kyori.adventure.text.TextComponent.Builder builder = net.kyori.adventure.text.Component.text();
                        // sender.sendFailure(ComponentUtils.fromMessage(var7.getRawMessage()));
                        builder.color(net.kyori.adventure.text.format.NamedTextColor.RED).append(io.papermc.paper.command.brigadier.MessageComponentSerializer.message().deserialize(e.getRawMessage()));
                        // Paper end - Add UnknownCommandEvent
            """);
            source.replace("Commands/finishParsing(ParseResults<CommandSourceStack>, String, CommandSourceStack)/call withClickEvent", """
                                .withStyle(s -> s.withClickEvent(new ClickEvent.SuggestCommand("/" + net.minecraft.util.StringUtil.filterText(commandString)))); // Paper - Filter out disallowed control chars
            """);
            source.replace("Commands/finishParsing(ParseResults<CommandSourceStack>, String, CommandSourceStack)/call sendFailure [2/2]", """
                            // Paper start - Add UnknownCommandEvent
                            // sender.sendFailure(context);
                            builder
                                .append(net.kyori.adventure.text.Component.newline())
                                .append(io.papermc.paper.adventure.PaperAdventure.asAdventure(context));
                        }
                        org.bukkit.event.command.UnknownCommandEvent event = new org.bukkit.event.command.UnknownCommandEvent(sender, commandString, org.spigotmc.SpigotConfig.unknownCommandMessage.isEmpty() ? null : builder.build());
                        org.bukkit.Bukkit.getServer().getPluginManager().callEvent(event);
                        if (event.message() != null) {
                            sender.sendFailure(io.papermc.paper.adventure.PaperAdventure.asVanilla(event.message()), false);
                            // Paper end - Add UnknownCommandEvent
            """);
            source.insert("before Commands/sendCommands(ServerPlayer)/new HashMap<>", """
                    // Paper start - Send empty commands if tab completion is disabled
                    if (org.spigotmc.SpigotConfig.tabComplete < 0) {
                        player.connection.send(new ClientboundCommandsPacket(new RootCommandNode<>(), COMMAND_NODE_INSPECTOR));
                        return;
                    }
                    // Paper end - Send empty commands if tab completion is disabled
                    // CraftBukkit start
                    // Register Vanilla commands into builtRoot as before
                    // Paper start - Perf: Async command map building
                    // Copy root node to avoid concurrent modification during building
                    final RootCommandNode<CommandSourceStack> rootNode = new RootCommandNode<>();
                    this.dispatcher.getRoot().getChildren().forEach(rootNode::addChild);
                    COMMAND_SENDING_POOL.execute(() -> this.sendAsync(player, rootNode));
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

                private void sendAsync(ServerPlayer player, RootCommandNode<CommandSourceStack> dispatcherRoot) {
                    // Paper end - Perf: Async command map building
            """);
            source.replace("before Commands/sendCommands(ServerPlayer)/call put", "after Commands/sendCommands(ServerPlayer)/call fillUsableCommands", """
                    // Paper start - Perf: Async command map building; pass copy of root
                    playerCommands.put(dispatcherRoot, root);
                    fillUsableCommands(dispatcherRoot, root, player.createCommandSourceStack(), playerCommands);
                    // Paper end - Perf: Async command map building; pass copy of root

                    java.util.Collection<String> bukkit = new java.util.LinkedHashSet<>();
                    for (CommandNode<?> node : root.getChildren()) {
                        bukkit.add(node.getName());
                    }
                    // Paper start - Perf: Async command map building
                    new com.destroystokyo.paper.event.brigadier.AsyncPlayerSendCommandsEvent<>(player.getBukkitEntity(), root, false).callEvent(); // Paper - Brigadier API
                    net.minecraft.server.MinecraftServer.getServer().execute(() -> {
                        runSync(player, bukkit, root);
                    });
                }

                private void runSync(ServerPlayer player, java.util.Collection<String> bukkit, RootCommandNode<CommandSourceStack> root) {
                    // Paper end - Perf: Async command map building
                    new com.destroystokyo.paper.event.brigadier.AsyncPlayerSendCommandsEvent<>(player.getBukkitEntity(), root, true).callEvent(); // Paper - Brigadier API
                    org.bukkit.event.player.PlayerCommandSendEvent event = new org.bukkit.event.player.PlayerCommandSendEvent(player.getBukkitEntity(), new java.util.LinkedHashSet<>(bukkit));
                    event.getPlayer().getServer().getPluginManager().callEvent(event);

                    // Remove labels that were removed during the event
                    for (String orig : bukkit) {
                        if (!event.getCommands().contains(orig)) {
                            root.removeCommand(orig);
                        }
                    }
                    // CraftBukkit end
            """);
            source.insert("before Commands/fillUsableCommands(CommandNode<S>, CommandNode<S>, S, Map<CommandNode<S>, CommandNode<S>>)/call canUse", """
                        // Paper start - Brigadier API
                        if (child.clientNode != null) {
                            child = child.clientNode;
                        }
                        // Paper end - Brigadier API
                        if (!org.spigotmc.SpigotConfig.sendNamespaced && child.getName().contains(":")) continue; // Spigot
            """);
            source.insert("before Commands/fillUsableCommands(CommandNode<S>, CommandNode<S>, S, Map<CommandNode<S>, CommandNode<S>>)/not_equal_to", """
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
                            if (builder.getRedirect() != null && converted.get(builder.getRedirect()) == null) {
                                // Create the argument builder with the same values as the specified node, but with a different literal and populated children

                                final CommandNode<S> redirect = builder.getRedirect();
                                // Diff copied from LiteralCommand#createBuilder
                                final com.mojang.brigadier.builder.LiteralArgumentBuilder<S> redirectBuilder = com.mojang.brigadier.builder.LiteralArgumentBuilder.literal(child.getName());
                                redirectBuilder.requires(redirect.getRequirement());
                                // builder.forward(redirect.getRedirect(), redirect.getRedirectModifier(), redirect.isFork()); We don't want to migrate the forward, since it's invalid.
                                if (redirect.getCommand() != null) {
                                    redirectBuilder.executes(redirect.getCommand());
                                }
                                // Diff copied from LiteralCommand#createBuilder
                                for (final CommandNode<S> redirectChild : redirect.getChildren()) {
                                    redirectBuilder.then(redirectChild);
                                }

                                builder = redirectBuilder;
                            }
                            // Paper end
            """);
        } else {
            source.insert("after Commands/<init>(Consumer<CommandDispatcher<CommandSourceStack>>)/use ParseBox", """
                    // Paper start - Brigadier API - store upstream dispatcher
                    this.upstreamDispatcher = new CommandDispatcher<>(new io.papermc.paper.command.brigadier.UpstreamRootNode(
                        dispatcher.getRoot(),
                        java.util.List.of(
                            new io.papermc.paper.command.brigadier.UpstreamRootNode.DownstreamRootNode<>(parseBox.dispatcher.getRoot(), parseBox.nodeConverter),
                            new io.papermc.paper.command.brigadier.UpstreamRootNode.DownstreamRootNode<>(suggestionBox.dispatcher.getRoot(), suggestionBox.nodeConverter)
                        )
                    ));
                    // Paper end - Brigadier API - store upstream dispatcher
            """);
            source.replace("Commands/createVanilla(Commands.CommandSelection, CommandBuildContext)/call registerVanillaCommands", """
                // Paper start - Brigadier API - modern minecraft overloads that do not use redirects but are copies instead
                    return createVanilla(commandSelection, context, false);
                }
                public final CommandDispatcher<CommandSourceStack> upstreamDispatcher;
                public static Commands createVanilla(final Commands.CommandSelection commandSelection, final CommandBuildContext context, final boolean modernVanillaNamespacing) {
                    return new Commands(dispatcher -> registerVanillaCommands(dispatcher, commandSelection, context, modernVanillaNamespacing));
                // Paper end - Brigadier API - modern minecraft overloads that do not use redirects but are copies instead
            """);
            source.insert("before Commands/registerVanillaCommands(CommandDispatcher<CommandSourceStack>, Commands.CommandSelection, CommandBuildContext)/use AdvancementCommands", """
                // Paper start - Brigadier API - modern minecraft overloads that do not use redirects but are copies instead
                    registerVanillaCommands(dispatcher, commandSelection, context, false);
                }
                public static void registerVanillaCommands(
                    final CommandDispatcher<CommandSourceStack> dispatcher, final Commands.CommandSelection commandSelection, final CommandBuildContext context, final boolean modernVanillaNamespacing
                ) {
                // Paper end - Brigadier API - modern minecraft overloads that do not use redirects but are copies instead
            """);
            source.insert("tail Commands/registerVanillaCommands(CommandDispatcher<CommandSourceStack>, Commands.CommandSelection, CommandBuildContext)", """
                    // Paper start - Vanilla command permission fixes
                    for (final com.mojang.brigadier.tree.CommandNode<net.minecraft.commands.CommandSourceStack> node : dispatcher.getRoot().getChildren()) {
                        if (node.getRequirement() == com.mojang.brigadier.builder.ArgumentBuilder.<CommandSourceStack>defaultRequirement()) {
                            final PermissionProviderCheck<CommandSourceStack> check = new PermissionProviderCheck<>(PermissionCheck.AlwaysPass.INSTANCE);
                            check.vanillaNode().set(node);
                            node.requirement = check;
                        } else if (node.getRequirement() instanceof PermissionProviderCheck<CommandSourceStack> check) {
                            check.vanillaNode().set(node);
                        }
                    }
                    // Paper end - Vanilla command permission fixes
                    // Paper start - Brigadier Command API
                    // Create legacy minecraft namespace commands
                    for (final com.mojang.brigadier.tree.CommandNode<net.minecraft.commands.CommandSourceStack> node : new java.util.ArrayList<>(dispatcher.getRoot().getChildren())) {
                        if (modernVanillaNamespacing) {
                            // Modern behaviour that simply creates a full copy of the commands node.
                            // Avoids plenty of issues around registering redirects *to* these nodes from the API
                            dispatcher.getRoot().addChild(
                                io.papermc.paper.command.brigadier.PaperBrigadier.copyLiteral(
                                    "minecraft:" + node.getName(),
                                    (com.mojang.brigadier.tree.LiteralCommandNode<CommandSourceStack>) node
                                )
                            );
                            continue;
                        }

                        // Legacy behaviour of creating a flattened redirecting node.
                        // Used by CommandArgumentUpgrader
                        com.mojang.brigadier.tree.CommandNode<net.minecraft.commands.CommandSourceStack> flattenedAliasTarget = node;
                        while (flattenedAliasTarget.getRedirect() != null) flattenedAliasTarget = flattenedAliasTarget.getRedirect();

                        dispatcher.register(
                            com.mojang.brigadier.builder.LiteralArgumentBuilder.<CommandSourceStack>literal("minecraft:" + node.getName())
                                .executes(flattenedAliasTarget.getCommand())
                                .requires(flattenedAliasTarget.getRequirement())
                                .redirect(flattenedAliasTarget));
                    }
                    // Paper end - Brigadier Command API
            """);
            source.insert("before Commands/performCommand(CommandSourceStack, ParseBox.Result, String)/call push", """
                    // Paper start
                    performCommand(executionContext, command, commandString, false);
                }

                public static void performCommand(final CommandSourceStack executionContext, final ParseBox.Result command, final String commandString, final boolean throwCommandError) {
                    org.spigotmc.AsyncCatcher.catchOp("Cannot perform command async");
                    // Paper end
            """);
            source.replace("Commands/performCommand(CommandSourceStack, ParseBox.Result, String)/e", """
                    } catch (Throwable e) { // Paper - always gracefully handle it, no matter how bad:tm:
                        if (throwCommandError) throw e; // rethrow directly if requested
            """);
            source.replace("before Commands/performCommand(CommandSourceStack, ParseBox.Result, String)/call isDebugEnabled", "before Commands/performCommand(CommandSourceStack, ParseBox.Result, String)/call getStackTrace", """
                        LOGGER.error("Command exception: /{}", commandString, e); // Paper - moved up from below
                        if (executionContext.getServer().isDebugging() || LOGGER.isDebugEnabled()) { // Paper - respect server debug flag
                            // Paper - moved up
            """);
            source.replace("Commands/finishParsing(ParseBox.Result, CommandSourceStack)/call fromMessage", """
                        // Paper start - Add UnknownCommandEvent
                        final net.kyori.adventure.text.TextComponent.Builder builder = net.kyori.adventure.text.Component.text();
                        // sender.sendFailure(ComponentUtils.fromMessage(e.getRawMessage()));
                        builder.color(net.kyori.adventure.text.format.NamedTextColor.RED).append(io.papermc.paper.command.brigadier.MessageComponentSerializer.message().deserialize(e.getRawMessage()));
                        // Paper end - Add UnknownCommandEvent
            """);
            source.replace("Commands/finishParsing(ParseBox.Result, CommandSourceStack)/call commandString", """
                                .withStyle(s -> s.withClickEvent(new ClickEvent.SuggestCommand("/" + net.minecraft.util.StringUtil.filterText(command.commandString())))); // Paper - Filter out disallowed control chars
            """);
            source.replace("Commands/finishParsing(ParseBox.Result, CommandSourceStack)/call sendFailure [2/2]", """
                            // Paper start - Add UnknownCommandEvent
                            // sender.sendFailure(context);
                            builder
                                .append(net.kyori.adventure.text.Component.newline())
                                .append(io.papermc.paper.adventure.PaperAdventure.asAdventure(context));
                        }
                        org.bukkit.event.command.UnknownCommandEvent event = new org.bukkit.event.command.UnknownCommandEvent(sender, command.commandString(), !io.papermc.paper.configuration.GlobalConfiguration.get().messages.sendCommandParseFailureMessage ? null : builder.build());
                        event.callEvent();
                        if (event.message() != null) {
                            sender.sendFailure(io.papermc.paper.adventure.PaperAdventure.asVanilla(event.message()), false);
                            // Paper end - Add UnknownCommandEvent
            """);
            source.insert("before Commands/sendCommands(ServerPlayer)", """
                // Paper start - Perf: Async command map building
                public static final java.util.concurrent.ExecutorService COMMAND_SENDING_POOL = new java.util.concurrent.ThreadPoolExecutor(
                    2, 2, 0, java.util.concurrent.TimeUnit.MILLISECONDS,
                    new java.util.concurrent.LinkedBlockingQueue<>(),
                    new com.google.common.util.concurrent.ThreadFactoryBuilder()
                        .setNameFormat("Paper Async Command Builder Thread Pool - %1$d")
                        .setUncaughtExceptionHandler(new net.minecraft.DefaultUncaughtExceptionHandlerWithName(net.minecraft.server.MinecraftServer.LOGGER))
                        .build(),
                    new java.util.concurrent.ThreadPoolExecutor.DiscardPolicy()
                );
                // Paper end - Perf: Async command map building

            """);
            source.replace("Commands/sendCommands(ServerPlayer)/call send", """
                    player.level().getServer().invalidateConsoleCommandTree(); // Paper - Console command view; the requirements the console's tree was filtered with may have changed too
                    // Paper start - Send empty commands if tab completion is disabled
                    if (!io.papermc.paper.configuration.GlobalConfiguration.get().commands.tabCompletion) {
                        player.connection.send(new net.minecraft.network.protocol.game.ClientboundCommandsPacket(new com.mojang.brigadier.tree.RootCommandNode<>(), SuggestionBox.COMMAND_NODE_INSPECTOR));
                        return;
                    }
                    // Paper end - Send empty commands if tab completion is disabled
                    // Paper start - Perf: Async command map building
                    COMMAND_SENDING_POOL.execute(() -> {
                        final com.mojang.brigadier.tree.RootCommandNode<net.minecraft.commands.suggestions.SuggestionContext> usableCommandRoot = this.suggestionBox.buildUsableCommandRoot(player);

                        final java.util.Collection<String> bukkit = new java.util.LinkedHashSet<>();
                        for (final com.mojang.brigadier.tree.CommandNode<net.minecraft.commands.suggestions.SuggestionContext> node : usableCommandRoot.getChildren()) {
                            bukkit.add(node.getName());
                        }

                        new com.destroystokyo.paper.event.brigadier.AsyncPlayerSendCommandsEvent<>(player.getBukkitEntity(), usableCommandRoot, false).callEvent(); // Paper - Brigadier API

                        net.minecraft.server.MinecraftServer.getServer().execute(() -> {
                            new com.destroystokyo.paper.event.brigadier.AsyncPlayerSendCommandsEvent<>(player.getBukkitEntity(), usableCommandRoot, true).callEvent(); // Paper - Brigadier API
                            org.bukkit.event.player.PlayerCommandSendEvent event = new org.bukkit.event.player.PlayerCommandSendEvent(player.getBukkitEntity(), new java.util.LinkedHashSet<>(bukkit));
                            event.getPlayer().getServer().getPluginManager().callEvent(event);

                            // Remove labels that were removed during the event
                            for (String orig : bukkit) {
                                if (!event.getCommands().contains(orig)) {
                                    usableCommandRoot.removeCommand(orig);
                                }
                            }

                            player.connection.send(new net.minecraft.network.protocol.game.ClientboundCommandsPacket(usableCommandRoot, SuggestionBox.COMMAND_NODE_INSPECTOR));
                        });
                    });
                    // Paper end - Perf: Async command map building
            """);
            source.insert("after Commands/validate()/access LAZY", """
                        , new CommandSourceStack(CommandSource.NULL, net.minecraft.world.phys.Vec3.ZERO, net.minecraft.world.phys.Vec2.ZERO, null, PermissionSet.ALL_PERMISSIONS, CommonComponents.EMPTY, null) // Paper - brigadier API - yield back command source stack for too wide suggestions and requirement blocks
            """);
        }
    }
}
