package io.papermc.paper.transforms.net.minecraft.world.level.entity;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntityAccess implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("EntityAccess/setRemoved(Entity.RemovalReason)", """
            // CraftBukkit start - add Bukkit remove cause
            default void setRemoved(Entity.RemovalReason removalReason) {
                this.setRemoved(removalReason, null);
            }

            void setRemoved(Entity.RemovalReason removalReason, org.bukkit.event.entity.EntityRemoveEvent.@org.jspecify.annotations.Nullable Cause eventCause);
            // CraftBukkit end - add Bukkit remove cause
        """);
    }
}
