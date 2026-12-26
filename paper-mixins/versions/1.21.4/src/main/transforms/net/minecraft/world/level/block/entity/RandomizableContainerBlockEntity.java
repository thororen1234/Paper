package io.papermc.paper.transforms.net.minecraft.world.level.block.entity;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class RandomizableContainerBlockEntity implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("head RandomizableContainerBlockEntity/getItem(int)/block", "after RandomizableContainerBlockEntity/getItem(int)/use this", """
                if (index == 0) this.unpackLootTable(null); // Paper - Perf: Optimize Hoppers
        """);
        source.insert("tail RandomizableContainerBlockEntity", """

            // Paper start - LootTable API
            final com.destroystokyo.paper.loottable.PaperLootableInventoryData lootableData = new com.destroystokyo.paper.loottable.PaperLootableInventoryData(); // Paper

            @Override
            public com.destroystokyo.paper.loottable.PaperLootableInventoryData lootableData() {
                return this.lootableData;
            }
            // Paper end - LootTable API
        """);
    }
}
