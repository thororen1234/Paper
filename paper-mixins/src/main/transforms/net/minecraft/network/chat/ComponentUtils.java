package io.papermc.paper.transforms.net.minecraft.network.chat;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ComponentUtils implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before ComponentUtils/resolve(ResolutionContext, Optional<Component>, int)", """
            @Deprecated @io.papermc.paper.annotation.DoNotUse // Paper - validate separators - right now this method is only used for separator evaluation. Error on build if this changes to re-evaluate.
        """);
        source.replace("ComponentUtils/resolve(ResolutionContext, Component, int)/context", """
            public static MutableComponent resolve(final ResolutionContext context, Component component, final int recursionDepth) throws CommandSyntaxException { // Paper - adventure; pass actual vanilla component
        """);
        source.insert("before ComponentUtils/resolve(ResolutionContext, Component, int)/call getContents", """
                    // Paper start - adventure; pass actual vanilla component
                    if (component instanceof io.papermc.paper.adventure.AdventureComponent adventureComponent) {
                        component = adventureComponent.deepConverted();
                    }
                    // Paper end - adventure; pass actual vanilla component
        """);
        source.insert("before ComponentUtils/resolveStyle(ResolutionContext, Style, int)", """
            // Paper start - validate separator
            public static Optional<MutableComponent> resolveSeparator(final ResolutionContext context, final Optional<Component> text, final int recursionDepth) throws CommandSyntaxException {
                if (text.isEmpty() || !isValidSelector(text.get())) return Optional.empty();
                return Optional.of(resolve(context, text.get(), recursionDepth));
            }

            public static boolean isValidSelector(final Component component) {
                final ComponentContents contents = component.getContents();

                if (contents instanceof net.minecraft.network.chat.contents.NbtContents || contents instanceof net.minecraft.network.chat.contents.SelectorContents)
                    return false;
                if (contents instanceof final net.minecraft.network.chat.contents.TranslatableContents translatableContents) {
                    for (final Object arg : translatableContents.getArgs()) {
                        if (arg instanceof final Component argumentAsComponent && !isValidSelector(argumentAsComponent))
                            return false;
                    }
                }

                return true;
            }
            // Paper end - validate separator

        """);
    }
}
