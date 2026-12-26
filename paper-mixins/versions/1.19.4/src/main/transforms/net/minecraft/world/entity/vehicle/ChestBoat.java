package io.papermc.paper.transforms.net.minecraft.world.entity.vehicle;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ChestBoat implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after ChestBoat/addAdditionalSaveData(CompoundTag)/call addAdditionalSaveData", """
                this.lootableData.saveNbt(nbt); // Paper
        """);
        source.insert("after ChestBoat/readAdditionalSaveData(CompoundTag)/call readAdditionalSaveData", """
                this.lootableData.loadNbt(nbt); // Paper
        """);
        source.replace("after ChestBoat/stopOpen(Player)", "before ChestBoat/transaction", """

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
    }
}
