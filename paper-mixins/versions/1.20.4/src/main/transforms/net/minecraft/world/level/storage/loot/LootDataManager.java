package io.papermc.paper.transforms.net.minecraft.world.level.storage.loot;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class LootDataManager implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("after LootDataManager/apply(Map<LootDataType<?>, Map<ResourceLocation, ?>>)/key", "after LootDataManager/apply(Map<LootDataType<?>, Map<ResourceLocation, ?>>)/table", """
                    if (lootTable instanceof LootTable table) { // Paper - Use correct variable for initializing CraftLootTable
        """);
    }
}
