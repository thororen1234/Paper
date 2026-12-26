package io.papermc.paper.transforms.net.minecraft.world.entity.vehicle;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ContainerEntity implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after ContainerEntity/addChestVehicleSaveData(CompoundTag, HolderLookup.Provider)/call toString", """
                    this.lootableData().saveNbt(nbt); // Paper
        """);
        source.replace("after ContainerEntity/addChestVehicleSaveData(CompoundTag, HolderLookup.Provider)/if [2/2]", "after ContainerEntity/addChestVehicleSaveData(CompoundTag, HolderLookup.Provider)/call saveAllItems", "");
        source.insert("tail ContainerEntity/addChestVehicleSaveData(CompoundTag, HolderLookup.Provider)", """
                ContainerHelper.saveAllItems(nbt, this.getItemStacks(), registriesLookup); // Paper - always save the items, table may still remain
        """);
        source.replace(
            //? if >= 1.21.1 {
            "after ContainerEntity/readChestVehicleSaveData(CompoundTag, HolderLookup.Provider)/int_literal", "after ContainerEntity/readChestVehicleSaveData(CompoundTag, HolderLookup.Provider)/call parse",
            //?} else {
            /*"after ContainerEntity/readChestVehicleSaveData(CompoundTag, HolderLookup.Provider)/int_literal", "after ContainerEntity/readChestVehicleSaveData(CompoundTag, HolderLookup.Provider)/call create",
            *///?}
            """
                    this.setLootTable(net.minecraft.Optionull.map(ResourceLocation.tryParse(nbt.getString("LootTable")), rl -> ResourceKey.create(Registries.LOOT_TABLE, rl))); // Paper - Validate ResourceLocation
                    // Paper start - LootTable API
                    if (this.getLootTable() != null) {
                        this.lootableData().loadNbt(nbt);
                    }
                    // Paper end - LootTable API
        """);
        source.replace("after ContainerEntity/readChestVehicleSaveData(CompoundTag, HolderLookup.Provider)/call getLong", "after ContainerEntity/readChestVehicleSaveData(CompoundTag, HolderLookup.Provider)/call loadAllItems", "");
        source.insert("tail ContainerEntity/readChestVehicleSaveData(CompoundTag, HolderLookup.Provider)", """
                ContainerHelper.loadAllItems(nbt, this.getItemStacks(), registriesLookup); // Paper - always save the items, table may still remain
        """);
        //? if >= 1.21.1 {
        source.replace("head ContainerEntity/interactWithContainerVehicle(Player)", "before ContainerEntity/interactWithContainerVehicle(Player)/return", """
                // Paper start - Fix InventoryOpenEvent cancellation
                if (player.openMenu(this).isEmpty()) {
                    return InteractionResult.PASS;
                }
                // Paper end - Fix InventoryOpenEvent cancellation
        """);
        //?}
        source.replace("after ContainerEntity/unpackChestVehicleLootTable(Player)/call getServer", "before ContainerEntity/unpackChestVehicleLootTable(Player)/lootTable", """
                if (minecraftServer != null && this.lootableData().shouldReplenish(this, com.destroystokyo.paper.loottable.PaperLootableInventoryData.ENTITY, player)) { // Paper - LootTable API
        """);
        source.replace("before ContainerEntity/unpackChestVehicleLootTable(Player)/call setLootTable", "before ContainerEntity/unpackChestVehicleLootTable(Player)/builder", """
                    // Paper start - LootTable API
                    if (this.lootableData().shouldClearLootTable(this, com.destroystokyo.paper.loottable.PaperLootableInventoryData.ENTITY, player)) {
                        this.setLootTable(null);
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
