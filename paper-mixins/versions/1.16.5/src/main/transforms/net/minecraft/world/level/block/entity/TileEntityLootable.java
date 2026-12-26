package io.papermc.paper.transforms.net.minecraft.world.level.block.entity;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class TileEntityLootable implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after TileEntityLootable/lootTableSeed", """
            public final com.destroystokyo.paper.loottable.PaperLootableInventoryData lootableData = new com.destroystokyo.paper.loottable.PaperLootableInventoryData(new com.destroystokyo.paper.loottable.PaperTileEntityLootableInventory(this)); // Paper
        """);
        source.insert("head TileEntityLootable/b(NBTTagCompound)", """
                this.lootableData.loadNbt(nbttagcompound); // Paper
        """);
        source.insert("before TileEntityLootable/b(NBTTagCompound)/call getLong", """
                    try { org.bukkit.craftbukkit.util.CraftNamespacedKey.fromMinecraft(this.lootTable); } catch (IllegalArgumentException ex) { this.lootTable = null; } // Paper - validate
        """);
        source.replace("after TileEntityLootable/b(NBTTagCompound)/call getLong", "tail TileEntityLootable/b(NBTTagCompound)/block [2/3]", """
                    return false; // Paper - always load the items, table may still remain
        """);
        source.insert("head TileEntityLootable/c(NBTTagCompound)", """
                this.lootableData.saveNbt(nbttagcompound); // Paper
        """);
        source.replace("before TileEntityLootable/c(NBTTagCompound)/return [2/2]", "tail TileEntityLootable/c(NBTTagCompound)/block [3/4]", """
                    return false; // Paper - always save the items, table may still remain
        """);
        source.replace("head TileEntityLootable/d(EntityHuman)", "before TileEntityLootable/d(EntityHuman)/loottable", """
                if (this.lootableData.shouldReplenish(entityhuman) && this.world.getMinecraftServer() != null) { // Paper
        """);
        source.replace("TileEntityLootable/d(EntityHuman)/assignment", """
                    //this.lootTable = null; // Paper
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
