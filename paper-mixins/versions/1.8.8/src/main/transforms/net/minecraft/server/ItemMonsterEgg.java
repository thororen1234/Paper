package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ItemMonsterEgg implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("head ItemMonsterEgg/a(World, int, double, double, double)", """
                // CraftBukkit start - delegate to spawnCreature
                return spawnCreature(world, i, d0, d1, d2, org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason.SPAWNER_EGG);
            }

            public static Entity spawnCreature(World world, int i, double d0, double d1, double d2, org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason spawnReason) {
                // CraftBukkit end
        """);
        source.replace("after ItemMonsterEgg/a(World, int, double, double, double)/call E", "after ItemMonsterEgg/a(World, int, double, double, double)/call x", """
                            // CraftBukkit start - don't return an entity when CreatureSpawnEvent is canceled
                            if (!world.addEntity(entity, spawnReason)) {
                                entity = null;
                            } else {
                                entityinsentient.x();
                            }
                            // CraftBukkit end
        """);
    }
}
