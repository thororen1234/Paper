package io.papermc.paper.transforms.net.minecraft.world.entity.monster.skeleton;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Skeleton implements SourceMixin {

    @Override
    public void apply(final Source source) {
        if (source.version().equals("26.3")) {
            source.replace("after Skeleton/string_literal", "after Skeleton/freezingTracker", """
                ).setEventReasons(org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason.FROZEN, org.bukkit.event.entity.EntityTransformEvent.TransformReason.FROZEN); // Paper - add spawn and transform reasons
            """);
        } else {
            source.replace("after Skeleton/null_literal", "after Skeleton/freezingTracker", """
                ).setEventReasons(org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason.FROZEN, org.bukkit.event.entity.EntityTransformEvent.TransformReason.FROZEN); // Paper - add spawn and transform reasons;
            """);
        }
    }
}
