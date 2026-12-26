package io.papermc.paper.transforms.net.minecraft.world.level.storage.loot;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class LootTable implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before LootTable/createStackSplitter(Consumer<ItemStack>)", """
            @Deprecated // Paper - preserve overstacked items
        """);
        source.insert("head LootTable/createStackSplitter(Consumer<ItemStack>)", """
            // Paper start - preserve overstacked items
                return createStackSplitter(lootConsumer, null);
            }

            public static Consumer<ItemStack> createStackSplitter(Consumer<ItemStack> lootConsumer, @org.jetbrains.annotations.Nullable net.minecraft.server.level.ServerLevel world) {
                boolean skipSplitter = world != null && !world.paperConfig.splitOverstackedLoot;
            // Paper end
        """);
        source.replace("before LootTable/createStackSplitter(Consumer<ItemStack>)/if", "after LootTable/createStackSplitter(Consumer<ItemStack>)/less_than", """
                    if (skipSplitter || itemstack.getCount() < itemstack.getMaxStackSize()) { // Paper - preserve overstacked items
        """);
        source.replace("head LootTable/getRandomItems(LootContext, Consumer<ItemStack>)", "tail LootTable/getRandomItems(LootContext, Consumer<ItemStack>)", """
                this.getRandomItemsRaw(context, LootTable.createStackSplitter(lootConsumer, context.getLevel())); // Paper - preserve overstacked items
        """);
    }
}
