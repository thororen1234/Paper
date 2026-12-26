package io.papermc.paper.transforms.net.minecraft.commands.suggestions;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class CustomSuggestion implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after CustomSuggestion/castOrThrow(SuggestionProvider<T>)/use wrapper", """
                // Paper start - brigadier API - convert non-tightened suggestion providers using legacy command source stack
                } else if (true) {
                    // We will *assume* that any other suggestion provider is an API provider using command source stack.
                    // This is technically not guaranteed, but suggestion provider has no other known subtypes so we have to guess.
                    return new BrigadierWrapper<>((ServerOnlyCustomSuggestion) (_, context, builder) -> {
                        final CommandContext<T> updatedContext = (CommandContext<T>) ((CommandContext) context).copyFor(context.getSource().legacyCommandSourceStack());
                        return original.getSuggestions(updatedContext, builder);
                    });
                // Paper end - brigadier API - convert non-tightened suggestion providers using legacy command source stack
        """);
    }
}
