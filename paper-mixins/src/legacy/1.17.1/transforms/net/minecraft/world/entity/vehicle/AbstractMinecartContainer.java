package io.papermc.paper.transforms.net.minecraft.world.entity.vehicle;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class AbstractMinecartContainer implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before AbstractMinecartContainer/transaction", """
            { this.lootableData = new com.destroystokyo.paper.loottable.PaperLootableInventoryData(new com.destroystokyo.paper.loottable.PaperMinecartLootableInventory(this)); } // Paper
        """);
        source.insert("before AbstractMinecartContainer/addAdditionalSaveData(CompoundTag)/null_literal", """
                this.lootableData.saveNbt(nbt); // Paper
        """);
        source.replace("after AbstractMinecartContainer/addAdditionalSaveData(CompoundTag)/if [2/2]", "before AbstractMinecartContainer/addAdditionalSaveData(CompoundTag)/call saveAllItems", """
                } if (true) { // Paper - Always save the items, Table may stick around
        """);
        source.insert("before AbstractMinecartContainer/readAdditionalSaveData(CompoundTag)/call withSize", """
                this.lootableData.loadNbt(nbt); // Paper
        """);
        source.replace("after AbstractMinecartContainer/readAdditionalSaveData(CompoundTag)/call getLong", "before AbstractMinecartContainer/readAdditionalSaveData(CompoundTag)/call loadAllItems", """
                } if (true) { // Paper - always load the items, table may still remain
        """);
        source.replace("head AbstractMinecartContainer/unpackLootTable(Player)", "before AbstractMinecartContainer/unpackLootTable(Player)/call get", """
                if (this.lootableData.shouldReplenish(player) && this.level.getServer() != null) { // Paper
        """);
        source.replace("AbstractMinecartContainer/unpackLootTable(Player)/assignment", """
                    //this.lootTable = null; // Paper
                    this.lootableData.processRefill(player); // Paper
        """);
    }
}
