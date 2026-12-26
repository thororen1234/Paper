package org.bukkit.block;

import com.destroystokyo.paper.loottable.LootableBlockInventory;
import org.bukkit.DyeColor;
//? if < 1.14.4 {
/*import org.bukkit.Nameable;
*///?}
import org.bukkit.loot.Lootable;
import org.jetbrains.annotations.NotNull;

/**
 * Represents a captured state of a ShulkerBox.
 */
//? if >= 1.14.4 {
public interface ShulkerBox extends Container, LootableBlockInventory { // Paper
//?} else {
/*public interface ShulkerBox extends Container, Nameable, LootableBlockInventory { // Paper
*///?}

    /**
     * Get the {@link DyeColor} corresponding to this ShulkerBox
     *
     * @return the {@link DyeColor} of this ShulkerBox
     */
    @NotNull
    public DyeColor getColor();
}
