package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ShulkerBoxBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before ShulkerBoxBlock/useWithoutItem(BlockState, Level, BlockPos, Player, BlockHitResult)/call canOpen", "after ShulkerBoxBlock/useWithoutItem(BlockState, Level, BlockPos, Player, BlockHitResult)/call openMenu", """
                    && canOpen(state, level, pos, shulkerBoxBlockEntity) // Paper - Fix InventoryOpenEvent cancellation - expand if for belows check
                    && player.openMenu(shulkerBoxBlockEntity).isPresent()) { // Paper - Fix InventoryOpenEvent cancellation
        """);
        source.replace("ShulkerBoxBlock/playerWillDestroy(Level, BlockPos, BlockState, Player)/call unpackLootTable", """
                        shulkerBoxBlockEntity.unpackLootTable(player, true); // Paper - force clear loot table so replenish data isn't persisted in the stack
        """);
        source.insert("before ShulkerBoxBlock/getDrops(BlockState, LootParams.Builder)/instance_of", "        Runnable reAdd = null; // Paper\n");
        source.insert("before ShulkerBoxBlock/getDrops(BlockState, LootParams.Builder)/call withDynamicDrop", """
                    // Paper start - clear loot table if it was already used
                    if (shulkerBoxBlockEntity.lootableData().getLastFill() != -1 || !params.getLevel().paperConfig().lootables.retainUnlootedShulkerBoxLootTableOnNonPlayerBreak) {
                        net.minecraft.resources.ResourceKey<net.minecraft.world.level.storage.loot.LootTable> lootTableResourceKey = shulkerBoxBlockEntity.getLootTable();
                        reAdd = () -> shulkerBoxBlockEntity.setLootTable(lootTableResourceKey);
                        shulkerBoxBlockEntity.setLootTable(null);
                    }
                    // Paper end - clear loot table if it was already used
        """);
        source.insert("before ShulkerBoxBlock/getDrops(BlockState, LootParams.Builder)/call getDrops", """
                // Paper start - re-set loot table if it was cleared
                try {
        """);
        source.insert("after ShulkerBoxBlock/getDrops(BlockState, LootParams.Builder)/call getDrops", """
                } finally {
                    if (reAdd != null) reAdd.run();
                }
                // Paper end - re-set loot table if it was cleared
        """);
    }
}
