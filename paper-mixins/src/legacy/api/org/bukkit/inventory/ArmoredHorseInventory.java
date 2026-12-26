package org.bukkit.inventory;
//? if >= 1.13.2 {
import org.jetbrains.annotations.Nullable;
//?}

public interface ArmoredHorseInventory extends AbstractHorseInventory {

    /**
     * Gets the item in the horse's armor slot.
     *
     * @return the armor item
     */
    //? if >= 1.13.2 {
    @Nullable
    //?}
    ItemStack getArmor();

    /**
     * Sets the item in the horse's armor slot.
     *
     * @param stack the new item
     */
    //? if >= 1.13.2 {
    void setArmor(@Nullable ItemStack stack);
    //?} else {
    /*void setArmor(ItemStack stack);
    *///?}
}
