package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class PathfinderGoalBreed implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before PathfinderGoalBreed/i()/entityhuman", """
                    // CraftBukkit start - set persistence for tame animals
                    if (entityageable instanceof EntityTameableAnimal && ((EntityTameableAnimal) entityageable).isTamed()) {
                        entityageable.persistent = true;
                    }
                    // CraftBukkit end
        """);
        source.replace("after PathfinderGoalBreed/i()/float_literal", "before PathfinderGoalBreed/i()/random", """
                    this.a.addEntity(entityageable, org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason.BREEDING); // CraftBukkit - added SpawnReason
        """);
    }
}
