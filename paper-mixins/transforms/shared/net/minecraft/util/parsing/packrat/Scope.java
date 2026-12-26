package io.papermc.paper.transforms.net.minecraft.util.parsing.packrat;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Scope implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after Scope/validateStructure()", """

            // Paper start - track depth
            private int depth;

            private static final Term<?> INCREASING_DEPTH_TERM = (parseState, scope, control) -> {
                if (++scope.depth > 512) {
                    parseState.errorCollector().store(parseState.mark(), new io.papermc.paper.brigadier.TagParseCommandSyntaxException("Too deep"));
                    return false;
                }
                return true;
            };

            @SuppressWarnings({"unchecked"})
            public static <S> Term<S> increaseDepth() {
                return (Term<S>) INCREASING_DEPTH_TERM;
            }

            private static final Term<?> DECREASING_DEPTH_TERM = (parseState, scope, control) -> {
                scope.depth--;
                return true;
            };

            @SuppressWarnings({"unchecked"})
            public static <S> Term<S> decreaseDepth() {
                return (Term<S>) DECREASING_DEPTH_TERM;
            }
            // Paper end - track depth
        """);
    }
}
