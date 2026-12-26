package io.papermc.paper.transforms.net.minecraft.world.level.entity;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntityLookup implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after EntityLookup/add(T)/call warn", """
                    // Paper start - extra debug info
                    if (entity instanceof net.minecraft.world.entity.Entity) {
                        final T old = this.byUuid.get(entity.getUUID());
                        if (old instanceof net.minecraft.world.entity.Entity oldCast && oldCast.getId() != entity.getId() && oldCast.valid) {
                            LOGGER.error("Overwrote an existing entity {} with {}", oldCast, entity);
                        }
                    }
                    // Paper end - extra debug info
        """);
    }
}
