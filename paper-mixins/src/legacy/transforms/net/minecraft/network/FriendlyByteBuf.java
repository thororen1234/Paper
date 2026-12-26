package io.papermc.paper.transforms.net.minecraft.network;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class FriendlyByteBuf implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert(
            //? if >= 1.21.3 {
            "before FriendlyByteBuf/use Short",
            //?} else {
            /*"after FriendlyByteBuf/source",
            *///?}
            """
            @Nullable public final java.util.Locale adventure$locale; // Paper - track player's locale for server-side translations
        """);
        source.insert("head FriendlyByteBuf/<init>(ByteBuf)", """
                this.adventure$locale = PacketEncoder.ADVENTURE_LOCALE.get(); // Paper - track player's locale for server-side translations
        """);
        source.insert("head FriendlyByteBuf/writeJsonWithCodec(Codec<T>, T)", """
                // Paper start - Adventure; add max length parameter
                this.writeJsonWithCodec(codec, value, MAX_STRING_LENGTH);
            }
            public <T> void writeJsonWithCodec(Codec<T> codec, T value, int maxLength) {
                // Paper end - Adventure; add max length parameter
        """);
        source.replace("after FriendlyByteBuf/writeJsonWithCodec(Codec<T>, T)/plus", "tail FriendlyByteBuf/writeJsonWithCodec(Codec<T>, T)", """
                })), maxLength); // Paper - Adventure; add max length parameter
        """);
    }
}
