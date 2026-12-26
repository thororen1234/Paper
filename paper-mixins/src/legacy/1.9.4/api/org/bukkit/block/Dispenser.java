package org.bukkit.block;

//? if >= 1.11.2 {
import org.bukkit.Nameable;
//?}
import com.destroystokyo.paper.loottable.LootableInventory; // Paper
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.projectiles.BlockProjectileSource;

/**
 * Represents a dispenser.
 */
//? if >= 1.11.2 {
public interface Dispenser extends BlockState, InventoryHolder, Lockable, Nameable, LootableInventory { // Paper
//?} else if >= 1.10.2 {
/*public interface Dispenser extends BlockState, InventoryHolder, Lockable, LootableInventory { // Paper
*///?} else {
/*public interface Dispenser extends BlockState, InventoryHolder, LootableInventory { // Paper
*///?}

    /**
     * Gets the BlockProjectileSource object for this dispenser.
     * <p>
     * If the block is no longer a dispenser, this will return null.
     *
     * @return a BlockProjectileSource if valid, otherwise null
     */
    public BlockProjectileSource getBlockProjectileSource();

    /**
     * Attempts to dispense the contents of this block.
     * <p>
     * If the block is no longer a dispenser, this will return false.
     *
     * @return true if successful, otherwise false
     */
    public boolean dispense();
}
