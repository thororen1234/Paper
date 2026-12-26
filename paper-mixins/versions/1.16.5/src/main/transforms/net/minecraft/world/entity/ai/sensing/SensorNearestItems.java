package io.papermc.paper.transforms.net.minecraft.world.entity.ai.sensing;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class SensorNearestItems implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("after SensorNearestItems/a(WorldServer, EntityInsentient)/list", "before SensorNearestItems/a(WorldServer, EntityInsentient)/call sort", """
                // Paper start - remove streams in favour of lists
        """);
        source.replace("before SensorNearestItems/a(WorldServer, EntityInsentient)/stream", "tail SensorNearestItems/a(WorldServer, EntityInsentient)", """
                EntityItem nearest = null;
                for (EntityItem entityItem : list) {
                    if (entityinsentient.i(entityItem.getItemStack()) && entityItem.a(entityinsentient, 9.0D) && entityinsentient.hasLineOfSight(entityItem)) {
                        nearest = entityItem;
                        break;
                    }
                }
                behaviorcontroller.setMemory(MemoryModuleType.NEAREST_VISIBLE_WANTED_ITEM, Optional.ofNullable(nearest));
                // Paper end
        """);
    }
}
