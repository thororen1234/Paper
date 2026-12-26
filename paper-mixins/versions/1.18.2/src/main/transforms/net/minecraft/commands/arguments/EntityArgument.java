package io.papermc.paper.transforms.net.minecraft.commands.arguments;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntityArgument implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("EntityArgument/listSuggestions(CommandContext<S>, SuggestionsBuilder)/int_literal", """
                    EntitySelectorParser argumentparserselector = new EntitySelectorParser(stringreader, icompletionprovider.hasPermission(2), true); // Paper
        """);
    }
}
