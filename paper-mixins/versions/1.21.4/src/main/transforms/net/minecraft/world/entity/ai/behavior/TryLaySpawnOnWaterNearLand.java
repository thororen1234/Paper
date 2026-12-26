package io.papermc.paper.transforms.net.minecraft.world.entity.ai.behavior;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class TryLaySpawnOnWaterNearLand implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before TryLaySpawnOnWaterNearLand/create(Block)/int_literal", """
                                                // CraftBukkit start
                                                if (!org.bukkit.craftbukkit.event.CraftEventFactory.callEntityChangeBlockEvent(entity, blockPos2, blockState)) {
                                                    isPregnant.erase();
                                                    return true;
                                                }
                                                // CraftBukkit end
        """);
    }
}
