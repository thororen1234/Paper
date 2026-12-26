package io.papermc.paper.transforms.net.minecraft.world.level.block.entity;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class RandomizableContainerBlockEntity implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after RandomizableContainerBlockEntity/lootTableSeed", """
            public final com.destroystokyo.paper.loottable.PaperLootableInventoryData lootableData = new com.destroystokyo.paper.loottable.PaperLootableInventoryData(new com.destroystokyo.paper.loottable.PaperTileEntityLootableInventory(this)); // Paper
        """);
        source.insert("head RandomizableContainerBlockEntity/tryLoadLootTable(CompoundTag)", """
                this.lootableData.loadNbt(nbt); // Paper
        """);
        source.insert("before RandomizableContainerBlockEntity/tryLoadLootTable(CompoundTag)/call getLong", """
                    try { org.bukkit.craftbukkit.util.CraftNamespacedKey.fromMinecraft(this.lootTable); } catch (IllegalArgumentException ex) { this.lootTable = null; } // Paper - validate
        """);
        source.replace("after RandomizableContainerBlockEntity/tryLoadLootTable(CompoundTag)/call getLong", "tail RandomizableContainerBlockEntity/tryLoadLootTable(CompoundTag)/block [2/3]", """
                    return false; // Paper - always load the items, table may still remain
        """);
        source.insert("head RandomizableContainerBlockEntity/trySaveLootTable(CompoundTag)", """
                this.lootableData.saveNbt(nbt); // Paper
        """);
        source.replace("before RandomizableContainerBlockEntity/trySaveLootTable(CompoundTag)/return [2/2]", "tail RandomizableContainerBlockEntity/trySaveLootTable(CompoundTag)/block [3/4]", """
                    return false; // Paper - always save the items, table may still remain
        """);
        source.replace("head RandomizableContainerBlockEntity/unpackLootTable(Player)", "before RandomizableContainerBlockEntity/unpackLootTable(Player)/call get", """
                if (this.lootableData.shouldReplenish(player) && this.level.getServer() != null) { // Paper
        """);
        source.replace("before RandomizableContainerBlockEntity/unpackLootTable(Player)/assignment", "before RandomizableContainerBlockEntity/unpackLootTable(Player)/builder", """
                    //this.lootTable = null; // Paper
                    this.lootableData.processRefill(player); // Paper
        """);
        source.replace("before RandomizableContainerBlockEntity/isEmpty()/return", "tail RandomizableContainerBlockEntity/isEmpty()",
        //? if >= 1.19.4 {
            """
                // Paper start
                for (final ItemStack itemStack : this.getItems()) {
                    if (!itemStack.isEmpty()) {
                        return false;
                    }
                }
                return true;
                // Paper end
        """);
        //?} else {
        /*    """
                // Paper start
                for (ItemStack itemStack : this.getItems()) {
                    if (!itemStack.isEmpty()) {
                        return false;
                    }
                }
                // Paper end
                return true;
        """);
        *///?}
        source.replace("after RandomizableContainerBlockEntity/getItem(int)/slot", "before RandomizableContainerBlockEntity/getItem(int)/return",
        //? if >= 1.19.4 {
            """
                if (slot == 0) this.unpackLootTable((Player)null); // Paper
        """);
        //?} else {
        /*    """
                if (slot == 0) this.unpackLootTable((Player) null); // Paper
        """);
        *///?}
    }
}
