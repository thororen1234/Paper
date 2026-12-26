package io.papermc.paper.transforms.net.minecraft.core.component;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class DataComponentPatch implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before DataComponentPatch/createStreamCodec(DataComponentPatch.CodecGetter)/anonymous/encode(RegistryFriendlyByteBuf, DataComponentPatch)/positiveCount", """
                            // Paper start - data sanitization for items
                            final io.papermc.paper.util.sanitizer.ItemObfuscationSession itemObfuscationSession = patch.map.isEmpty()
                                ? null // Avoid thread local lookup of current session if it won't be needed anyway.
                                : io.papermc.paper.util.sanitizer.ItemObfuscationSession.currentSession();
                            // Paper end - data sanitization for items
        """);
        source.replace("DataComponentPatch/createStreamCodec(DataComponentPatch.CodecGetter)/anonymous/encode(RegistryFriendlyByteBuf, DataComponentPatch)/postfix_increment [1/2]", """
                                    if (!io.papermc.paper.util.sanitizer.ItemComponentSanitizer.shouldDrop(itemObfuscationSession, entry.getKey())) positiveCount++; // Paper - data sanitization for items
        """);
        source.insert("after DataComponentPatch/createStreamCodec(DataComponentPatch.CodecGetter)/anonymous/encode(RegistryFriendlyByteBuf, DataComponentPatch)/value", """
                                value = io.papermc.paper.util.sanitizer.ItemComponentSanitizer.override(itemObfuscationSession, entry.getKey(), value); // Paper - data sanitization for items
        """);
        source.replace("DataComponentPatch/createStreamCodec(DataComponentPatch.CodecGetter)/anonymous/encodeComponent(RegistryFriendlyByteBuf, DataComponentType<T>, Object)/call apply", """
                        // Paper start - codec errors of random anonymous classes are useless
                        try {
                            codecGetter.apply(type).encode(output, (T)value);
                        } catch (final Exception e) {
                            throw new RuntimeException("Error encoding component " + type, e);
                        }
                        // Paper end - codec errors of random anonymous classes are useless
        """);
        source.insert("before DataComponentPatch/Builder/set(DataComponentType<T>, T)", """
                // CraftBukkit start
                public void copy(DataComponentPatch orig) {
                    this.map.putAll(orig.map);
                }

                public void clear(DataComponentType<?> type) {
                    this.map.remove(type);
                }

                public boolean isSet(DataComponentType<?> type) {
                    return this.map.containsKey(type);
                }

                public boolean isEmpty() {
                    return this.map.isEmpty();
                }

                @Override
                public boolean equals(Object object) {
                    if (this == object) {
                        return true;
                    }

                    if (object instanceof DataComponentPatch.Builder patch) {
                        return this.map.equals(patch.map);
                    }

                    return false;
                }

                @Override
                public int hashCode() {
                    return this.map.hashCode();
                }
                // CraftBukkit end

        """);
    }
}
