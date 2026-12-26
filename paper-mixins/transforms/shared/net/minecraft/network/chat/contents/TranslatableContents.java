package io.papermc.paper.transforms.net.minecraft.network.chat.contents;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class TranslatableContents implements SourceMixin {

    @Override
    public void apply(final Source source) {
        if (source.version().equals("26.3")) {
            source.insert("before TranslatableContents/visit(FormattedText.ContentConsumer<T>)/call decompose", """
                    // Paper start - Count visited parts
                    try {
                        return this.visit(new TranslatableContentConsumer<>(output));
                    } catch (IllegalArgumentException ignored) {
                        return output.accept("...");
                    }
                }

                private <T> Optional<T> visit(TranslatableContentConsumer<T> output) {
                    // Paper end - Count visited parts
            """);
            source.insert("before TranslatableContents/resolve(ResolutionContext, int)", """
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
        } else {
            source.insert("before TranslatableContents/visitUnbounded(FormattedText.ContentConsumer<T>)/call decompose", """
                    // Paper start - Count visited parts
                    try {
                        return this.visitUnbounded(new TranslatableContentConsumer<>(output));
                    } catch (IllegalArgumentException ignored) {
                        return output.accept("...");
                    }
                }

                private <T> Optional<T> visitUnbounded(final TranslatableContentConsumer<T> output) {
                    output.enterNested(); // Make sure to count empty contents
                    // Paper end - Count visited parts
            """);
            source.insert("before TranslatableContents/resolve(ResolutionContext, int)", """
                // Paper start - Count visited parts
                private static final class TranslatableContentConsumer<T> implements FormattedText.ContentConsumer<T> {
                    private static final IllegalArgumentException NESTED_TOO_LONG = new IllegalArgumentException("Too long");

                    private final FormattedText.ContentConsumer<T> visitor;
                    private int visited;
                    private int nested;

                    private TranslatableContentConsumer(final FormattedText.ContentConsumer<T> visitor) {
                        this.visitor = visitor;
                    }

                    private void enterNested() {
                        if (this.nested++ > 256) {
                            throw NESTED_TOO_LONG;
                        }
                        if (this.visitor instanceof TranslatableContentConsumer<T> parent) {
                            parent.enterNested();
                        }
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
}
