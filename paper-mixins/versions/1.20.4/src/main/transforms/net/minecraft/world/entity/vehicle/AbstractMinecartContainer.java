package io.papermc.paper.transforms.net.minecraft.world.entity.vehicle;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class AbstractMinecartContainer implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("after AbstractMinecartContainer/lootTableSeed", "before AbstractMinecartContainer/transaction", """

            // Paper start
            {
                this.lootableData = new com.destroystokyo.paper.loottable.PaperLootableInventoryData(new com.destroystokyo.paper.loottable.PaperContainerEntityLootableInventory(this));
            }
            @Override
            public Entity getEntity() {
                return this;
            }

            @Override
            public com.destroystokyo.paper.loottable.PaperLootableInventoryData getLootableData() {
                return this.lootableData;
            }
            // Paper end
            // CraftBukkit start
        """);
        source.insert("after AbstractMinecartContainer/addAdditionalSaveData(CompoundTag)/call addAdditionalSaveData", """
                this.lootableData.saveNbt(nbt); // Paper
        """);
        source.insert("after AbstractMinecartContainer/readAdditionalSaveData(CompoundTag)/call readAdditionalSaveData", """
                this.lootableData.loadNbt(nbt); // Paper
        """);
    }
}
