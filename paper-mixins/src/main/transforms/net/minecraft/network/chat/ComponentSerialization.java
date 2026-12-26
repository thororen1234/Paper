package io.papermc.paper.transforms.net.minecraft.network.chat;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ComponentSerialization implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after ComponentSerialization/call fromCodecTrusted", """
            public static final ThreadLocal<Boolean> DONT_RENDER_TRANSLATABLES = ThreadLocal.withInitial(() -> false); // Paper - adventure; conditionally render translatable components
        """);
        source.insert("before ComponentSerialization/createCodec(Codec<Component>)/call xmap", """
                // Paper start - adventure
                final Codec<Component> origCodec = fullCodec;
                fullCodec = new Codec<>() {
                    @Override
                    public <T> DataResult<Pair<Component, T>> decode(final DynamicOps<T> ops, final T input) {
                        return origCodec.decode(ops, input);
                    }

                    @Override
                    public <T> DataResult<T> encode(final Component input, final DynamicOps<T> ops, final T prefix) {
                        final java.util.Locale locale = !DONT_RENDER_TRANSLATABLES.get() && ops instanceof io.papermc.paper.adventure.LocaleAwareOps localeAwareOps ? localeAwareOps.locale() : null;
                        final net.kyori.adventure.text.Component adventureComponent;
                        if (input instanceof io.papermc.paper.adventure.AdventureComponent adv) {
                            adventureComponent = adv.adventure$component();
                        } else if (locale != null && input.getContents() instanceof TranslatableContents && io.papermc.paper.adventure.PaperAdventure.hasAnyTranslations()) {
                            adventureComponent = io.papermc.paper.adventure.PaperAdventure.asAdventure(input);
                        } else {
                            return origCodec.encode(input, ops, prefix);
                        }
                        return io.papermc.paper.adventure.PaperAdventure.localizedCodec(locale)
                            .encode(adventureComponent, ops, prefix);
                    }

                    @Override
                    public String toString() {
                        return origCodec.toString() + "[AdventureComponentAware]";
                    }
                };
                // Paper end - adventure
        """);
    }
}
