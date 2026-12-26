package io.papermc.paper.transforms.net.minecraft.world.entity.vehicle;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ContainerEntity implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("after ContainerEntity/addChestVehicleSaveData(CompoundTag)/if [2/2]", "before ContainerEntity/addChestVehicleSaveData(CompoundTag)/call saveAllItems", """
                } else if (true) { // Paper - always load the items, table may still remain
        """);
        source.replace("after ContainerEntity/readChestVehicleSaveData(CompoundTag)/call getLong", "before ContainerEntity/readChestVehicleSaveData(CompoundTag)/call loadAllItems", """
                } else if (true) { // Paper - always load the items, table may still remain
        """);
        source.replace("after ContainerEntity/unpackChestVehicleLootTable(Player)/call getServer", "before ContainerEntity/unpackChestVehicleLootTable(Player)/call get", """
                if (this.getLootableData().shouldReplenish(player) && minecraftServer != null) { // Paper
        """);
        source.replace("before ContainerEntity/unpackChestVehicleLootTable(Player)/call setLootTable", "before ContainerEntity/unpackChestVehicleLootTable(Player)/builder", """
                    // this.setLootTable((ResourceLocation)null); // Paper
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
