package io.papermc.paper.transforms.net.minecraft.world.entity.ai.behavior;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class TryLaySpawnOnFluidNearLand implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before TryLaySpawnOnFluidNearLand/create(Block)/call setBlockAndUpdate", """
                                                // CraftBukkit start
                                                if (!org.bukkit.craftbukkit.event.CraftEventFactory.callEntityChangeBlockEvent(body, spawnPos, newState)) {
                                                    pregnant.erase();
                                                    return true;
                                                }
                                                // CraftBukkit end
        """);
    }
}
