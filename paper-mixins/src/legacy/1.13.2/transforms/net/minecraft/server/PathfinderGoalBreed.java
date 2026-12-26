package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class PathfinderGoalBreed implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before PathfinderGoalBreed/g()/entityplayer", """
                    // CraftBukkit start - set persistence for tame animals
                    if (entityageable instanceof EntityTameableAnimal && ((EntityTameableAnimal) entityageable).isTamed()) {
                        entityageable.persistent = true;
                    }
                    // CraftBukkit end
        """);
        source.insert("after PathfinderGoalBreed/g()/if [2/4]", """
                    // CraftBukkit start - call EntityBreedEvent
                    int experience = this.animal.getRandom().nextInt(7) + 1;
                    org.bukkit.event.entity.EntityBreedEvent entityBreedEvent = org.bukkit.craftbukkit.event.CraftEventFactory.callEntityBreedEvent(entityageable, animal, partner, entityplayer, this.animal.breedItem, experience);
                    if (entityBreedEvent.isCancelled()) {
                        return;
                    }
                    experience = entityBreedEvent.getExperience();
                    // CraftBukkit end
        """);
        source.replace(
            //? if >= 1.14.4 {
            "after PathfinderGoalBreed/g()/float_literal", "before PathfinderGoalBreed/g()/type_cast",
            //?} else {
            /*"after PathfinderGoalBreed/g()/float_literal", "before PathfinderGoalBreed/g()/random",
            *///?}
            """
                    this.b.addEntity(entityageable, org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason.BREEDING); // CraftBukkit - added SpawnReason
        """);
        //? if >= 1.15.2 {
        source.replace("PathfinderGoalBreed/g()/plus", """
                        // CraftBukkit start - use event experience
                        if (experience > 0) {
                            this.b.addEntity(new EntityExperienceOrb(this.b, this.animal.locX(), this.animal.locY(), this.animal.locZ(), experience, org.bukkit.entity.ExperienceOrb.SpawnReason.BREED, entityplayer, entityageable)); // Paper
                        }
                        // CraftBukkit end
        """);
        //?} else if >= 1.14.4 {
        /*source.replace("PathfinderGoalBreed/g()/plus", """
                        // CraftBukkit start - use event experience
                        if (experience > 0) {
                            this.b.addEntity(new EntityExperienceOrb(this.b, this.animal.locX, this.animal.locY, this.animal.locZ, experience, org.bukkit.entity.ExperienceOrb.SpawnReason.BREED, entityplayer, entityageable)); // Paper
                        }
                        // CraftBukkit end
        """);
        *///?} else {
        /*source.replace("PathfinderGoalBreed/g()/call nextInt", """
                        // CraftBukkit start - use event experience
                        if (experience > 0) {
                            this.b.addEntity(new EntityExperienceOrb(this.b, this.animal.locX, this.animal.locY, this.animal.locZ, experience, org.bukkit.entity.ExperienceOrb.SpawnReason.BREED, entityplayer, entityageable)); // Paper
                        }
                        // CraftBukkit end
        """);
        *///?}
    }
}
