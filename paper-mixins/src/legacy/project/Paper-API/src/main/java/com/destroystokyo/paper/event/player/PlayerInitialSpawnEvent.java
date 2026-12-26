package com.destroystokyo.paper.event.player;

import org.bukkit.Location;
import org.bukkit.entity.Player;
//? if >= 1.19.4 {
import org.jetbrains.annotations.ApiStatus;
//?}
import org.jetbrains.annotations.NotNull;
import org.spigotmc.event.player.PlayerSpawnLocationEvent;

/**
 * @deprecated Use {@link PlayerSpawnLocationEvent}, Duplicate API
 */
//? if >= 1.19.4 {
@Deprecated(forRemoval = true) @ApiStatus.ScheduledForRemoval(inVersion = "1.21")
//?} else {
/*@Deprecated
*///?}
public class PlayerInitialSpawnEvent extends PlayerSpawnLocationEvent {

    public PlayerInitialSpawnEvent(@NotNull Player who, @NotNull Location spawnLocation) {
        super(who, spawnLocation);
    }
}
