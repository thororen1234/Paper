package io.papermc.paper.transforms.net.minecraft.world.entity.vehicle;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class AbstractChestBoat implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("AbstractChestBoat/openCustomInventoryScreen(Player)/call openMenu", """
                // Paper - fix inventory open cancel - moved into below if
        """);
        source.replace("before AbstractChestBoat/openCustomInventoryScreen(Player)/if", "after AbstractChestBoat/openCustomInventoryScreen(Player)/use world", """
                if (world instanceof ServerLevel worldserver && player.openMenu(this).isPresent()) { // Paper - Fix InventoryOpenEvent cancellation
        """);
        source.replace("before AbstractChestBoat/createMenu(int, Inventory, Player)/if", "after AbstractChestBoat/createMenu(int, Inventory, Player)/use player", """
                if (this.lootTable != null && player.isSpectator()) { // Paper - LootTable API (TODO spectators can open chests that aren't ready to be re-generated but this doesn't support that)
        """);
        source.replace("after AbstractChestBoat/stopOpen(Player)", "before AbstractChestBoat/use List", """

            // Paper start - LootTable API
            final com.destroystokyo.paper.loottable.PaperLootableInventoryData lootableData = new com.destroystokyo.paper.loottable.PaperLootableInventoryData();

            @Override
            public com.destroystokyo.paper.loottable.PaperLootableInventoryData lootableData() {
                return this.lootableData;
            }
            // Paper end - LootTable API
            // CraftBukkit start
        """);
    }
}
