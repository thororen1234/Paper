package io.papermc.paper.transforms.com.mojang.brigadier.tree;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class LiteralCommandNode implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after LiteralCommandNode/literalLowerCase", """
            private final String nonPrefixed; // Paper - prioritize mc commands in function parsing
        """);
        source.insert("tail LiteralCommandNode/<init>(String, Command<S>, Predicate<S>, CommandNode<S>, RedirectModifier<S>, boolean)", """
                // Paper start - prioritize mc commands in function parsing
                if (literal.startsWith("minecraft:")) {
                    this.nonPrefixed = literal.substring("minecraft:".length());
                } else {
                    this.nonPrefixed = null;
                }
                // Paper end - prioritize mc commands in function parsing
        """);
        source.replace("LiteralCommandNode/parse(StringReader, CommandContextBuilder<S>)/end", """
                // Paper start - prioritize mc commands in function parsing
                int end = parse(reader, false);
                if (end == -1 && this.nonPrefixed != null) {
                    end = parse(reader, true);
                }
                // Paper end - prioritize mc commands in function parsing
        """);
        source.replace("before LiteralCommandNode/parse(StringReader)", "head LiteralCommandNode/parse(StringReader)", """
            // Paper start - prioritize mc commands in function parsing
            private int parse(final StringReader reader, final boolean secondPass) {
                String literal = secondPass ? this.nonPrefixed : this.literal;
                // Paper end - prioritize mc commands in function parsing
        """);
        source.replace("head LiteralCommandNode/isValidInput(String)/block", "tail LiteralCommandNode/isValidInput(String)", """
                return parse(new StringReader(input), false) > -1; // Paper - prioritize mc commands in function parsing
        """);
    }
}
