package io.papermc.paper.transforms.net.minecraft.world.entity.vehicle;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ContainerEntity implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("after ContainerEntity/addChestVehicleSaveData(CompoundTag)/if [2/2]", "after ContainerEntity/addChestVehicleSaveData(CompoundTag)/call saveAllItems", "");
        source.insert("tail ContainerEntity/addChestVehicleSaveData(CompoundTag)", """
                ContainerHelper.saveAllItems(nbt, this.getItemStacks()); // Paper - always save the items, table may still remain
        """);
        source.replace("after ContainerEntity/readChestVehicleSaveData(CompoundTag)/int_literal", "before ContainerEntity/readChestVehicleSaveData(CompoundTag)/call getLong", """
                    this.setLootTable(ResourceLocation.tryParse(nbt.getString("LootTable"))); // Paper - Validate ResourceLocation
        """);
        source.replace("after ContainerEntity/readChestVehicleSaveData(CompoundTag)/call getLong", "after ContainerEntity/readChestVehicleSaveData(CompoundTag)/call loadAllItems", "");
        source.insert("tail ContainerEntity/readChestVehicleSaveData(CompoundTag)", """
                ContainerHelper.loadAllItems(nbt, this.getItemStacks()); // Paper - always load the items, table may still remain
        """);
        source.replace("after ContainerEntity/unpackChestVehicleLootTable(Player)/call getServer", "before ContainerEntity/unpackChestVehicleLootTable(Player)/lootTable", """
                if (this.getLootableData().shouldReplenish(player) && minecraftServer != null) { // Paper
        """);
        source.replace("before ContainerEntity/unpackChestVehicleLootTable(Player)/call setLootTable", "before ContainerEntity/unpackChestVehicleLootTable(Player)/builder", """
                    this.getLootableData().processRefill(player); // Paper
        """);
        source.insert("tail ContainerEntity", """
            // Paper start
            default Entity getEntity() {
                throw new UnsupportedOperationException();
            }

            default com.destroystokyo.paper.loottable.PaperLootableInventoryData getLootableData() {
                throw new UnsupportedOperationException();
            }
            // Paper end
        """);
    }
}
