package io.papermc.paper.transforms.net.minecraft.network.chat;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ComponentSerialization implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before ComponentSerialization/createCodec(Codec<Component>)", """
            // Paper start - adventure; create separate codec for each locale
            private static final java.util.Map<java.util.Locale, Codec<Component>> LOCALIZED_CODECS = new java.util.concurrent.ConcurrentHashMap<>();

            public static Codec<Component> localizedCodec(final java.util.@org.checkerframework.checker.nullness.qual.Nullable Locale locale) {
                if (locale == null) {
                    return CODEC;
                }
                return LOCALIZED_CODECS.computeIfAbsent(locale,
                    loc -> ExtraCodecs.recursive("Component", selfCodec -> createCodec(selfCodec, loc)));
            }
            // Paper end - adventure; create separate codec for each locale

        """);
        source.insert("head ComponentSerialization/createCodec(Codec<Component>)", """
                // Paper start - adventure; create separate codec for each locale
                return createCodec(selfCodec, null);
            }

            private static Codec<Component> createCodec(Codec<Component> selfCodec, @javax.annotation.Nullable java.util.Locale locale) {
                // Paper end - adventure; create separate codec for each locale
        """);
        source.insert("after ComponentSerialization/createCodec(Codec<Component>)/codec", """
                // Paper start - adventure; create separate codec for each locale
                final Codec<Component> origCodec = codec;
                codec = new Codec<>() {
                    @Override
                    public <T> DataResult<com.mojang.datafixers.util.Pair<Component, T>> decode(final DynamicOps<T> ops, final T input) {
                        return origCodec.decode(ops, input);
                    }

                    @Override
                    public <T> DataResult<T> encode(final Component input, final DynamicOps<T> ops, final T prefix) {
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
                // Paper end - adventure; create separate codec for each locale
        """);
    }
}
