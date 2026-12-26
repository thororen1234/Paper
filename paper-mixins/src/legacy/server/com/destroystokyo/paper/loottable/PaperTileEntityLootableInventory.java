package com.destroystokyo.paper.loottable;

import net.minecraft.server.MCUtil;
//? if >= 1.16.5 {
import net.minecraft.world.level.World;
import net.minecraft.world.level.block.entity.TileEntityLootable;
//?} else {
/*import net.minecraft.server.MinecraftKey;
import net.minecraft.server.TileEntityLootable;
import net.minecraft.server.World;
*///?}
import org.bukkit.Bukkit;
import org.bukkit.craftbukkit.util.CraftNamespacedKey;

public class PaperTileEntityLootableInventory implements PaperLootableBlockInventory {
    private TileEntityLootable tileEntityLootable;

    public PaperTileEntityLootableInventory(TileEntityLootable tileEntityLootable) {
        this.tileEntityLootable = tileEntityLootable;
    }

    @Override
    public org.bukkit.loot.LootTable getLootTable() {
        //? if >= 1.16.5 {
        return tileEntityLootable.lootTable != null ? Bukkit.getLootTable(CraftNamespacedKey.fromMinecraft(tileEntityLootable.lootTable)) : null;
        //?} else {
        /*return tileEntityLootable.getLootTableKey() != null ? Bukkit.getLootTable(CraftNamespacedKey.fromMinecraft(tileEntityLootable.getLootTableKey())) : null;
        *///?}
    }

    @Override
    public void setLootTable(org.bukkit.loot.LootTable table, long seed) {
        setLootTable(table);
        setSeed(seed);
    }

    @Override
    public void setLootTable(org.bukkit.loot.LootTable table) {
        //? if >= 1.16.5 {
        tileEntityLootable.lootTable = (table == null) ? null : CraftNamespacedKey.toMinecraft(table.getKey());
        //?} else {
        /*MinecraftKey newKey = (table == null) ? null : CraftNamespacedKey.toMinecraft(table.getKey());
        tileEntityLootable.setLootTable(newKey);
        *///?}
    }

    @Override
    public void setSeed(long seed) {
        //? if >= 1.16.5 {
        tileEntityLootable.lootTableSeed = seed;
        //?} else {
        /*tileEntityLootable.setSeed(seed);
        *///?}
    }

    @Override
    public long getSeed() {
        //? if >= 1.16.5 {
        return tileEntityLootable.lootTableSeed;
        //?} else {
        /*return tileEntityLootable.getSeed();
        *///?}
    }

    @Override
    public PaperLootableInventoryData getLootableData() {
        return tileEntityLootable.lootableData;
    }

    @Override
    public TileEntityLootable getTileEntity() {
        return tileEntityLootable;
    }

    @Override
    public LootableInventory getAPILootableInventory() {
        World world = tileEntityLootable.getWorld();
        if (world == null) {
            return null;
        }
        return (LootableInventory) getBukkitWorld().getBlockAt(MCUtil.toLocation(world, tileEntityLootable.getPosition())).getState();
    }

    @Override
    public World getNMSWorld() {
        return tileEntityLootable.getWorld();
    }
}
