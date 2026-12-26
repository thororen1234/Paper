package com.destroystokyo.paper.loottable;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity;
import org.bukkit.Chunk;
import org.bukkit.block.Block;

public interface PaperLootableBlockInventory extends LootableBlockInventory, PaperLootableInventory {

    RandomizableContainerBlockEntity getTileEntity();

    @Override
    default LootableInventory getAPILootableInventory() {
        return this;
    }

    @Override
    default Level getNMSWorld() {
        //? if >= 1.19.4 {
        return this.getTileEntity().getLevel();
        //?} else {
        /*return getTileEntity().getLevel();
        *///?}
    }

    default Block getBlock() {
        //? if >= 1.19.4 {
        final BlockPos position = this.getTileEntity().getBlockPos();
        final Chunk bukkitChunk = this.getBukkitWorld().getChunkAt(org.bukkit.craftbukkit.block.CraftBlock.at(this.getNMSWorld(), position));
        //?} else {
        /*final BlockPos position = getTileEntity().getBlockPos();
        final Chunk bukkitChunk = getTileEntity().getLevel().getChunkAt(position).bukkitChunk;
        *///?}
        return bukkitChunk.getBlock(position.getX(), position.getY(), position.getZ());
    }

    @Override
    default PaperLootableInventoryData getLootableData() {
        //? if >= 1.19.4 {
        return this.getTileEntity().lootableData;
        //?} else {
        /*return getTileEntity().lootableData;
        *///?}
    }
}
