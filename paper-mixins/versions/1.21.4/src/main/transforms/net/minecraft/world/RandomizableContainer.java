package io.papermc.paper.transforms.net.minecraft.world;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class RandomizableContainer implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before RandomizableContainer/setLootTable(ResourceKey<LootTable>, long)", "after RandomizableContainer/setLootTable(ResourceKey<LootTable>, long)/seed", """
            default void setLootTable(@Nullable ResourceKey<LootTable> lootTable, long seed) { // Paper - add nullable
        """);
        source.replace("RandomizableContainer/tryLoadLootTable(CompoundTag)/call parse", """
                    this.setLootTable(net.minecraft.Optionull.map(ResourceLocation.tryParse(tag.getString("LootTable")), rl -> ResourceKey.create(Registries.LOOT_TABLE, rl))); // Paper - Validate ResourceLocation
                    if (this.lootableData() != null && this.getLootTable() != null) this.lootableData().loadNbt(tag); // Paper - LootTable API
        """);
        source.replace("before RandomizableContainer/tryLoadLootTable(CompoundTag)/return [1/2]", "tail RandomizableContainer/tryLoadLootTable(CompoundTag)/block [2/5]", """
                    return this.lootableData() == null; // Paper - only track the loot table if there is chance for replenish
        """);
        source.insert("before RandomizableContainer/trySaveLootTable(CompoundTag)/lootTableSeed", """
                    if (this.lootableData() != null) this.lootableData().saveNbt(tag); // Paper - LootTable API
        """);
        source.replace("before RandomizableContainer/trySaveLootTable(CompoundTag)/return [2/2]", "tail RandomizableContainer/trySaveLootTable(CompoundTag)/block [3/4]", """
                    return this.lootableData() == null; // Paper - only track the loot table if there is chance for replenish
        """);
        source.insert("head RandomizableContainer/unpackLootTable(Player)", """
                // Paper start - LootTable API
                this.unpackLootTable(player, false);
            }
            default void unpackLootTable(@Nullable final Player player, final boolean forceClearLootTable) {
                // Paper end - LootTable API
        """);
        source.replace("RandomizableContainer/unpackLootTable(Player)/conditional_and", """
                // Paper start - LootTable API
                lootReplenish: if (lootTable != null && level != null && level.getServer() != null) {
                    if (this.lootableData() != null && !this.lootableData().shouldReplenish(this, com.destroystokyo.paper.loottable.PaperLootableInventoryData.CONTAINER, player)) {
                        if (forceClearLootTable) {
                            this.setLootTable(null);
                        }
                        break lootReplenish;
                    }
                    // Paper end - LootTable API
        """);
        source.insert("before RandomizableContainer/unpackLootTable(Player)/call setLootTable", """
                    if (forceClearLootTable || this.lootableData() == null || this.lootableData().shouldClearLootTable(this, com.destroystokyo.paper.loottable.PaperLootableInventoryData.CONTAINER, player)) { // Paper - LootTable API
        """);
        source.insert("before RandomizableContainer/unpackLootTable(Player)/builder", """
                    } // Paper - LootTable API
        """);
        source.insert("tail RandomizableContainer", """

            // Paper start - LootTable API
            @Nullable
            @org.jetbrains.annotations.Contract(pure = true)
            default com.destroystokyo.paper.loottable.PaperLootableInventoryData lootableData() {
                return null; // some containers don't really have a "replenish" ability like decorated pots
            }

            default com.destroystokyo.paper.loottable.PaperLootableInventory getLootableInventory() {
                final org.bukkit.block.Block block = org.bukkit.craftbukkit.block.CraftBlock.at(java.util.Objects.requireNonNull(this.getLevel(), "Cannot manage loot tables on block entities not in world"), this.getBlockPos());
                return (com.destroystokyo.paper.loottable.PaperLootableInventory) block.getState(false);
            }
            // Paper end - LootTable API
        """);
    }
}
