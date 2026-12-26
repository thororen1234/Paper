package io.papermc.paper.transforms.net.minecraft.world;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class RandomizableContainer implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("RandomizableContainer/setLootTable(ResourceKey<LootTable>, long)/seed", """
            default void setLootTable(final @Nullable ResourceKey<LootTable> lootTable, final long seed) { // Paper - add nullable
        """);
        source.insert("before RandomizableContainer/tryLoadLootTable(ValueInput)/call getLongOr", """
                if (this.lootableData() != null && lootTable != null) this.lootableData().loadNbt(base); // Paper - LootTable API
        """);
        source.replace("RandomizableContainer/tryLoadLootTable(ValueInput)/not_equal_to", """
                return lootTable != null && this.lootableData() == null; // Paper - only track the loot table if there is chance for replenish
        """);
        source.insert("before RandomizableContainer/trySaveLootTable(ValueOutput)/call getLootTableSeed", """
                if (this.lootableData() != null) this.lootableData().saveNbt(base); // Paper - LootTable API
        """);
        source.replace("RandomizableContainer/trySaveLootTable(ValueOutput)/return [2/2]", """
                return this.lootableData() == null; // Paper - only track the loot table if there is chance for replenish
        """);
        source.insert("before RandomizableContainer/unpackLootTable(Player)/call getLevel", """
                // Paper start - LootTable API
                this.unpackLootTable(player, false);
            }
            default void unpackLootTable(@Nullable final Player player, final boolean forceClearLootTable) {
                // Paper end - LootTable API
        """);
        source.replace("RandomizableContainer/unpackLootTable(Player)/conditional_and", """
                // Paper start - LootTable API
                lootReplenish: if (lootTableKey != null && level != null && level.getServer() != null) {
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
        source.insert("before RandomizableContainer/unpackLootTable(Player)/call atCenterOf", "            } // Paper - LootTable API\n");
        source.insert("after RandomizableContainer/unpackLootTable(Player)", """

            // Paper start - LootTable API
            @org.jetbrains.annotations.Contract(pure = true)
            default com.destroystokyo.paper.loottable.@Nullable PaperLootableInventoryData lootableData() {
                return null; // some containers don't really have a "replenish" ability like decorated pots
            }

            default com.destroystokyo.paper.loottable.PaperLootableInventory getLootableInventory() {
                org.bukkit.block.Block block = org.bukkit.craftbukkit.block.CraftBlock.at(java.util.Objects.requireNonNull(this.getLevel(), "Cannot manage loot tables on block entities not in world"), this.getBlockPos());
                return (com.destroystokyo.paper.loottable.PaperLootableInventory) block.getState(false);
            }
            // Paper end - LootTable API
        """);
    }
}
