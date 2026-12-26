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
    }
}
