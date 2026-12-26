package io.papermc.paper.transforms.net.minecraft.world.item.component;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class CustomData implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace(
            //? if >= 1.21.3 {
            "before CustomData/CODEC", "after CustomData/access CODEC",
            //?} else {
            /*"after CustomData/EMPTY", "after CustomData/call withAlternative",
            *///?}
            """
            // Paper start - Item serialization as json
            public static ThreadLocal<Boolean> SERIALIZE_CUSTOM_AS_SNBT = ThreadLocal.withInitial(() -> false);
            public static final Codec<CustomData> CODEC = Codec.either(CompoundTag.CODEC, TagParser.AS_CODEC)
                .xmap(com.mojang.datafixers.util.Either::unwrap, data -> { // Both will be used for deserialization, but we decide which one to use for serialization
                    if (!SERIALIZE_CUSTOM_AS_SNBT.get()) {
                        return com.mojang.datafixers.util.Either.left(data); // First codec
                    } else {
                        return com.mojang.datafixers.util.Either.right(data); // Second codec
                    }
                })
                // Paper end - Item serialization as json
        """);
    }
}
