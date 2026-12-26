package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class PathfinderGoalMakeLove implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("after PathfinderGoalMakeLove/i()/float_literal", "after PathfinderGoalMakeLove/i()/call addEntity", """
                this.d.addEntity(entityvillager, org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason.BREEDING); // CraftBukkit - added SpawnReason
        """);
    }
}
