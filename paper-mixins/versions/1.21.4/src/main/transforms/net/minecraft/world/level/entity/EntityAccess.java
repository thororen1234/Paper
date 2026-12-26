package io.papermc.paper.transforms.net.minecraft.world.level.entity;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntityAccess implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("tail EntityAccess/shouldBeSaved()", """
            // CraftBukkit start - add Bukkit remove cause
            default void setRemoved(Entity.RemovalReason entity_removalreason, org.bukkit.event.entity.EntityRemoveEvent.Cause cause) {
                this.setRemoved(entity_removalreason);
            }
            // CraftBukkit end

        """);
    }
}
