package org.bukkit.craftbukkit.entity;

//? if >= 1.13.2 {
import com.destroystokyo.paper.loottable.PaperLootableEntityInventory; // Paper
//?} else {
/*import com.destroystokyo.paper.loottable.CraftLootableEntityInventory; // Paper
*///?}
import net.minecraft.server.EntityMinecartChest;
import org.bukkit.craftbukkit.CraftServer;
import org.bukkit.craftbukkit.inventory.CraftInventory;
import org.bukkit.entity.EntityType;
//? if >= 1.11.2 {
import org.bukkit.entity.minecart.StorageMinecart;
//?} else {
/*import org.bukkit.entity.StorageMinecart;
*///?}
import org.bukkit.inventory.Inventory;

@SuppressWarnings("deprecation")
//? if >= 1.13.2 {
public class CraftMinecartChest extends CraftMinecartContainer implements StorageMinecart, PaperLootableEntityInventory { // Paper
//?} else {
/*public class CraftMinecartChest extends CraftMinecart implements StorageMinecart, CraftLootableEntityInventory { // Paper
*///?}
    private final CraftInventory inventory;

    public CraftMinecartChest(CraftServer server, EntityMinecartChest entity) {
        super(server, entity);
        inventory = new CraftInventory(entity);
    }

    //? if >= 1.14.4 {
    @Override
    //?}
    public Inventory getInventory() {
        return inventory;
    }

    @Override
    public String toString() {
        return "CraftMinecartChest{" + "inventory=" + inventory + '}';
    }

    //? if >= 1.14.4 {
    @Override
    //?}
    public EntityType getType() {
        return EntityType.MINECART_CHEST;
    }
}
