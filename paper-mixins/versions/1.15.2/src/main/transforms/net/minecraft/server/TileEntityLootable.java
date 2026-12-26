package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class TileEntityLootable implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("after TileEntityLootable/annotation", "after TileEntityLootable/lootTableSeed", """
            public MinecraftKey lootTable; public MinecraftKey getLootTableKey() { return this.lootTable; } public void setLootTable(final MinecraftKey key) { this.lootTable = key; } // Paper - OBFHELPER
            public long lootTableSeed; public long getSeed() { return this.lootTableSeed; } public void setSeed(final long seed) { this.lootTableSeed = seed; } // Paper - OBFHELPER
            public final com.destroystokyo.paper.loottable.PaperLootableInventoryData lootableData = new com.destroystokyo.paper.loottable.PaperLootableInventoryData(new com.destroystokyo.paper.loottable.PaperTileEntityLootableInventory(this)); // Paper
        """);
        source.insert("head TileEntityLootable/d(NBTTagCompound)", """
                this.lootableData.loadNbt(nbttagcompound); // Paper
        """);
        source.replace("after TileEntityLootable/d(NBTTagCompound)/call getLong", "tail TileEntityLootable/d(NBTTagCompound)/block [2/3]", """
                    return false; // Paper - always load the items, table may still remain
        """);
        source.insert("head TileEntityLootable/e(NBTTagCompound)", """
                this.lootableData.saveNbt(nbttagcompound); // Paper
        """);
        source.replace("before TileEntityLootable/e(NBTTagCompound)/return [2/2]", "tail TileEntityLootable/e(NBTTagCompound)/block [3/4]", """
                    return false; // Paper - always save the items, table may still remain
        """);
        source.replace("head TileEntityLootable/d(EntityHuman)", "before TileEntityLootable/d(EntityHuman)/loottable", """
                if (this.lootableData.shouldReplenish(entityhuman) && this.world.getMinecraftServer() != null) { // Paper
        """);
        source.replace("TileEntityLootable/d(EntityHuman)/assignment", """
                    this.lootableData.processRefill(entityhuman); // Paper
        """);
        source.replace("after TileEntityLootable/isEmpty()/call d", "tail TileEntityLootable/isEmpty()", """
                // Paper start
                for (ItemStack itemStack : this.f()) {
                    if (!itemStack.isEmpty()) {
                        return false;
                    }
                }
                // Paper end
                return true;
        """);
        source.replace("after TileEntityLootable/getItem(int)/i", "after TileEntityLootable/getItem(int)/call d", """
                if (i == 0) this.d((EntityHuman) null); // Paper
        """);
    }
}
