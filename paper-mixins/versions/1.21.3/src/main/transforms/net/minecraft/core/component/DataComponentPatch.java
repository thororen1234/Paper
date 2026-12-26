package io.papermc.paper.transforms.net.minecraft.core.component;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class DataComponentPatch implements SourceMixin {

    @Override
    public void apply(final Source source) {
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
