package io.papermc.paper.transforms.net.minecraft.network.codec;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ByteBufCodecs implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("ByteBufCodecs/tagCodec(Supplier<NbtAccounter>)/anonymous/decode(ByteBuf)/call get", """
                        // Paper start - Track codec depth
                        final NbtAccounter acc = accounter.get();
                        if (input instanceof FriendlyByteBuf friendlyByteBuf && friendlyByteBuf.trackCodecDepth) {
                            acc.pushDepth(friendlyByteBuf.codecDepth * 3);
                        }
                        Tag result = FriendlyByteBuf.readNbt(input, acc);
                        // Paper end - Track codec depth
        """);
        source.replace("ByteBufCodecs/fromCodec(DynamicOps<T>, Codec<V>)/anonymous/encode(B, V)/call getOrThrow", """
                        T payload = (T)codec.encodeStart(new io.papermc.paper.adventure.LocaleAwareOps.Delegating<>(ops, output instanceof FriendlyByteBuf friendlyByteBuf ? friendlyByteBuf.adventure$locale : null), value).getOrThrow(msg -> new EncoderException("Failed to encode: " + msg + " " + value)); // Paper - adventure
        """);
        if (source.version().equals("26.3")) {
            source.replace("ByteBufCodecs/fromCodecWithRegistries(Codec<T>, Supplier<NbtAccounter>)/anonymous/encode(RegistryFriendlyByteBuf, T)/call registryAccess", """
                            RegistryOps<Tag> ops = new io.papermc.paper.adventure.LocaleAwareOps.Registry<>(NbtOps.INSTANCE, output.registryAccess(), output.adventure$locale); // Paper - adventure
            """);
        } else {
            source.replace("ByteBufCodecs/fromCodecWithRegistries(Codec<T>, Supplier<NbtAccounter>)/anonymous/encode(RegistryFriendlyByteBuf, T)/call registries", """
                            RegistryOps<Tag> ops = new io.papermc.paper.adventure.LocaleAwareOps.Registry<>(NbtOps.INSTANCE, output.registries(), output.adventure$locale); // Paper - adventure
            """);
        }
        source.insert("before ByteBufCodecs/optional(StreamCodec<? super B, V>)", """
            // Paper start - Track codec depth
            static <B extends FriendlyByteBuf, V> StreamCodec<B, V> trackDepth(final StreamCodec<B, V> codec) {
                return new StreamCodec<>() {
                    @Override
                    public V decode(B buffer) {
                        buffer.trackCodecDepth = true;
                        try {
                            return codec.decode(buffer);
                        } finally {
                            buffer.trackCodecDepth = false;
                            buffer.codecDepth = 0;
                        }
                    }

                    @Override
                    public void encode(B buffer, V value) {
                        codec.encode(buffer, value);
                    }
                };
            }

            static <B extends FriendlyByteBuf, V> StreamCodec<B, V> increaseDepth(final StreamCodec<B, V> codec) {
                return new StreamCodec<>() {
                    @Override
                    public V decode(B buffer) {
                        if (!buffer.trackCodecDepth) {
                            return codec.decode(buffer);
                        }
                        if (++buffer.codecDepth > 64) {
                            throw new DecoderException("Too deep");
                        }
                        return codec.decode(buffer);
                    }

                    @Override
                    public void encode(B buffer, V value) {
                        codec.encode(buffer, value);
                    }
                };
            }
            // Paper end - Track codec depth

        """);
        if (source.version().equals("26.3")) {
            source.replace("ByteBufCodecs/registryFriendlyLengthPrefixed(int)/call lengthPrefixed", """
                    return lengthPrefixed(maxSize, (parent, child) -> new RegistryFriendlyByteBuf(child, parent)); // Paper - Track codec depth
            """);
        } else {
            source.replace("ByteBufCodecs/registryFriendlyLengthPrefixed(int)/call ids", """
                    return lengthPrefixed(maxSize, (parent, child) -> new RegistryFriendlyByteBuf(child, parent)); // Paper - Track codec depth
            """);
        }
    }
}
