package io.papermc.paper.transforms.net.minecraft.tags;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class TagKey implements SourceMixin {

    @Override
    public void apply(final Source source) {
        if (source.version().equals("26.3")) {
            source.replace("TagKey/create(ResourceKey<? extends Registry<T>>, Identifier)/call intern", """
                    return (TagKey<T>)VALUES.intern(new TagKey<>(registry, ((ca.spottedleaf.moonrise.patches.typed_instance.InternIdentifier)location).moonrise$intern())); // Paper - optimise TypedInstance
            """);
        } else {
            source.replace("TagKey/create(ResourceKey<? extends Registry<? extends T>>, Identifier)/call intern", """
                    return (TagKey<T>)VALUES.intern(new TagKey<>(castAway, ((ca.spottedleaf.moonrise.patches.typed_instance.InternIdentifier)location).moonrise$intern())); // Paper - optimise TypedInstance
            """);
        }
        source.insert("before TagKey/toString()", """
            // Paper start - optimise TypedInstance
            @Override
            public final boolean equals(final Object obj) {
                if (obj == null || obj.getClass() != TagKey.class) {
                    return false;
                }
                if (this == obj) {
                    return true;
                }
                final TagKey<?> other = ((TagKey<?>)obj);
                return this.registry == other.registry() && (this.location == other.location() || this.location.equals(other.location()));
            }
            // Paper end - optimise TypedInstance

        """);
    }
}
