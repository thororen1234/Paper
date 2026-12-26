package io.papermc.paper.transforms.net.minecraft.world.item.component;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class CustomData implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("CustomData/call withAlternative", """
            // Paper start - Item serialization as json
            public static ThreadLocal<Boolean> SERIALIZE_CUSTOM_AS_SNBT = ThreadLocal.withInitial(() -> false);
            public static final Codec<CompoundTag> COMPOUND_TAG_CODEC = Codec.either(CompoundTag.CODEC, TagParser.FLATTENED_CODEC)
                .xmap(com.mojang.datafixers.util.Either::unwrap, data -> { // Both will be used for deserialization, but we decide which one to use for serialization
                    if (!SERIALIZE_CUSTOM_AS_SNBT.get()) {
                        return com.mojang.datafixers.util.Either.left(data); // First codec
                    } else {
                        return com.mojang.datafixers.util.Either.right(data); // Second codec
                    }
                });
            // Paper end - Item serialization as json
        """);
        source.insert("before CustomData/equals(Object)", """
            // Paper start - expose unsafe internal compound tag for read only access
            @Deprecated
            public CompoundTag getUnsafe() {
                return this.tag;
            }

            public boolean contains(String key) {
                return this.tag.contains(key);
            }
            // Paper end - expose unsafe internal compound tag for read only access

        """);
    }
}
