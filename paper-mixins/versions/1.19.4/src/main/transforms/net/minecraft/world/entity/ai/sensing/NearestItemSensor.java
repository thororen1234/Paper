package io.papermc.paper.transforms.net.minecraft.world.entity.ai.sensing;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class NearestItemSensor implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("after NearestItemSensor/doTick(ServerLevel, Mob)/call inflate", "after NearestItemSensor/doTick(ServerLevel, Mob)/boolean_literal", """
                    return itemEntity.closerThan(entity, 9.0D) && entity.wantsToPickUp(itemEntity.getItem()); // Paper - move predicate into getEntities
        """);
        source.replace("after NearestItemSensor/doTick(ServerLevel, Mob)/list", "tail NearestItemSensor/doTick(ServerLevel, Mob)", """
                list.sort((e1, e2) -> Double.compare(entity.distanceToSqr(e1), entity.distanceToSqr(e2))); // better to take the sort perf hit than using line of sight more than we need to.
                // Paper start - remove streams
                // Paper start - remove streams in favour of lists
                ItemEntity nearest = null;
                for (int i = 0; i < list.size(); i++) {
                    ItemEntity entityItem = list.get(i);
                    if (entity.hasLineOfSight(entityItem)) {
                        // Paper end - remove streams
                        nearest = entityItem;
                        break;
                    }
                }
                brain.setMemory(MemoryModuleType.NEAREST_VISIBLE_WANTED_ITEM, Optional.ofNullable(nearest));
                // Paper end
        """);
    }
}
