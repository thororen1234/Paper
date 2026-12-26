package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class TileEntityLootable implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after package", """

        import com.destroystokyo.paper.loottable.CraftLootableInventoryData; // Paper
        import com.destroystokyo.paper.loottable.CraftLootableInventory; // Paper
        import com.destroystokyo.paper.loottable.LootableInventory; // Paper
        """);
        source.replace("before TileEntityLootable", "head TileEntityLootable", """
        public abstract class TileEntityLootable extends TileEntityContainer implements ILootable, CraftLootableInventory { // Paper
        """);
        source.replace("after TileEntityLootable/m", "after TileEntityLootable/n", """
            protected long n; public long getLootTableSeed() { return n; } // Paper - OBFHELPER
        """);
        source.insert("head TileEntityLootable/c(NBTTagCompound)", """
                lootableData.loadNbt(nbttagcompound); // Paper
        """);
        source.replace("after TileEntityLootable/c(NBTTagCompound)/call getLong", "tail TileEntityLootable/c(NBTTagCompound)/block [2/3]", """
                    return false; // Paper - always load the items, table may still remain
        """);
        source.insert("head TileEntityLootable/d(NBTTagCompound)", """
                lootableData.saveNbt(nbttagcompound); // Paper
        """);
        source.replace("before TileEntityLootable/d(NBTTagCompound)/return [1/2]", "tail TileEntityLootable/d(NBTTagCompound)/block [2/4]", """
                    return false; // Paper - always save the items, table may still remain
        """);
        source.replace(
            //? if >= 1.12.2 {
            "head TileEntityLootable/d(EntityHuman)", "before TileEntityLootable/d(EntityHuman)/loottable",
            //?} else {
            /*"head TileEntityLootable/d(EntityHuman)", "before TileEntityLootable/d(EntityHuman)/call ak",
            *///?}
            """
                if (lootableData.shouldReplenish(entityhuman)) { // Paper
        """);
        source.replace("before TileEntityLootable/d(EntityHuman)/assignment [1/3]", "before TileEntityLootable/d(EntityHuman)/random", """
                    lootableData.processRefill(entityhuman); // Paper
        """);
        source.insert("before TileEntityLootable/b()", """
            public MinecraftKey getLootTableKey() { return b(); } // Paper - OBFHELPER
        """);
        source.insert("before TileEntityLootable/a(MinecraftKey, long)", """
            public void setLootTable(MinecraftKey key, long seed) { a(key, seed);} // Paper - OBFHELPER
        """);
        source.insert("tail TileEntityLootable", """

            // Paper start - LootTable API
            private final CraftLootableInventoryData lootableData = new CraftLootableInventoryData(this);

            @Override
            public CraftLootableInventoryData getLootableData() {
                return lootableData;
            }

            @Override
            public LootableInventory getAPILootableInventory() {
                return (LootableInventory) getBukkitWorld().getBlockAt(MCUtil.toLocation(world, getPosition())).getState();
            }

            @Override
            public World getNMSWorld() {
                return world;
            }

            public String getLootTableName() {
                final MinecraftKey key = getLootTableKey();
                return key != null ? key.toString() : null;
            }

            @Override
            public String setLootTable(String name, long seed) {
                String prev = getLootTableName();
                setLootTable(new MinecraftKey(name), seed);
                return prev;
            }

            @Override
            public void clearLootTable() {
                //noinspection RedundantCast
                this.m = (MinecraftKey) null;
            }
            // Paper end

        """);
    }
}
