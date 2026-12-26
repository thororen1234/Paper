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
                this(reader, atAllowed, false);
            }
            public EntitySelectorParser(StringReader reader, boolean atAllowed, boolean parsingEntityArgumentSuggestions) {
                this.parsingEntityArgumentSuggestions = parsingEntityArgumentSuggestions;
                // Paper end - tell clients to ask server for suggestions for EntityArguments
        """);
        //? if >= 1.21.1 {
        source.replace("after EntitySelectorParser/allowSelectors(S)/instance_of", "after EntitySelectorParser/allowSelectors(S)/int_literal", """
                    if (source instanceof net.minecraft.commands.CommandSourceStack stack ? stack.bypassSelectorPermissions || stack.hasPermission(2, "minecraft.command.selector") : icompletionprovider.hasPermission(2)) { // Paper - Fix EntityArgument permissions
        """);
        //?}
    }
}
