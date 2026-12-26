package org.bukkit.craftbukkit.inventory;

import net.minecraft.world.Container;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.LlamaInventory;

public class CraftInventoryLlama extends CraftInventoryAbstractHorse implements LlamaInventory {

    public CraftInventoryLlama(Container inventory) {
        super(inventory);
    }

    @Override
    public ItemStack getDecor() {
        //? if >= 1.20.4 {
        return this.getItem(1);
        //?} else {
        /*return getItem(1);
        *///?}
    }

    @Override
    public void setDecor(ItemStack stack) {
        //? if >= 1.20.4 {
        this.setItem(1, stack);
        //?} else {
        /*setItem(1, stack);
        *///?}
    }
}
