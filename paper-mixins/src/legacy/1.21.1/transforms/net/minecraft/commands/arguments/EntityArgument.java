package io.papermc.paper.transforms.net.minecraft.commands.arguments;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntityArgument implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace(
            //? if >= 1.21.3 {
            "EntityArgument/listSuggestions(CommandContext<S>, SuggestionsBuilder)/call allowSelectors",
            //?} else {
            /*"after EntityArgument/listSuggestions(CommandContext<S>, SuggestionsBuilder)/call getStart", "after EntityArgument/listSuggestions(CommandContext<S>, SuggestionsBuilder)/call allowSelectors",
            *///?}
            """
                    // Paper start - Fix EntityArgument permissions
                    final boolean permission = object instanceof CommandSourceStack stack
                            ? stack.bypassSelectorPermissions || stack.hasPermission(2, "minecraft.command.selector")
                            : icompletionprovider.hasPermission(2);
                    EntitySelectorParser argumentparserselector = new EntitySelectorParser(stringreader, permission, true); // Paper - tell clients to ask server for suggestions for EntityArguments
                    // Paper end - Fix EntityArgument permissions
        """);
        source.replace(
            //? if >= 1.21.3 {
            "EntityArgument/listSuggestions(CommandContext<S>, SuggestionsBuilder)/collection",
            //?} else {
            /*"before EntityArgument/listSuggestions(CommandContext<S>, SuggestionsBuilder)/collection", "before EntityArgument/listSuggestions(CommandContext<S>, SuggestionsBuilder)/iterable",
            *///?}
            """
                        // Paper start - tell clients to ask server for suggestions for EntityArguments
                        final Collection<String> collection;
                        if (icompletionprovider instanceof CommandSourceStack commandSourceStack && commandSourceStack.getEntity() instanceof ServerPlayer sourcePlayer) {
                            collection = new java.util.ArrayList<>();
                            for (final ServerPlayer player : commandSourceStack.getServer().getPlayerList().getPlayers()) {
                                if (sourcePlayer.getBukkitEntity().canSee(player.getBukkitEntity())) {
                                    collection.add(player.getGameProfile().getName());
                                }
                            }
                        } else {
                            collection = icompletionprovider.getOnlinePlayerNames();
                        }
                        // Paper end - tell clients to ask server for suggestions for EntityArguments
        """);
    }
}
