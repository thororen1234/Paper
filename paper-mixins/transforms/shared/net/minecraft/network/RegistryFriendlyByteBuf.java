package io.papermc.paper.transforms.net.minecraft.network;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class RegistryFriendlyByteBuf implements SourceMixin {

    @Override
    public void apply(final Source source) {
        if (source.version().equals("26.3")) {
            source.insert("before RegistryFriendlyByteBuf/registryAccess()", """
                // Paper start - Track codec depth
                public RegistryFriendlyByteBuf(final ByteBuf source, final RegistryFriendlyByteBuf parent) {
                    super(source);
                    this.registryAccess = parent.registryAccess;
                    this.trackCodecDepth = parent.trackCodecDepth;
                    this.codecDepth = parent.codecDepth;
                }
                // Paper end - Track codec depth

            """);
        } else {
            source.insert("before RegistryFriendlyByteBuf/registries()", """
                // Paper start - Track codec depth
                public RegistryFriendlyByteBuf(final ByteBuf source, final RegistryFriendlyByteBuf parent) {
                    this(source, parent.registries, parent.ids);
                    this.trackCodecDepth = parent.trackCodecDepth;
                    this.codecDepth = parent.codecDepth;
                }
                // Paper end - Track codec depth

            """);
        }
    }
}
