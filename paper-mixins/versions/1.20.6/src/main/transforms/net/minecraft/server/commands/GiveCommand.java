package io.papermc.paper.transforms.net.minecraft.server.commands;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class GiveCommand implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("tail GiveCommand/register(CommandDispatcher<CommandSourceStack>, CommandBuildContext)", """
                // Paper start - support component removals with a custom pgive command
                final com.mojang.brigadier.tree.CommandNode<net.minecraft.commands.CommandSourceStack> node = net.minecraft.commands.Commands
                    .literal("pgive").requires((css) ->  css.hasPermission(2))
                    .then(net.minecraft.commands.Commands.argument("targets", EntityArgument.players())
                        .then(net.minecraft.commands.Commands.argument("item", new ItemArgument(commandRegistryAccess, true)).executes((ctx) -> {
                            return GiveCommand.giveItem(ctx.getSource(), ItemArgument.getItem(ctx, "item"), EntityArgument.getPlayers(ctx, "targets"), 1);
                        })
                            .then(net.minecraft.commands.Commands.argument("count", IntegerArgumentType.integer(1)).executes((ctx) -> {
                                return GiveCommand.giveItem(ctx.getSource(), ItemArgument.getItem(ctx, "item"), EntityArgument.getPlayers(ctx, "targets"), IntegerArgumentType.getInteger(ctx, "count"));
                            }))
                        )
                    ).build();
                setClientNodes(node);
                dispatcher.getRoot().addChild(node);
            }
            static void setClientNodes(com.mojang.brigadier.tree.CommandNode<net.minecraft.commands.CommandSourceStack> node) {
                if (node instanceof com.mojang.brigadier.tree.ArgumentCommandNode<net.minecraft.commands.CommandSourceStack,?> argumentNode) {
                    if (argumentNode.getType() instanceof ItemArgument) {
                        node.clientNode = new com.mojang.brigadier.tree.ArgumentCommandNode<>(
                            argumentNode.getName(),
                            com.mojang.brigadier.arguments.StringArgumentType.greedyString(),
                            argumentNode.getCommand(),
                            argumentNode.getRequirement(),
                            argumentNode.getRedirect(),
                            argumentNode.getRedirectModifier(),
                            argumentNode.isFork(),
                            (ctx, builder) -> builder.buildFuture()
                        );
                    }
                }
                node.getChildren().forEach(GiveCommand::setClientNodes);
                // Paper end - support component removals with a custom pgive command
        """);
        source.insert("before GiveCommand/giveItem(CommandSourceStack, ItemInput, Collection<ServerPlayer>, int)/j", """
                final Component displayName = itemstack.getDisplayName(); // Paper - get display name early
        """);
        source.replace("head GiveCommand/giveItem(CommandSourceStack, ItemInput, Collection<ServerPlayer>, int)/block [11/13]", "tail GiveCommand/giveItem(CommandSourceStack, ItemInput, Collection<ServerPlayer>, int)/block [11/13]", """
                            return Component.translatable("commands.give.success.single", count, displayName, ((ServerPlayer) targets.iterator().next()).getDisplayName()); // Paper - use cached display name
        """);
        source.replace("head GiveCommand/giveItem(CommandSourceStack, ItemInput, Collection<ServerPlayer>, int)/block [13/13]", "tail GiveCommand/giveItem(CommandSourceStack, ItemInput, Collection<ServerPlayer>, int)/block [13/13]", """
                            return Component.translatable("commands.give.success.single", count, displayName, targets.size()); // Paper - use cached display name
        """);
    }
}
