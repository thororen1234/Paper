package io.papermc.paper.transforms.com.mojang.brigadier.suggestion;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Suggestion implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before Suggestion/compareTo(Suggestion)", """
            // Paper start - fix unstable Suggestion comparison
            private static int compare0(final Suggestion lhs, final Suggestion rhs, final java.util.Comparator<String> textComparator) {
                if (lhs instanceof final IntegerSuggestion lis && rhs instanceof final IntegerSuggestion ris) {
                    return Integer.compare(lis.getValue(), ris.getValue());
                } else if (lhs instanceof IntegerSuggestion) {
                    return -1;
                } else if (rhs instanceof IntegerSuggestion) {
                    return 1;
                } else {
                    return textComparator.compare(lhs.text, rhs.text);
                }
            }
            // Paper end - fix unstable Suggestion comparison

        """);
        source.replace("Suggestion/compareTo(Suggestion)/call compareTo", """
                return compare0(this, o, java.util.Comparator.naturalOrder()); // Paper - fix unstable Suggestion comparison
        """);
        source.replace("Suggestion/compareToIgnoreCase(Suggestion)/call compareToIgnoreCase", """
                return compare0(this, b, String.CASE_INSENSITIVE_ORDER); // Paper - fix unstable Suggestion comparison
        """);
    }
}
