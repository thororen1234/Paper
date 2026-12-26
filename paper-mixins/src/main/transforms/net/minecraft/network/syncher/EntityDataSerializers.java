package io.papermc.paper.transforms.net.minecraft.network.syncher;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntityDataSerializers implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before EntityDataSerializers/ITEM_STACK", """
            // Paper start - do not obfuscate items sent as entity data
            public static final StreamCodec<RegistryFriendlyByteBuf, ItemStack> OVERSIZED_ITEM_CODEC = new net.minecraft.network.codec.StreamCodec<>() {
                @Override
                public net.minecraft.world.item.ItemStack decode(final net.minecraft.network.RegistryFriendlyByteBuf buffer) {
                    return ItemStack.OPTIONAL_STREAM_CODEC.decode(buffer);
                }

                @Override
                public void encode(final net.minecraft.network.RegistryFriendlyByteBuf buffer, final net.minecraft.world.item.ItemStack value) {
                    // If the codec is called during an obfuscation session, downgrade the context's obf level to OVERSIZED if it isn't already.
                    // Entity data cannot be fully obfuscated as entities might render out specific values (e.g. count or custom name).
                    try (final io.papermc.paper.util.SafeAutoClosable ignored = io.papermc.paper.util.sanitizer.ItemObfuscationSession.withContext(c -> c.level(io.papermc.paper.util.sanitizer.ItemObfuscationSession.ObfuscationLevel.OVERSIZED))) {
                        ItemStack.OPTIONAL_STREAM_CODEC.encode(buffer, value);
                    }
                }
            };
            // Paper end - do not obfuscate items sent as entity data
        """);
        source.replace("EntityDataSerializers/anonymous/codec()/access OPTIONAL_STREAM_CODEC", """
                    return OVERSIZED_ITEM_CODEC; // Paper - do not obfuscate items sent as entity data
        """);
    }
}
