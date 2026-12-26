package io.papermc.paper.transforms.net.minecraft.world.level.storage.loot;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class LootTable implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("head LootTable/createStackSplitter(ServerLevel, Consumer<ItemStack>)", """
                boolean skipSplitter = world != null && !world.paperConfig().fixes.splitOverstackedLoot; // Paper - preserve overstacked items
        """);
        source.replace("LootTable/createStackSplitter(ServerLevel, Consumer<ItemStack>)/less_than", """
                        if (skipSplitter || itemstack.getCount() < itemstack.getMaxStackSize()) { // Paper - preserve overstacked items
        """);
        source.replace("before LootTable/Builder/pools", "after LootTable/Builder/functions", """
                private final ImmutableList.Builder<LootPool> pools = ImmutableList.builder();
                private final ImmutableList.Builder<LootItemFunction> functions = ImmutableList.builder();
        """);
    }
}
