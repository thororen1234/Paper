package io.papermc.paper.transforms.net.minecraft.commands.arguments;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntityArgument implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before EntityArgument/parse(StringReader, boolean)/start", """
                // CraftBukkit start
                return this.parse(reader, allowSelectors, false);
            }
            public EntitySelector parse(final StringReader reader, final boolean allowSelectors, final boolean overridePermissions) throws CommandSyntaxException {
                // CraftBukkit end
        """);
        source.replace("EntityArgument/parse(StringReader, boolean)/call parse", """
                EntitySelector selector = parser.parse(overridePermissions); // CraftBukkit
        """);
        if (source.version().equals("26.3")) {
            source.replace("EntityArgument/listSuggestions(CommandContext<S>, SuggestionsBuilder)/call permissions", """
                        // Paper start - Fix EntityArgument permissions
                        final boolean permission = source instanceof CommandSourceStack stack
                            ? stack.bypassSelectorPermissions || stack.hasPermission(Permissions.COMMANDS_ENTITY_SELECTORS, "minecraft.command.selector")
                            // Only CommandSourceStack implements SharedSuggestionProvider. If *somehow* anything else ends up here, try to query its permission level, otherwise yield false.
                            : source.permissions().hasPermission(Permissions.COMMANDS_ENTITY_SELECTORS);
                        EntitySelectorParser parser = new EntitySelectorParser(reader, permission);
                        // Paper end - Fix EntityArgument permissions
            """);
        } else {
            source.replace("EntityArgument/listSuggestions(CommandContext<? extends SuggestionContext>, SuggestionsBuilder)/call allowsSelectors", """
                    // Paper start - Fix EntityArgument permissions
                    final boolean permission = (source instanceof final net.minecraft.commands.CommandSourceStack stack && stack.bypassSelectorPermissions)
                        || source.hasPermission(net.minecraft.server.permissions.Permissions.COMMANDS_ENTITY_SELECTORS, "minecraft.command.selector");
                    EntitySelectorParser parser = new EntitySelectorParser(reader, permission);
                    // Paper end - Fix EntityArgument permissions
            """);
        }
    }
}
