package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class PathfinderGoalBreed implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert(
            //? if >= 1.9.4 {
            "before PathfinderGoalBreed/i()/entityhuman",
            //?} else {
            /*"before PathfinderGoalBreed/g()/entityhuman",
            *///?}
            """
                    // CraftBukkit start - set persistence for tame animals
                    if (entityageable instanceof EntityTameableAnimal && ((EntityTameableAnimal) entityageable).isTamed()) {
                        entityageable.persistent = true;
                    }
                    // CraftBukkit end
        """);
        source.replace(
            //? if >= 1.9.4 {
            "after PathfinderGoalBreed/i()/float_literal", "before PathfinderGoalBreed/i()/random",
            //?} else {
            /*"after PathfinderGoalBreed/g()/float_literal", "before PathfinderGoalBreed/g()/random",
            *///?}
            """
                    this.a.addEntity(entityageable, org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason.BREEDING); // CraftBukkit - added SpawnReason
        """);
    }
}
