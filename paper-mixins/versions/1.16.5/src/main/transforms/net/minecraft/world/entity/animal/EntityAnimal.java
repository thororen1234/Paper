package io.papermc.paper.transforms.net.minecraft.world.entity.animal;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntityAnimal implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before EntityAnimal", """
        // CraftBukkit start
        import net.minecraft.world.entity.EntityTameableAnimal;
        import org.bukkit.craftbukkit.event.CraftEventFactory;
        import org.bukkit.event.entity.EntityEnterLoveModeEvent;
        // CraftBukkit end

        """);
        source.insert("after EntityAnimal/breedCause", """
            public ItemStack breedItem; // CraftBukkit - Add breedItem variable
        """);
        source.insert("before EntityAnimal/damageEntity(DamageSource, float)", """
            /* CraftBukkit start
            // Function disabled as it has no special function anymore after
            // setSitting is disabled.
        """);
        source.insert("after EntityAnimal/damageEntity(DamageSource, float)", """
            // CraftBukkit end */
        """);
        source.replace("head EntityAnimal/g(EntityHuman)", "before EntityAnimal/g(EntityHuman)/if", """
                // CraftBukkit start
                EntityEnterLoveModeEvent entityEnterLoveModeEvent = CraftEventFactory.callEntityEnterLoveModeEvent(entityhuman, this, 600);
                if (entityEnterLoveModeEvent.isCancelled()) {
                    return;
                }
                this.loveTicks = entityEnterLoveModeEvent.getTicksInLove();
                // CraftBukkit end
        """);
        source.insert("after EntityAnimal/g(EntityHuman)/if", """
                this.breedItem = entityhuman.inventory.getItemInHand(); // CraftBukkit
        """);
        source.insert("before EntityAnimal/a(WorldServer, EntityAnimal)/entityplayer", """
                    // CraftBukkit start - set persistence for tame animals
                    if (entityageable instanceof EntityTameableAnimal && ((EntityTameableAnimal) entityageable).isTamed()) {
                        entityageable.persistent = true;
                    }
                    // CraftBukkit end
        """);
        source.insert("after EntityAnimal/a(WorldServer, EntityAnimal)/if [2/4]", """
                    // CraftBukkit start - call EntityBreedEvent
                    entityageable.setBaby(true);
                    entityageable.setPositionRotation(this.locX(), this.locY(), this.locZ(), 0.0F, 0.0F);
                    int experience = this.getRandom().nextInt(7) + 1;
                    org.bukkit.event.entity.EntityBreedEvent entityBreedEvent = org.bukkit.craftbukkit.event.CraftEventFactory.callEntityBreedEvent(entityageable, this, entityanimal, entityplayer, this.breedItem, experience);
                    if (entityBreedEvent.isCancelled()) {
                        return;
                    }
                    experience = entityBreedEvent.getExperience();
                    // CraftBukkit end
        """);
        source.replace("before EntityAnimal/a(WorldServer, EntityAnimal)/call setBaby", "before EntityAnimal/a(WorldServer, EntityAnimal)/type_cast", """
                    worldserver.addAllEntities(entityageable, org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason.BREEDING); // CraftBukkit - added SpawnReason
        """);
        source.replace("EntityAnimal/a(WorldServer, EntityAnimal)/plus", """
                        // CraftBukkit start - use event experience
                        if (experience > 0) {
                            worldserver.addEntity(new EntityExperienceOrb(worldserver, this.locX(), this.locY(), this.locZ(), experience, org.bukkit.entity.ExperienceOrb.SpawnReason.BREED, entityplayer, entityageable)); // Paper
                        }
                        // CraftBukkit end
        """);
    }
}
