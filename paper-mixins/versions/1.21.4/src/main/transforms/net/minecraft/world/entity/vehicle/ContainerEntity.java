package io.papermc.paper.transforms.net.minecraft.world.entity.vehicle;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ContainerEntity implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before ContainerEntity/addChestVehicleSaveData(CompoundTag, HolderLookup.Provider)/long_literal", """
                    this.lootableData().saveNbt(tag); // Paper
        """);
        source.replace("tail ContainerEntity/addChestVehicleSaveData(CompoundTag, HolderLookup.Provider)/block [2/4]", "after ContainerEntity/addChestVehicleSaveData(CompoundTag, HolderLookup.Provider)/call saveAllItems", "");
        source.insert("tail ContainerEntity/addChestVehicleSaveData(CompoundTag, HolderLookup.Provider)", """
                ContainerHelper.saveAllItems(tag, this.getItemStacks(), levelRegistry); // Paper - always save the items, table may still remain
        """);
        source.replace("ContainerEntity/readChestVehicleSaveData(CompoundTag, HolderLookup.Provider)/call parse", """
                    this.setContainerLootTable(net.minecraft.Optionull.map(ResourceLocation.tryParse(tag.getString("LootTable")), rl -> ResourceKey.create(Registries.LOOT_TABLE, rl))); // Paper - Validate ResourceLocation
                    // Paper start - LootTable API
                    if (this.getContainerLootTable() != null) {
                        this.lootableData().loadNbt(tag);
                    }
                    // Paper end - LootTable API
        """);
        source.replace("after ContainerEntity/readChestVehicleSaveData(CompoundTag, HolderLookup.Provider)/call getLong", "after ContainerEntity/readChestVehicleSaveData(CompoundTag, HolderLookup.Provider)/call loadAllItems", "");
        source.insert("tail ContainerEntity/readChestVehicleSaveData(CompoundTag, HolderLookup.Provider)", """
                ContainerHelper.loadAllItems(tag, this.getItemStacks(), levelRegistry); // Paper - always read the items, table may still remain
        """);
        source.replace("head ContainerEntity/interactWithContainerVehicle(Player)", "after ContainerEntity/interactWithContainerVehicle(Player)/use this", """
                // Paper start - Fix InventoryOpenEvent cancellation
                if (player.openMenu(this).isEmpty()) {
                    return InteractionResult.PASS;
                }
                // Paper end - Fix InventoryOpenEvent cancellation
        """);
        source.replace("ContainerEntity/unpackChestVehicleLootTable(Player)/conditional_and", """
                if (server != null && this.lootableData().shouldReplenish(this, com.destroystokyo.paper.loottable.PaperLootableInventoryData.ENTITY, player)) { // Paper - LootTable API
        """);
        source.replace("ContainerEntity/unpackChestVehicleLootTable(Player)/call setContainerLootTable", """
                    // Paper start - LootTable API
                    if (this.lootableData().shouldClearLootTable(this, com.destroystokyo.paper.loottable.PaperLootableInventoryData.ENTITY, player)) {
                        this.setContainerLootTable(null);
                    }
                    // Paper end - LootTable API
        """);
        source.insert("tail ContainerEntity", """

            // Paper start - LootTable API
            default com.destroystokyo.paper.loottable.PaperLootableInventoryData lootableData() {
                throw new UnsupportedOperationException("Implement this method");
            }

            default com.destroystokyo.paper.loottable.PaperLootableInventory getLootableInventory() {
                return ((com.destroystokyo.paper.loottable.PaperLootableInventory) ((net.minecraft.world.entity.Entity) this).getBukkitEntity());
            }
            // Paper end - LootTable API
        """);
    }
}
