package io.papermc.paper.transforms.net.minecraft.world.level.storage.loot;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class LootTable implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after LootTable/use ItemStack", """
            public org.bukkit.craftbukkit.CraftLootTable craftLootTable; // CraftBukkit
        """);
        source.insert("head LootTable/createStackSplitter(ServerLevel, Consumer<ItemStack>)", """
                boolean skipSplitter = level != null && !level.paperConfig().fixes.splitOverstackedLoot; // Paper - preserve overstacked items
        """);
        source.replace("LootTable/createStackSplitter(ServerLevel, Consumer<ItemStack>)/less_than", """
                        if (skipSplitter || itemStack.getCount() < itemStack.getMaxStackSize()) { // Paper - preserve overstacked items
        """);
        source.insert("head LootTable/fill(Container, LootParams, long)", """
                // CraftBukkit start
                this.fillInventory(container, params, seed, false);
            }

            public void fillInventory(Container container, LootParams params, long seed, boolean plugin) {
                // CraftBukkit end
        """);
        source.insert("before LootTable/fill(Container, LootParams, long)/use List", """
                // CraftBukkit start
                org.bukkit.event.world.LootGenerateEvent event = org.bukkit.craftbukkit.event.CraftEventFactory.callLootGenerateEvent(container, this, lootContext, randomItems, plugin);
                if (event.isCancelled()) {
                    return;
                }
                randomItems = event.getLoot().stream().map(org.bukkit.craftbukkit.inventory.CraftItemStack::asNMSCopy).collect(ObjectArrayList.toList());
                // CraftBukkit end
        """);
    }
}
