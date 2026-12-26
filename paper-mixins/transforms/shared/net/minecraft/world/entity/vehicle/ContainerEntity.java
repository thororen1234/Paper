package io.papermc.paper.transforms.net.minecraft.world.entity.vehicle;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ContainerEntity implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before ContainerEntity/addChestVehicleSaveData(ValueOutput)/long_literal", "            this.lootableData().saveNbt(output); // Paper\n");
        source.replace("before ContainerEntity/addChestVehicleSaveData(ValueOutput)/block [4/4]", "after ContainerEntity/addChestVehicleSaveData(ValueOutput)/call saveAllItems", "");
        source.insert("tail ContainerEntity/addChestVehicleSaveData(ValueOutput)", """
                ContainerHelper.saveAllItems(output, this.getItemStacks()); // Paper - always save the items, table may still remain
        """);
        source.replace("ContainerEntity/readChestVehicleSaveData(ValueInput)/equal_to", """
                // Paper start - LootTable API
                if (this.getContainerLootTable() != null) {
                    this.lootableData().loadNbt(input);
                }
                // Paper end - LootTable API
                if (true || lootTable == null) { // Paper - always read the items, table may still remain
        """);
        source.replace("ContainerEntity/interactWithContainerVehicle(Player)/call openMenu", """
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
        source.insert("after ContainerEntity/isChestVehicleStillValid(Player)", """

            // Paper start - LootTable API
            default com.destroystokyo.paper.loottable.PaperLootableInventoryData lootableData() {
                throw new UnsupportedOperationException("Implement this method");
            }

            default com.destroystokyo.paper.loottable.PaperLootableInventory getLootableInventory() {
                return ((com.destroystokyo.paper.loottable.PaperLootableInventory) ((Entity) this).getBukkitEntity());
            }
            // Paper end - LootTable API
        """);
    }
}
