package org.bukkit.craftbukkit.inventory;

import net.minecraft.world.Container;
import org.bukkit.inventory.HorseInventory;
import org.bukkit.inventory.ItemStack;

public class CraftInventoryHorse extends CraftSaddledInventory implements HorseInventory {

    public CraftInventoryHorse(Container inventory) {
        super(inventory);
    }

    @Override
    public ItemStack getArmor() {
       //? if >= 1.20.4 {
       return this.getItem(1);
       //?} else {
       /*return getItem(1);
       *///?}
    }

    @Override
    public void setArmor(ItemStack stack) {
        //? if >= 1.20.4 {
        this.setItem(1, stack);
        //?} else {
        /*setItem(1, stack);
        *///?}
    }
}
