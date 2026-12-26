package io.papermc.paper.transforms.net.minecraft.commands;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class SuggestionBox implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before SuggestionBox/call create", "    public interface RestrictedMarker { boolean restricted(); } // Paper - restricted api\n");
        source.replace("SuggestionBox/anonymous/noPermissionSource", """
                // Paper start - brigadier API - yield back command source stack for too wide suggestions and requirement blocks
                private final PermissionSetSupplier noPermissionSource = new net.minecraft.server.permissions.PermissionSetSupplier() {
                    @Override
                    public net.minecraft.server.permissions.PermissionSet permissions() {
                        return net.minecraft.server.permissions.PermissionSet.NO_PERMISSIONS;
                    }

                    @Override
                    public CommandSourceStack legacyCommandSourceStack() {
                        return new CommandSourceStack(
                            net.minecraft.commands.CommandSource.NULL,
                            net.minecraft.world.phys.Vec3.ZERO,
                            net.minecraft.world.phys.Vec2.ZERO,
                            net.minecraft.server.MinecraftServer.getServer().findRespawnDimension(),
                            permissions(),
                            net.minecraft.server.MinecraftServer.getServer(),
                            null
                        );
                    }
                };
                // Paper end - brigadier API - yield back command source stack for too wide suggestions and requirement blocks
        """);
        source.insert("before SuggestionBox/anonymous/isRestricted(CommandNode<? extends PermissionSetSupplier>)/call canNodeRun", """
                    if (node.getRequirement() instanceof final RestrictedMarker marker) return marker.restricted(); // Paper - restricted api
        """);
        source.insert("before SuggestionBox/fromFullTree(CommandDispatcher<CommandSourceStack>)", """
            // Paper start - Brigadier API - incremental node conversion
            private SuggestionBox(final CommandDispatcher<SuggestionContext> dispatcher, final CommandBox.@Nullable NodeConverter<CommandSourceStack, SuggestionContext> nodeConverter) {
                super(dispatcher, nodeConverter);
            }
            // Paper end - Brigadier API - incremental node conversion

        """);
        source.replace("SuggestionBox/fromFullTree(CommandDispatcher<CommandSourceStack>)/call convert", """
                final SuggestionBox.SuggestionNodeConverter converter = new SuggestionBox.SuggestionNodeConverter(); // Paper - Brigadier API - incremental node conversion
                return new SuggestionBox(converter.convert(dispatcher), converter); // Paper - Brigadier API - incremental node conversion
        """);
        source.replace("SuggestionBox/toPacket(ServerPlayer)/player", """
            public RootCommandNode<SuggestionContext> buildUsableCommandRoot(final ServerPlayer player) { // Paper - Perf: Async command map building
            // Paper start - Console command view
                return this.buildUsableCommandRoot(new ServerPlayerSuggestionContext(player), io.papermc.paper.configuration.GlobalConfiguration.get().commands.sendNamespacedCommands);
            }

            public RootCommandNode<SuggestionContext> buildUsableCommandRoot(final SuggestionContext commandFilter, final boolean includeNamespaced) {
            // Paper end - Console command view
        """);
        source.replace("before SuggestionBox/toPacket(ServerPlayer)/call fillUsableCommands", "after SuggestionBox/toPacket(ServerPlayer)/new ClientboundCommandsPacket", """
                fillUsableCommands(this.dispatcher.getRoot(), root, commandFilter, playerCommands, includeNamespaced); // Paper - Console command view
            // Paper start - Perf: Async command map building
                return root;
            }
            public ClientboundCommandsPacket toPacket(final ServerPlayer player) {
                return new ClientboundCommandsPacket(buildUsableCommandRoot(player), COMMAND_NODE_INSPECTOR);
            // Paper end - Perf: Async command map building
        """);
        source.replace("SuggestionBox/fillUsableCommands(CommandNode<S>, CommandNode<S>, S, Map<CommandNode<S>, CommandNode<S>>)/source", """
                final CommandNode<S> source, final CommandNode<S> target, final S commandFilter, final Map<CommandNode<S>, CommandNode<S>> converted, final boolean includeNamespaced // Paper - Console command view
        """);
        source.insert("before SuggestionBox/fillUsableCommands(CommandNode<S>, CommandNode<S>, S, Map<CommandNode<S>, CommandNode<S>>)/call canUse", """
                    // Paper start - Brigadier API
                    if (child.clientNode != null) {
                        child = child.clientNode;
                    }
                    // Paper end - Brigadier API
                    if (!includeNamespaced && child.getName().contains(":")) continue; // Paper - sendNamespaced, console command view
        """);
        source.insert("before SuggestionBox/fillUsableCommands(CommandNode<S>, CommandNode<S>, S, Map<CommandNode<S>, CommandNode<S>>)/not_equal_to", """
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

                        if (io.papermc.paper.configuration.GlobalConfiguration.get().commands.serverSideDimensionSuggestions
                            && builder instanceof final RequiredArgumentBuilder<?,?> requiredArgumentBuilder
                            && requiredArgumentBuilder.getSuggestionsProvider() == null
                            && requiredArgumentBuilder.getType() instanceof final SerializableArgument.BrigadierWrapper<?> brigadierWrapper
                            && brigadierWrapper.argument().type().equals(net.minecraft.commands.arguments.DimensionArgument.TYPE)) {
                            requiredArgumentBuilder.suggests(((net.minecraft.commands.suggestions.ServerOnlyCustomSuggestion) (_, context, suggestionsBuilder) -> brigadierWrapper.listSuggestions(context, suggestionsBuilder)).toBrigadier());
                        }
                        // Paper end
        """);
        source.replace("SuggestionBox/fillUsableCommands(CommandNode<S>, CommandNode<S>, S, Map<CommandNode<S>, CommandNode<S>>)/call fillUsableCommands", """
                            fillUsableCommands(child, node, commandFilter, converted, includeNamespaced); // Paper - Console command view
        """);
    }
}
