package org.bukkit.block;

import org.bukkit.MinecraftExperimental;
//? if >= 1.20.6 {
import org.bukkit.MinecraftExperimental.Requires;
//?}
import org.jetbrains.annotations.ApiStatus;

/**
 * Represents a captured state of a trial spawner.
 */
//? if >= 1.20.6 {
@MinecraftExperimental(Requires.UPDATE_1_21)
//?} else {
/*@MinecraftExperimental
*///?}
@ApiStatus.Experimental
public interface TrialSpawner extends TileState {
}
