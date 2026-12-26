package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ShulkerBoxBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        //? if >= 1.21.3 {
        source.replace("before ShulkerBoxBlock/useWithoutItem(BlockState, Level, BlockPos, Player, BlockHitResult)/use state", "after ShulkerBoxBlock/useWithoutItem(BlockState, Level, BlockPos, Player, BlockHitResult)/call openMenu", """
                    && canOpen(state, world, pos, shulkerBoxBlockEntity) // Paper - Fix InventoryOpenEvent cancellation - expand if for belows check
                    && player.openMenu(shulkerBoxBlockEntity).isPresent()) {  // Paper - Fix InventoryOpenEvent cancellation
        """);
        //?} else {
        /*source.replace("after ShulkerBoxBlock/useWithoutItem(BlockState, Level, BlockPos, Player, BlockHitResult)/instance_of", "after ShulkerBoxBlock/useWithoutItem(BlockState, Level, BlockPos, Player, BlockHitResult)/call openMenu", """
                    if (canOpen(state, world, pos, shulkerBoxBlockEntity) && player.openMenu(shulkerBoxBlockEntity).isPresent()) { // Paper - Fix InventoryOpenEvent cancellation
        """);
        *///?}
        source.replace("ShulkerBoxBlock/playerWillDestroy(Level, BlockPos, BlockState, Player)/call unpackLootTable", """
                        shulkerBoxBlockEntity.unpackLootTable(player, true); // Paper - force clear loot table so replenish data isn't persisted in the stack
        """);
        source.insert("before ShulkerBoxBlock/getDrops(BlockState, LootParams.Builder)/if", """
                Runnable reAdd = null; // Paper
        """);
        source.insert(
            //? if >= 1.21.3 {
            "before ShulkerBoxBlock/getDrops(BlockState, LootParams.Builder)/assignment",
            //?} else {
            /*"after ShulkerBoxBlock/getDrops(BlockState, LootParams.Builder)/instance_of",
            *///?}
            """
                    // Paper start - clear loot table if it was already used
                    if (shulkerBoxBlockEntity.lootableData().getLastFill() != -1 || !builder.getLevel().paperConfig().lootables.retainUnlootedShulkerBoxLootTableOnNonPlayerBreak) {
                        net.minecraft.resources.ResourceKey<net.minecraft.world.level.storage.loot.LootTable> lootTableResourceKey = shulkerBoxBlockEntity.getLootTable();
                        reAdd = () -> shulkerBoxBlockEntity.setLootTable(lootTableResourceKey);
                        shulkerBoxBlockEntity.setLootTable(null);
                    }
                    // Paper end
        """);
        source.insert("before ShulkerBoxBlock/getDrops(BlockState, LootParams.Builder)/return", """
                // Paper start - re-set loot table if it was cleared
                try {
        """);
        source.insert("tail ShulkerBoxBlock/getDrops(BlockState, LootParams.Builder)", """
                } finally {
                    if (reAdd != null) reAdd.run();
                }
                // Paper end - re-set loot table if it was cleared
        """);
    }
}
