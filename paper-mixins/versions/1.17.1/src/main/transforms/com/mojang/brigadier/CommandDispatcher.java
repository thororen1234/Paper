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
        source.insert("after CommandDispatcher/getCompletionSuggestions(ParseResults<S>, int)/try", """
                    }
                    // Paper end
        """);
    }
}
