package org.bukkit.block;

//? if >= 1.11.2 {
import org.bukkit.Nameable;
//?}
import com.destroystokyo.paper.loottable.LootableInventory; // Paper
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;

/**
 * Represents a chest.
 */
//? if >= 1.11.2 {
public interface Chest extends BlockState, InventoryHolder, Lockable, Nameable, LootableInventory { // Paper
//?} else if >= 1.10.2 {
/*public interface Chest extends BlockState, InventoryHolder, Lockable, LootableInventory { // Paper
*///?} else {
/*public interface Chest extends BlockState, InventoryHolder, LootableInventory { // Paper
*///?}

    /**
     * Returns the chest's inventory. If this is a double chest, it returns
     * just the portion of the inventory linked to this half of the chest.
     *
     * @return The inventory.
     */
    Inventory getBlockInventory();
}
