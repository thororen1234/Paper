package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class PathfinderGoalMakeLove implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after PathfinderGoalMakeLove/i()/call b", """
                // CraftBukkit start - call EntityBreedEvent
                if (org.bukkit.craftbukkit.event.CraftEventFactory.callEntityBreedEvent(entityvillager, this.b, this.c, null, null, 0).isCancelled()) {
                    return;
                }
                // CraftBukkit end
        """);
        source.replace("after PathfinderGoalMakeLove/i()/float_literal", "after PathfinderGoalMakeLove/i()/call addEntity", """
                this.d.addEntity(entityvillager, org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason.BREEDING); // CraftBukkit - added SpawnReason
        """);
    }
}
