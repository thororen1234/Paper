package io.papermc.paper.transforms.net.minecraft.world.level.block.entity.vault;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class VaultBlockEntity implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before VaultBlockEntity/Server/tryInsertKey(ServerLevel, BlockPos, BlockState, VaultConfig, VaultServerData, VaultSharedData, Player, ItemStack)/use unlock", """
                                // CraftBukkit start
                                org.bukkit.event.block.BlockDispenseLootEvent vaultDispenseLootEvent = org.bukkit.craftbukkit.event.CraftEventFactory.callBlockDispenseLootEvent(level, pos, player, list);
                                if (vaultDispenseLootEvent.isCancelled()) return;
                                list = vaultDispenseLootEvent.getDispensedLoot().stream().map(org.bukkit.craftbukkit.inventory.CraftItemStack::asNMSCopy).toList();
                                // CraftBukkit end
        """);
        source.insert("before VaultBlockEntity/Server/cycleDisplayItemFromLootTable(ServerLevel, VaultState, VaultConfig, VaultSharedData, BlockPos)/use randomDisplayItemFromLootTable", """
                        // CraftBukkit start
                        org.bukkit.event.block.VaultDisplayItemEvent event = org.bukkit.craftbukkit.event.CraftEventFactory.callVaultDisplayItemEvent(level, pos, randomDisplayItemFromLootTable);
                        if (event.isCancelled()) return;
                        randomDisplayItemFromLootTable = org.bukkit.craftbukkit.inventory.CraftItemStack.asNMSCopy(event.getDisplayItem());
                        // CraftBukkit end
        """);
    }
}
