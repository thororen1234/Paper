package io.papermc.paper.transforms.net.minecraft.network.chat;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ComponentUtils implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before ComponentUtils/updateForEntity(CommandSourceStack, Optional<Component>, Entity, int)", """
            @io.papermc.paper.annotation.DoNotUse // Paper - validate separators - right now this method is only used for separator evaluation. Error on build if this changes to re-evaluate.
        """);
        source.insert("before ComponentUtils/updateForEntity(CommandSourceStack, Component, Entity, int)", """
            // Paper start - validate separator
            public static Optional<MutableComponent> updateSeparatorForEntity(@Nullable CommandSourceStack source, Optional<Component> text, @Nullable Entity sender, int depth) throws CommandSyntaxException {
                if (text.isEmpty() || !isValidSelector(text.get())) return Optional.empty();
                return Optional.of(updateForEntity(source, text.get(), sender, depth));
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
        source.insert("before ComponentUtils/updateForEntity(CommandSourceStack, Component, Entity, int)/call resolve", """
                    // Paper start - adventure; pass actual vanilla component
                    if (component instanceof io.papermc.paper.adventure.AdventureComponent adventureComponent) {
                        component = adventureComponent.deepConverted();
                    }
                    // Paper end - adventure; pass actual vanilla component

        """);
    }
}
