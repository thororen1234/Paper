package com.destroystokyo.paper.loottable;

//? if >= 1.16.5 {
import net.minecraft.world.level.World;
//?} else {
/*import net.minecraft.server.World;
*///?}
import org.bukkit.entity.Entity;

public interface PaperLootableEntityInventory extends LootableEntityInventory, PaperLootableInventory {

    //? if >= 1.16.5 {
    net.minecraft.world.entity.Entity getHandle();
    //?} else {
    /*net.minecraft.server.Entity getHandle();
    *///?}

    @Override
    default LootableInventory getAPILootableInventory() {
        return this;
    }

    default Entity getEntity() {
        return getHandle().getBukkitEntity();
    }

    @Override
    default World getNMSWorld() {
        return getHandle().getWorld();
    }

    @Override
    default PaperLootableInventoryData getLootableData() {
        return getHandle().lootableData;
    }
}
