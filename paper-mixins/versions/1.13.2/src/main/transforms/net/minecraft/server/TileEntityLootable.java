package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class TileEntityLootable implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before TileEntityLootable/g", "after TileEntityLootable/h", """
            protected MinecraftKey g; public MinecraftKey getLootTableKey() { return g; } public void setLootTable(MinecraftKey key) { g = key; } // Paper - OBFHELPER
            protected long h; public long getSeed() { return h; } public void setSeed(long seed) { h = seed; } // Paper - OBFHELPER
        """);
        source.insert("after TileEntityLootable/i", """
            public final com.destroystokyo.paper.loottable.PaperLootableInventoryData lootableData = new com.destroystokyo.paper.loottable.PaperLootableInventoryData(new com.destroystokyo.paper.loottable.PaperTileEntityLootableInventory(this)); // Paper
        """);
        source.insert("head TileEntityLootable/d(NBTTagCompound)", """
                lootableData.loadNbt(nbttagcompound); // Paper
        """);
        source.replace("after TileEntityLootable/d(NBTTagCompound)/call getLong", "tail TileEntityLootable/d(NBTTagCompound)/block [2/3]", """
                    return false; // Paper - always load the items, table may still remain
        """);
        source.insert("head TileEntityLootable/e(NBTTagCompound)", """
                lootableData.saveNbt(nbttagcompound); // Paper
        """);
        source.replace("before TileEntityLootable/e(NBTTagCompound)/return [2/2]", "tail TileEntityLootable/e(NBTTagCompound)/block [3/4]", """
                    return false; // Paper - always save the items, table may still remain
        """);
        source.replace("head TileEntityLootable/d(EntityHuman)", "before TileEntityLootable/d(EntityHuman)/loottable", """
                if (lootableData.shouldReplenish(entityhuman) && this.world.getMinecraftServer() != null) { // Paper
        """);
        source.replace("before TileEntityLootable/d(EntityHuman)/assignment [1/3]", "before TileEntityLootable/d(EntityHuman)/random", """
                    lootableData.processRefill(entityhuman); // Paper
        """);
    }
}
