package org.bukkit.entity;

import org.bukkit.MinecraftExperimental;
//? if >= 1.20.6 {
import org.bukkit.MinecraftExperimental.Requires;
//?}
import org.jetbrains.annotations.ApiStatus;

/**
 * Represents a Breeze. Whoosh!
 */
//? if >= 1.20.6 {
@MinecraftExperimental(Requires.UPDATE_1_21)
//?} else {
/*@MinecraftExperimental
*///?}
@ApiStatus.Experimental
public interface Breeze extends Monster {
}
