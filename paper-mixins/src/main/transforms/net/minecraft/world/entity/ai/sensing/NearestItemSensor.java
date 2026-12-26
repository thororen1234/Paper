package io.papermc.paper.transforms.net.minecraft.world.entity.ai.sensing;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class NearestItemSensor implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("NearestItemSensor/doTick(ServerLevel, Mob)/call inflate", """
                List<ItemEntity> items = level.getEntitiesOfClass(ItemEntity.class, body.getBoundingBox().inflate(32.0, 16.0, 32.0), item -> item.closerThan(body, MAX_DISTANCE_TO_WANTED_ITEM) && body.wantsToPickUp(level, item.getItem())); // Paper - Perf: Move predicate into getEntities
        """);
        source.replace("before NearestItemSensor/doTick(ServerLevel, Mob)/call filter", "after NearestItemSensor/doTick(ServerLevel, Mob)/call setMemory", """
                // Paper start - Perf: remove streams from hot code
                ItemEntity nearest = null;
                for (final ItemEntity item : items) {
                    if (body.hasLineOfSight(item)) { // Paper - Perf: Move predicate into getEntities
                        nearest = item;
                        break;
                    }
                }
                brain.setMemory(MemoryModuleType.NEAREST_VISIBLE_WANTED_ITEM, Optional.ofNullable(nearest));
                // Paper end - Perf: remove streams from hot code
        """);
    }
}
