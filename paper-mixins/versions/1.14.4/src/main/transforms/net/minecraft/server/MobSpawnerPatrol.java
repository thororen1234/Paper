package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class MobSpawnerPatrol implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("head MobSpawnerPatrol/a(WorldServer, boolean, boolean)", """
                if (worldserver.paperConfig.disablePillagerPatrols) return 0; // Paper
        """);
        source.replace("after MobSpawnerPatrol/a(World, BlockPosition, Random, boolean)/call prepare", "after MobSpawnerPatrol/a(World, BlockPosition, Random, boolean)/call addEntity", """
                        world.addEntity(entitymonsterpatrolling, org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason.PATROL); // CraftBukkit
        """);
    }
}
