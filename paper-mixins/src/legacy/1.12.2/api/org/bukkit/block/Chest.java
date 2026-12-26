package org.bukkit.block;

//? if >= 1.13.2 {
import com.destroystokyo.paper.loottable.LootableBlockInventory;
//?}
import org.bukkit.Nameable;
//? if < 1.13.2 {
/*import com.destroystokyo.paper.loottable.LootableInventory; // Paper
*///?}
import org.bukkit.inventory.Inventory;
//? if >= 1.13.2 {
import org.bukkit.loot.Lootable;
import org.jetbrains.annotations.NotNull;
//?}

/**
 * Represents a captured state of a chest.
 */
//? if >= 1.13.2 {
public interface Chest extends Container, Nameable, LootableBlockInventory { // Paper
//?} else {
/*public interface Chest extends Container, Nameable, LootableInventory { // Paper
*///?}

    /**
     * Gets the inventory of the chest block represented by this block state.
     * <p>
     * If the chest is a double chest, it returns just the portion of the
     * inventory linked to the half of the chest corresponding to this block state.
     * <p>
     * If the block was changed to a different type in the meantime, the
     * returned inventory might no longer be valid.
     * <p>
     * If this block state is not placed this will return the captured
     * inventory snapshot instead.
     *
     * @return the inventory
     */
    //? if >= 1.13.2 {
    @NotNull
    //?}
    Inventory getBlockInventory();
}
