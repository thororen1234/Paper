package io.papermc.paper.transforms.net.minecraft.world.entity;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntityReference implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after EntityReference/hashCode()", """

            // Paper start - utility for reading an entity from a nullable entity reference via a UUIDLookup
            @Nullable
            public static <StoredEntityType extends UniquelyIdentifyable> StoredEntityType getEntity(
                final @Nullable EntityReference<StoredEntityType> ref,
                final UUIDLookup<? extends UniquelyIdentifyable> uuidLookup,
                final Class<StoredEntityType> entityClass
            ) {
                return ref == null ? null : ref.getEntity(uuidLookup, entityClass);
            }
            // Paper end - utility for reading an entity from a nullable entity reference via a UUIDLookup
        """);
    }
}
