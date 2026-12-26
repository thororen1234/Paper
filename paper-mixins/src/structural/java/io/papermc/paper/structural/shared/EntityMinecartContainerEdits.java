package io.papermc.paper.structural.shared;

import io.papermc.paper.structural.Source;

public final class EntityMinecartContainerEdits {

    private EntityMinecartContainerEdits() {
    }

    public static void addLootableInventory(final Source source) {
        source.insert("tail EntityMinecartContainer", """

            // Paper start
            private final CraftLootableInventoryData lootableData = new CraftLootableInventoryData(this);

            @Override
            public CraftLootableInventoryData getLootableData() {
                return lootableData;
            }

            @Override
            public LootableInventory getAPILootableInventory() {
                return (LootableInventory) this.getBukkitEntity();
            }

            @Override
            public World getNMSWorld() {
                return this.world;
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
                this.c = (MinecraftKey) null;
            }
            // Paper end
        """);
    }
}
