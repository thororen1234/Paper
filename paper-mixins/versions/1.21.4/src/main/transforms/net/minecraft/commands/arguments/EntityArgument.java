package io.papermc.paper.transforms.net.minecraft.commands.arguments;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntityArgument implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("head EntityArgument/parse(StringReader, boolean)", """
                // CraftBukkit start
                return this.parse(reader, allowSelectors, false);
            }
            public EntitySelector parse(StringReader reader, boolean allowSelectors, boolean overridePermissions) throws CommandSyntaxException {
                // CraftBukkit end
        """);
        source.replace("EntityArgument/parse(StringReader, boolean)/call parse", """
                EntitySelector entitySelector = entitySelectorParser.parse(overridePermissions); // CraftBukkit
        """);
        source.replace("EntityArgument/listSuggestions(CommandContext<S>, SuggestionsBuilder)/call allowSelectors", """
                    // Paper start - Fix EntityArgument permissions
                    final boolean permission = sharedSuggestionProvider instanceof CommandSourceStack stack
                        ? stack.bypassSelectorPermissions || stack.hasPermission(2, "minecraft.command.selector")
                        : sharedSuggestionProvider.hasPermission(2);
                    EntitySelectorParser entitySelectorParser = new EntitySelectorParser(stringReader, permission, true); // Paper - tell clients to ask server for suggestions for EntityArguments
                    // Paper end - Fix EntityArgument permissions
        """);
        source.replace("EntityArgument/listSuggestions(CommandContext<S>, SuggestionsBuilder)/use Collection", """
                            // Paper start - tell clients to ask server for suggestions for EntityArguments
                            final Collection<String> onlinePlayerNames;
                            if (sharedSuggestionProvider instanceof CommandSourceStack commandSourceStack && commandSourceStack.getEntity() instanceof ServerPlayer sourcePlayer) {
                                onlinePlayerNames = new java.util.ArrayList<>();
                                for (final ServerPlayer player : commandSourceStack.getServer().getPlayerList().getPlayers()) {
                                    if (sourcePlayer.getBukkitEntity().canSee(player.getBukkitEntity())) {
                                        onlinePlayerNames.add(player.getGameProfile().getName());
                                    }
                                }
                            } else {
                                onlinePlayerNames = sharedSuggestionProvider.getOnlinePlayerNames();
                            }
                            // Paper end - tell clients to ask server for suggestions for EntityArguments
        """);
    }
}
