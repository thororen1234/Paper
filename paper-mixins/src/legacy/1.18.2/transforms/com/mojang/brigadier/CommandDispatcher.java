package io.papermc.paper.transforms.com.mojang.brigadier;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class CommandDispatcher implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before CommandDispatcher/getCompletionSuggestions(ParseResults<S>, int)/try", """
                    // Paper start - Don't suggest if the requirement isn't met
                    if (parent != this.root || node.canUse(context.getSource())) {
        """);
        //? if >= 1.18.2 {
        source.replace("CommandDispatcher/getCompletionSuggestions(ParseResults<S>, int)/if", """
                        future = node.listSuggestions(context.build(truncatedInput), new SuggestionsBuilder(truncatedInput, truncatedInputLowerCase, start)); // CraftBukkit
        """);
        //?}
        source.insert("after CommandDispatcher/getCompletionSuggestions(ParseResults<S>, int)/try", """
                    }
                    // Paper end
        """);
    }
}
