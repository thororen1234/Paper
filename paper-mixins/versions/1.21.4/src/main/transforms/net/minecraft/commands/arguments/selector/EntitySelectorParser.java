package io.papermc.paper.transforms.net.minecraft.commands.arguments.selector;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntitySelectorParser implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after EntitySelectorParser/usesSelectors", """
            public boolean parsingEntityArgumentSuggestions; // Paper - tell clients to ask server for suggestions for EntityArguments
        """);
        source.insert("head EntitySelectorParser/<init>(StringReader, boolean)", """
                // Paper start - tell clients to ask server for suggestions for EntityArguments
                this(reader, allowSelectors, false);
            }
            public EntitySelectorParser(StringReader reader, boolean allowSelectors, boolean parsingEntityArgumentSuggestions) {
                this.parsingEntityArgumentSuggestions = parsingEntityArgumentSuggestions;
                // Paper end - tell clients to ask server for suggestions for EntityArguments
        """);
        source.insert("head EntitySelectorParser/allowSelectors(S)", """
                // Paper start - Fix EntityArgument permissions
                if (suggestionProvider instanceof net.minecraft.commands.CommandSourceStack stack) {
                    return stack.bypassSelectorPermissions || stack.hasPermission(2, "minecraft.command.selector");
                }
                // Paper end - Fix EntityArgument permissions
        """);
        source.replace("before EntitySelectorParser/parseSelector()", "after EntitySelectorParser/parseSelector()/access usesSelectors", """
            // CraftBukkit start
            protected void parseSelector(boolean overridePermissions) throws CommandSyntaxException {
                this.usesSelectors = !overridePermissions;
                // CraftBukkit end
        """);
        source.insert("head EntitySelectorParser/parse()", """
                // CraftBukkit start
                return this.parse(false);
            }

            public EntitySelector parse(boolean overridePermissions) throws CommandSyntaxException {
                // CraftBukkit end
        """);
        source.replace("EntitySelectorParser/parse()/call parseSelector", """
                    this.parseSelector(overridePermissions); // CraftBukkit
        """);
    }
}
