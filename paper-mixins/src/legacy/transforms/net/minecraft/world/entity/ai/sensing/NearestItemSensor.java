package io.papermc.paper.transforms.net.minecraft.world.entity.ai.sensing;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class NearestItemSensor implements SourceMixin {

    @Override
    public void apply(final Source source) {
        //? if >= 1.21.3 {
        source.replace("NearestItemSensor/doTick(ServerLevel, Mob)/list", """
                List<ItemEntity> list = world.getEntitiesOfClass(ItemEntity.class, entity.getBoundingBox().inflate(32.0, 16.0, 32.0), itemEntity -> itemEntity.closerThan(entity, MAX_DISTANCE_TO_WANTED_ITEM) && entity.wantsToPickUp(world, itemEntity.getItem())); // Paper - Perf: Move predicate into getEntities
        """);
        source.replace("before NearestItemSensor/doTick(ServerLevel, Mob)/optional", "tail NearestItemSensor/doTick(ServerLevel, Mob)",
        //?} else {
        /*source.replace("after NearestItemSensor/doTick(ServerLevel, Mob)/brain", "after NearestItemSensor/doTick(ServerLevel, Mob)/list", """
                List<ItemEntity> list = world.getEntitiesOfClass(ItemEntity.class, entity.getBoundingBox().inflate(32.0, 16.0, 32.0), itemEntity -> itemEntity.closerThan(entity, MAX_DISTANCE_TO_WANTED_ITEM) && entity.wantsToPickUp(itemEntity.getItem())); // Paper - Perf: Move predicate into getEntities
        """);
        source.replace("after NearestItemSensor/doTick(ServerLevel, Mob)/call sort", "tail NearestItemSensor/doTick(ServerLevel, Mob)",
        *///?}
            """
                // Paper start - Perf: remove streams from hot code
                ItemEntity nearest = null;
                for (ItemEntity entityItem : list) {
                    if (entity.hasLineOfSight(entityItem)) { // Paper - Perf: Move predicate into getEntities
                        nearest = entityItem;
                        break;
                    }
                }
                brain.setMemory(MemoryModuleType.NEAREST_VISIBLE_WANTED_ITEM, Optional.ofNullable(nearest));
                // Paper end - Perf: remove streams from hot code
        """);
    }
}
