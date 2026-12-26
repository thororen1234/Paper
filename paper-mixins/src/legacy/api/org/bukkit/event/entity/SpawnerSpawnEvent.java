package org.bukkit.event.entity;

import org.bukkit.block.CreatureSpawner;
import org.bukkit.entity.Entity;
//? if >= 1.13.2 {
import org.jetbrains.annotations.NotNull;
//?}

/**
 * Called when an entity is spawned into a world by a spawner.
 * <p>
 * If a Spawner Spawn event is cancelled, the entity will not spawn.
 */
public class SpawnerSpawnEvent extends EntitySpawnEvent {
    private final CreatureSpawner spawner;

    //? if >= 1.13.2 {
    public SpawnerSpawnEvent(@NotNull final Entity spawnee, @NotNull final CreatureSpawner spawner) {
    //?} else {
    /*public SpawnerSpawnEvent(final Entity spawnee, final CreatureSpawner spawner) {
    *///?}
        super(spawnee);
        this.spawner = spawner;
    }

    //? if >= 1.13.2 {
    @NotNull
    //?}
    public CreatureSpawner getSpawner() {
        return spawner;
    }
}
