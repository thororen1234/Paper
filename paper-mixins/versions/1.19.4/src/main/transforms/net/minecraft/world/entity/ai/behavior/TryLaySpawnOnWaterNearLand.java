package io.papermc.paper.transforms.net.minecraft.world.entity.ai.behavior;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class TryLaySpawnOnWaterNearLand implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after TryLaySpawnOnWaterNearLand/create(Block)/blockState", """
                                            // Paper start
                                            if (org.bukkit.craftbukkit.event.CraftEventFactory.callEntityChangeBlockEvent(entity, blockPos3, blockState).isCancelled()) {
                                                isPregnant.erase(); // forgot pregnant memory
                                                return true;
                                            }
                                            // Paper end
        """);
    }
}
