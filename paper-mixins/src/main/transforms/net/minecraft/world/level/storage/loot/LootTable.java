package io.papermc.paper.transforms.net.minecraft.world.level.storage.loot;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class LootTable implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after LootTable/modifier", "    public org.bukkit.craftbukkit.CraftLootTable craftLootTable; // CraftBukkit\n");
        source.insert("before LootTable/createStackSplitter(ServerLevel, Consumer<ItemStack>)/result", """
                boolean skipSplitter = level != null && !level.paperConfig().fixes.splitOverstackedLoot; // Paper - preserve overstacked items
        """);
        source.replace("LootTable/createStackSplitter(ServerLevel, Consumer<ItemStack>)/less_than", """
                        if (skipSplitter || result.getCount() < result.getMaxStackSize()) { // Paper - preserve overstacked items
        """);
        source.replace("LootTable/fill(Container, LootParams, long)/call create", """
                // CraftBukkit start
                this.fill(container, params, optionalRandomSeed == 0L ? null : RandomSource.create(optionalRandomSeed), false);
            }

            public void fill(Container container, LootParams params, RandomSource randomSource, boolean plugin) {
                // CraftBukkit end
                LootContext context = new LootContext.Builder(params).withOptionalRandomSource(randomSource).create(this.randomSequence);
        """);
        source.insert("before LootTable/fill(Container, LootParams, long)/call getAvailableSlots", """
                // CraftBukkit start
                org.bukkit.event.world.LootGenerateEvent event = org.bukkit.craftbukkit.event.CraftEventFactory.callLootGenerateEvent(container, this, context, itemStacks, plugin);
                if (event.isCancelled()) {
                    return;
                }
                itemStacks = event.getLoot().stream().map(org.bukkit.craftbukkit.inventory.CraftItemStack::asNMSCopy).collect(ObjectArrayList.toList());
                // CraftBukkit end
        """);
    }
}
