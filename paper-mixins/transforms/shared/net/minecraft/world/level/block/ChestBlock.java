package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ChestBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("ChestBlock/anonymous/acceptDouble(ChestBlockEntity, ChestBlockEntity)/access of [2/2]", """
                    return Optional.of(org.bukkit.craftbukkit.inventory.CraftInventoryDoubleChest.Provider.wrap(new MenuProvider() { // CraftBukkit - wrap for identification
        """);
        source.replace("ChestBlock/anonymous/acceptDouble(ChestBlockEntity, ChestBlockEntity)/anonymous/getDisplayName()/call translatable", """
                                return second.hasCustomName() ? second.getDisplayName() : Component.translatable("container.chestDouble"); // Paper - diff on change - CraftDoubleChestInventoryViewBuilder.defaultTitle
        """);
        source.replace("after ChestBlock/anonymous/acceptDouble(ChestBlockEntity, ChestBlockEntity)/anonymous/getDisplayName()", "after ChestBlock/anonymous/acceptDouble(ChestBlockEntity, ChestBlockEntity)/anonymous", """
                    }, (CompoundContainer) container)); // CraftBukkit - wrap for identification
        """);
        source.replace("before ChestBlock/useWithoutItem(BlockState, Level, BlockPos, Player, BlockHitResult)/not_equal_to", "after ChestBlock/useWithoutItem(BlockState, Level, BlockPos, Player, BlockHitResult)/call openMenu", """
                    if (menuProvider != null && player.openMenu(menuProvider).isPresent()) { // Paper - Fix InventoryOpenEvent cancellation
        """);
        source.replace("ChestBlock/getMenuProvider(BlockState, Level, BlockPos)/call apply", """
            // CraftBukkit start
                return this.getMenuProvider(state, level, pos, false);
            }

            public @Nullable MenuProvider getMenuProvider(final BlockState state, final Level level, final BlockPos pos, final boolean ignoreObstructions) {
                return this.combine(state, level, pos, ignoreObstructions).apply(MENU_PROVIDER_COMBINER).orElse(null);
            // CraftBukkit end
        """);
        source.insert("before ChestBlock/isCatSittingOnChest(LevelAccessor, BlockPos)/call getX", """
                // Paper start - Option to disable chest cat detection
                if (level.getMinecraftWorld().paperConfig().entities.behavior.disableChestCatDetection) {
                    return false;
                }
                // Paper end - Option to disable chest cat detection
        """);
    }
}
