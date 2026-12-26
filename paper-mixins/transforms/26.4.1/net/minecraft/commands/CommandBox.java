package io.papermc.paper.transforms.net.minecraft.commands;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class CommandBox implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after CommandBox/dispatcher", """
            public CommandBox.@Nullable NodeConverter<CommandSourceStack, C> nodeConverter; // Paper - Brigadier API - incremental node conversion
        """);
        source.insert("before CommandBox/canNodeRun(CommandNode<? extends PermissionSetSupplier>, PermissionSetSupplier)", """
            // Paper start - Brigadier API - incremental node conversion
            protected CommandBox(final CommandDispatcher<C> dispatcher, final CommandBox.@Nullable NodeConverter<CommandSourceStack, C> nodeConverter) {
                this.dispatcher = dispatcher;
                this.nodeConverter = nodeConverter;
            }
            // Paper end - Brigadier API - incremental node conversion

        """);
        source.insert("after CommandBox/canNodeRun(CommandNode<? extends PermissionSetSupplier>, PermissionSetSupplier)/call test", """
                        // Paper start - support nodes added while sending commands
                    } else if (requirement == DEFAULT_ARGUMENT_PREDICATE) {
                        return true;
                        // Paper end - support nodes added while sending commands
                        // Paper start - support bukkit permission check
                    } else if (requirement instanceof final io.papermc.paper.command.brigadier.BukkitPermissionPredicate bukkit) {
                        return bukkit.test(context);
                        // Paper end - support bukkit permission check
                        // Paper start - brigadier API - support legacy command source stack based requirements
                    } else if (requirement instanceof final LegacyCommandSourceStackBasedRequirement legacyCommandSourceStackBasedRequirement) {
                        return legacyCommandSourceStackBasedRequirement.test(context);
                        // Paper end - brigadier API - support legacy command source stack based requirements
        """);
        source.insert("before CommandBox/convertNodePermissionCheck(Predicate<? extends PermissionSetSupplier>)", """
            // Paper start - brigadier API - convert non-tightened suggestion providers using legacy command source stack
            interface LegacyCommandSourceStackBasedRequirement<T extends PermissionSetSupplier> extends Predicate<T> {

            }
            // Paper end - brigadier API - convert non-tightened suggestion providers using legacy command source stack

        """);
        source.insert("after CommandBox/convertNodePermissionCheck(Predicate<? extends PermissionSetSupplier>)/access ALWAYS_PASS", """
                // Paper start - support bukkit permission check
                } else if (original instanceof final io.papermc.paper.command.brigadier.BukkitPermissionPredicate<?> bukkit) {
                    return bukkit.cast();
                // Paper end - support bukkit permission check
                // Paper start - brigadier API - convert non-tightened suggestion providers using legacy command source stack
                } else if (true) {
                    // We will *assume* that any other permission requirement  is an API provider using command source stack.
                    // This is technically not guaranteed, but requirement predicates have no other known subtypes so we have to guess.
                    return (LegacyCommandSourceStackBasedRequirement<T>) t -> ((java.util.function.Predicate) original).test(t.legacyCommandSourceStack());
                // Paper end - brigadier API - convert non-tightened suggestion providers using legacy command source stack
        """);
        source.insert("before CommandBox/NodeConverter/discoverNodes(CommandNode<I>)", """
                // Paper start - Brigadier API - incremental node conversion
                public CommandNode<O> convertSubtree(final CommandNode<I> input) {
                    this.postponedNodes.clear();
                    this.discoverNodes(input);

                    for (final CommandNode<I> postponedNode : this.postponedNodes) {
                        this.resolvePostponedNodes(postponedNode);
                    }
                    this.postponedNodes.clear();

                    this.linkSubtree(input);
                    return this.clonedNodes.get(input);
                }

                private void linkSubtree(final CommandNode<I> input) {
                    this.linkNodes(input, this.clonedNodes.get(input));
                    for (final CommandNode<I> child : input.getChildren()) {
                        this.linkSubtree(child);
                    }
                }

                public void removeNodeMapping(final CommandNode<I> input) {
                    this.clonedNodes.remove(input);
                }

                public void removeSubtreeMapping(final CommandNode<I> input) {
                    if (this.clonedNodes.remove(input) == null) {
                        return;
                    }

                    for (final CommandNode<I> child : input.getChildren()) {
                        this.removeSubtreeMapping(child);
                    }
                }

                public void clearAndReset(final RootCommandNode<I> inputRoot, final RootCommandNode<O> outputRoot) {
                    this.clonedNodes.clear();
                    this.postponedNodes.clear();
                    this.clonedNodes.put(inputRoot, outputRoot);
                }
                // Paper end - Brigadier API - incremental node conversion

        """);
        source.insert("before CommandBox/NodeConverter/convertTypeSpecific(CommandNode<I>)/argument", """
                        // Paper start - brigadier API - map wrapping argument nodes
                        case final io.papermc.paper.command.brigadier.argument.WrappedArgumentCommandNode<?,?,I> argument -> {
                            io.papermc.paper.command.brigadier.argument.WrappedArgumentCommandNode.WrappedArgumentCommandNodeBuilder<?, ?, O> result = new io.papermc.paper.command.brigadier.argument.WrappedArgumentCommandNode.WrappedArgumentCommandNodeBuilder<>(
                                argument.getName(), this.convert(argument.getType()), argument.getPureArgumentType()
                            );
                            SuggestionProvider<I> customSuggestions = argument.getCustomSuggestions();
                            if (customSuggestions != null) {
                                result.suggests(this.convert(customSuggestions));
                            }

                            yield result;
                        }
                        // Paper end - brigadier API - map wrapping argument nodes
        """);
    }
}
