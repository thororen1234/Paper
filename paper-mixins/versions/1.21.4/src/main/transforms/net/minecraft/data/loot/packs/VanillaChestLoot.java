package io.papermc.paper.transforms.net.minecraft.data.loot.packs;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class VanillaChestLoot implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before VanillaChestLoot/generate(BiConsumer<ResourceKey<LootTable>, LootTable.Builder>)/call setDamage [6/12]", "after VanillaChestLoot/generate(BiConsumer<ResourceKey<LootTable>, LootTable.Builder>)/call apply [250/307]", "");
    }
}
