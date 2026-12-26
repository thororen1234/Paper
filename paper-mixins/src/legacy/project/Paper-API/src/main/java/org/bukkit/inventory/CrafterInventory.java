package org.bukkit.inventory;

import org.bukkit.MinecraftExperimental;
//? if >= 1.20.6 {
import org.bukkit.MinecraftExperimental.Requires;
//?}
import org.jetbrains.annotations.ApiStatus;

/**
 * Interface to the inventory of a Crafter.
 */
@ApiStatus.Experimental
//? if >= 1.20.6 {
@MinecraftExperimental(Requires.UPDATE_1_21)
//?} else {
/*@MinecraftExperimental
*///?}
public interface CrafterInventory extends Inventory { }
