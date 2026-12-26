package io.papermc.paper.transforms.net.minecraft.commands.arguments;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntityArgument implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("EntityArgument/listSuggestions(CommandContext<S>, SuggestionsBuilder)/int_literal", """
                    // Paper start
                    final boolean permission = object instanceof CommandSourceStack stack
                            ? stack.bypassSelectorPermissions || stack.hasPermission(2, "minecraft.command.selector")
                            : icompletionprovider.hasPermission(2);
                    EntitySelectorParser argumentparserselector = new EntitySelectorParser(stringreader, permission, true); // Paper
                    // Paper end
        """);
    }
}
