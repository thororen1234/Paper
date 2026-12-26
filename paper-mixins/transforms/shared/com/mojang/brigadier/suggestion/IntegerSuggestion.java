package io.papermc.paper.transforms.com.mojang.brigadier.suggestion;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class IntegerSuggestion implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("IntegerSuggestion/compareTo(Suggestion)/instance_of", """
                if (false && o instanceof IntegerSuggestion) { // Paper - fix unstable Suggestion comparison
        """);
        source.replace("IntegerSuggestion/compareToIgnoreCase(Suggestion)/call compareTo", """
                return super.compareToIgnoreCase(b); // Paper - fix unstable Suggestion comparison
        """);
    }
}
