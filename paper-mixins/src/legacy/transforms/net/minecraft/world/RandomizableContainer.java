package io.papermc.paper.transforms.net.minecraft.world;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class RandomizableContainer implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace(
            //? if >= 1.21.3 {
            "before RandomizableContainer/setLootTable(ResourceKey<LootTable>, long)", "after RandomizableContainer/setLootTable(ResourceKey<LootTable>, long)/modifiers",
            //?} else {
            /*"before RandomizableContainer/setLootTable(ResourceKey<LootTable>, long)", "head RandomizableContainer/setLootTable(ResourceKey<LootTable>, long)",
            *///?}
            """
            default void setLootTable(@Nullable ResourceKey<LootTable> lootTableId, long lootTableSeed) { // Paper - add nullable
        """);
        source.replace("RandomizableContainer/tryLoadLootTable(CompoundTag)/call parse", """
                    this.setLootTable(net.minecraft.Optionull.map(ResourceLocation.tryParse(nbt.getString("LootTable")), rl -> ResourceKey.create(Registries.LOOT_TABLE, rl))); // Paper - Validate ResourceLocation
                    if (this.lootableData() != null && this.getLootTable() != null) this.lootableData().loadNbt(nbt); // Paper - LootTable API
        """);
        source.replace("before RandomizableContainer/tryLoadLootTable(CompoundTag)/return [1/2]", "tail RandomizableContainer/tryLoadLootTable(CompoundTag)/block [2/5]", """
                    return this.lootableData() == null; // Paper - only track the loot table if there is chance for replenish
        """);
        source.insert("before RandomizableContainer/trySaveLootTable(CompoundTag)/l", """
                    if (this.lootableData() != null) this.lootableData().saveNbt(nbt); // Paper - LootTable API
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
        source.replace(
            //? if >= 1.21.3 {
            "RandomizableContainer/unpackLootTable(Player)/conditional_and",
            //?} else {
            /*"after RandomizableContainer/unpackLootTable(Player)/resourceKey", "before RandomizableContainer/unpackLootTable(Player)/lootTable",
            *///?}
            """
                // Paper start - LootTable API
                lootReplenish: if (resourceKey != null && level != null && level.getServer() != null) {
                    if (this.lootableData() != null && !this.lootableData().shouldReplenish(this, com.destroystokyo.paper.loottable.PaperLootableInventoryData.CONTAINER, player)) {
                        if (forceClearLootTable) {
                            this.setLootTable(null);
                        }
                        break lootReplenish;
                    }
                    // Paper end - LootTable API
        """);
        source.replace(
            //? if >= 1.21.3 {
            "RandomizableContainer/unpackLootTable(Player)/call setLootTable",
            //?} else {
            /*"before RandomizableContainer/unpackLootTable(Player)/call setLootTable", "before RandomizableContainer/unpackLootTable(Player)/builder",
            *///?}
            """
                    // Paper start - LootTable API
                    if (forceClearLootTable || this.lootableData() == null || this.lootableData().shouldClearLootTable(this, com.destroystokyo.paper.loottable.PaperLootableInventoryData.CONTAINER, player)) {
                        this.setLootTable(null);
                    }
                    // Paper end - LootTable API
        """);
        source.insert("tail RandomizableContainer", """

            // Paper start - LootTable API
            @Nullable @org.jetbrains.annotations.Contract(pure = true)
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
