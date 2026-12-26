package org.bukkit.block;

//? if >= 1.13.2 {
import com.destroystokyo.paper.loottable.LootableBlockInventory;
//?}
import org.bukkit.Nameable;
//? if >= 1.13.2 {
import org.bukkit.loot.Lootable;
//?} else {
/*import com.destroystokyo.paper.loottable.LootableInventory; // Paper
*///?}
import org.bukkit.projectiles.BlockProjectileSource;
//? if >= 1.13.2 {
import org.jetbrains.annotations.Nullable;
//?}

/**
 * Represents a captured state of a dispenser.
 */
//? if >= 1.13.2 {
public interface Dispenser extends Container, Nameable, LootableBlockInventory { // Paper
//?} else {
/*public interface Dispenser extends Container, Nameable, LootableInventory { // Paper
*///?}

    /**
     * Gets the BlockProjectileSource object for the dispenser.
     * <p>
     * If the block represented by this state is no longer a dispenser, this
     * will return null.
     *
     * @return a BlockProjectileSource if valid, otherwise null
     * @throws IllegalStateException if this block state is not placed
     */
    //? if >= 1.13.2 {
    @Nullable
    //?}
    public BlockProjectileSource getBlockProjectileSource();

    /**
     * Attempts to dispense the contents of the dispenser.
     * <p>
     * If the block represented by this state is no longer a dispenser, this
     * will return false.
     *
     * @return true if successful, otherwise false
     * @throws IllegalStateException if this block state is not placed
     */
    public boolean dispense();
}
