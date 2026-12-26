package io.papermc.paper.transforms.net.minecraft.core.component;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class DataComponentPatch implements SourceMixin {

    @Override
    public void apply(final Source source) {
        //? if < 1.21.1 {
        /*source.replace("DataComponentPatch/anonymous/decode(RegistryFriendlyByteBuf)/plus", """
                        Reference2ObjectMap<DataComponentType<?>, Optional<?>> reference2objectmap = new Reference2ObjectArrayMap(Math.min(i + j, 256)); // Paper - sensible initial size limit
        """);
        *///?}
        source.insert("head DataComponentPatch/anonymous/encodeComponent(RegistryFriendlyByteBuf, DataComponentType<T>, Object)", """
                    // Paper start - codec errors of random anonymous classes are useless
                    try {
        """);
        source.insert("tail DataComponentPatch/anonymous/encodeComponent(RegistryFriendlyByteBuf, DataComponentType<T>, Object)", """
                    } catch (final Exception e) {
                        throw new RuntimeException("Error encoding component " + type, e);
                    }
                    // Paper end - codec errors of random anonymous classes are useless
        """);
    }
}
