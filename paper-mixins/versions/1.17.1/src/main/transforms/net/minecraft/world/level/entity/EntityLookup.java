package io.papermc.paper.transforms.net.minecraft.world.level.entity;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntityLookup implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("after EntityLookup/getEntities(EntityTypeTest<T, U>, Consumer<U>)/not_equal_to", "after EntityLookup/getEntities(EntityTypeTest<T, U>, Consumer<U>)/call accept", """
                        action.accept(entityAccess2); // Paper - decompile fix
        """);
        source.insert("after EntityLookup/add(T)/call warn", """
                    // Paper start - extra debug info
                    if (entity instanceof net.minecraft.world.entity.Entity) {
                        if (net.minecraft.server.level.ServerLevel.DEBUG_ENTITIES) {
                            ((net.minecraft.world.entity.Entity) entity).addedToWorldStack = net.minecraft.server.level.ServerLevel.getAddToWorldStackTrace((net.minecraft.world.entity.Entity) entity);
                        }

                        T old = this.byUuid.get(entity.getUUID());
                        if (old instanceof net.minecraft.world.entity.Entity && old != null && old.getId() != entity.getId() && ((net.minecraft.world.entity.Entity) old).valid) {
                            Logger logger = LogManager.getLogger();
                            logger.error("Overwrote an existing entity " + old + " with " + entity);
                            if (net.minecraft.server.level.ServerLevel.DEBUG_ENTITIES) {
                                if (((net.minecraft.world.entity.Entity) old).addedToWorldStack != null) {
                                    ((net.minecraft.world.entity.Entity) old).addedToWorldStack.printStackTrace();
                                } else {
                                    logger.error("Oddly, the old entity was not added to the world in the normal way. Plugins?");
                                }
                                ((net.minecraft.world.entity.Entity) entity).addedToWorldStack.printStackTrace();
                            }
                        }
                    }
                    // Paper end
        """);
    }
}
