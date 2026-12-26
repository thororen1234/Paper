package io.papermc.paper.transforms.net.minecraft.world.entity.vehicle;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class AbstractMinecartContainer implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace(
            //? if >= 1.21.3 {
            "after AbstractMinecartContainer/lootTableSeed", "before AbstractMinecartContainer/use List",
            //?} else {
            /*"after AbstractMinecartContainer/lootTableSeed", "before AbstractMinecartContainer/transaction",
            *///?}
            """

            // Paper start - LootTable API
            final com.destroystokyo.paper.loottable.PaperLootableInventoryData lootableData = new com.destroystokyo.paper.loottable.PaperLootableInventoryData();

            @Override
            public com.destroystokyo.paper.loottable.PaperLootableInventoryData lootableData() {
                return this.lootableData;
            }
            // Paper end - LootTable API
            // CraftBukkit start
        """);
    }
}
