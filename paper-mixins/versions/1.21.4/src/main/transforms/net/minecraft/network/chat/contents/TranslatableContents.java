package io.papermc.paper.transforms.net.minecraft.network.chat.contents;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class TranslatableContents implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before TranslatableContents/visit(FormattedText.ContentConsumer<T>)/call decompose", """
                // Paper start - Count visited parts
                try {
                    return this.visit(new TranslatableContentConsumer<>(contentConsumer));
                } catch (IllegalArgumentException ignored) {
                    return contentConsumer.accept("...");
                }
            }

            private <T> Optional<T> visit(TranslatableContentConsumer<T> contentConsumer) {
                // Paper end - Count visited parts
        """);
        source.insert("before TranslatableContents/resolve(CommandSourceStack, Entity, int)", """
            // Paper start - Count visited parts
            private static final class TranslatableContentConsumer<T> implements FormattedText.ContentConsumer<T> {
                private static final IllegalArgumentException NESTED_TOO_LONG = new IllegalArgumentException("Too long");

                private final FormattedText.ContentConsumer<T> visitor;
                private int visited;

                private TranslatableContentConsumer(final FormattedText.ContentConsumer<T> visitor) {
                    this.visitor = visitor;
                }

                @Override
                public Optional<T> accept(final String asString) {
                    if (this.visited++ > 32) {
                        throw NESTED_TOO_LONG;
                    }
                    return this.visitor.accept(asString);
                }
            }
            // Paper end - Count visited parts

        """);
    }
}
