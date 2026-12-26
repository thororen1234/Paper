package io.papermc.paper.transforms.net.minecraft.world.level.entity;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntityLookup implements SourceMixin {

    @Override
    public void apply(final Source source) {
        //? if >= 1.19.4 {
        source.replace("before EntityLookup/getEntities(EntityTypeTest<T, U>, AbortableIterationConsumer<U>)/if", "before EntityLookup/getEntities(EntityTypeTest<T, U>, AbortableIterationConsumer<U>)/return", """
                    if (entityAccess2 != null && consumer.accept(entityAccess2).shouldAbort()) { // Paper - decompile fix
        """);
        //?} else {
        /*source.replace("after EntityLookup/getEntities(EntityTypeTest<T, U>, Consumer<U>)/not_equal_to", "after EntityLookup/getEntities(EntityTypeTest<T, U>, Consumer<U>)/call accept", """
                        action.accept(entityAccess2); // Paper - decompile fix
        """);
        *///?}
        source.insert("after EntityLookup/add(T)/call warn", """
                    // Paper start - extra debug info
                    if (entity instanceof net.minecraft.world.entity.Entity entityCast) {
                        if (net.minecraft.server.level.ServerLevel.DEBUG_ENTITIES) {
                            entityCast.addedToWorldStack = net.minecraft.server.level.ServerLevel.getAddToWorldStackTrace(entityCast);
                        }

                        T old = this.byUuid.get(entity.getUUID());
                        if (old instanceof net.minecraft.world.entity.Entity oldCast && old != null && oldCast.getId() != entity.getId() && oldCast.valid) {
                            LOGGER.error("Overwrote an existing entity " + oldCast + " with " + entity);
                            if (net.minecraft.server.level.ServerLevel.DEBUG_ENTITIES) {
                                if (oldCast.addedToWorldStack != null) {
                                    oldCast.addedToWorldStack.printStackTrace();
                                } else {
                                    LOGGER.error("Oddly, the old entity was not added to the world in the normal way. Plugins?");
                                }
                                entityCast.addedToWorldStack.printStackTrace();
                            }
                        }
                    }
                    // Paper end
        """);
    }
}
