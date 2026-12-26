package org.bukkit.craftbukkit.entity;

//? if >= 1.13.2 {
import com.destroystokyo.paper.loottable.PaperLootableEntityInventory; // Paper
//?} else {
/*import com.destroystokyo.paper.loottable.CraftLootableEntityInventory; // Paper
*///?}
import net.minecraft.server.EntityMinecartHopper;
import org.bukkit.craftbukkit.CraftServer;
import org.bukkit.craftbukkit.inventory.CraftInventory;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.minecart.HopperMinecart;
import org.bukkit.inventory.Inventory;

//? if >= 1.13.2 {
public final class CraftMinecartHopper extends CraftMinecartContainer implements HopperMinecart, PaperLootableEntityInventory { // Paper
//?} else {
/*final class CraftMinecartHopper extends CraftMinecart implements HopperMinecart, CraftLootableEntityInventory { // Paper
*///?}
    private final CraftInventory inventory;

    //? if >= 1.13.2 {
    public CraftMinecartHopper(CraftServer server, EntityMinecartHopper entity) {
    //?} else {
    /*CraftMinecartHopper(CraftServer server, EntityMinecartHopper entity) {
    *///?}
        super(server, entity);
        inventory = new CraftInventory(entity);
    }

    @Override
    public String toString() {
        return "CraftMinecartHopper{" + "inventory=" + inventory + '}';
    }

    //? if >= 1.14.4 {
    @Override
    //?}
    public EntityType getType() {
        return EntityType.MINECART_HOPPER;
    }

    //? if >= 1.14.4 {
    @Override
    //?}
    public Inventory getInventory() {
        return inventory;
    }

    @Override
    public boolean isEnabled() {
        return ((EntityMinecartHopper) getHandle()).isEnabled();
    }

    @Override
    public void setEnabled(boolean enabled) {
        ((EntityMinecartHopper) getHandle()).setEnabled(enabled);
    }
}
