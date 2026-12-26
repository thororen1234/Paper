package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ChestBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before ChestBlock/codec()", """
            // CraftBukkit start
            public static class DoubleInventory implements MenuProvider {

                private final ChestBlockEntity tileentitychest;
                private final ChestBlockEntity tileentitychest1;
                public final CompoundContainer inventorylargechest;

                public DoubleInventory(ChestBlockEntity tileentitychest, ChestBlockEntity tileentitychest1, CompoundContainer inventorylargechest) {
                    this.tileentitychest = tileentitychest;
                    this.tileentitychest1 = tileentitychest1;
                    this.inventorylargechest = inventorylargechest;
                }

                @Nullable
                @Override
                public AbstractContainerMenu createMenu(int syncId, Inventory playerInventory, Player player) {
                    if (this.tileentitychest.canOpen(player) && this.tileentitychest1.canOpen(player)) {
                        this.tileentitychest.unpackLootTable(playerInventory.player);
                        this.tileentitychest1.unpackLootTable(playerInventory.player);
                        return ChestMenu.sixRows(syncId, playerInventory, this.inventorylargechest);
                    } else {
                        return null;
                    }
                }

                @Override
                public Component getDisplayName() {
                    return (Component) (this.tileentitychest.hasCustomName() ? this.tileentitychest.getDisplayName() : (this.tileentitychest1.hasCustomName() ? this.tileentitychest1.getDisplayName() : Component.translatable("container.chestDouble")));
                }
            };
            // CraftBukkit end

        """);
        source.replace("before ChestBlock/useWithoutItem(BlockState, Level, BlockPos, Player, BlockHitResult)/not_equal_to", "after ChestBlock/useWithoutItem(BlockState, Level, BlockPos, Player, BlockHitResult)/call openMenu", """
                    if (menuProvider != null && player.openMenu(menuProvider).isPresent()) { // Paper - Fix InventoryOpenEvent cancellation
        """);
        source.replace("head ChestBlock/getMenuProvider(BlockState, Level, BlockPos)/block", "tail ChestBlock/getMenuProvider(BlockState, Level, BlockPos)", """
            // CraftBukkit start
                return this.getMenuProvider(state, level, pos, false);
            }

            @Nullable
            public MenuProvider getMenuProvider(BlockState state, Level level, BlockPos pos, boolean ignoreObstructions) {
                return this.combine(state, level, pos, ignoreObstructions).apply(MENU_PROVIDER_COMBINER).orElse(null);
            // CraftBukkit end
        """);
        source.insert("head ChestBlock/isCatSittingOnChest(LevelAccessor, BlockPos)", """
                // Paper start - Option to disable chest cat detection
                if (level.getMinecraftWorld().paperConfig().entities.behavior.disableChestCatDetection) {
                    return false;
                }
                // Paper end - Option to disable chest cat detection
        """);
    }
}
