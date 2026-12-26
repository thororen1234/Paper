package io.papermc.paper.transforms.com.mojang.brigadier.builder;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ArgumentBuilder implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("head ArgumentBuilder", """
            // Paper start - Vanilla command permission fixes
            private static final Predicate<Object> DEFAULT_REQUIREMENT = s -> true;

            @SuppressWarnings("unchecked")
            public static <S> Predicate<S> defaultRequirement() {
                return (Predicate<S>) DEFAULT_REQUIREMENT;
            }
            // Paper end - Vanilla command permission fixes
        """);
        source.replace("ArgumentBuilder/s", """
            private Predicate<S> requirement = defaultRequirement(); // Paper - Vanilla command permission fixes
        """);
    }
}
