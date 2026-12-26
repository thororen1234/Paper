package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class PathfinderGoalMakeLove implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after PathfinderGoalMakeLove/i()/entityvillager", """
                // CraftBukkit start - call EntityBreedEvent
                if (org.bukkit.craftbukkit.event.CraftEventFactory.callEntityBreedEvent(entityvillager, this.a, this.b, null, null, 0).isCancelled()) {
                    return;
                }
                // CraftBukkit end
        """);
        source.replace("after PathfinderGoalMakeLove/i()/float_literal", "before PathfinderGoalMakeLove/i()/type_cast", """
                this.c.addEntity(entityvillager, org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason.BREEDING); // CraftBukkit - added SpawnReason
        """);
    }
}
