package io.papermc.paper.transforms.com.mojang.serialization.codecs;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class KeyDispatchCodec implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("after KeyDispatchCodec/decode(DynamicOps<T>, MapLike<T>)/ops", "after KeyDispatchCodec/decode(DynamicOps<T>, MapLike<T>)/elementName", """
                // Paper start - bandaid MC-197883
                T elementName = input.get(typeKey);
                if (elementName == null && "type".equals(typeKey)) {
                    elementName = input.get("name");
                }
                // Paper end
        """);
    }
}
