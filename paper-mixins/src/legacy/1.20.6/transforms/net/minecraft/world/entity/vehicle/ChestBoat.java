package io.papermc.paper.transforms.net.minecraft.world.entity.vehicle;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ChestBoat implements SourceMixin {

    @Override
    public void apply(final Source source) {
        //? if >= 1.21.1 {
        source.replace("after ChestBoat/openCustomInventoryScreen(Player)/player", "after ChestBoat/openCustomInventoryScreen(Player)/call level", """
                if (!player.level().isClientSide && player.openMenu(this).isPresent()) { // Paper - Fix InventoryOpenEvent cancellation
        """);
        //?}
        source.replace("before ChestBoat/createMenu(int, Inventory, Player)/if", "after ChestBoat/createMenu(int, Inventory, Player)/not_equal_to", """
                if (this.lootTable != null && player.isSpectator()) { // Paper - LootTable API (TODO spectators can open chests that aren't ready to be re-generated but this doesn't support that)
        """);
        source.replace("after ChestBoat/stopOpen(Player)", "before ChestBoat/transaction", """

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
