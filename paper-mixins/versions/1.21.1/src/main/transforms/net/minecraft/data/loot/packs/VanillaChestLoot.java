package io.papermc.paper.transforms.net.minecraft.data.loot.packs;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class VanillaChestLoot implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("after VanillaChestLoot/generate(BiConsumer<ResourceKey<LootTable>, LootTable.Builder>)/call exactly [34/52]", "after VanillaChestLoot/generate(BiConsumer<ResourceKey<LootTable>, LootTable.Builder>)/call apply [250/307]", "");
    }
}
