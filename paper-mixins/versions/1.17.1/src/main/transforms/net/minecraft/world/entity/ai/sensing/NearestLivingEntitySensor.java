package io.papermc.paper.transforms.net.minecraft.world.entity.ai.sensing;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class NearestLivingEntitySensor implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("after NearestLivingEntitySensor/doTick(ServerLevel, LivingEntity)/list", "before NearestLivingEntitySensor/doTick(ServerLevel, LivingEntity)/brain", """
                // Paper start - remove streams
                list.sort((e1, e2) -> Double.compare(entity.distanceToSqr(e1), entity.distanceToSqr(e2)));
        """);
        source.replace("before NearestLivingEntitySensor/doTick(ServerLevel, LivingEntity)/call filter", "tail NearestLivingEntitySensor/doTick(ServerLevel, LivingEntity)", """
                // Paper start - remove streams in favour of lists
                List<LivingEntity> visibleMobs = new java.util.ArrayList<>();
                for (int i = 0, len = list.size(); i < len; i++) {
                    LivingEntity nearby = list.get(i);
                    if (Sensor.isEntityTargetable(entity, nearby)) {
                        visibleMobs.add(nearby);
                    }
                }
                // Paper end - remove streams
                brain.setMemory(MemoryModuleType.NEAREST_VISIBLE_LIVING_ENTITIES, visibleMobs);
                // Paper end
        """);
    }
}
