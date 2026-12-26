package io.papermc.paper.transforms.net.minecraft.network.chat;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ComponentSerialization implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace(
            //? if >= 1.21.3 {
            "ComponentSerialization/STREAM_CODEC",
            //?} else {
            /*"after ComponentSerialization/CODEC", "after ComponentSerialization/STREAM_CODEC",
            *///?}
            """
            public static final StreamCodec<RegistryFriendlyByteBuf, Component> STREAM_CODEC = createTranslationAware(() -> net.minecraft.nbt.NbtAccounter.create(net.minecraft.network.FriendlyByteBuf.DEFAULT_NBT_QUOTA)); // Paper - adventure
        """);
        source.replace(
            //? if >= 1.21.3 {
            "ComponentSerialization/TRUSTED_STREAM_CODEC",
            //?} else {
            /*"after ComponentSerialization/OPTIONAL_STREAM_CODEC", "after ComponentSerialization/TRUSTED_STREAM_CODEC",
            *///?}
            """
            // Paper start - adventure; use locale from bytebuf for translation
            public static final ThreadLocal<Boolean> DONT_RENDER_TRANSLATABLES = ThreadLocal.withInitial(() -> false);
            public static final StreamCodec<RegistryFriendlyByteBuf, Component> TRUSTED_STREAM_CODEC = createTranslationAware(net.minecraft.nbt.NbtAccounter::unlimitedHeap);
            private static StreamCodec<RegistryFriendlyByteBuf, Component> createTranslationAware(final Supplier<net.minecraft.nbt.NbtAccounter> sizeTracker) {
                return new StreamCodec<>() {
                    final StreamCodec<ByteBuf, net.minecraft.nbt.Tag> streamCodec = ByteBufCodecs.tagCodec(sizeTracker);
                    @Override
                    public Component decode(RegistryFriendlyByteBuf registryFriendlyByteBuf) {
                        net.minecraft.nbt.Tag tag = this.streamCodec.decode(registryFriendlyByteBuf);
                        RegistryOps<net.minecraft.nbt.Tag> registryOps = registryFriendlyByteBuf.registryAccess().createSerializationContext(net.minecraft.nbt.NbtOps.INSTANCE);
                        return CODEC.parse(registryOps, tag).getOrThrow(error -> new io.netty.handler.codec.DecoderException("Failed to decode: " + error + " " + tag));
                    }

                    @Override
                    public void encode(RegistryFriendlyByteBuf registryFriendlyByteBuf, Component object) {
                        RegistryOps<net.minecraft.nbt.Tag> registryOps = registryFriendlyByteBuf.registryAccess().createSerializationContext(net.minecraft.nbt.NbtOps.INSTANCE);
                        net.minecraft.nbt.Tag tag = (DONT_RENDER_TRANSLATABLES.get() ? CODEC : ComponentSerialization.localizedCodec(registryFriendlyByteBuf.adventure$locale))
                            .encodeStart(registryOps, object).getOrThrow(error -> new io.netty.handler.codec.EncoderException("Failed to encode: " + error + " " + object));
                        this.streamCodec.encode(registryFriendlyByteBuf, tag);
                    }
                };
            }
            // Paper end - adventure; use locale from bytebuf for translation
        """);
        source.insert("before ComponentSerialization/createCodec(Codec<Component>)", """
            // Paper start - adventure; create separate codec for each locale
            private static final java.util.Map<java.util.Locale, Codec<Component>> LOCALIZED_CODECS = new java.util.concurrent.ConcurrentHashMap<>();

            public static Codec<Component> localizedCodec(final java.util.@org.checkerframework.checker.nullness.qual.Nullable Locale locale) {
                if (locale == null) {
                    return CODEC;
                }
                return LOCALIZED_CODECS.computeIfAbsent(locale,
                    loc -> Codec.recursive("Component", selfCodec -> createCodec(selfCodec, loc)));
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
        source.insert(
            //? if >= 1.21.3 {
            "before ComponentSerialization/createCodec(Codec<Component>)/call xmap",
            //?} else {
            /*"after ComponentSerialization/createCodec(Codec<Component>)/codec",
            *///?}
            """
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
