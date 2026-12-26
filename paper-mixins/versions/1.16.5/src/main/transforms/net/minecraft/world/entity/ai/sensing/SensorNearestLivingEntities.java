package io.papermc.paper.transforms.net.minecraft.world.entity.ai.sensing;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class SensorNearestLivingEntities implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before SensorNearestLivingEntities/a(WorldServer, EntityLiving)/type_cast", "tail SensorNearestLivingEntities/a(WorldServer, EntityLiving)", """
                behaviorcontroller.setMemory(MemoryModuleType.MOBS, list); // Paper - decompile error
                // Paper start - remove streams in favour of lists
                List<EntityLiving> visibleMobs = new java.util.ArrayList<>(list);
                visibleMobs.removeIf(otherEntityLiving -> !Sensor.a(entityliving, otherEntityLiving));
                behaviorcontroller.setMemory(MemoryModuleType.VISIBLE_MOBS, visibleMobs);
                // Paper end
        """);
    }
}
