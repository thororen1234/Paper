package org.bukkit.block;

//? if >= 1.11.2 {
import org.bukkit.Nameable;
//?}
import com.destroystokyo.paper.loottable.LootableInventory; // Paper
import org.bukkit.inventory.InventoryHolder;

/**
 * Represents a hopper.
 */
//? if >= 1.11.2 {
public interface Hopper extends BlockState, InventoryHolder, Lockable, Nameable, LootableInventory { // Paper
//?} else if >= 1.10.2 {
/*public interface Hopper extends BlockState, InventoryHolder, Lockable, LootableInventory { // Paper
*///?} else {
/*public interface Hopper extends BlockState, InventoryHolder, LootableInventory { // Paper
*///?}

}
