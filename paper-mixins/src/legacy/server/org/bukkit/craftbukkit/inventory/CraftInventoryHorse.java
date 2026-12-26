package org.bukkit.craftbukkit.inventory;

//? if >= 1.16.5 {
import net.minecraft.world.IInventory;
//?} else {
/*import net.minecraft.server.IInventory;
*///?}
import org.bukkit.inventory.HorseInventory;
import org.bukkit.inventory.ItemStack;

public class CraftInventoryHorse extends CraftSaddledInventory implements HorseInventory {

    public CraftInventoryHorse(IInventory inventory) {
        super(inventory);
    }

    //? if >= 1.14.4 {
    @Override
    //?}
    public ItemStack getArmor() {
       return getItem(1);
    }

    //? if >= 1.14.4 {
    @Override
    //?}
    public void setArmor(ItemStack stack) {
        setItem(1, stack);
    }
}
