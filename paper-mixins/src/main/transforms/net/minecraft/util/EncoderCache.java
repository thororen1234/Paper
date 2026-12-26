package io.papermc.paper.transforms.net.minecraft.util;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EncoderCache implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before EncoderCache/wrap(Codec<A>)/anonymous", """
                final boolean requiresObfLevel = codec instanceof io.papermc.paper.util.sanitizer.OversizedItemComponentSanitizer.ObfuscationDependantCodec; // Paper - include item obf level in encoder cache
        """);
        source.replace("EncoderCache/wrap(Codec<A>)/anonymous/encode(A, DynamicOps<T>, T)/new EncoderCache.Key<>", """
                            .getUnchecked(new EncoderCache.Key<>(codec, input, ops, requiresObfLevel ? io.papermc.paper.util.sanitizer.ItemObfuscationSession.currentSession().obfuscationLevel() : io.papermc.paper.util.sanitizer.ItemObfuscationSession.ObfuscationLevel.NONE)) // Paper - include item obf level in encoder cache
        """);
        source.replace("EncoderCache/Key/ops", """
            private record Key<A, T>(Codec<A> codec, A value, DynamicOps<T> ops, io.papermc.paper.util.sanitizer.ItemObfuscationSession.ObfuscationLevel level) { // Paper - include item obf level in encoder cache
        """);
        source.replace("EncoderCache/Key/equals(Object)/call equals", """
                        || obj instanceof EncoderCache.Key<?, ?> key && this.codec == key.codec && this.value.equals(key.value) && this.ops.equals(key.ops) && this.level == key.level; // Paper - include item obf level in encoder cache
        """);
        source.insert("before EncoderCache/Key/hashCode()/access value", """
                    result = 31 * result + this.level.hashCode(); // Paper - include item obf level in encoder cache
        """);
    }
}
