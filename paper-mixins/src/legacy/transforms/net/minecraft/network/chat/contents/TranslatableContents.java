package io.papermc.paper.transforms.net.minecraft.network.chat.contents;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class TranslatableContents implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert(
            //? if >= 1.21.3 {
            "before TranslatableContents/visit(FormattedText.ContentConsumer<T>)/call decompose",
            //?} else {
            /*"after TranslatableContents/visit(FormattedText.ContentConsumer<T>)/visitor",
            *///?}
            """
                // Paper start - Count visited parts
                try {
                    return this.visit(new TranslatableContentConsumer<>(visitor));
                } catch (IllegalArgumentException ignored) {
                    return visitor.accept("...");
                }
            }
            private <T> Optional<T> visit(TranslatableContentConsumer<T> visitor) {
                // Paper end - Count visited parts
        """);
        source.insert("after TranslatableContents/visit(FormattedText.ContentConsumer<T>)", """
            // Paper start - Count visited parts
            private static final class TranslatableContentConsumer<T> implements FormattedText.ContentConsumer<T> {
                private static final IllegalArgumentException EX = new IllegalArgumentException("Too long");
                private final FormattedText.ContentConsumer<T> visitor;
                private int visited;

                private TranslatableContentConsumer(FormattedText.ContentConsumer<T> visitor) {
                    this.visitor = visitor;
                }

                @Override
                public Optional<T> accept(final String asString) {
                    if (visited++ > 32) {
                        throw EX;
                    }
                    return this.visitor.accept(asString);
                }
            }
            // Paper end - Count visited parts
        """);
    }
}
