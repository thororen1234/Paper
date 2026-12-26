package com.destroystokyo.paper.event.inventory;

import org.bukkit.Warning;
import org.bukkit.inventory.GrindstoneInventory;
import org.bukkit.inventory.InventoryView;
import org.bukkit.inventory.ItemStack;
//? if >= 1.20.4 {
import org.jetbrains.annotations.ApiStatus;
//?}
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

//? if >= 1.20.4 {
/**
 * Called when an item is put in a slot for grinding in a Grindstone
 *
 * @deprecated use {@link org.bukkit.event.inventory.PrepareGrindstoneEvent}
 */
@Deprecated
//?} else {
/*/^*
 * Called when an item is put in a slot for grinding in a Grindstone
 * @deprecated use {@link org.bukkit.event.inventory.PrepareGrindstoneEvent}
 ^/
@Deprecated
*///?}
//? if >= 1.20.4 {
@Warning
//?} else {
/*@Warning(false)
*///?}
public class PrepareGrindstoneEvent extends PrepareResultEvent {

    //? if >= 1.20.4 {
    @ApiStatus.Internal
    //?}
    public PrepareGrindstoneEvent(@NotNull InventoryView inventory, @Nullable ItemStack result) {
        super(inventory, result);
    }

    @NotNull
    @Override
    public GrindstoneInventory getInventory() {
        return (GrindstoneInventory) super.getInventory();
    }

}
