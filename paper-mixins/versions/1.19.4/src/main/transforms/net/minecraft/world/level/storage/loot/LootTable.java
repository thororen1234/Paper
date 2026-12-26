package io.papermc.paper.transforms.net.minecraft.world.level.storage.loot;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class LootTable implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before LootTable/createStackSplitter(LootContext, Consumer<ItemStack>)", """
            // Paper start - preserve overstacked items
            @Deprecated
        """);
        source.insert("head LootTable/createStackSplitter(LootContext, Consumer<ItemStack>)", """
                return createStackSplitter(context, consumer, null);
            }
            public static Consumer<ItemStack> createStackSplitter(LootContext context, Consumer<ItemStack> consumer, @org.jetbrains.annotations.Nullable net.minecraft.server.level.ServerLevel level) {
                boolean skipSplitter = level != null && !level.paperConfig().fixes.splitOverstackedLoot;
                // Paper end
        """);
        source.replace("LootTable/createStackSplitter(LootContext, Consumer<ItemStack>)/less_than", """
                        if (skipSplitter || itemstack.getCount() < itemstack.getMaxStackSize()) { // Paper - preserve overstacked items
        """);
        source.insert("after LootTable/createStackSplitter(LootContext, Consumer<ItemStack>)/i", """

        """);
        source.replace("head LootTable/getRandomItems(LootContext, Consumer<ItemStack>)", "tail LootTable/getRandomItems(LootContext, Consumer<ItemStack>)", """
                this.getRandomItemsRaw(context, LootTable.createStackSplitter(context, lootConsumer, context.getLevel())); // Paper - preserve overstacked items
        """);
    }
}
